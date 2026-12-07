package fr.iutlan.tp3

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import fr.iutlan.tp3.databinding.ActivityInfosBinding

class InfosActivity : AppCompatActivity() {

    private lateinit var ui: ActivityInfosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityInfosBinding.inflate(layoutInflater)
        setContentView(ui.root)
        setTitle(localClassName)

        ui.bouton1.setOnClickListener(this::onRetourClick)
        ui.boutonCours.setOnClickListener(this::onCoursClick)
    }

    // finish() suffit : on revient sur MainActivity si elle est encore dans la pile,
    // sinon on revient directement sur le bureau (pile vide).
    private fun onRetourClick(view: View?) {
        finish()
    }

    private fun onCoursClick(view: View?) {
        val url = "http://pierre.nerzic.free.fr/Android"
        val intentURL = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intentURL)
    }
}
