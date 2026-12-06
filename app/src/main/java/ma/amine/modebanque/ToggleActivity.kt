package ma.amine.modebanque

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

/**
 * Point d'entrée « icône d'accueil » : bascule le Mode Banque puis se ferme.
 * Donne un retour visible (Toast) en plus de la tuile Réglages rapides.
 */
class ToggleActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val msg: String = if (BankModeController.isActive(this)) {
            RestoreScheduler.cancel(this)
            val err = BankModeController.disable(this)
            if (err == null) {
                Notifier.show(this, "Mode banque désactivé", "N'oublie pas de réactiver Sensors Off 🔒")
                "Mode banque OFF"
            } else "Erreur : $err"
        } else {
            val err = BankModeController.enable(this)
            if (err == null) {
                RestoreScheduler.schedule(this)
                "Mode banque ON — ouvre ta banque."
            } else {
                "Erreur : $err"
            }
        }

        ModeBanqueTileService.requestUpdate(this)
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        finish()
    }
}
