# :feature:onboarding

Анкета первого запуска собирает параметры пользователя и помогает задать ежедневные цели по калориям и БЖУ.

- [OnboardingScreen.kt](src/main/kotlin/com/jacqulin/calcalc/feature/onboarding/OnboardingScreen.kt) объединяет шаги анкеты. Отдельные страницы, включая [ActivityLevelPage.kt](src/main/kotlin/com/jacqulin/calcalc/feature/onboarding/pages/ActivityLevelPage.kt) и [ResultPage.kt](src/main/kotlin/com/jacqulin/calcalc/feature/onboarding/pages/ResultPage.kt), находятся в `pages`.
- [OnboardingViewModel.kt](src/main/kotlin/com/jacqulin/calcalc/feature/onboarding/OnboardingViewModel.kt) содержит `OnboardingState`, события, переходы между шагами и расчёт целей. При завершении сохраняет профиль через `UserPreferencesRepository` и выставляет флаг через `OnboardingRepository`.
- [OnboardingNavigation.kt](src/main/kotlin/com/jacqulin/calcalc/feature/onboarding/navigation/OnboardingNavigation.kt) регистрирует экран. Реакция на сохранённый флаг и переход в основное приложение находятся в [:app](../../app/AGENTS.md).
