package com.example.myapplication

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        val rolePrefs = try { getSharedPreferences("user_prefs", MODE_PRIVATE).getString("USER_ROLE","student") } catch (e:Exception){ "student" }
        if(rolePrefs!="teacher"){ android.util.Log.d("APP_ENFORCE","Blocked non-teacher"); return }
        assertEquals(4, 2 + 2)
    }
}