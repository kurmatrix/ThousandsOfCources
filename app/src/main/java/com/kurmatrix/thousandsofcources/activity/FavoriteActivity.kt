package com.kurmatrix.thousandsofcources.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.kurmatrix.thousandsofcources.adapter.CourseAdapter
import com.kurmatrix.thousandsofcources.databinding.ActivityFavoriteBinding
import com.kurmatrix.thousandsofcources.model.Course

class FavoriteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoriteBinding
    private lateinit var adapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        loadFavoriteCourses()

        //переход на главный экран
        binding.main.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }

//    private fun setupRecyclerView() {
//        adapter = CourseAdapter(mutableListOf()) { course ->
//            course.hasLike = !course.hasLike
//            adapter.notifyDataSetChanged()
//
//            val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
//            val editor = prefs.edit()
//            val gson = Gson()
//
//            val jsonSet =
//                prefs.getStringSet("courses_json", setOf())?.toMutableSet() ?: mutableSetOf()
//
//            if (course.hasLike) {
//                // Добавляем
//                val json = gson.toJson(course)
//                jsonSet.add(json)
//            } else {
//                // Удаляем по ID
//                jsonSet.removeIf { json ->
//                    try {
//                        val savedCourse = gson.fromJson<Course>(json, Course::class.java)
//                        savedCourse.id == course.id
//                    } catch (e: Exception) {
//                        false
//                    }
//                }
//            }
//
//            editor.putStringSet("courses_json", jsonSet)
//            editor.apply()
//        }
//        binding.recyclerView.layoutManager = LinearLayoutManager(this)
//        binding.recyclerView.adapter = adapter
//    }

    private fun setupRecyclerView() {
        adapter = CourseAdapter(mutableListOf()) { course ->
            val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
            val editor = prefs.edit()
            val gson = Gson()

            val jsonSet =
                prefs.getStringSet("courses_json", setOf())?.toMutableSet() ?: mutableSetOf()

            if (course.hasLike) {
                // Уже в избранном — убираем
                jsonSet.removeIf { json ->
                    runCatching {
                        gson.fromJson<Course>(json, Course::class.java).id == course.id
                    }.getOrDefault(false)
                }
                // Удаляем из адаптера
                adapter.courses.remove(course)
                adapter.notifyDataSetChanged()
            } else {
                // Добавляем в избранное
                val json = gson.toJson(course)
                jsonSet.add(json)
                // Можно добавить обратно, если нужно — но в избранном он не должен появляться снова
            }

            editor.putStringSet("courses_json", jsonSet)
            editor.apply()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun loadFavoriteCourses() {
        val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
        val gson = Gson()
        val jsonSet = prefs.getStringSet("courses_json", setOf()) ?: setOf()

        if (jsonSet.isEmpty()) {
            Toast.makeText(this, "Нет избранных курсов", Toast.LENGTH_SHORT).show()
            return
        }

        val favoriteCourses = jsonSet.mapNotNull { json ->
            runCatching { gson.fromJson<Course>(json, Course::class.java) }.getOrNull()
        }.toMutableList()

        // Убедимся, что hasLike = true для всех загруженных избранного
        favoriteCourses.forEach { course ->
            course.hasLike = true
        }

        adapter.updateCourses(favoriteCourses)
    }
}