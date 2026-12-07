package fr.iutlan.tp3

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import fr.iutlan.tp3.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var ui: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // initialisation interne de l'activité
        super.onCreate(savedInstanceState)

        // mise en place du layout par un view binding
        ui = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // titre de l'activité
        setTitle(localClassName)

        // écouteur quand on valide la saisie du pseudo
        ui.username.setOnEditorActionListener(this::onEditorAction)
    }

    private fun onEditorAction(
        textView: TextView?,
        actionId: Int,
        keyEvent: KeyEvent?
    ): Boolean {
        // récupérer le texte tapé dans l'EditText
        val username = ui.username.text.toString()

        // lancer MainActivity avec le pseudo en extra
        val intentMain = Intent(this, MainActivity::class.java)
        intentMain.putExtra(MainActivity.EXTRA_USERNAME, username)
        startActivity(intentMain)

        // empêcher un retour dans LoginActivity par le bouton back
        finish()

        // pour empêcher un double appel de cet écouteur
        ui.username.setOnEditorActionListener(null)
        return true
    }
}
