# :feature:home

Дневник питания и сценарии работы с блюдами. [HomeNavigation.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/navigation/HomeNavigation.kt) перечисляет маршруты и параметры переходов между экранами.

- [HomeScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/home/HomeScreen.kt) и [HomeViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/home/HomeViewModel.kt) отвечают за выбранную дату, сводку КБЖУ и список приёмов пищи. Части главного экрана находятся в `ui/home/sections`.
- Ручное добавление находится в `ui/manual`, выбор блюда из избранного — в `ui/favorite`, детали блюда и нутриентов — в `ui/mealdetail` и `ui/macrodetail`.
- Для анализа по описанию начни с [AiMealDescriptionViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/aitext/AiMealDescriptionViewModel.kt) и [AiMealDescriptionScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/aitext/AiMealDescriptionScreen.kt). Редактор результата — [MealResultEditor.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/aitext/components/MealResultEditor.kt). Для отдельного сценария проверки блюда по фотографии смотри [MealReviewScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/home/ui/review/MealReviewScreen.kt).
