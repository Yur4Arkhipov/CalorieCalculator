# :feature:statistics

Сейчас этот модуль реализует вкладку «Избранное». Экран выбора избранного блюда для добавления в дневник находится отдельно в [:feature:home](../home/AGENTS.md).

- [StatisticsNavigation.kt](src/main/kotlin/com/jacqulin/calcalc/feature/statistics/navigation/StatisticsNavigation.kt) регистрирует маршрут, а [StatisticsScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/statistics/StatisticsScreen.kt) показывает список блюд, пустое состояние и режим множественного выбора.
- [FavoritesViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/statistics/FavoritesViewModel.kt) наблюдает за списком через `MealRepository.observeFavoriteMeals()`, хранит выбранные ID и снимает отметку избранного через `removeFromFavorites`.
