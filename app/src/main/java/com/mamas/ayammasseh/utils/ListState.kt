package com.mamas.ayammasseh.utils

import android.view.View
import com.mamas.ayammasseh.databinding.ViewListStateBinding

fun <T> ViewListStateBinding.render(
    result: Resource<List<T>>,
    emptyText: String,
    onData: (List<T>) -> Unit
) {
    val loading = result is Resource.Loading
    progressBar.visibility = if (loading && !swipeRefresh.isRefreshing) View.VISIBLE else View.GONE
    if (!loading) swipeRefresh.isRefreshing = false

    when (result) {
        is Resource.Success -> {
            onData(result.data)
            tvMessage.text = emptyText
            tvMessage.visibility = if (result.data.isEmpty()) View.VISIBLE else View.GONE
        }
        is Resource.Error -> {
            onData(emptyList())
            tvMessage.text = result.message + "\n\nTarik ke bawah untuk mencoba lagi."
            tvMessage.visibility = View.VISIBLE
        }
        is Resource.Loading -> tvMessage.visibility = View.GONE
    }
}
