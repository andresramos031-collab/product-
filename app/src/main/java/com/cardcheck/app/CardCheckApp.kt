package com.cardcheck.app

import android.app.Application
import com.cardcheck.app.data.AppDatabase
import com.cardcheck.app.data.ProductCardRepository

class CardCheckApp : Application() {

    lateinit var repository: ProductCardRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = ProductCardRepository(AppDatabase.getInstance(this).productCardDao())
    }
}
