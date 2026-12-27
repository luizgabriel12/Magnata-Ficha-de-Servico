# Magnata – Ficha de Serviço

App Android nativo para registrar e gerenciar fichas de serviço da oficina Magnata.

Versões fixas
- Java 17 (LTS)
- Gradle 7.5 (wrapper)
- Android Gradle Plugin 7.3.0
- Kotlin 1.7.10
- compileSdk/targetSdk 33, minSdk 24
- Compose BOM 2022.10.00, kotlinCompilerExtension 1.3.0

Tema
- Theme.MaterialComponents.DayNight.NoActionBar (não usar Material3)

Build
1. Instale Java 17 e configure JAVA_HOME.
2. Abra no Android Studio Flamingo/Chipmunk ou rode:
```
./gradlew assembleDebug
```
3. Instale o APK gerado em `app/build/outputs/apk/debug/`.

Permissões
- Uso de `FileProvider` para compartilhar PDF (MIME application/pdf). Salva em `Documents/Magnata/`.

Assinatura
- Para release: gere um keystore e configure `signingConfigs` no `app/build.gradle`.

Troubleshooting
- Unsupported class file major version 68: use Java 17.
- Theme.Material3 not found: usar `MaterialTheme.colors` e dependência `androidx.compose.material:material`.
- Não usar AGP 8.x, Kotlin 1.9.x, Gradle 8.x, compileSdk 34.

