package com.neup.presentation.ui.model

sealed interface LoadState<out T> {

    data object Loading : LoadState<Nothing>

    data class Loaded<T>(val value: T) : LoadState<T>

    data object NotFound : LoadState<Nothing>

    data object Failed : LoadState<Nothing>
}

val <T> LoadState<T>.loadedValue: T?
    get() = (this as? LoadState.Loaded)?.value

fun <T> LoadState<T>.mapLoaded(transform: (T) -> T): LoadState<T> =
    if (this is LoadState.Loaded) LoadState.Loaded(transform(value)) else this