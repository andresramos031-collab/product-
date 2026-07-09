package com.cardcheck.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cardcheck.app.data.ProductCardRepository

class ViewModelFactory(private val repository: ProductCardRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CardCheckViewModel::class.java))
        return CardCheckViewModel(repository) as T
    }
}
