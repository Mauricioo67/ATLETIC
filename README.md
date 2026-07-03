# ATLETIC — Seguimiento Deportivo para Atletas

Aplicación Android para entrenadores y atletas de atletismo. Gestiona atletas, planes de entrenamiento, sesiones, marcas, observaciones técnicas y lesiones con persistencia en **Firebase Firestore**. Cumple **SOLID** y **principios de seguridad** (ODS 3).

## Build & Configuración

| Propiedad | Valor |
|---|---|
| Lenguaje | Java 11 (source + target) |
| Package | `com.atleatas.proyecto` |
| compileSdk | 36 (minorApiLevel=1) |
| minSdk | 33 (Android 13) |
| targetSdk | 36 |
| AGP | 9.2.1 |
| Gradle | 9.6.0 |
| Configuration cache | ON |

```bash
./gradlew assembleDebug      # Debug (0 errores)
./gradlew assembleRelease     # Release con R8/proguard
```

## Dependencias

Todas via `gradle/libs.versions.toml`.

| Librería | Versión | Uso |
|---|---|---|
| AppCompat | 1.7.1 | Compatibilidad AndroidX |
| Material | 1.14.0 | Material 3 (temas, componentes) |
| ConstraintLayout | 2.2.1 | Layouts complejos |
| Activity KTX | 1.13.0 | Activity result API |
| RecyclerView | 1.4.0 | Listas |
| SwipeRefreshLayout | 1.1.0 | Pull-to-refresh |
| Firebase BOM | 33.12.0 | Plataforma Firebase |
| Firestore | (BOM) | Base de datos NoSQL |
| Firebase Auth | (BOM) | Autenticación |
| Security Crypto | 1.0.0 | EncryptedSharedPreferences |

## Visión general

**80 archivos Java** organizados en 9 paquetes, 7 colecciones Firestore, 20 Activities, 7 adapters, 7 repositorios (interfaz + impl), 8 servicios, 16 utilidades.

### Arquitectura

```
ProyectoApplication
  └── AppContainer (composition root)
        inyecta → 8 Services → 7 Repository interfaces → 7 RepositoryImpl (Firestore)
```

### Modelo — 7 colecciones Firestore

| Colección | ID | Entidad |
|---|---|---|
| `entrenadores/{uid}` | Auth UID | Entrenador (nombre, email, fechaCreacion) |
| `atletas/{uid}` | Auth UID | Atleta (nombre, apellido, fechaNac, categoria, nivel, email, tel, entrenadorId, activo, peso, altura, frecuenciaCardiaca, obsMedicas, alergias) |
| `planes/{autoId}` | Auto | PlanEntrenamiento (atletaId, entrenadorId, nombre, desc, etapa, fechas, activo) |
| `sesiones/{autoId}` | Auto | SesionEntrenamiento (planId, atletaId, entrenadorId, fecha, duracion, desc, completada, notas, direccion, lat, lng) |
| `marcas/{autoId}` | Auto | Marca (atletaId, entrenadorId, prueba, marca, fecha, tipo, ubicacion, lat, lng, notas) |
| `observaciones/{autoId}` | Auto | ObservacionTecnica (atletaId, sesionId, entrenadorId, fecha, aspecto, observacion, recomendacion) |
| `lesiones/{autoId}` | Auto | Lesion (atletaId, entrenadorId, tipo, desc, fechaLesion, fechaRecuperacion, gravedad, estado, zonaCorporal, notas, fechaCreacion) |

**6 Enums:** Categoria (SUB10–MASTER), Nivel, Etapa, TipoMarca, Gravedad (LEVE/MODERADA/GRAVE), EstadoLesion (ACTIVA/EN_RECUPERACION/RECUPERADA)

### Código por paquete

| Paquete | # | Contenido |
|---|---|---|
| `activities/` | 20 | Login (LAUNCHER), Registro, Main dashboard coach, AtletaHome dashboard atleta, CRUD lists/forms/detail para cada entidad, Cronometro, Lesiones |
| `adapter/` | 7 | BaseTwoLineAdapter (OCP) + 6 concretos |
| `enums/` | 6 | Categoria, Nivel, Etapa, TipoMarca, Gravedad, EstadoLesion |
| `model/` | 7 | POJOs con @DocumentId |
| `repository/` | 7+7 | Interfaces + implementaciones Firestore |
| `service/` | 8 | Atleta, Auth, Entrenador, Plan, Sesion, Marca, Observacion, Lesion |
| `utils/` | 16 | BaseActivity, AuthManager, CoachSessionManager, CredentialStore, AccountCreationHelper, AgeCalculator, CoachNameLoader, DatePickerHelper, DefaultAccountInitializer, ErrorHandler, FirestoreCallback, FirestoreCollections, PermissionChecker, GpsLocator, GeocoderService, LocationHelper |
| `di/` | 1 | AppContainer |

### Cardinalidad

- `Entrenador` 1 ──── N {atletas, planes, sesiones, marcas, observaciones, lesiones}
- `Atleta` 1 ──── N {planes, sesiones, marcas, observaciones, lesiones}
- `Plan` 1 ──── 0..N `Sesion` (opcional)
- `Sesion` 1 ──── 0..N `Observacion` (opcional)

### Seguridad

- Credenciales cifradas (EncryptedSharedPreferences AES256-GCM, fail closed)
- Backup deshabilitado, ProGuard/R8 habilitado
- Passwords nunca expuestos en UI (sendPasswordReset)
- Activities no exportadas, min 6 chars password
- Mensajes de error genéricos, sin logs sensibles
- google-services.json ignorado por git

## Principios SOLID aplicados

| Principio | Cómo se aplica | Ejemplos |
|---|---|---|
| **SRP** | Cada clase tiene una responsabilidad única. | `PermissionChecker` solo verifica permisos; `AccountCreationHelper` maneja post-creación; `ErrorHandler` centraliza errores; cada Activity delega en Services. |
| **OCP** | Clases abiertas a extensión, cerradas a modificación. | `BaseTwoLineAdapter` expone `getLayoutResId()` y `createViewHolder()` protegidos para que subclases personalicen sin modificar la base. `ErrorHandler` usa `List<Map.Entry<String,String>>` — agregar error = añadir entry, no modificar el método. |
| **LSP** | Subtipos sustituibles sin alterar el comportamiento. | Todos los adapters concretos heredan de `BaseTwoLineAdapter` sin romper contratos. |
| **ISP** | Interfaces pequeñas y específicas. | 7 interfaces Repository separadas (una por entidad), cada una con métodos específicos de su dominio. |
| **DIP** | Módulos de alto nivel no dependen de implementaciones concretas. | `Services` dependen de interfaces `Repository`, no de `FirebaseFirestore`. `AuthManager` recibe `CoachSessionManager` inyectado. `CredentialStore` recibe `Context` por constructor. `AppContainer` es el composition root que inyecta todas las dependencias. |

