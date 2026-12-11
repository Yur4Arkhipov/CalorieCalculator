# :core:model

Общие типы, которые используют несколько модулей. В этом проекте их Kotlin-пакет — `com.jacqulin.taskmanager.core.model`.

- [Nutrition.kt](src/main/java/com/jacqulin/taskmanager/core/model/Nutrition.kt) и [Ingredient.kt](src/main/java/com/jacqulin/taskmanager/core/model/Ingredient.kt) описывают пищевую ценность и ингредиенты. Модели записей дневника и профиля находятся в [:core:domain](../domain/AGENTS.md).
- [AiData.kt](src/main/java/com/jacqulin/taskmanager/core/model/AiData.kt), [AiApiProvider.kt](src/main/java/com/jacqulin/taskmanager/core/model/AiApiProvider.kt) и [YandexModel.kt](src/main/java/com/jacqulin/taskmanager/core/model/YandexModel.kt) задают конфигурацию ИИ. При изменении списка моделей проверь сохранение выбора в [:core:datastore](../datastore/AGENTS.md), селектор в [:feature:profile](../../feature/profile/AGENTS.md) и сопоставление модели с API в [:core:network](../network/AGENTS.md).
