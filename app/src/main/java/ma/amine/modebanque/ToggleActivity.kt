package ma.amine.modebanque

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import rikka.shizuku.Shizuku

/**
 * Point d'entrée « icône d'accueil » : bascule le Mode Banque puis se ferme.
 * Au premier lancement, si Shizuku tourne mais n'est pas encore autorisé,
 * demande l'autorisation (pour le god mode de restauration de la tuile).
 */
class ToggleActivity : Activity() {

    private val reqCode = 7001

    private val permListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        if (code == reqCode) {
            val ok = grantResult == PackageManager.PERMISSION_GRANTED
            Toast.makeText(
                this,
                if (ok) "Shizuku autorisé ✓ — retape Mode Banque" else "Shizuku refusé",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si Shizuku tourne mais pas encore autorisé → demander et attendre la réponse.
        if (ShizukuRunner.isAvailable() && !ShizukuRunner.hasPermission()) {
            try {
                Shizuku.addRequestPermissionResultListener(permListener)
                Shizuku.requestPermission(reqCode)
                return
            } catch (_: Throwable) {
                // Shizuku pas prêt → on continue quand même (le cœur marche sans lui).
            }
        }

        doToggle()
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            Shizuku.removeRequestPermissionResultListener(permListener)
        } catch (_: Throwable) {
        }
    }

    private fun doToggle() {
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
    }
}
