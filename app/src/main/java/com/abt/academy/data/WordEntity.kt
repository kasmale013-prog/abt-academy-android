package com.abt.academy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eng: String,
    val ara: String,
    val level: String,
    val isFavorite: Boolean = false
)
