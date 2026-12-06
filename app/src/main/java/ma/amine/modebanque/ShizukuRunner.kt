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

    /** Exécute une commande shell via Shizuku. @return true si code de sortie 0.
     *  newProcess est masqué (privé) dans l'API : on y accède par réflexion. */
    fun exec(cmd: String): Boolean = try {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        val process = method.invoke(null, arrayOf("sh", "-c", cmd), null, null)
        val waitFor = process.javaClass.getMethod("waitFor")
        (waitFor.invoke(process) as Int) == 0
    } catch (_: Throwable) {
        false
    }
}
