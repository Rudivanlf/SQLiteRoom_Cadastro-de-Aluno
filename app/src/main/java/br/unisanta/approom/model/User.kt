package br.unisanta.approom.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo("username")
    val username: String,

    @ColumnInfo("password")
    val password: String,

    @ColumnInfo("name")
    val name: String,

    @ColumnInfo("age")
    val age: Int,

    @ColumnInfo("phone")
    val phone: String,

    @ColumnInfo("course")
    val course: String
)