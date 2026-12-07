package fr.iutlan.tp3

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import fr.iutlan.tp3.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    companion object {
        // nom de l'extra contenant le nom de connexion
        val EXTRA_USERNAME = "username"
    }

    private val TAG = "TP3"
    private var compteur = 0
    private lateinit var ui: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // initialisation interne de l'activité
        super.onCreate(savedInstanceState)

        // mise en place du layout par un view binding
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // titre de l'activité dans l'ActionBar
        setTitle(localClassName)

        // message d'information
        Log.i(TAG, "dans ${localClassName}.onCreate")

        // récupération du pseudo envoyé par LoginActivity
        val username = intent.getStringExtra(EXTRA_USERNAME)
        if (username != null) {
            ui.message.text = "Bonjour $username"
        }

        // bouton 1 : lambda
        ui.bouton1.setOnClickListener {
            compteur += 1
            ui.message.text = "compteur = $compteur"
        }

        // bouton 2 : classe privée anonyme
        ui.bouton2.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                compteur += 2
                ui.message.text = "compteur = $compteur"
            }
        })

        // bouton 3 : référence de méthode
        ui.bouton3.setOnClickListener(this::onBouton3Click)

        // bouton 4 : lance InfosActivity en laissant MainActivity vivante
        ui.bouton4.setOnClickListener(this::onBouton4Click)

        // bouton 5 : lance InfosActivity et termine MainActivity
        ui.bouton5.setOnClickListener(this::onBouton5Click)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "dans ${localClassName}.onDestroy")
    }

    override fun onPause() {
        super.onPause()
        Log.i(TAG, "dans ${localClassName}.onPause")
    }

    override fun onResume() {
        super.onResume()
        Log.i(TAG, "dans ${localClassName}.onResume")
    }

    private fun onBouton3Click(view: View?) {
        compteur *= 2
        ui.message.text = "compteur = $compteur"
    }

    private fun onBouton4Click(view: View?) {
        val intentA2 = Intent(this, InfosActivity::class.java)
        startActivity(intentA2)
    }

    private fun onBouton5Click(view: View?) {
        val intentA2 = Intent(this, InfosActivity::class.java)
        startActivity(intentA2)
        finish()
    }
}
