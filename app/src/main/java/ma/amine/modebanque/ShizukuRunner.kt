package ma.amine.modebanque

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

/**
 * God mode : exécute des commandes avec les privilèges shell/ADB via Shizuku,
 * sans root. Sert ici à lancer `cmd statusbar add-tile` qu'une app normale
 * n'a pas le droit d'exécuter.
 */
object ShizukuRunner {

    /** Shizuku est-il installé et en cours d'exécution ? */
    fun isAvailable(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    /** L'app a-t-elle l'autorisation Shizuku ? */
    fun hasPermission(): Boolean = try {
        isAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    fun requestPermission(code: Int) {
        try {
            Shizuku.requestPermission(code)
        } catch (_: Throwable) {
        }
    }

    /** Exécute une commande shell. @return true si code de sortie 0. */
    fun exec(cmd: String): Boolean = try {
        val p = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
        p.waitFor() == 0
    } catch (_: Throwable) {
        false
    }
}
