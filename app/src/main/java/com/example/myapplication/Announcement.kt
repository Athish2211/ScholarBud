package com.example.myapplication

data class Announcement(
    val author: String,
    val date: String,
    val message: String,
    val attachment: String? = null
)