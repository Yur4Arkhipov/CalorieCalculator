# :core:util

Общие типы для обработки результатов, ошибок и событий UI.

- [Result.kt](src/main/java/com/jacqulin/calcalc/core/util/Result.kt) описывает успешный и ошибочный исход операции. [AppError.kt](src/main/java/com/jacqulin/calcalc/core/util/errors/AppError.kt) задаёт ошибки приложения, а [ErrorHandler.kt](src/main/java/com/jacqulin/calcalc/core/util/errors/ErrorHandler.kt) сопоставляет исключения с этими типами.
- [UiEffect.kt](src/main/java/com/jacqulin/calcalc/core/util/effects/UiEffect.kt) и [SnackbarMessageCode.kt](src/main/java/com/jacqulin/calcalc/core/util/effects/SnackbarMessageCode.kt) описывают одноразовые события и коды сообщений. Для изменения конкретного snackbar проверь также обработчик эффекта на соответствующем экране.
- 