package com.boneclaw.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.CartItemEntity

@Database(
    entities = [CartItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class BoneClawDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
}
