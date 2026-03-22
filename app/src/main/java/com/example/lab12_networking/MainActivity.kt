package com.example.lab12_networking

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.Scanner

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        fetchFirstPostTitle(tvTitle)
    }

    private fun fetchFirstPostTitle(textView: TextView) {
        Thread {
            try {
                val url = URL("https://jsonplaceholder.typicode.com/posts")
                val urlConnection = url.openConnection() as HttpURLConnection
                try {
                    val inputStream = urlConnection.inputStream
                    val scanner = Scanner(inputStream).useDelimiter("\\A")
                    val jsonResponse = if (scanner.hasNext()) scanner.next() else ""

                    // Parse JSON
                    val jsonArray = JSONArray(jsonResponse)
                    if (jsonArray.length() > 0) {
                        val firstPost = jsonArray.getJSONObject(0)
                        val title = firstPost.getString("title")

                        // Update UI on UI Thread
                        runOnUiThread {
                            textView.text = title
                        }
                    }
                } finally {
                    urlConnection.disconnect()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    textView.text = "Error: ${e.message}"
                }
            }
        }.start()
    }
}
