package com.example.trackizer.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.trackizer.auth.AuthRepository
import com.example.trackizer.auth.AuthRepositoryImpl
import com.example.trackizer.database.AppDatabase
import com.example.trackizer.utils.AppConstants.DATABASE_NAME
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.components.SingletonComponent
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class ApplicationModule {

    /*@Binds
    @ActivityRetainedScoped
     abstract fun bindAuthRepo(
        authRepository: AuthRepositoryImpl
    ): AuthRepository*/

    @Singleton
    @Provides
    fun provideAppContext(@ApplicationContext appContext: Context): Context {
        return appContext
    }

    @Provides
    @Singleton
    fun providerAppDataBase(@ApplicationContext appContext: Context): AppDatabase {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
            }
        }

        return synchronized(this) {
            Room.databaseBuilder(appContext, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }

    @Provides
    @Singleton
    fun providerCompositeDisposable(): CompositeDisposable = CompositeDisposable()


    @Provides
    @Singleton
    fun firebaseFireStoreHelper(): FirebaseFirestoreHelper = FirebaseFirestoreHelper()
}