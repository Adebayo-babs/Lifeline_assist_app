package com.example.lifeline_assist_app

object Routes {
    const val SPLASH         = "splash"
    const val ONBOARDING     = "onboarding"
    const val LOGIN          = "login"
    const val REGISTER       = "register"
    const val HOME           = "home"
    const val FIRST_AID_LIST = "first_aid_list"
    const val FIRST_AID_DETAIL = "first_aid_detail/{guideId}"
    const val SOS            = "sos"
    const val CONTACTS       = "contacts"
    const val NEARBY         = "nearby"
    const val PROFILE        = "profile"
    const val SOS_HISTORY    = "sos_history"

    fun firstAidDetail(guideId: Int) = "first_aid_detail/$guideId"
}