package com.kurmatrix.thousandsofcources.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kurmatrix.thousandsofcources.R
import com.kurmatrix.thousandsofcources.databinding.ItemCourseBinding
import com.kurmatrix.thousandsofcources.model.Course
import java.text.SimpleDateFormat
import java.util.Locale

class CourseAdapter(
    var courses: MutableList<Course>,
    private val onBookmarkClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.ItemCourseViewHolder>() {

    class ItemCourseViewHolder(val binding: ItemCourseBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemCourseViewHolder {
        val binding = ItemCourseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ItemCourseViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ItemCourseViewHolder,
        position: Int
    ) {
        val course = courses[position]
        val binding = holder.binding
        binding.title.text = course.title
        binding.text.text = course.text
        binding.price.text = course.price + " ₽"
        binding.rate.text = course.rate

        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = inputFormat.parse(course.publishDate)

val outputFormat = SimpleDateFormat("d MMMM yyyy", Locale("ru"))
        binding.publishDate.text = outputFormat.format(date)
        binding.bookmark.setImageResource(
            if (course.hasLike) R.drawable.ic_bookmark_fill
            else R.drawable.ic_bookmark
        )

        binding.bookmark.setOnClickListener { onBookmarkClick(course) }

        val imageRes = when (course.id) {
            100 -> R.drawable.cover100
            101 -> R.drawable.cover101
            102 -> R.drawable.cover102
            else -> R.drawable.placeholder
        }
        binding.imageCard.setImageResource(imageRes)
    }


    override fun getItemCount() = courses.size

    fun updateCourses(newCourses: MutableList<Course>) {
        courses.clear()
        courses.addAll(newCourses)
        notifyDataSetChanged()
    }
}