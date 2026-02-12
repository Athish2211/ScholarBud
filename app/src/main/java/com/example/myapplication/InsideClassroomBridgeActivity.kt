package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Bridge activity that launches the InsideClassroom MainActivity (from the merged InsideClassroom module).
 * It simply forwards the classroomId (or any extras) to the InsideClassroom activity.
 *
 * Usage from MyApplication:
 * val intent = Intent(this, InsideClassroomBridgeActivity::class.java)
 * intent.putExtra("classroomId", classroomId)
 * startActivity(intent)
 *
 * This avoids having to copy the whole navigation graph; it launches the other activity directly.
 */
class InsideClassroomBridgeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get extras (if any) to forward
        val extras = intent.extras
        android.util.Log.d("APP_BRIDGE", "Bridge received extras=" + (extras?.toString()?: "null"))

        // Build explicit intent to the InsideClassroom MainActivity
        val target = Intent()
        target.setClassName(this, "com.example.insideclassroom.MainActivity")
        if (extras != null) {
            target.putExtras(extras)
        }

        // Launch the InsideClassroom activity and finish this bridge
        startActivity(target)
        finish()
    }
}
