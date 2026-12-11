# :core:designsystem

Общий UI для экранов CalCalc. Здесь находятся тема Material, переиспользуемые composable, иконки и строковые ресурсы.

- [Theme.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/theme/Theme.kt), [Color.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/theme/Color.kt) и [Type.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/theme/Type.kt) задают оформление. Иконки собраны в [AppIcons.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/icon/AppIcons.kt) и ресурсах `drawable`.
- В `component` ищи готовые элементы перед добавлением новых, например [MealCard.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/component/MealCard.kt), [NutrientField.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/component/NutrientField.kt) и [AddMealSnackbar.kt](src/main/kotlin/com/jacqulin/calcalc/core/designsystem/component/AddMealSnackbar.kt).
- Строки экранов хранятся в [базовых](src/main/res/values/strings.xml), [русских](src/main/res/values-ru/strings.xml) и [английских](src/main/res/values-en/strings.xml) ресурсах. Используй одинаковый ключ во всех вариантах.