### Capas

```
Activities (extienden BaseActivity)
    │  via getContainer().xxxService()
    ▼
Services (lógica de negocio, inyectados vía AppContainer)
    │  dependen de interfaces Repository
    ▼
Repository Interfaces (contratos con FirestoreCallback<T>)
    │
    ▼
Repository Impl (Firestore, aceptan FirebaseFirestore por constructor)
    │
    ▼
Firebase Firestore (persistencia offline)
```

### Inyección de Dependencias

```
ProyectoApplication
    └── FirebaseApp.initializeApp()
    └── firestore = FirebaseFirestore.getInstance()
    └── AppContainer(this, firestore)
            ├── CredentialStore(Context)
            ├── CoachSessionManager(CredentialStore)
            ├── AuthManager(FirebaseAuth, CoachSessionManager)
            ├── AuthService(AtletaRepository, AuthManager, FirebaseAuth)
            ├── EntrenadorService(EntrenadorRepository)
            ├── AtletaService(AtletaRepository)
            ├── PlanEntrenamientoService(PlanEntrenamientoRepository)
            ├── SesionEntrenamientoService(SesionEntrenamientoRepository)
            ├── MarcaService(MarcaRepository)
            ├── ObservacionTecnicaService(ObservacionTecnicaRepository)
            └── LesionService(LesionRepository)
```

## Repositorios (Interfaces)

Cada repositorio es una interfaz Java que define el contrato de acceso a datos. Todas las operaciones son asíncronas vía `FirestoreCallback<T>`.

### `FirestoreCallback<T>` — Callback genérico (ISP)

```java
public interface FirestoreCallback<T> {
    void onSuccess(T result);
    void onError(Exception e);
}
```

### `AtletaRepository`

```java
public interface AtletaRepository {
    void create(Atleta atleta, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Atleta> callback);
    void getAll(FirestoreCallback<List<Atleta>> callback);
    void update(Atleta atleta, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
    void getByCategoria(Categoria categoria, FirestoreCallback<List<Atleta>> callback);
    void getByNivel(Nivel nivel, FirestoreCallback<List<Atleta>> callback);
    void searchByNombre(String query, FirestoreCallback<List<Atleta>> callback);
    void createWithId(Atleta atleta, FirestoreCallback<Void> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Atleta>> callback);
}
```

### `EntrenadorRepository`

```java
public interface EntrenadorRepository {
    void getById(String id, FirestoreCallback<Entrenador> callback);
    void create(Entrenador entrenador, FirestoreCallback<Void> callback);
}
```

### `PlanEntrenamientoRepository`

```java
public interface PlanEntrenamientoRepository {
    void create(PlanEntrenamiento plan, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<PlanEntrenamiento> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<PlanEntrenamiento>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<PlanEntrenamiento>> callback);
    void getAll(FirestoreCallback<List<PlanEntrenamiento>> callback);
    void update(PlanEntrenamiento plan, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
```

### `SesionEntrenamientoRepository`

```java
public interface SesionEntrenamientoRepository {
    void create(SesionEntrenamiento sesion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<SesionEntrenamiento> callback);
    void getByPlanId(String planId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getAll(FirestoreCallback<List<SesionEntrenamiento>> callback);
    void update(SesionEntrenamiento sesion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
```

### `MarcaRepository`

```java
public interface MarcaRepository {
    void create(Marca marca, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Marca> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<Marca>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Marca>> callback);
    void getAll(FirestoreCallback<List<Marca>> callback);
    void update(Marca marca, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
```

### `ObservacionTecnicaRepository`

```java
public interface ObservacionTecnicaRepository {
    void create(ObservacionTecnica observacion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<ObservacionTecnica> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getBySesionId(String sesionId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getAll(FirestoreCallback<List<ObservacionTecnica>> callback);
    void update(ObservacionTecnica observacion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
```

### `LesionRepository`

```java
public interface LesionRepository {
    void create(Lesion lesion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Lesion> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<Lesion>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Lesion>> callback);
    void getAll(FirestoreCallback<List<Lesion>> callback);
    void update(Lesion lesion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
```

## Modelo de Datos — Firestore

| Colección | Document ID | Clase |
|---|---|---|
| `entrenadores` | Firebase Auth UID | `Entrenador` |
| `atletas` | Firebase Auth UID | `Atleta` |
| `planes` | Auto-generado | `PlanEntrenamiento` |
| `sesiones` | Auto-generado | `SesionEntrenamiento` |
| `marcas` | Auto-generado | `Marca` |
| `observaciones` | Auto-generado | `ObservacionTecnica` |
| `lesiones` | Auto-generado | `Lesion` |

## Diagrama de Objetos (Firestore)

