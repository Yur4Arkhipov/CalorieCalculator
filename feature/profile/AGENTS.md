# :feature:profile

Профиль пользователя, редактирование параметров и целей питания, выбор языка и настройки ИИ. Маршруты находятся в [ProfileNavigation.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/navigation/ProfileNavigation.kt).

- [ProfileScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/ProfileScreen.kt) и [ProfileViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/ProfileViewModel.kt) управляют профилем. Редакторы вынесены в [EditParamsSheet.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/ui/EditParamsSheet.kt) и [EditMacrosSheet.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/ui/EditMacrosSheet.kt).
- [AiSettingsScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/AiSettingsScreen.kt) отображает состояние [AiSettingsViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/AiSettingsViewModel.kt). Проверка, сохранение и очистка токенов, а также выбор модели Yandex проходят через use case из `:core:domain`.
- Компоненты формы ИИ находятся в `ui/ai`. Для изменения обратной связи смотри [AiSettingsEffect.kt](src/main/kotlin/com/jacqulin/calcalc/feature/profile/model/AiSettingsEffect.kt) и обработку сообщений на экране.
