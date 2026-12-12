package com.jacqulin.calcalc.feature.home.ui.manual

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.home.ui.components.CreateMealHeader
import com.jacqulin.calcalc.feature.home.ui.manual.components.DatabaseProductRow
import com.jacqulin.calcalc.feature.home.ui.manual.components.IngredientSearchBar
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEvent
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealUiState
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import com.jacqulin.taskmanager.core.model.CatalogProduct

@Composable
internal fun IngredientSearchScreen(
    state: ManualAddMealUiState,
    onEvent: (ManualAddMealEvent) -> Unit,
    onBackClick: () -> Unit,
    onDetails: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        if (state.products == null && !state.searchFailed && state.productQuery.isBlank()) {
            onEvent(ManualAddMealEvent.ProductQueryChanged(""))
        }
    }

    val firstBarcode = state.portions.firstOrNull()?.barcode
    var previousQuery by rememberSaveable { mutableStateOf(state.productQuery) }
    var previousBarcode by rememberSaveable { mutableStateOf(firstBarcode) }
    LaunchedEffect(state.productQuery, firstBarcode) {
        if (previousQuery != state.productQuery || previousBarcode != firstBarcode) {
            listState.scrollToItem(0)
            previousQuery = state.productQuery
            previousBarcode = firstBarcode
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        bottomBar = {
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.ingredient_done))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            CreateMealHeader(
                title = stringResource(R.string.ingredient_search_title),
                onBackClick = onBackClick
            )

            Spacer(Modifier.height(12.dp))

            IngredientSearchBar(state.productQuery) { query ->
                onEvent(ManualAddMealEvent.ProductQueryChanged(query))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.ingredient_database),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.ingredient_per_100),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                overscrollEffect = null
            ) {
                items(
                    items = state.portions,
                    key = { it.barcode }
                ) { portion ->
                    DatabaseProductRow(
                        product = portion.product,
                        portion = portion,
                        onDetails = { onDetails(portion.barcode) },
                        modifier = Modifier.animateItem()
                    ) {
                        onEvent(ManualAddMealEvent.RemoveIngredient(portion.barcode))
                    }
                }
                when {
                    state.searchFailed -> item {
                        Text(
                            text = stringResource(R.string.home_manual_search_error),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    state.products == null -> item {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    state.products.isEmpty() ->  item {
                        Text(
                            text = stringResource(R.string.home_manual_search_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    else -> items(
                        items = state.searchResults,
                        key = { it.barcode }
                    ) { product ->
                        DatabaseProductRow(
                            product = product,
                            onDetails = { onDetails(product.barcode) },
                            modifier = Modifier.animateItem()
                        ) {
                            focusManager.clearFocus()
                            onEvent(ManualAddMealEvent.AddIngredient(product))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800, locale = "ru")
@Composable
private fun IngredientSearchScreenPreview() {
    CalorieCalculatorTheme {
        IngredientSearchScreen(
            state = ManualAddMealUiState(
                productQuery = "Молоко",
                portions = listOf(MealPortion(CatalogProduct("1", "Молоко 3,2%", "Домик в деревне", "930 мл", 60.0, 3.0, 3.2, 4.7))),
                products = listOf(
                    CatalogProduct("2", "Молоко 2,5%", "Простоквашино", "1 л", 52.0, 3.0, 2.5, 4.7),
                    CatalogProduct("3", "Молоко овсяное", "", "1 л", 45.0, 1.0, 1.5, 6.9)
                )
            ),
            onEvent = {},
            onBackClick = {},
            onDetails = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800, locale = "ru")
@Composable
private fun IngredientSearchScreenSearchFailedPreview() {
    CalorieCalculatorTheme {
        IngredientSearchScreen(
            state = ManualAddMealUiState(
                productQuery = "Молоко",
                portions = listOf(MealPortion(CatalogProduct("1", "Молоко 3,2%", "Домик в деревне", "930 мл", 60.0, 3.0, 3.2, 4.7))),
                products = listOf(
                    CatalogProduct("2", "Молоко 2,5%", "Простоквашино", "1 л", 52.0, 3.0, 2.5, 4.7),
                    CatalogProduct("3", "Молоко овсяное", "", "1 л", 45.0, 1.0, 1.5, 6.9)
                ),
                searchFailed = true
            ),
            onEvent = {},
            onBackClick = {},
            onDetails = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800, locale = "ru")
@Composable
private fun IngredientSearchScreenSearchEmptyPreview() {
    CalorieCalculatorTheme {
        IngredientSearchScreen(
            state = ManualAddMealUiState(
                productQuery = "Молоко",
                portions = listOf(MealPortion(CatalogProduct("1", "Молоко 3,2%", "Домик в деревне", "930 мл", 60.0, 3.0, 3.2, 4.7))),
                products = emptyList(),
            ),
            onEvent = {},
            onBackClick = {},
            onDetails = {}
        )
    }
}