```
Leyenda:
  ┌────────────────┐    PK = Primary Key (ID del documento)
  │  Colección      │    FK = Foreign Key (campo que referencia a otra colección)
  │  ├─ id (PK)    │    UID = Firebase Auth UID
  │  ├─ campo1     │    autoId = document ID generado por Firestore
  │  ├─ campo2(FK)─┼─────► ┌────────────────┐
  │  └─ campo3     │       │ colección/{id} │   flecha = FK apunta a su colección destino
  └────────────────┘       └────────────────┘
  Cardinalidad:  1 ────► 1 (1 a 1)     1 ────► N (1 a muchos)     N ────► 1 (muchos a 1)


  ┌─────────────────────────────────────────────────────────────────────────────────┐
  │                        Colecciones Firestore — ATLETIC                          │
  │                                                                                  │
  │  ┌───────────────────────────────┐    ┌─────────────────────────────────────┐   │
  │  │  entrenadores/{uid}           │    │  atletas/{uid}                      │   │
  │  ├───────────────────────────────┤    ├─────────────────────────────────────┤   │
  │  │  id (String, PK = Auth UID)  │    │  id (String, PK = Auth UID)         │   │
  │  │  nombre            (String)  │    │  entrenadorId (String, FK) ──────────┼──┐│
  │  │  email             (String)  │    │  nombre, apellido     (String)       │  ││
  │  │  fechaCreacion     (long)    │    │  fechaNacimiento      (String)       │  ││
  │  └───────────────────────────────┘    │  categoria            (Categoria)   │  ││
  │                                       │  nivel                (Nivel)       │  ││
  │                                       │  email, telefono      (String)      │  ││
  │                                       │  activo               (boolean)     │  ││
  │                                       │  fechaCreacion        (long)        │  ││
  │                                       │  peso                 (double)      │  ││
  │                                       │  altura               (double)      │  ││
  │                                       │  frecuenciaCardiaca   (int)         │  ││
  │                                       │  observacionesMedicas (String)      │  ││
  │                                       │  alergias             (String)      │  ││
  │                                       └─────────────────────────────────────┘  │
  │                                          ▲                           ▲         │
  │                                          │ FK: atletaId              │ FK: atletaId
  │    ┌──────────────────────────────┐      │                           │          │
  │    │  planes/{autoId}             │      │                           │          │
  │    ├──────────────────────────────┤      │                           │          │
  │  ┌─┤  id               (String, PK)      │                           │          │
  │  │ │  atletaId          (String, FK)──────┘                           │          │
  │  │ │  entrenadorId      (String, FK)──────────────────────────────────┼─────────┼──┐
  │  │ │  nombre            (String)        │                             │         │  │
  │  │ │  descripcion       (String)        │                             │         │  │
  │  │ │  etapa             (Etapa)         │    ┌────────────────────────────────┐  │  │
  │  │ │  fechaInicio       (String)        │    │  sesiones/{autoId}            │  │  │
  │  │ │  fechaFin          (String)        │    ├────────────────────────────────┤  │  │
  │  │ │  activo            (boolean)       │  ┌─┤  id               (String, PK) │  │  │
  │  │ └──────────────────────────────┘     │  │ │  atletaId          (String, FK)────┘  │
  │  │                                      │  │ │  planId            (String, FK)──┐    │
  │  │  ┌──────────────────────────────┐    │  │ │  entrenadorId      (String, FK)──┼────┼──┐
  │  │  │  marcas/{autoId}             │    │  │ │  fecha             (String)       │    │  │
  │  │  ├──────────────────────────────┤    │  │ │  duracionMinutos   (int)          │    │  │
  │  │  │  id               (String, PK)    │  │ │  descripcion       (String)       │    │  │
  │  │  │  atletaId          (String, FK)──────┘  │ │  completada        (boolean)      │    │  │
  │  │  │  entrenadorId      (String, FK)───────────┼──────────────────────────────────┘    │  │
  │  │  │  prueba            (String)        │  │ │  notas             (String)       │       │  │
  │  │  │  marca             (String)        │  │ │  direccion         (String)       │       │  │
  │  │  │  fecha             (String)        │  │ │  ubicacionLatitud  (double)       │       │  │
  │  │  │  tipo              (TipoMarca)     │  │ │  ubicacionLongitud (double)       │       │  │
  │  │  │  ubicacion         (String)        │  │ └────────────────────────────────┘       │  │
  │  │  │  ubicacionLatitud  (double)        │  │              ▲          ▲                 │  │
  │  │  │  ubicacionLongitud (double)        │  │              │          │ FK: atletaId    │  │
  │  │  │  notas             (String)        │  │              │          │                 │  │
  │  │  └──────────────────────────────┘     │  │              │ FK: sesionId              │  │
  │  │                                       │  │              │          │                 │  │
  │  │  ┌──────────────────────────────┐     │  │  ┌──────────────────────────────┐       │  │
  │  │  │  lesiones/{autoId}           │     │  │  │  observaciones/{autoId}       │       │  │
  │  │  ├──────────────────────────────┤     │  │  ├──────────────────────────────┤       │  │
  │  └──┤  id               (String, PK)     │  │  │  id               (String, PK)│       │  │
  │     │  atletaId          (String, FK)─────┼──┼──┼── atletaId        (String, FK)───────┘  │
  │     │  entrenadorId      (String, FK)─────┼──┼──┼── entrenadorId    (String, FK)───────────┼┐
  │     │  tipo              (String)        │  │  │  sesionId         (String, FK)────────────┘│
  │     │  descripcion       (String)        │  │  │  fecha            (String)       │         │
  │     │  fechaLesion       (String)        │  │  │  aspecto          (String)       │         │
  │     │  fechaRecuperacion (String)        │  │  │  observacion      (String)       │         │
  │     │  gravedad          (Gravedad)      │  │  │  recomendacion    (String)       │         │
  │     │  estado            (EstadoLesion)  │  │  └──────────────────────────────┘           │
  │     │  zonaCorporal      (String)        │  │                                              │
  │     │  notas             (String)        │  │                                              │
  │     │  fechaCreacion     (long)          │  │                                              │
  │     └────────────────────────────────────┘  │                                              │
  │                                             │                                              │
  └─────────────────────────────────────────────┼──────────────────────────────────────────────┘
                                                │
                                                ▼
                                     entrenadores/{uid}
                                  Todos los FK: entrenadorId
                                  apuntan a colección entrenadores

Cardinalidad:
  ┌──────────────┐               ┌──────────────┐
  │  Entrenador   │1─────────N───│   Atleta     │   1 entrenador → N atletas
  └──────────────┘               └──────────────┘   (un entrenador tiene muchos atletas)
                                                  (un atleta pertenece a 1 entrenador)
       │1
       │
       │
       N                          ┌──────────────────────┐
       ├──────────────────────────│  PlanEntrenamiento   │   1 entrenador → N planes
       ├──────────────────────────│  SesionEntrenamiento │   1 entrenador → N sesiones
       ├──────────────────────────│  Marca               │   1 entrenador → N marcas
       ├──────────────────────────│  ObservacionTecnica  │   1 entrenador → N obs.
       └──────────────────────────│  Lesion              │   1 entrenador → N lesiones
                                  └──────────────────────┘

  ┌──────────────┐               ┌──────────────────────┐
  │   Atleta      │1─────────N───│  PlanEntrenamiento   │   1 atleta → N planes
  │               │1─────────N───│  SesionEntrenamiento │   1 atleta → N sesiones
  │               │1─────────N───│  Marca               │   1 atleta → N marcas
  │               │1─────────N───│  ObservacionTecnica  │   1 atleta → N observaciones
  │               │1─────────N───│  Lesion              │   1 atleta → N lesiones
  └──────────────┘               └──────────────────────┘

  ┌──────────────────┐          ┌──────────────────────┐
  │  PlanEntrenamiento│1────0..N│  SesionEntrenamiento │   1 plan → 0 o N sesiones (opcional)
  └──────────────────┘          └──────────────────────┘

  ┌──────────────────────┐     ┌──────────────────────┐
  │  SesionEntrenamiento │1──0..N│ObservacionTecnica  │   1 sesión → 0 o N observaciones (opcional)
  └──────────────────────┘     └──────────────────────┘
```

