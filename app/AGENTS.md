# :app

Точка входа в приложение. Модуль создаёт Android Application с Hilt, выбирает стартовый экран и связывает графы навигации фич.

- [MainActivity.kt](src/main/kotlin/com/jacqulin/calcalc/MainActivity.kt) запускает Compose UI. Класс Application находится в корневом пакете, а одноимённый composable `App` — в пакете `main`.
- [RootScreen.kt](src/main/kotlin/com/jacqulin/calcalc/navigation/RootScreen.kt) отображает загрузку, онбординг или основную часть приложения по состоянию `RootViewModel`. Источник решения — флаг завершения онбординга.
- [AppNavHost.kt](src/main/kotlin/com/jacqulin/calcalc/navigation/AppNavHost.kt) связывает маршруты дневника, избранного и профиля. При изменении вкладок нижней панели проверь также [TopLevelDestination.kt](src/main/kotlin/com/jacqulin/calcalc/navigation/TopLevelDestination.kt).
