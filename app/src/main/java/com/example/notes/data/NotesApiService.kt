package com.example.notes.data

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface NotesApiService {

    @GET("reminder-notes")
    suspend fun getNotes(): Response<RemoteNotesResponse>

    companion object {
        fun create(): NotesApiService {
            return Retrofit.Builder()
                .baseUrl("https://gateway-staging.superglue.games/android/api/v1/public/mocks/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NotesApiService::class.java)
        }
    }
}