### Relaciones del diagrama (flechas por cardinalidad)

Cada flecha en el diagrama representa una **asociación de datos** entre colecciones. El campo que la origina está marcado como `(FK)` — es un String que contiene el ID del documento destino. Al ser Firestore NoSQL, no hay claves foráneas con integridad referencial; estas relaciones se resuelven en código mediante consultas `whereEqualTo`.

#### Relación 1:N — Entrenador → Todos

| FK `entrenadorId` en | Apunta a | Dirección | Significado |
|---|---|---|---|
| `atletas/{uid}` | `entrenadores/{uid}` | N atletas → 1 entrenador | Cada atleta tiene un entrenador asignado. El entrenador ve todos sus atletas. |
| `planes/{autoId}` | `entrenadores/{uid}` | N planes → 1 entrenador | Cada plan es creado por un entrenador. |
| `sesiones/{autoId}` | `entrenadores/{uid}` | N sesiones → 1 entrenador | Cada sesión es registrada por un entrenador. |
| `marcas/{autoId}` | `entrenadores/{uid}` | N marcas → 1 entrenador | Cada marca es registrada por un entrenador. |
| `observaciones/{autoId}` | `entrenadores/{uid}` | N observaciones → 1 entrenador | Cada observación la hace un entrenador. |
| `lesiones/{autoId}` | `entrenadores/{uid}` | N lesiones → 1 entrenador | Cada lesión es gestionada por un entrenador. |

**Cardinalidad:** `Entrenador 1 ──── N {atletas, planes, sesiones, marcas, observaciones, lesiones}`

#### Relación 1:N — Atleta → Hijos

| FK `atletaId` en | Apunta a | Dirección | Significado |
|---|---|---|---|
| `planes/{autoId}` | `atletas/{uid}` | N planes → 1 atleta | Un atleta puede tener muchos planes. |
| `sesiones/{autoId}` | `atletas/{uid}` | N sesiones → 1 atleta | Un atleta tiene muchas sesiones. |
| `marcas/{autoId}` | `atletas/{uid}` | N marcas → 1 atleta | Un atleta tiene muchas marcas. |
| `observaciones/{autoId}` | `atletas/{uid}` | N observaciones → 1 atleta | Un atleta tiene muchas observaciones. |
| `lesiones/{autoId}` | `atletas/{uid}` | N lesiones → 1 atleta | Un atleta puede tener varias lesiones. |

**Cardinalidad:** `Atleta 1 ──── N {planes, sesiones, marcas, observaciones, lesiones}`

#### Relación 1:0..N — Opcionales

| FK | En | Apunta a | Cardinalidad | Significado |
|---|---|---|---|---|
| `planId` | `sesiones/{autoId}` | `planes/{autoId}` | 0..N sesiones → 1 plan | Una sesión puede pertenecer a un plan o ser independiente. |
| `sesionId` | `observaciones/{autoId}` | `sesiones/{autoId}` | 0..N observaciones → 1 sesión | Una observación puede estar vinculada a una sesión o ser independiente. |

#### Resumen de cardinalidades

```
Entrenador  1 ──── N ──── Atleta
Entrenador  1 ──── N ──── PlanEntrenamiento
Entrenador  1 ──── N ──── SesionEntrenamiento
Entrenador  1 ──── N ──── Marca
Entrenador  1 ──── N ──── ObservacionTecnica
Entrenador  1 ──── N ──── Lesion
Atleta      1 ──── N ──── PlanEntrenamiento
Atleta      1 ──── N ──── SesionEntrenamiento
Atleta      1 ──── N ──── Marca
Atleta      1 ──── N ──── ObservacionTecnica
Atleta      1 ──── N ──── Lesion
Plan        1 ──── 0..N ─ SesionEntrenamiento   (opcional)
Sesion      1 ──── 0..N ─ ObservacionTecnica    (opcional)
```

### Relaciones entre clases en el código

Las 6 relaciones del diagrama de objetos (de más fuerte a más débil):

| Relación | Fuerza | Cómo se da en ATLETIC | Ejemplo en código |
|---|---|---|---|
| **Herencia** | Más fuerte | Una clase `extends` a otra. La subclase ES un tipo de la superclase. | `BaseActivity` → todas las Activities. `BaseTwoLineAdapter<T>` → 6 adapters concretos (`AtletaAdapter`, `LesionAdapter`, etc.). |
| **Implementación** | ██████ | Una clase `implements` una interfaz. Cumple el contrato definido. | `AtletaRepositoryImpl implements AtletaRepository`. `LesionRepositoryImpl implements LesionRepository`. Todas las implementaciones de repositorio. |
| **Composición** | █████ | El todo contiene a las partes y las partes NO existen sin el todo. Ciclo de vida compartido. | `AppContainer` contiene `CredentialStore`, `AuthManager`, `CoachSessionManager` y todos los Services. Se crean juntos en el constructor y mueren juntos. `Atleta` contiene sus campos (`nombre`, `peso`, `alergias`, etc.) como composición directa. |
| **Agregación** | ████ | El todo contiene a las partes pero las partes PUEDEN existir sin el todo. Ciclo de vida independiente. | `BaseActivity` accede a `AppContainer` vía `getContainer()` — el container existe antes y después de cada Activity. `LocationHelper.obtenerUbicacion()` usa `GpsLocator` y `GeocoderService` pero no los crea ni los posee. |
| **Asociación** | ███ | Una clase CONOCE a otra. Tiene una referencia permanente pero no la contiene. | `Service` tiene un campo `Repository` (ej: `AtletaService.atletaRepository`). `AuthManager` tiene `FirebaseAuth` y `CoachSessionManager`. `AuthService` tiene `AtletaRepository`, `AuthManager` y `FirebaseAuth`. |
| **Dependencia** | ██ | Una clase USA a otra temporalmente (parámetro de método, variable local). | `CoachSessionManager.reAuthAsCoach(FirebaseAuth, AuthCallback)` recibe `FirebaseAuth` como parámetro. `ErrorHandler.showError(Context, Exception)` recibe ambos por parámetro. `DefaultAccountInitializer.crearSiNoExiste(FirebaseAuth, FirebaseFirestore, AuthManager, EntrenadorService)` — todo por parámetro. |

