package ma.amine.modebanque

import android.content.Context
import android.provider.Settings

/**
 * Cœur du Mode Banque.
 *
 * ON  : mémorise l'état courant, puis coupe options dév + service(s) d'accessibilité
 *       (c'est ce que CIH / Attijariwafa détectent).
 * OFF : restaure fidèlement l'état mémorisé.
 *
 * Nécessite la permission WRITE_SECURE_SETTINGS, accordée une fois par ADB :
 *   adb shell pm grant ma.amine.modebanque android.permission.WRITE_SECURE_SETTINGS
 */
object BankModeController {

    private const val PREFS = "mode_banque"
    private const val KEY_ACTIVE = "active"
    private const val KEY_SAVED_ACC = "saved_acc_services"
    private const val KEY_SAVED_ACC_ENABLED = "saved_acc_enabled"
    private const val KEY_SAVED_DEV = "saved_dev_options"
    private const val KEY_SAVED_QS = "saved_qs_tiles"
    private const val QS_TILES = "sysui_qs_tiles"

    fun isActive(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_ACTIVE, false)

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** @return null si tout s'est bien passé, sinon un message d'erreur. */
    fun enable(ctx: Context): String? {
        val cr = ctx.contentResolver
        return try {
            // Snapshot de l'état courant (on ne code rien en dur :
            // si d'autres services d'accessibilité existent, ils seront restaurés aussi).
            val accServices = Settings.Secure.getString(
                cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""
            val accEnabled = Settings.Secure.getInt(
                cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0
            )
            val devOptions = Settings.Global.getInt(
                cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
            )
            // Disposition des tuiles capturée AVANT de couper les options dév,
            // tant que la tuile Sensors Off y est encore présente.
            val qsTiles = Settings.Secure.getString(cr, QS_TILES) ?: ""

            prefs(ctx).edit()
                .putString(KEY_SAVED_ACC, accServices)
                .putInt(KEY_SAVED_ACC_ENABLED, accEnabled)
                .putInt(KEY_SAVED_DEV, devOptions)
                .putString(KEY_SAVED_QS, qsTiles)
                .putBoolean(KEY_ACTIVE, true)
                .apply()

            // Coupe tout ce que la banque surveille.
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, "")
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0)
            null
        } catch (e: SecurityException) {
            prefs(ctx).edit().putBoolean(KEY_ACTIVE, false).apply()
            "Permission WRITE_SECURE_SETTINGS manquante — lance la commande ADB de grant."
        } catch (e: Exception) {
            e.message ?: "Erreur inconnue"
        }
    }

    /** @return null si tout s'est bien passé, sinon un message d'erreur. */
    fun disable(ctx: Context): String? {
        val cr = ctx.contentResolver
        return try {
            val p = prefs(ctx)
            val accServices = p.getString(KEY_SAVED_ACC, "") ?: ""
            val accEnabled = p.getInt(KEY_SAVED_ACC_ENABLED, 1)
            val devOptions = p.getInt(KEY_SAVED_DEV, 1)
            val qsTiles = p.getString(KEY_SAVED_QS, "") ?: ""

            // 1) options dév d'abord (la tuile Sensors Off redevient valide),
            // 2) accessibilité, 3) on repose la disposition des tuiles d'origine.
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, devOptions)
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, accServices)
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, accEnabled)
            if (qsTiles.isNotEmpty()) {
                Settings.Secure.putString(cr, QS_TILES, qsTiles)
            }

            p.edit().putBoolean(KEY_ACTIVE, false).apply()
            null
        } catch (e: SecurityException) {
            "Permission WRITE_SECURE_SETTINGS manquante — lance la commande ADB de grant."
        } catch (e: Exception) {
            e.message ?: "Erreur inconnue"
        }
    }
}
