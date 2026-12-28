
package com.example.cinehome

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.Color
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var titleInput: EditText
    private lateinit var urlInput: EditText
    private lateinit var moviesList: LinearLayout

    private val prefs by lazy {
        getSharedPreferences("cinehome", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 15, 20)
        window.navigationBarColor = Color.BLACK

        player = ExoPlayer.Builder(this).build()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.rgb(18, 18, 25))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "CineHome"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 20)
        }
        content.addView(heading)

        playerView = PlayerView(this).apply {
            player = this@MainActivity.player
            useController = true
        }

        content.addView(
            playerView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                220.dp
            )
        )

        titleInput = EditText(this).apply {
            hint = "اسم الفيلم"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }
        content.addView(titleInput)

        urlInput = EditText(this).apply {
            hint = "رابط الفيديو المباشر HTTPS"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            inputType = 17
        }
        content.addView(urlInput)

        val addButton = Button(this).apply {
            text = "إضافة فيلم"
            setOnClickListener { addMovie() }
        }
        content.addView(addButton)

        val listTitle = TextView(this).apply {
            text = "مكتبتي"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(0, 20, 0, 10)
        }
        content.addView(listTitle)

        moviesList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(moviesList)

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
        loadMovies()
    }

    private fun addMovie() {
        val title = titleInput.text.toString().trim()
        val url = urlInput.text.toString().trim()

        if (title.isEmpty() || url.isEmpty()) {
            Toast.makeText(this, "أدخل اسم الفيلم والرابط", Toast.LENGTH_SHORT).show()
            return
        }

        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            Toast.makeText(this, "الرابط غير صالح", Toast.LENGTH_SHORT).show()
            return
        }

        val movies = readMovies()
        val movie = JSONObject()
        movie.put("title", title)
        movie.put("url", url)
        movies.put(movie)

        prefs.edit().putString("movies", movies.toString()).apply()

        titleInput.text.clear()
        urlInput.text.clear()
        loadMovies()

        Toast.makeText(this, "تمت إضافة الفيلم", Toast.LENGTH_SHORT).show()
    }

    private fun readMovies(): JSONArray {
        return try {
            JSONArray(prefs.getString("movies", "[]"))
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun loadMovies() {
        moviesList.removeAllViews()
        val movies = readMovies()

        for (i in 0 until movies.length()) {
            val movie = movies.getJSONObject(i)
            val title = movie.getString("title")
            val url = movie.getString("url")

            val button = Button(this).apply {
                text = "▶  $title"
                setOnClickListener { playMovie(url) }
            }
            moviesList.addView(button)
        }
    }

    private fun playMovie(url: String) {
        val item = MediaItem.fromUri(url)
        player?.setMediaItem(item)
        player?.prepare()
        player?.play()
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()
}
