package com.example.dogappv20.di

import android.content.Context
import com.example.dogappv20.BuildConfig
import com.example.dogappv20.data.DogApi
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun auth(@ApplicationContext context: Context): FirebaseAuth {
        if (!BuildConfig.LOCAL_AUTH) return FirebaseAuth.getInstance()

        // A demo project cannot access production Firebase resources.
        val options = FirebaseOptions.Builder()
            .setProjectId("demo-dogapp")
            .setApplicationId("1:1234567890:android:1234567890abcdef")
            .setApiKey("demo-dogapp-local-only")
            .build()
        val app = FirebaseApp.initializeApp(context, options, "local-auth")
        return FirebaseAuth.getInstance(app).apply { useEmulator("127.0.0.1", 9099) }
    }

    @Provides
    @Singleton
    fun dogApi(): DogApi = Retrofit.Builder()
        .baseUrl("https://dog.ceo/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DogApi::class.java)
}
