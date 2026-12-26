# SCARR OS 1.0

Prototype d'application Android native en Kotlin et Jetpack Compose, conçue pour Android 13.

## Contenu
- `app/` : application Android.
- `app/src/main/java/com/scarr/os/MainActivity.kt` : interface Liquid Glass et navigation.
- `app/src/main/AndroidManifest.xml` : déclaration Android.
- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` : configuration Gradle.
- `.github/workflows/build-apk.yml` : compilation automatique sur GitHub Actions.

## Compilation
Sur GitHub, ouvrir l'onglet Actions puis lancer « Build SCARR OS APK ».
L'APK debug est publiée dans les Artifacts du workflow.
