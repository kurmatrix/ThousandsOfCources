package com.kurmatrix.thousandsofcources.model

data class Course(
    var id: Int,
    var title: String,
    var text: String,
    var price: String,
    var rate: String,
    var startDate: String,
    var hasLike: Boolean,
    var publishDate: String,
    var image: String = ""
)