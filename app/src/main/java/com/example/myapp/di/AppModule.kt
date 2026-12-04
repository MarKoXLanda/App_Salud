package com.example.myapp.di

import android.content.Context
import androidx.room.Room
import com.example.myapp.room.SaludDatabase
import com.example.myapp.room.SaludDatabaseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Le dice a Hilt cómo construir la BD y el Dao (una sola instancia)
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun providesSaludDao(saludDatabase: SaludDatabase): SaludDatabaseDao {
        return saludDatabase.saludDao()
    }

    @Singleton
    @Provides
    fun providesSaludDatabase(@ApplicationContext context: Context): SaludDatabase {
        return Room.databaseBuilder(
            context,
            SaludDatabase::class.java,
            "salud_db"
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
