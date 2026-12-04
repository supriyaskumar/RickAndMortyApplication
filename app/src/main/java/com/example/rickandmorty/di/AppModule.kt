package com.example.rickandmorty.di

import com.example.rickandmorty.data.network.repository.ApiConstants
import com.example.rickandmorty.data.network.repository.CharactersApi
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

/**
 * Hilt module that tells Hilt how to build the networking objects. They are installed in
 * [SingletonComponent], so one instance of each is shared for the lifetime of the app.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** JSON parser. The models use generated adapters (`@JsonClass`), so no extra factory is needed. */
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .build()
    }

    /** HTTP client for the Rick and Morty API, parsing response bodies with [moshi]. */
    @Provides
    @Singleton
    fun providesRetrofit(moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi)).build()
    }

    /** Retrofit's generated implementation of [CharactersApi]. */
    @Provides
    @Singleton
    fun providesCharacters(retrofit: Retrofit): CharactersApi {
        return retrofit.create(CharactersApi::class.java)
    }
}