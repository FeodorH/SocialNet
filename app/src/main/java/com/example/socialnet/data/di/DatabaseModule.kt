package com.example.socialnet.data.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.socialnet.data.local.SocialNetDatabase
import com.example.socialnet.data.local.dao.PostDao
import com.example.socialnet.data.local.dao.SubscriptionDao
import com.example.socialnet.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val CACHE_TTL_DAYS = 7L
    private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SocialNetDatabase =
        Room.databaseBuilder(
            context,
            SocialNetDatabase::class.java,
            "socialnet.db"
        )
            .fallbackToDestructiveMigration(false) // TODO для MVP; в проде — миграции
            .addCallback(object : RoomDatabase.Callback() {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    CoroutineScope(Dispatchers.IO).launch{
                    val threshold = System.currentTimeMillis() - CACHE_TTL_DAYS * MILLIS_PER_DAY
                    // Индексы на cachedAt гарантируют быстрое выполнение (<10 мс)
                    db.execSQL("DELETE FROM posts WHERE cachedAt < ?", arrayOf(threshold))
                    db.execSQL("DELETE FROM users WHERE cachedAt < ?", arrayOf(threshold))
                    }
                }
            })
            .build()

    @Provides fun providePostDao(db: SocialNetDatabase): PostDao = db.postDao()
    @Provides fun provideUserDao(db: SocialNetDatabase): UserDao = db.userDao()
    @Provides fun provideSubscriptionDao(db: SocialNetDatabase): SubscriptionDao = db.subscriptionDao()
}