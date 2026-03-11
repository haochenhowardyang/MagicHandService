package com.boneclaw.core.database.di

import android.content.Context
import androidx.room.Room
import com.boneclaw.core.database.BoneClawDatabase
import com.boneclaw.core.database.dao.CartDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): BoneClawDatabase = Room.databaseBuilder(
        context,
        BoneClawDatabase::class.java,
        "boneclaw_database"
    ).fallbackToDestructiveMigration().build()

    @Provides
    @Singleton
    fun provideCartDao(database: BoneClawDatabase): CartDao = database.cartDao()
}
