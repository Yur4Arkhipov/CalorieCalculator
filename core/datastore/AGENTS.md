# :core:datastore

Модуль хранит конфигурацию ИИ и признаки закрытых подсказок. Хранилища создаёт [DataStoreModule.kt](src/main/java/com/jacqulin/calcalc/core/datastore/di/DataStoreModule.kt).

- [AiTokensDataStore.kt](src/main/java/com/jacqulin/calcalc/core/datastore/AiTokensDataStore.kt) читает, обновляет и очищает данные доступа, сохраняет выбранную модель Yandex и предоставляет поток её изменений.
- [AiTokens.kt](src/main/java/com/jacqulin/calcalc/core/datastore/model/AiTokens.kt) описывает сохраняемую запись, а [AiTokensSerializer.kt](src/main/java/com/jacqulin/calcalc/core/datastore/AiTokensSerializer.kt) читает и записывает JSON. При добавлении поля учти чтение записей, сохранённых предыдущими версиями.
- [UiPreferencesDataSource.kt](src/main/java/com/jacqulin/calcalc/core/datastore/UiPreferencesDataSource.kt) хранит флаги подсказок профиля и настроек ИИ в Preferences DataStore.