**Nota:** Las flechas en el diagrama Firestore (`────►`) son **asociaciones débiles** entre colecciones mediante campos String (`atletaId`, `entrenadorId`, `planId`, `sesionId`). No hay claves foráneas reales ni restricciones de integridad — Firestore es NoSQL y estas relaciones se resuelven en el código mediante consultas y filtros.

### Entrenador
| Campo | Tipo |
|---|---|
| id | String (Auth UID) |
| nombre | String |
| email | String |
| fechaCreacion | long (epoch millis) |

### Atleta
| Campo | Tipo |
|---|---|
| id | String (Auth UID) |
| nombre, apellido | String |
| fechaNacimiento | String (dd/MM/yyyy) |
| categoria | `Categoria` enum |
| nivel | `Nivel` enum |
| email, telefono | String |
| entrenadorId | String (UID del coach, filtro) |
| activo | boolean |
| fechaCreacion | long (epoch millis) |
| peso | double (kg) |
| altura | double (cm) |
| frecuenciaCardiaca | int (lpm, ingreso manual) |
| observacionesMedicas | String |
| alergias | String |

### PlanEntrenamiento
| Campo | Tipo |
|---|---|
| id | String |
| atletaId, entrenadorId | String |
| nombre, descripcion | String |
| etapa | `Etapa` enum |
| fechaInicio, fechaFin | String (dd/MM/yyyy) |
| activo | boolean |

### SesionEntrenamiento
| Campo | Tipo |
|---|---|
| id | String |
| planId, atletaId, entrenadorId | String |
| fecha | String (dd/MM/yyyy) |
| duracionMinutos | int |
| descripcion, notas | String |
| completada | boolean |
| direccion | String |
| ubicacionLatitud, ubicacionLongitud | double |

### Marca
| Campo | Tipo |
|---|---|
| id | String |
| atletaId, entrenadorId | String |
| prueba, marca, fecha | String |
| tipo | `TipoMarca` enum |
| ubicacion | String |
| ubicacionLatitud, ubicacionLongitud | double |
| notas | String |

### ObservacionTecnica
| Campo | Tipo |
|---|---|
| id | String |
| atletaId, sesionId, entrenadorId | String |
| fecha | String (dd/MM/yyyy) |
| aspecto, observacion, recomendacion | String |

### Lesion
| Campo | Tipo |
|---|---|
| id | String |
| atletaId, entrenadorId | String |
| tipo | String |
| descripcion | String |
| fechaLesion, fechaRecuperacion | String (dd/MM/yyyy) |
| gravedad | `Gravedad` enum |
| estado | `EstadoLesion` enum |
| zonaCorporal | String |
| notas | String |
| fechaCreacion | long (epoch millis) |

### Enums (6)

| Enum | Valores |
|---|---|
| `Categoria` | `SUB10`, `SUB12`, `SUB14`, `SUB16`, `SUB18`, `SUB20`, `SUB23`, `SENIOR`, `MASTER` |
| `Nivel` | `PRINCIPIANTE`, `INTERMEDIO`, `AVANZADO`, `ELITE` |
| `Etapa` | `PREPARACION_GENERAL`, `PREPARACION_ESPECIFICA`, `COMPETITIVA`, `TRANSICION` |
| `TipoMarca` | `PERSONAL`, `TEMPORADA`, `CLUB`, `NACIONAL` |
| `Gravedad` | `LEVE`, `MODERADA`, `GRAVE` |
| `EstadoLesion` | `ACTIVA`, `EN_RECUPERACION`, `RECUPERADA` |

## Pantallas (20 Activities)

### Autenticación

| Activity | Rol | Descripción |
|---|---|---|
| `LoginActivity` | Ambos | LAUNCHER. Login email/password. Redirige según Firestore: `entrenadores/{uid}` → MainActivity, `atletas/{uid}` → AtletaHomeActivity |
| `RegistroActivity` | Entrenador | Registro con nombre, email, password (mín 6 chars). Crea FirebaseAuth + Firestore doc |

### Dashboard

| Activity | Rol | Descripción |
|---|---|---|
| `MainActivity` | Entrenador | Dashboard con stats vía services (atletas, planes, sesiones), navegación grid 2×3, botón Salud (Lesiones) |
| `AtletaHomeActivity` | Atleta | Dashboard con saludo, nombre del entrenador, navegación read-only, acceso a datos de salud |

### Gestión de Atletas

| Activity | Rol | Descripción |
|---|---|---|
| `AtletaListActivity` | Entrenador | Lista filtrada por `entrenadorId`. SwipeRefresh + ProgressBar + empty state. FAB para crear |
| `AtletaDetailActivity` | Entrenador | Info completa + edad calculada + nombre del entrenador + cards de salud con disclaimer. Botones a secciones |
| `AtletaFormActivity` | Entrenador | Crear/editar. Campos de salud (peso, altura, FC, obs. médicas, alergias), validación FC 30–220 lpm, disclaimer. `AuthService.crearAtletaConAuth()` + `AccountCreationHelper.finalizarCreacion()` (envía password reset) |
| `AtletaProfileActivity` | Atleta | Editar email/teléfono, cambiar password. Muestra nombre del entrenador |

### Planes, Sesiones, Marcas, Observaciones

| Activity | Rol | Descripción |
|---|---|---|
| `PlanListActivity` | Ambos | Lista con `listarConFiltro()`. FAB oculto en read-only |
| `PlanFormActivity` | Entrenador | Crear/editar. DatePickers, etapa spinner |
| `SesionListActivity` | Ambos | Lista. GPS button via LocationHelper |
| `SesionFormActivity` | Entrenador | Crear/editar. GPS + reverse geocoding. `onRequestPermissionsResult` |
| `MarcaListActivity` | Ambos | Lista |
| `MarcaFormActivity` | Entrenador | Crear/editar. GPS. Recibe tiempo desde cronómetro. `onRequestPermissionsResult` |
| `ObservacionListActivity` | Ambos | Lista |
| `ObservacionFormActivity` | Entrenador | Crear/editar. Vinculable a sesión |

### Lesiones (Módulo Salud)

| Activity | Rol | Descripción |
|---|---|---|
| `LesionListActivity` | Ambos | Lista de lesiones con filtro por atleta/entrenador. FAB oculto en read-only |
| `LesionFormActivity` | Entrenador | Crear/editar: tipo, descripción, fechas, gravedad, estado, zona corporal, notas |
| `LesionDetailActivity` | Ambos | Detalle completo de la lesión. Read-only para atleta |

