package com.jacqulin.calcalc.core.data.di

import com.jacqulin.calcalc.core.data.usecase.AnalyzeMealFromImageUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.AnalyzeMealUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.DeleteMealUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.GenerateWeekDaysUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.GetDayDataUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.GetMealDetailUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.ObserveSelectedDateUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.ObserveUserProfileUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.RefineMealUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.SaveManualAddMealDBUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.SetSelectedDateUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.UpdateMealUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.CheckAiTokensSavedUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.DismissAiSettingsHintUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.DismissProfileHintUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.GetLanguageUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.InitializeAppLanguageUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.IsAiSettingsHintDismissedUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.IsProfileHintDismissedUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.ClearAiTokensUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.SaveAiTokensUseCaseImpl
import com.jacqulin.calcalc.core.data.usecase.settings.SetLanguageUseCaseImpl
import com.jacqulin.calcalc.core.domain.repository.AiRepository
import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.domain.repository.ImageRepository
import com.jacqulin.calcalc.core.domain.repository.LanguageRepository
import com.jacqulin.calcalc.core.domain.repository.MealRepository
import com.jacqulin.calcalc.core.domain.repository.ProductRepository
import com.jacqulin.calcalc.core.domain.repository.SelectedDateHolder
import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import com.jacqulin.calcalc.core.domain.repository.UserPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.AnalyzeMealFromImageUseCase
import com.jacqulin.calcalc.core.domain.usecase.AnalyzeMealUseCase
import com.jacqulin.calcalc.core.domain.usecase.DeleteMealUseCase
import com.jacqulin.calcalc.core.domain.usecase.GenerateWeekDaysUseCase
import com.jacqulin.calcalc.core.domain.usecase.GetDayDataUseCase
import com.jacqulin.calcalc.core.domain.usecase.GetMealDetailUseCase
import com.jacqulin.calcalc.core.domain.usecase.ObserveSelectedDateUseCase
import com.jacqulin.calcalc.core.domain.usecase.ObserveUserProfileUseCase
import com.jacqulin.calcalc.core.domain.usecase.RefineMealUseCase
import com.jacqulin.calcalc.core.domain.usecase.SaveManualAddMealDBUseCase
import com.jacqulin.calcalc.core.domain.usecase.SetSelectedDateUseCase
import com.jacqulin.calcalc.core.domain.usecase.UpdateMealUseCase
import com.jacqulin.calcalc.core.domain.usecase.meal.SearchProductsUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.CheckAiTokensSavedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissAiSettingsHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissProfileHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.GetLanguageUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.InitializeAppLanguageUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsAiSettingsHintDismissedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsProfileHintDismissedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.ClearAiTokensUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.ObserveYandexModelUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SetYandexModelUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SaveAiTokensUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SetLanguageUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideSearchProductsUseCase(repository: ProductRepository) =
        SearchProductsUseCase(repository)

    @Provides
    fun provideGetDayDataUseCase(mealRepository: MealRepository) : GetDayDataUseCase {
        return GetDayDataUseCaseImpl(mealRepository)
    }

    @Provides
    fun provideGenerateWeekDaysUseCase(mealRepository: MealRepository): GenerateWeekDaysUseCase {
        return GenerateWeekDaysUseCaseImpl(mealRepository)
    }

    @Provides
    fun provideObserveDayDataUseCase(selectedDateRepository: SelectedDateHolder) : ObserveSelectedDateUseCase {
        return ObserveSelectedDateUseCaseImpl(selectedDateRepository)
    }

    @Provides
    fun setSelectedDateUseCase(selectedDateRepository: SelectedDateHolder) : SetSelectedDateUseCase {
        return SetSelectedDateUseCaseImpl(selectedDateRepository)
    }

    @Provides
    fun provideSaveManualAddMealDBUseCase(mealRepository: MealRepository): SaveManualAddMealDBUseCase {
        return SaveManualAddMealDBUseCaseImpl(mealRepository)
    }

    @Provides
    fun observeUserProfileUseCase(userPreferencesRepository: UserPreferencesRepository): ObserveUserProfileUseCase {
        return ObserveUserProfileUseCaseImpl(userPreferencesRepository)
    }

    @Provides
    fun provideAnalyzeMealUseCase(
        aiRepository: AiRepository,
    ): AnalyzeMealUseCase {
        return AnalyzeMealUseCaseImpl(aiRepository)
    }

    @Provides
    fun provideAnalyzeMealFromImageUseCase(
        aiRepository: AiRepository,
        imageRepository: ImageRepository,
    ): AnalyzeMealFromImageUseCase {
        return AnalyzeMealFromImageUseCaseImpl(
            aiRepository,
            imageRepository,
        )
    }

    @Provides
    fun provideUpdateMealUseCase(mealRepository: MealRepository): UpdateMealUseCase {
        return UpdateMealUseCaseImpl(mealRepository)
    }

    @Provides
    fun provideDeleteMealUseCase(mealRepository: MealRepository): DeleteMealUseCase {
        return DeleteMealUseCaseImpl(mealRepository)
    }

    @Provides
    fun provideIsProfileHintDismissedUseCase(
        uiPreferencesRepository: UiPreferencesRepository
    ): IsProfileHintDismissedUseCase {
        return IsProfileHintDismissedUseCaseImpl(uiPreferencesRepository)
    }

    @Provides
    fun provideDismissProfileHintUseCase(
        uiPreferencesRepository: UiPreferencesRepository
    ): DismissProfileHintUseCase {
        return DismissProfileHintUseCaseImpl(uiPreferencesRepository)
    }

    @Provides
    fun provideIsAiSettingsHintDismissedUseCase(
        uiPreferencesRepository: UiPreferencesRepository
    ): IsAiSettingsHintDismissedUseCase {
        return IsAiSettingsHintDismissedUseCaseImpl(uiPreferencesRepository)
    }

    @Provides
    fun provideDismissAiSettingsHintUseCase(
        uiPreferencesRepository: UiPreferencesRepository
    ): DismissAiSettingsHintUseCase {
        return DismissAiSettingsHintUseCaseImpl(uiPreferencesRepository)
    }


    @Provides
    fun provideRefineMealUseCase(
        aiRepository: AiRepository,
    ): RefineMealUseCase {
        return RefineMealUseCaseImpl(aiRepository)
    }

    @Provides
    fun provideGetMealDetailUseCase(
        mealRepository: MealRepository
    ): GetMealDetailUseCase {
        return GetMealDetailUseCaseImpl(mealRepository)
    }

    @Provides
    fun provideGetLanguageUseCase(
        repository: LanguageRepository
    ): GetLanguageUseCase {
        return GetLanguageUseCaseImpl(repository)
    }

    @Provides
    fun provideSetLanguageUseCase(
        repository: LanguageRepository
    ): SetLanguageUseCase {
        return SetLanguageUseCaseImpl(repository)
    }

    @Provides
    fun provideInitializeAppLanguageUseCase(
        repository: LanguageRepository
    ): InitializeAppLanguageUseCase {
        return InitializeAppLanguageUseCaseImpl(repository)
    }
    /*@Provides
    fun provideGetAiTokensUseCase(repository: AiTokensRepository): GetAiTokensUseCase =
        GetAiTokensUseCaseImpl(repository)*/

    @Provides
    fun provideSaveAiTokensUseCase(repository: AiTokensRepository): SaveAiTokensUseCase =
        SaveAiTokensUseCaseImpl(repository)

    @Provides
    fun provideObserveYandexModelUseCase(repository: AiTokensRepository) = ObserveYandexModelUseCase(repository)

    @Provides
    fun provideSetYandexModelUseCase(repository: AiTokensRepository) = SetYandexModelUseCase(repository)

    @Provides
    fun provideClearAiTokensUseCase(repository: AiTokensRepository): ClearAiTokensUseCase =
        ClearAiTokensUseCaseImpl(repository)

    @Provides
    fun provideCheckAiTokensUseCase(repository: AiTokensRepository): CheckAiTokensSavedUseCase =
        CheckAiTokensSavedUseCaseImpl(repository)

    /*@Provides
    fun provideClearAiTokensUseCase(repository: AiTokensRepository): ClearAiTokensUseCase =
        ClearAiTokensUseCaseImpl(repository)*/
}
