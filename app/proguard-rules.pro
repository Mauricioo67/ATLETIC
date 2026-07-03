-keepattributes Signature
-keepattributes *Annotation*

-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

-keep class com.atleatas.proyecto.model.** { *; }
-keep class com.atleatas.proyecto.enums.** { *; }

-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

-keep class com.google.firebase.firestore.DocumentId { *; }
-keep class com.google.firebase.firestore.PropertyName { *; }
