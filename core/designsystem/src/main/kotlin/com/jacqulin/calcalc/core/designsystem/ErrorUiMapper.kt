package com.jacqulin.calcalc.core.designsystem

import androidx.annotation.StringRes
import com.jacqulin.calcalc.core.util.RootError
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.calcalc.core.util.errors.ErrorContext

object ErrorUiMapper {
    @StringRes
    fun messageRes(error: RootError, context: ErrorContext = ErrorContext.GENERAL): Int = when (error) {
        is AppError -> mapUiError(error, context)
    }

    @StringRes
    private fun mapUiError(error: AppError, context: ErrorContext): Int = when (error) {
        is AppError.HttpError -> when (error.type) {
            AppError.Http.BAD_REQUEST -> when (context) {
                ErrorContext.GENERAL -> R.string.error_bad_request
                ErrorContext.SEND_CODE -> R.string.error_account_exists
                ErrorContext.VERIFY_CODE -> R.string.error_invalid_code
                ErrorContext.SIGN_UP -> R.string.error_sign_up
            }
            AppError.Http.UNAUTHORIZED -> R.string.ai_error_invalid_token
            AppError.Http.PAYMENT_REQUIRED -> R.string.error_payment_required
            AppError.Http.FORBIDDEN -> R.string.ai_error_invalid_token
            AppError.Http.NOT_FOUND -> R.string.error_not_found
            AppError.Http.METHOD_NOT_ALLOWED -> R.string.error_method_not_allowed
            AppError.Http.NOT_ACCEPTABLE -> R.string.error_not_acceptable
            AppError.Http.PROXY_AUTHENTICATION_REQUIRED -> R.string.error_proxy_auth
            AppError.Http.REQUEST_TIMEOUT -> R.string.error_timeout
            AppError.Http.CONFLICT -> R.string.error_conflict
            AppError.Http.GONE -> R.string.error_gone
            AppError.Http.LENGTH_REQUIRED -> R.string.error_length_required
            AppError.Http.PRECONDITION_FAILED -> R.string.error_precondition
            AppError.Http.PAYLOAD_TOO_LARGE -> R.string.error_payload_large
            AppError.Http.URI_TOO_LONG -> R.string.error_uri_long
            AppError.Http.UNSUPPORTED_MEDIA_TYPE -> R.string.error_media_type
            AppError.Http.RANGE_NOT_SATISFIABLE -> R.string.error_range
            AppError.Http.EXPECTATION_FAILED -> R.string.error_expectation
            AppError.Http.I_AM_TEAPOT -> R.string.error_unknown
            AppError.Http.LOCKED -> R.string.error_locked
            AppError.Http.TOO_MANY_REQUESTS -> R.string.error_rate_limit
            AppError.Http.SERVER_ERROR -> R.string.ai_error_server
            AppError.Http.UNKNOWN -> R.string.ai_error_network
        }
        is AppError.LocalInternetError -> when (error.type) {
            AppError.LocalInternet.NO_INTERNET -> R.string.error_offline
            AppError.LocalInternet.LOCAL_REQUEST_TIMEOUT -> R.string.error_timeout
            AppError.LocalInternet.SOCKET_ABORT -> R.string.error_connection_lost
        }
        AppError.Serialization -> R.string.error_serialization
        AppError.NotFood -> R.string.error_not_food
        AppError.Unknown -> R.string.error_unknown
    }
}