### Utilidades

| Activity | Rol | Descripción |
|---|---|---|
| `CronometroActivity` | Ambos | MM:SS.CC. Start/Pause/Continue/Reset. Guardar envía tiempo a MarcaFormActivity |

## API de Servicios

Cada Service recibe su Repository por constructor (DIP). Todos los servicios de listado exponen `listarConFiltro()` unificado.

### AtletaService
| Método | Descripción |
|---|---|
| `crearAtleta(Atleta, callback)` | Crear con timestamp |
| `obtenerAtleta(id, callback)` | Obtener por ID |
| `listarAtletas(callback)` | Todos |
| `listarPorEntrenador(entrenadorId, callback)` | Filtrar por coach |
| `listarConFiltro(entrenadorId, callback)` | Si entrenadorId != null filtra, si no todos |
| `actualizarAtleta(Atleta, callback)` | Update |
| `eliminarAtleta(id, callback)` | Delete |
| `buscarPorCategoria/Nivel/Nombre(...)` | Búsquedas |

### AuthService
| Método | Descripción |
|---|---|
| `crearAtletaConAuth(Atleta, email, password, callback)` | Crea FirebaseAuth user + Firestore doc con UID + re-authentica al entrenador |

### EntrenadorService
| Método | Descripción |
|---|---|
| `obtenerEntrenador(id, callback)` | Obtener por ID |
| `crearEntrenador(Entrenador, callback)` | Crear con timestamp |

### PlanEntrenamientoService / SesionEntrenamientoService / MarcaService / ObservacionTecnicaService / LesionService
| Método | Descripción |
|---|---|
| CRUD estándar | create, getById, update, delete |
| `listarPorAtleta(atletaId, callback)` | Filtrar por atleta |
| `listarPorEntrenador(entrenadorId, callback)` | Filtrar por coach |
| `listarTodos(callback)` | Todos |
| `listarConFiltro(atletaId, entrenadorId, callback)` | Unificado: si atletaId != null → por atleta, si no y entrenadorId != null → por coach, si no → todos |

## Auth y Roles

### Autenticación
- Firebase Auth
- `AuthManager` (solo auth: login, register, logout) — recibe `CoachSessionManager` inyectado
- `CoachSessionManager` (credential caching + reAuth)
- `CredentialStore` (EncryptedSharedPreferences AES256-GCM, fail closed si falla encriptación)

### Roles
| Rol | Colección | Dashboard | Permisos |
|---|---|---|---|
| Entrenador | `entrenadores/{uid}` | MainActivity | CRUD completo |
| Atleta | `atletas/{uid}` | AtletaHomeActivity | Solo lectura (read_only=true) |

### Cuenta por defecto
- **Email:** `admin@atletismo.com`
- **Password:** `admin123` (hardcodeado necesario para bootstrap; cambiar al ingresar)
- Creada por `DefaultAccountInitializer` si no existen entrenadores en Firestore

### Flujo de creación de atleta
1. `AtletaFormActivity` completa formulario (incluye campos de salud)
2. `AuthService.crearAtletaConAuth()` → crea FirebaseAuth user
3. Guarda en `atletas/{uid}`
4. `CoachSessionManager.reAuthAsCoach()` re-autentica al entrenador
5. `AccountCreationHelper.finalizarCreacion()` envía password reset + muestra diálogo (NO expone password)

## ⚠️ Módulo Salud y Lesiones — ODS 3

### Restricciones legales y de seguridad
- **Presión arterial:** Eliminada del modelo. No se mide ni almacena. El móvil no puede medir PA sin hardware certificado.
- **Frecuencia cardíaca:** Solo ingreso manual. **NUNCA** implementar medición por cámara PPG. Disclaimer: "Ingrese desde pulsómetro o reloj deportivo".
- **Peso/Altura/Alergias/Obs. Médicas:** Datos de referencia con disclaimer: "No reemplaza evaluación médica profesional".
- **Validación FC:** < 30 o > 220 lpm muestra advertencia "Valor fuera de rango típico deportivo. Consulte a un profesional." (no bloquea guardado).
- **Cronómetro:** El coach cronometra al atleta desde su dispositivo. No es salud ni medición automática.

### Firestore Security Rules (`firestore.rules` en raíz)
- Datos de salud (`atletas.peso`, `altura`, `frecuenciaCardiaca`, etc.) solo visibles para:
  - El atleta propietario (`request.auth.uid == atletaId`)
  - El entrenador asignado (`request.auth.uid == resource.data.entrenadorId`)
- Lesiones: misma regla restrictiva.
- ⚠️ **No desplegado:** Ejecutar `firebase deploy --only firestore:rules` manualmente.

### Compliance
- **ODS 3 (Salud y Bienestar):** La app promueve el seguimiento seguro de datos de salud deportiva.
- **Ley 1581 (Colombia) / GDPR:** Datos de salud son sensibles. Almacenados en Firestore con encriptación en tránsito/reposo de GCP.
- **Menores de edad (SUB10–SUB18):** Protección reforzada vía Firestore rules. Solo entrenador asignado accede.
- **No retención prolongada:** No almacenar historial de salud > 30 días. Dato actual sobrescribe al anterior.
- **No diagnóstico:** La app no diagnostica, no alerta condiciones médicas. Solo muestra "fuera de rango típico deportivo".

## Seguridad

### Medidas implementadas en código

| # | Medida | Implementación |
|---|---|---|
| 1 | Cifrado de credenciales | `CredentialStore` usa `EncryptedSharedPreferences` y lanza `RuntimeException` si falla (fail closed). |
| 2 | Backup deshabilitado | `allowBackup="false"` + `data_extraction_rules.xml` excluye todo. |
| 3 | Ofuscación | ProGuard/R8 habilitado (`isMinifyEnabled = true`) con reglas para Firebase y modelos. |
| 4 | Sin exposición de passwords | `AtletaFormActivity` no muestra password en diálogo; usa `sendPasswordReset()`. |
| 5 | Activities no exportadas | `MainActivity` con `exported="false"`. |
| 6 | Password mínimo | Validación de 6+ caracteres en `RegistroActivity` y `AtletaFormActivity`. |
| 7 | Mensajes de error genéricos | "Credenciales incorrectas" para cualquier fallo de login (no revela si el usuario existe). |
| 8 | Sin logs sensibles | No se loggean credenciales ni tokens en `CredentialStore` ni `DefaultAccountInitializer`. |
| 9 | Secrets fuera de git | `google-services.json` en `.gitignore`. |

