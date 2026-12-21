package com.example.wordmemo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.wordmemo.data.local.dao.ProgressDao
import com.example.wordmemo.data.local.dao.ReviewLogDao
import com.example.wordmemo.data.local.dao.SavedQuoteDao
import com.example.wordmemo.data.local.dao.WordDao
import com.example.wordmemo.data.local.entity.ReviewLogEntity
import com.example.wordmemo.data.local.entity.SavedQuoteEntity
import com.example.wordmemo.data.local.entity.WordEntity
import com.example.wordmemo.data.local.entity.WordProgressEntity

@Database(
    entities = [
        WordEntity::class,
        WordProgressEntity::class,
        ReviewLogEntity::class,
        SavedQuoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun progressDao(): ProgressDao
    abstract fun reviewLogDao(): ReviewLogDao
    abstract fun savedQuoteDao(): SavedQuoteDao

    companion object {
        /** 由 DI 调用，构建应用级单例数据库 */
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "word_memo.db"
            ).fallbackToDestructiveMigration().build()
    }
}
