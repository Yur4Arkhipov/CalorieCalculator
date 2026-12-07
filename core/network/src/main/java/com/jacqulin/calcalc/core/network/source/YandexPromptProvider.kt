package com.jacqulin.calcalc.core.network.source

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

internal object YandexPromptProvider {

    const val MODEL = "gpt://b1gd0h769ghblmknef7n/qwen3.6-35b-a3b/latest"

    val textSystemInstructions = """
        Оцени блюдо по текстовому описанию: определи его название, ингредиенты,
        примерный вес и КБЖУ.
    
        Используй указанные массы. Если масса или состав не указаны — оцени их
        по типичной порции и рецепту. Если способ приготовления неизвестен,
        считай продукт готовым. Не добавляй нетипичные ингредиенты.
    
        Округляй числа до целых. КБЖУ блюда должны соответствовать сумме
        значений его ингредиентов. Если это не еда или блюдо невозможно определить,
        верни not_food и нулевые значения по схеме.
    """.trimIndent()

    val nutritionSchema: JsonObject = Json.parseToJsonElement(
        """
        {
          "type": "object",
          "properties": {
            "name": { "type": "string" },
            "weight": { "type": "integer" },
            "calories": { "type": "integer" },
            "protein": { "type": "integer" },
            "fat": { "type": "integer" },
            "carb": { "type": "integer" },
            "ingredients": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "name": { "type": "string" },
                  "weight": { "type": "integer" },
                  "calories": { "type": "integer" },
                  "protein": { "type": "integer" },
                  "fat": { "type": "integer" },
                  "carb": { "type": "integer" }
                },
                "required": ["name", "weight", "calories", "protein", "fat", "carb"]
              }
            }
          },
          "required": ["name", "weight", "calories", "protein", "fat", "carb", "ingredients"]
        }
        """.trimIndent()
    ).jsonObject
}
