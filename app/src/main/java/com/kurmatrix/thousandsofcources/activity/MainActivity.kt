package com.kurmatrix.thousandsofcources.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.kurmatrix.thousandsofcources.adapter.CourseAdapter
import com.kurmatrix.thousandsofcources.databinding.ActivityMainBinding
import com.kurmatrix.thousandsofcources.network.RetrofitClient
import com.kurmatrix.thousandsofcources.model.Course
import kotlinx.coroutines.launch
import kotlin.apply
import kotlin.text.toMutableList

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadCourses()
        enableEdgeToEdge()

        binding.favorite.setOnClickListener {
            val intent = Intent(this, FavoriteActivity::class.java)
            startActivity(intent)
        }

        binding.sort.setOnClickListener { sort() }
    }

    private fun setupRecyclerView() {
        adapter = CourseAdapter(mutableListOf(), ::onBookmarkClick)
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }
    private var isSorted = false

    private fun sort() {
            isSorted = !isSorted
            val sortedList = if (isSorted) {
                adapter.courses.sortedByDescending { it.publishDate }
            } else {
                adapter.courses.sortedBy { it.publishDate }
            }
            adapter.updateCourses(sortedList.toMutableList())
    }


    private fun loadCourses() {
    lifecycleScope.launch {
        try {
            val response = RetrofitClient.api.getCourses()
            if (response.isSuccessful) {
                val courses = response.body()?.courses.orEmpty().toMutableList()
                if (courses.isNotEmpty()) {

                    // Синхронизируем с локальным состоянием "избранного"
                    val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
                    val gson = Gson()
                    val favoriteJsonSet = prefs.getStringSet("courses_json", setOf())

                    // Создаём множество ID избранных курсов из локального хранилища
                    val favoriteIds = favoriteJsonSet?.mapNotNull { json ->
                        runCatching {
                            gson.fromJson<Course>(json, Course::class.java).id
                        }.getOrNull()
                    }?.toSet() ?: setOf()

                    // Принудительно устанавливаем hasLike на основе локальных данных
                    courses.forEach { course ->
                        course.hasLike = favoriteIds.contains(course.id)
                    }

                    adapter.updateCourses(courses)
                } else {
                    showError("Нет доступных курсов")
                }
            } else {
                showError("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            showError("Неизвестная ошибка: ${e.message}")
        }
    }
}

    private fun onBookmarkClick(course: Course) {
        course.hasLike = !course.hasLike
        adapter.notifyDataSetChanged()

        val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()

        val favorites = prefs.getStringSet("courses_json", setOf())?.toMutableSet() ?: mutableSetOf()

        if (course.hasLike) {
            val json = gson.toJson(course)
            favorites.add(json)
        } else {
            favorites.removeIf { json ->
                val savedCourse = gson.fromJson<Course>(json, Course::class.java)
                savedCourse.id == course.id
            }
        }
        editor.putStringSet("courses_json", favorites)
        editor.apply()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}