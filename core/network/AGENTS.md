# :core:network

Сетевой клиент Yandex AI для анализа текстового описания блюда. Точка входа для слоя данных — [YandexNetworkDataSource.kt](src/main/java/com/jacqulin/calcalc/core/network/source/YandexNetworkDataSource.kt).

- [YandexRequestFactory.kt](src/main/java/com/jacqulin/calcalc/core/network/source/YandexRequestFactory.kt) собирает тело запроса. В [YandexPromptProvider.kt](src/main/java/com/jacqulin/calcalc/core/network/source/YandexPromptProvider.kt) находятся инструкции модели, JSON-схема ответа и сопоставление `YandexModel` с URI модели.
- [YandexAiApiService.kt](src/main/java/com/jacqulin/calcalc/core/network/service/YandexAiApiService.kt) объявляет вызов Retrofit. Формат обмена описан в `dto/yandex`, обработка ответа — в [YandexNetworkDataSourceImpl.kt](src/main/java/com/jacqulin/calcalc/core/network/source/YandexNetworkDataSourceImpl.kt).
- [NetworkModule.kt](src/main/java/com/jacqulin/calcalc/core/network/di/NetworkModule.kt) настраивает OkHttp, Retrofit и сериализацию. Привязка реализации источника данных находится в [NetworkDataSourceModule.kt](src/main/java/com/jacqulin/calcalc/core/network/di/NetworkDataSourceModule.kt).
