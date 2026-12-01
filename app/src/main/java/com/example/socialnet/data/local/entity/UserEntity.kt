package com.example.socialnet.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index("cachedAt")
    ]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String?,
    val avatarPublicId: String?,
    val bio: String?,
    val createdAtEpochMillis: Long,
    val cachedAt: Long = System.currentTimeMillis()
)