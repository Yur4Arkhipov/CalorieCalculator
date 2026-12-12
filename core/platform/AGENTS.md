# :core:platform

Здесь находятся интеграции с Android, общие для других модулей.

- [AppLanguageManager.kt](src/main/kotlin/com/jacqulin/calcalc/core/platform/language/AppLanguageManager.kt) и [AppLanguageManagerImpl.kt](src/main/kotlin/com/jacqulin/calcalc/core/platform/language/AppLanguageManagerImpl.kt) отвечают за чтение и применение языка приложения через `AppCompatDelegate`. Тексты переводов находятся в [:core:designsystem](../designsystem/AGENTS.md).
- Привязки платформенных реализаций для Hilt находятся в [PlatformModule.kt](src/main/kotlin/com/jacqulin/calcalc/core/platform/di/PlatformModule.kt).
