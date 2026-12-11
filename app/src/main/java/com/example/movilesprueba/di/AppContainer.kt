package com.example.movilesprueba.di

import android.content.Context
import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.remote.RetrofitInstance
import com.example.movilesprueba.repository.IndicadoresRepository
import com.example.movilesprueba.repository.NoticiasRepository
import com.example.movilesprueba.repository.NoticiasRepositoryImpl
import com.example.movilesprueba.repository.ProyectosRepository

object AppContainer {
    @Volatile
    private var userPreferencesInstance: UserPreferences? = null

    @Volatile
    private var noticiasRepositoryInstance: NoticiasRepository? = null

    val proyectosRepository: ProyectosRepository by lazy { ProyectosRepository() }
    val indicadoresRepository: IndicadoresRepository by lazy { IndicadoresRepository() }

    fun getUserPreferences(context: Context): UserPreferences {
        return userPreferencesInstance ?: synchronized(this) {
            userPreferencesInstance ?: UserPreferences(context.applicationContext).also {
                userPreferencesInstance = it
            }
        }
    }

    fun getNoticiasRepository(context: Context): NoticiasRepository {
        return noticiasRepositoryInstance ?: synchronized(this) {
            noticiasRepositoryInstance ?: NoticiasRepositoryImpl(
                api = RetrofitInstance.crearApi(),
                userPreferences = getUserPreferences(context)
            ).also {
                noticiasRepositoryInstance = it
            }
        }
    }
}