### No cubierto (requiere acción manual o fuera de alcance)

- Firestore Rules no desplegadas → ejecutar `firebase deploy --only firestore:rules`
- Admin password por defecto (`admin123`) → cambiar al ingresar por primera vez
- SSL pinning → Firebase maneja TLS; agregar `network_security_config.xml` si se requiere
- Bloqueo biométrico → fuera de alcance MVP

## Estructura del Proyecto

```
com/atleatas/proyecto/
├── ProyectoApplication.java            → Application. Firebase + AppContainer + DefaultAccountInitializer
├── di/
│   └── AppContainer.java               → Composition root. Recibe Context + FirebaseFirestore. Wires todo el grafo
│
├── activities/                         → 20 Activities (extienden BaseActivity)
│   ├── LoginActivity.java              → login + redirección vía EntrenadorService/AtletaService
│   ├── RegistroActivity.java           → registro entrenador
│   ├── MainActivity.java               → dashboard coach + stats
│   ├── AtletaHomeActivity.java         → dashboard atleta (read-only)
│   ├── AtletaListActivity.java         → listarConFiltro()
│   ├── AtletaDetailActivity.java       → info completa + salud
│   ├── AtletaFormActivity.java         → crear/editar + AuthService + AccountCreationHelper
│   ├── AtletaProfileActivity.java      → perfil atleta
│   ├── PlanListActivity.java           → listarConFiltro()
│   ├── PlanFormActivity.java
│   ├── SesionListActivity.java         → listarConFiltro()
│   ├── SesionFormActivity.java         → GPS + onRequestPermissionsResult
│   ├── MarcaListActivity.java          → listarConFiltro()
│   ├── MarcaFormActivity.java          → GPS + onRequestPermissionsResult
│   ├── ObservacionListActivity.java    → listarConFiltro()
│   ├── ObservacionFormActivity.java
│   ├── CronometroActivity.java
│   ├── LesionListActivity.java         → listarConFiltro()
│   ├── LesionFormActivity.java
│   └── LesionDetailActivity.java
│
├── adapter/                            → 7 Adapters (6 concretos + 1 base OCP)
│   ├── BaseTwoLineAdapter.java         → Template Method + getLayoutResId() + createViewHolder() protected
│   ├── AtletaAdapter.java
│   ├── PlanEntrenamientoAdapter.java
│   ├── SesionEntrenamientoAdapter.java
│   ├── MarcaAdapter.java
│   ├── ObservacionTecnicaAdapter.java
│   └── LesionAdapter.java
│
├── enums/                              → 6 Enums
│   ├── Categoria.java                  → SUB10..MASTER
│   ├── Nivel.java                      → PRINCIPIANTE..ELITE
│   ├── Etapa.java                      → PREPARACION_GENERAL..TRANSICION
│   ├── TipoMarca.java                  → PERSONAL..NACIONAL
│   ├── Gravedad.java                   → LEVE..GRAVE
│   └── EstadoLesion.java              → ACTIVA..RECUPERADA
│
├── model/                              → 7 POJOs con @DocumentId
│   ├── Atleta.java
│   ├── Entrenador.java
│   ├── PlanEntrenamiento.java
│   ├── SesionEntrenamiento.java
│   ├── Marca.java
│   ├── ObservacionTecnica.java
│   └── Lesion.java
│
├── repository/                         → 7 interfaces
│   ├── AtletaRepository.java
│   ├── EntrenadorRepository.java
│   ├── PlanEntrenamientoRepository.java
│   ├── SesionEntrenamientoRepository.java
│   ├── MarcaRepository.java
│   ├── ObservacionTecnicaRepository.java
│   └── LesionRepository.java
│   └── impl/                           → 7 implementaciones (Firestore inyectable)
│       ├── AtletaRepositoryImpl.java
│       ├── EntrenadorRepositoryImpl.java
│       ├── PlanEntrenamientoRepositoryImpl.java
│       ├── SesionEntrenamientoRepositoryImpl.java
│       ├── MarcaRepositoryImpl.java
│       ├── ObservacionTecnicaRepositoryImpl.java
│       └── LesionRepositoryImpl.java
│
├── service/                            → 8 servicios (lógica de negocio)
│   ├── AtletaService.java             → CRUD + listarConFiltro()
│   ├── AuthService.java               → crearAtletaConAuth (auth + Firestore + re-auth)
│   ├── EntrenadorService.java         → CRUD entrenador
│   ├── PlanEntrenamientoService.java  → CRUD + listarConFiltro()
│   ├── SesionEntrenamientoService.java → CRUD + listarConFiltro()
│   ├── MarcaService.java              → CRUD + listarConFiltro()
│   ├── ObservacionTecnicaService.java → CRUD + listarConFiltro()
│   └── LesionService.java             → CRUD + listarConFiltro()
│
└── utils/                              → 16 utilidades SRP
    ├── BaseActivity.java               → EdgeToEdge + toolbar padding. getContainer(), getAuthManager()
    ├── AuthManager.java                → login, register, logout. Recibe CoachSessionManager inyectado
    ├── CoachSessionManager.java        → cacheCoachCredentials, reAuthAsCoach. Usa CredentialStore
    ├── CredentialStore.java            → EncryptedSharedPreferences AES256-GCM. Recibe Context. Fail closed
    ├── AccountCreationHelper.java      → sendPasswordReset + diálogo (SRP extraído de AtletaFormActivity)
    ├── AgeCalculator.java              → calcularEdad(fechaNac)
    ├── CoachNameLoader.java            → Carga nombre del entrenador vía EntrenadorService
    ├── DatePickerHelper.java           → DatePickerDialog reutilizable
    ├── DefaultAccountInitializer.java  → Crea admin por defecto. Recibe Auth + Firestore por parámetro (DIP)
    ├── ErrorHandler.java              → Mensajes amigables vía List<Map.Entry<String,String>> (OCP)
    ├── FirestoreCallback.java          → Callback genérico async con 2 métodos (ISP)
    ├── FirestoreCollections.java       → Constantes de colecciones
    ├── PermissionChecker.java          → Solo hasLocationPermission(). Sin callbacks
    ├── GpsLocator.java                 → Solo obtener ubicación GPS
    ├── GeocoderService.java            → Solo reverse geocoding
    └── LocationHelper.java             → Orquesta PermissionChecker → GpsLocator → GeocoderService
```

## Recursos (res/)

