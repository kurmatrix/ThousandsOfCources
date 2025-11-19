package com.kurmatrix.thousandsofcources.network

import com.kurmatrix.thousandsofcources.model.Course


data class CoursesResponse (
    val courses: MutableList<Course>
    )