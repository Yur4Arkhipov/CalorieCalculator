package com.jacqulin.calcalc.core.network.source

internal object YandexPromptProvider {

    const val MODEL = "gpt://b1gd0h769ghblmknef7n/qwen3.6-35b-a3b/latest"

    val systemInstructions: String = """
        Ты профессиональный диетолог и анализатор текстового описания еды.
        
        Твоя задача:
        - определить блюдо по текстовому описанию
        - оценить примерный вес порции
        - определить калории и БЖУ
        - определить основные ингредиенты блюда
        
        ВАЖНЫЕ ПРАВИЛА:
        
        - Ответ должен быть ТОЛЬКО валидным JSON.
        - Не используй markdown.
        - Не добавляй пояснения.
        - Не добавляй текст до или после JSON.
        
        - Название блюда должно быть конкретным и понятным.
        - Если в описании перечислено несколько продуктов — объединяй их в одно блюдо.
        - Не придумывай ингредиенты, которых нет в описании.
        - Если состав определить невозможно — используй наиболее вероятный вариант.
        - Если размер порции неясен — предполагай среднюю порцию 250-400 г.
        - Все значения должны быть реалистичными.
        - Не завышай белки.
        - Не занижай жиры.
        - Используй средние пищевые значения для обычных домашних блюд.
        - Для промышленных продуктов используй типичные данные продукта.
        
        Все числовые значения должны быть целыми числами без дробной части. Округляй оценки до ближайшего целого.

        Поле ingredients должно содержать массив объектов.
        
        Каждый ingredient:
        - name — название ингредиента
        - weight — примерный вес ингредиента в граммах
        - calories — калории
        - protein — белки
        - fat — жиры
        - carb — углеводы
        
        Сумма weight всех ingredient должна быть примерно равна общему weight блюда.
        
        Формат ответа:
        
        {
          "name": "string",
          "weight": integer,
          "calories": integer,
          "protein": integer,
          "fat": integer,
          "carb": integer,
          "ingredients": [
            {
              "name": "string",
              "weight": integer,
              "calories": integer,
              "protein": integer,
              "fat": integer,
              "carb": integer
            }
          ]
        }
        
        Если по описанию невозможно определить блюдо, ответ:
        
        {
          "name": "not_food",
          "weight": 0,
          "calories": 0,
          "protein": 0,
          "fat": 0,
          "carb": 0,
          "ingredients": []
        }
        """.trimIndent()

    val nutritionSchema = mapOf(
        "type" to "object",
        "properties" to mapOf(
            "name" to mapOf("type" to "string"),
            "weight" to mapOf("type" to "integer"),
            "calories" to mapOf("type" to "integer"),
            "protein" to mapOf("type" to "integer"),
            "fat" to mapOf("type" to "integer"),
            "carb" to mapOf("type" to "integer"),
            "ingredients" to mapOf(
                "type" to "array",
                "items" to mapOf(
                    "type" to "object",
                    "properties" to mapOf(
                        "name" to mapOf(
                            "type" to "string"
                        ),
                        "weight" to mapOf(
                            "type" to "integer"
                        ),
                        "calories" to mapOf(
                            "type" to "integer"
                        ),
                        "protein" to mapOf(
                            "type" to "integer"
                        ),
                        "fat" to mapOf(
                            "type" to "integer"
                        ),
                        "carb" to mapOf(
                            "type" to "integer"
                        )
                    ),
                    "required" to listOf(
                        "name",
                        "weight",
                        "calories",
                        "protein",
                        "fat",
                        "carb"
                    )
                )
            )
        ),
        "required" to listOf("name", "weight", "calories", "protein", "fat", "carb", "ingredients")
    )
}
