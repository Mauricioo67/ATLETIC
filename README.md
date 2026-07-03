# ATLETIC — Seguimiento Deportivo para Atletas

[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android)](https://developer.android.com/about/versions/13/features)
[![Language](https://img.shields.io/badge/Java-11-orange?logo=java)](https://openjdk.org/projects/jdk/11/)
[![Build](https://img.shields.io/badge/build-passing-success?logo=gradle)](https://gradle.org)
[![API](https://img.shields.io/badge/Firebase-Firestore%20%7C%20Auth-FFCA28?logo=firebase)](https://firebase.google.com)
[![minSdk](https://img.shields.io/badge/minSdk-33-blue)](https://developer.android.com/studio/write/vector-asset-studio)
[![License](https://img.shields.io/badge/license-MIT-lightgrey)](LICENSE)

Aplicación Android nativa para la gestión integral del entrenamiento deportivo en atletismo. Permite a entrenadores administrar atletas, planificar entrenamientos, registrar marcas, realizar observaciones técnicas, cronometrar sesiones y gestionar el historial de lesiones — todo con persistencia en **Firebase Firestore** y cumplimiento de principios **SOLID**, **ODS 3** y normativa de protección de datos de salud.

> **Repo:** `github.com/Mauricioo67/ATLETIC`

---

## Tabla de Contenidos

- [Quick Start](#quick-start)
- [Stack Técnico](#stack-técnico)
- [Arquitectura](#arquitectura)
- [Modelo de Datos](#modelo-de-datos)
- [Pantallas](#pantallas)
- [Módulo Salud y Lesiones](#módulo-salud-y-lesiones)
- [Seguridad](#seguridad)
- [Principios SOLID](#principios-solid)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Recursos](#recursos)

---

## Quick Start

```bash
# 1. Clonar
git clone git@github.com:Mauricioo67/ATLETIC.git
cd ATLETIC

# 2. Agregar configuración Firebase
# Copiar google-services.json de Firebase Console a app/

# 3. Compilar
./gradlew assembleDebug        # Debug (0 errores)
./gradlew assembleRelease      # Release con R8/ProGuard
```

**Requisitos:** Android Studio Hedgehog+, JDK 11, dispositivo/emulador API 33+.

---

## Stack Técnico

| Componente | Tecnología |
|---|---|
| **Lenguaje** | Java 11 (source + target) |
| **Package** | `com.atleatas.proyecto` |
| **UI** | Material 3, ConstraintLayout, RecyclerView |
| **Backend** | Firebase Firestore (NoSQL, persistencia offline) |
| **Auth** | Firebase Auth (email/password) |
| **DI** | Manual via `AppContainer` (composition root) |
| **minSdk / targetSdk** | 33 / 36 |
| **Build** | AGP 9.2.1, Gradle 9.6.0, Configuration Cache ON |
| **Ofuscación** | R8/ProGuard |

### Dependencias clave

| Librería | Versión | Propósito |
|---|---|---|
| AppCompat | 1.7.1 | Compatibilidad AndroidX |
| Material | 1.14.0 | Material 3 (temas, componentes, shapes) |
| ConstraintLayout | 2.2.1 | Layouts complejos |
| SwipeRefreshLayout | 1.1.0 | Pull-to-refresh |
| Firebase BOM | 33.12.0 | Plataforma Firebase |
| Security Crypto | 1.0.0 | EncryptedSharedPreferences |

Todas las dependencias se gestionan via `gradle/libs.versions.toml` (version catalog).

---

## Arquitectura

```
ProyectoApplication
  └── AppContainer (composition root)
        inyecta → 8 Services → 7 Repository interfaces → 7 RepositoryImpl (Firestore)
```

Capas (estrictamente separadas):

```
Activities  ──→  Services  ──→  Repository (interfaces)  ──→  RepositoryImpl (Firestore)
  (UI)            (negocio)         (contratos)                   (datos)
```

- **Activities:** Extienden `BaseActivity`, obtienen dependencias via `getContainer()`
- **Services:** Lógica de negocio, dependen de interfaces Repository (DIP)
- **Repositories:** Interfaces con `FirestoreCallback<T>` — implementaciones intercambiables
- **Firestore:** Persistencia offline, consultas `whereEqualTo` por `entrenadorId`/`atletaId`

### Inyección de Dependencias

```
AppContainer(Context, FirebaseFirestore)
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

Sin DI framework — todo wired manualmente en `AppContainer.java` (composition root).

---

## Modelo de Datos

### Colecciones Firestore (7)

| Colección | ID | Entidad |
|---|---|---|
| `entrenadores/{uid}` | Auth UID | Entrenador (nombre, email, fechaCreacion) |
| `atletas/{uid}` | Auth UID | Atleta + datos de salud |
| `planes/{autoId}` | Auto | Plan de entrenamiento |
| `sesiones/{autoId}` | Auto | Sesión de entrenamiento + ubicación GPS |
| `marcas/{autoId}` | Auto | Marca deportiva |
| `observaciones/{autoId}` | Auto | Observación técnica |
| `lesiones/{autoId}` | Auto | Lesión |

### Enums (6)

`Categoria` (SUB10–MASTER), `Nivel` (PRINCIPIANTE–ELITE), `Etapa` (PREPARACION_GENERAL–TRANSICION), `TipoMarca` (PERSONAL–NACIONAL), `Gravedad` (LEVE–GRAVE), `EstadoLesion` (ACTIVA–RECUPERADA)

### Cardinalidad

```
Entrenador 1 ── N {Atleta, Plan, Sesion, Marca, Observacion, Lesion}
Atleta     1 ── N {Plan, Sesion, Marca, Observacion, Lesion}
Plan       1 ── 0..N Sesion
Sesion     1 ── 0..N Observacion
```

---

## Pantallas

| Actividad | Rol | Descripción |
|---|---|---|
| **LoginActivity** | Ambos | LAUNCHER. Login email/password + redirección por rol |
| **RegistroActivity** | Entrenador | Creación de cuenta (nombre, email, password) |
| **MainActivity** | Entrenador | Dashboard con stats, navegación grid 2×3, módulos |
| **AtletaHomeActivity** | Atleta | Dashboard read-only, datos personales y de salud |
| **AtletaListActivity** | Entrenador | Lista de atletas filtrada por coach |
| **AtletaDetailActivity** | Entrenador | Ficha completa + salud + acceso a secciones |
| **AtletaFormActivity** | Entrenador | Crear/editar atleta + crear cuenta Auth + password reset |
| **AtletaProfileActivity** | Atleta | Editar perfil, cambiar password |
| **PlanListActivity** | Ambos | Planes de entrenamiento |
| **PlanFormActivity** | Entrenador | CRUD planes |
| **SesionListActivity** | Ambos | Sesiones con GPS |
| **SesionFormActivity** | Entrenador | CRUD sesiones + ubicación |
| **MarcaListActivity** | Ambos | Marcas deportivas |
| **MarcaFormActivity** | Entrenador | CRUD marcas + tiempo desde cronómetro |
| **ObservacionListActivity** | Ambos | Observaciones técnicas |
| **ObservacionFormActivity** | Entrenador | CRUD observaciones |
| **LesionListActivity** | Ambos | Historial de lesiones |
| **LesionFormActivity** | Entrenador | CRUD lesiones |
| **LesionDetailActivity** | Ambos | Detalle de lesión |
| **CronometroActivity** | Ambos | Cronómetro MM:SS.CC |

---

## Módulo Salud y Lesiones

Cumple **ODS 3 (Salud y Bienestar)** y normativa **Ley 1581 (Colombia) / GDPR**.

| Dato | Cómo se maneja |
|---|---|
| **Peso, Altura** | Ingreso manual, referencia informativa |
| **Frecuencia cardíaca** | Solo ingreso manual (nunca por cámara PPG). Disclaimer: "Ingrese desde pulsómetro o reloj deportivo" |
| **Alergias / Obs. médicas** | Texto libre. Disclaimer: "No reemplaza evaluación médica profesional" |
| **Presión arterial** | ❌ Eliminada del modelo |
| **Validación FC** | Advertencia si < 30 o > 220 lpm (no bloquea guardado) |

### Firestore Security Rules

Datos de salud y lesiones visibles solo para:
- El atleta propietario (`request.auth.uid == atletaId`)
- El entrenador asignado (`request.auth.uid == resource.data.entrenadorId`)

> ⚠️ **Pendiente:** Ejecutar `firebase deploy --only firestore:rules` para aplicar las reglas.

---

## Seguridad

| Medida | Implementación |
|---|---|
| Cifrado de credenciales | `CredentialStore` con EncryptedSharedPreferences AES256-GCM (fail closed) |
| Backup deshabilitado | `allowBackup="false"` + `data_extraction_rules.xml` |
| Ofuscación | R8/ProGuard habilitado |
| Passwords | Mínimo 6 caracteres, nunca expuestos en UI (sendPasswordReset) |
| Error messages | Genéricos ("Credenciales incorrectas") — no revelan existencia de cuenta |
| Activities no exportadas | `exported="false"` en todas |
| Secrets | `google-services.json` en `.gitignore` |
| Firebase Auth | Protección server-side contra bruteforce |
| Admin por defecto | `admin@atletismo.com` / `admin123` (cambiar al primer ingreso) |

---

## Principios SOLID

| Principio | Aplicación |
|---|---|
| **SRP** | Cada clase tiene una responsabilidad única. `PermissionChecker` solo verifica permisos; `AccountCreationHelper` maneja post-creación; `ErrorHandler` centraliza errores |
| **OCP** | `BaseTwoLineAdapter` expone `getLayoutResId()` y `createViewHolder()` protegidos. `ErrorHandler` usa `List<Map.Entry>` — agregar error = añadir entry, no modificar método |
| **LSP** | Todos los adapters heredan de `BaseTwoLineAdapter` sin romper contratos |
| **ISP** | 7 interfaces Repository separadas, cada una con métodos de su dominio |
| **DIP** | Services dependen de interfaces Repository, no de FirebaseFirestore. `AuthManager` recibe `CoachSessionManager` inyectado |

---

## Estructura del Proyecto

```
com/atleatas/proyecto/
├── ProyectoApplication.java              → Firebase + AppContainer + cuenta admin
├── di/
│   └── AppContainer.java                 → Composition root (wires todo el grafo)
├── activities/                           → 20 Activities
├── adapter/                              → 7 adapters (6 concretos + BaseTwoLineAdapter)
├── enums/                                → 6 enums
├── model/                                → 7 POJOs con @DocumentId
├── repository/                           → 7 interfaces
│   └── impl/                             → 7 implementaciones Firestore
├── service/                              → 8 servicios (lógica de negocio)
└── utils/                                → 16 utilidades
    ├── BaseActivity.java                 → EdgeToEdge + toolbar padding (DRY)
    ├── AuthManager.java                  → FirebaseAuth wrapper
    ├── CoachSessionManager.java          → Credential caching + reAuth
    ├── CredentialStore.java              → EncryptedSharedPreferences AES256-GCM
    ├── AccountCreationHelper.java        → Password reset post-creación
    ├── ErrorHandler.java                 → Mensajes de error OCP
    ├── LocationHelper.java              → GPS PermissionChecker → GpsLocator → GeocoderService
    └── ...
```

**83 archivos Java**, 10 paquetes, ~11,000 líneas de código.

---

## Recursos UI

- **Tema:** Material 3 `NoActionBar` (light/dark)
- **Paleta:** Primary `#1A56DB`, Secondary `#EA580C`, Tertiary `#008B74`
- **Shapes:** 8dp / 16dp / 24dp esquinas redondeadas
- **Dashboard:** Grid 2×3 con iconos vectoriales Material Design
- **Listas:** SwipeRefreshLayout + RecyclerView + ProgressBar + empty state
- **Formularios:** MaterialCardView + TextInputLayout FilledBox
- **Cronómetro:** Display MM:SS.CC con botones circulares

---

## Notas

- **Package `com.atleatas.proyecto`:** El typo "atleatas" es intencional — cambiarlo rompe Firebase
- **`google-services.json`:** No incluido en el repo — obtener de Firebase Console
- **GPS en emulador:** Puede fallar con `Phenotype.API not available` (bug conocido de emulador)
- **100% Java:** Sin Kotlin, sin REST APIs, sin backend propio
- **Compilación verificada:** `./gradlew assembleDebug` — 0 errores
