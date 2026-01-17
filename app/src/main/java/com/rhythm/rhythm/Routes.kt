package com.rhythm.rhythm

object Routes {
    const val HOME = "home"
    const val LIST = "list"
    const val DETAIL = "detail/{id}"

    fun detail(id: Long) = "detail/$id"

    object PARAMS {
        const val ID = "id"
    }
}