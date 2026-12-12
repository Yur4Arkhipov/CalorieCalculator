# Общие модули CalCalc

`:core` объединяет Gradle-модули, которыми пользуются приложение и его фичи. Выбери модуль по тому, какую часть поведения нужно изменить.

| Модуль | Что в нём искать |
| --- | --- |
| [domain](domain/AGENTS.md) | Контракты репозиториев и use case |
| [data](data/AGENTS.md) | Реализации контрактов, Room и привязки Hilt |
| [model](model/AGENTS.md) | Общие типы для питания, языка и конфигурации ИИ |
| [network](network/AGENTS.md) | Запросы к Yandex AI, DTO и обработка ответов |
| [datastore](datastore/AGENTS.md) | Сохранение параметров ИИ и состояния подсказок |
| [platform](platform/AGENTS.md) | Язык приложения |
| [designsystem](designsystem/AGENTS.md) | Тема Compose, компоненты, иконки и локализация |
| [util](util/AGENTS.md) | Результаты операций, ошибки и общие UI-эффекты |
