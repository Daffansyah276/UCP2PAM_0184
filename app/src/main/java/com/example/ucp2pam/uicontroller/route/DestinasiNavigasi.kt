package com.example.ucp2pam.uicontroller.route

import com.example.ucp2pam.R

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi { override val route = "login"; override val titleRes = R.string.title_login }
object DestinasiRegister : DestinasiNavigasi { override val route = "register"; override val titleRes = R.string.title_register }
object DestinasiHome : DestinasiNavigasi { override val route = "home"; override val titleRes = R.string.title_home }
