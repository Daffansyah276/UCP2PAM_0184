package com.example.ucp2pam.uicontroller.route

import com.example.ucp2pam.R

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi { override val route = "login"; override val titleRes = R.string.title_login }
object DestinasiRegister : DestinasiNavigasi { override val route = "register"; override val titleRes = R.string.title_register }
object DestinasiHome : DestinasiNavigasi { override val route = "home"; override val titleRes = R.string.title_home }
object DestinasiEntry : DestinasiNavigasi { override val route = "item_entry"; override val titleRes = R.string.title_entry_hewan }

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.title_detail_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.title_edit_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}
