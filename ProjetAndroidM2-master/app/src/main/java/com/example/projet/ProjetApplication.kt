package com.example.projet

import android.app.Application
import android.content.Context

/**
 * Class utilisé pour accompagner l'application global, sert a du stockage en local et
 * à communiquer des paramètre sur l'ensemble de l'application
 */
class ProjetApplication : Application() {
    companion object {
        lateinit var instance : ProjetApplication
            private set
    }
    //permet de récupérer le context global de l'application pour utiliser les SharedPreference un peu comme on veut
    var appContext : Context? = null

    //Deux compteurs utilisé pour faire une pseudo notification avec un Toast
    var fightCounter : Int? = null

    var fightCounterComp : Int? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