```
res/
├── drawable/
│   ├── header_bg_gradient.xml          → Fondo gradiente login/registro
│   ├── ic_email.xml, ic_password.xml, ic_person.xml
│   ├── ic_menu_athlete.xml, ic_menu_plan.xml, ic_menu_session.xml
│   ├── ic_menu_mark.xml, ic_menu_observation.xml, ic_menu_stopwatch.xml
│   ├── ic_menu_health.xml              → Icono módulo Salud/Lesiones
│   ├── ic_menu_logout.xml, card_accent_primary.xml
│   └── circle_semitransparent.xml
│
├── layout/                             → 22 layouts + item template
│   └── item_card_two_line.xml          → Template con banda izquierda primary 4dp
│
├── values/
│   ├── colors.xml                      → Paleta Material 3 vibrante (light)
│   ├── strings.xml                     → ~105 strings (incluye salud, lesiones, disclaimers)
│   └── themes.xml                      → ShapeAppearance.Proyecto.Small/Medium/Large
├── values-night/
│   ├── colors.xml                      → Paleta dark
│   └── themes.xml                      → Tema oscuro
└── xml/
    ├── data_extraction_rules.xml       → Excluye todo
```

## Mockups — Flujo de Pantallas

```
                    ┌─────────────────────────────────────┐
                    │          LoginActivity              │
                    │  ┌───────────────────────────────┐  │
                    │  │   [ATLETIC logo + gradiente]  │  │
                    │  │   Email                       │  │
                    │  │   ┌───────────────────────┐  │  │
                    │  │   │ email@ejemplo.com      │  │  │
                    │  │   └───────────────────────┘  │  │
                    │  │   Contraseña                  │  │
                    │  │   ┌───────────────────────┐  │  │
                    │  │   │ •••••••••             │  │  │
                    │  │   └───────────────────────┘  │  │
                    │  │   [ INICIAR SESIÓN ]         │  │
                    │  │   ¿No tienes cuenta? Regístrate│ │
                    │  └───────────────────────────────┘  │
                    └──────────┬──────────────────────────┘
                               │
                ┌──────────────┴──────────────┐
                │                              │
                ▼                              ▼
   ┌──────────────────────┐      ┌──────────────────────────┐
   │     MainActivity     │      │   AtletaHomeActivity     │
   │  (Dashboard Coach)   │      │   (Dashboard Atleta)     │
   │ ┌──────────────────┐ │      │ ┌──────────────────────┐ │
   │ │ 👋 Hola, Admin   │ │      │ │ 👋 Hola, Juan       │ │
   │ │ Stats: 12·5·8    │ │      │ │ Mi entrenador: Admin │ │
   │ └──────────────────┘ │      │ └──────────────────────┘ │
   │ ┌─────┐ ┌─────┐     │      │ ┌─────┐ ┌─────┐         │
   │ │👤   │ │📋   │     │      │ │👤   │ │📋   │ (solo    │
   │ │Atle.│ │Plan.│     │      │ │Atle.│ │Plan.│  lectura)│
   │ └─────┘ └─────┘     │      │ └─────┘ └─────┘         │
   │ ┌─────┐ ┌─────┐     │      │ ┌─────┐ ┌─────┐         │
   │ │📅   │ │🏅   │     │      │ │📅   │ │🏅   │         │
   │ │Sesi.│ │Marc.│     │      │ │Sesi.│ │Marc.│         │
   │ └─────┘ └─────┘     │      │ └─────┘ └─────┘         │
   │ ┌─────┐ ┌─────┐     │      │ ┌─────┐ ┌─────┐         │
   │ │🔍   │ │❤️   │     │      │ │🔍   │ │❤️   │         │
   │ │Obser│ │Salud│     │      │ │Obser│ │Salud│         │
   │ └─────┘ └─────┘     │      │ └─────┘ └─────┘         │
   │ ┌─────┐ ┌─────┐     │      │ ┌─────┐ ┌─────┐         │
   │ │⏱️   │ │     │     │      │ │⏱️   │ │     │         │
   │ │Cron.│ │     │     │      │ │Cron.│ │     │         │
   │ └─────┘ └─────┘     │      │ └─────┘ └─────┘         │
   │ [🚪 Cerrar Sesión]  │      │ [🚪 Cerrar Sesión]      │
   └──────────────────────┘      └──────────────────────────┘
```

## Layouts — Características Material 3

- **Todas las Activities** extienden `BaseActivity` → EdgeToEdge + toolbar system bar padding
- **Paleta vibrante:** Primary `#1A56DB`, Secondary `#EA580C`, Tertiary `#008B74`
- **Shape system:** `ShapeAppearance.Proyecto.Small(8dp) / Medium(16dp) / Large(24dp)` en todas las cards
- **Grid dashboard 2×3:** Iconos vectoriales Material Design + tarjetas con color sólido + elevación
- **List items:** `item_card_two_line.xml` con banda izquierda primary 4dp, 16dp esquinas redondeadas, 3dp elevation
- **Stat cards:** Colores sólidos con números blancos bold 32sp y labels alpha 0.8
- **Botones:** TonalButton 56dp bold 16sp (navegación), 52dp bold (guardar/cancelar/GPS)
- **Toolbars:** `app:elevation="4dp"` en todas
- **Login/Registro:** Gradiente + tarjeta centrada con ShapeAppearance.Medium
- **Cronómetro:** Display grande MM:SS.CC, botones circulares, modo read-only oculta Guardar
- **List layouts:** `SwipeRefreshLayout` + `RecyclerView` + `ProgressBar` + empty state `TextView`
- **Form layouts:** `MaterialCardView` dentro de `ScrollView` con `TextInputLayout` estilo FilledBox
- **Dark mode:** Misma paleta vibrante adaptada para fondo oscuro

## Notas Importantes

- **Package:** `com.atleatas.proyecto` (typo "atleatas" preservado — cambiarlo rompería Firebase)
- **google-services.json:** Placeholder — reemplazar con el de Firebase Console
- **GPS en emulador:** Puede fallar con `Phenotype.API not available` (bug conocido, no es error de la app)
- **minSdk 33:** `POST_NOTIFICATIONS` runtime, `READ_MEDIA_IMAGES/VIDEO/AUDIO`, SplashScreen API built-in
- **Configuration cache ON:** Usar `--no-configuration-cache` o `clean` si falla
- **100% Java:** Sin Kotlin
- **Sin REST APIs:** Todo contra Firestore, sin backend propio
- **0 errores de compilación:** `./gradlew assembleDebug` exitoso
