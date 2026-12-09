package com.example.ucp2pam.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    fun detail(id: Int) = "detail/$id"
    fun form(id: Int? = null) = if (id == null) "form" else "form?id=$id"
}