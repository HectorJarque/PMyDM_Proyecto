package com.example.fbcv.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

fun retrofit(baseUrl: String): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
