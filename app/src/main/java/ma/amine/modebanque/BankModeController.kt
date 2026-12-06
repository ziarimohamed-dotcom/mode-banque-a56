package ma.amine.modebanque

import android.content.Context
import android.provider.Settings
import android.util.Log

/**
 * Cœur du Mode Banque. Trace chaque étape dans logcat (tag "ModeBanque")
 * et renvoie l'étape fautive exacte en cas d'erreur.
 */
object BankModeController {

    private const val TAG = "ModeBanque"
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

    fun enable(ctx: Context): String? {
        val cr = ctx.contentResolver
        var step = "init"
        return try {
            step = "lecture accessibilité"
            val accServices = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
            val accEnabled = Settings.Secure.getInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
            step = "lecture options dév"
            val devOptions = Settings.Global.getInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0)
            step = "lecture tuiles"
            val qsTiles = Settings.Secure.getString(cr, QS_TILES) ?: ""

            prefs(ctx).edit()
                .putString(KEY_SAVED_ACC, accServices)
                .putInt(KEY_SAVED_ACC_ENABLED, accEnabled)
                .putInt(KEY_SAVED_DEV, devOptions)
                .putString(KEY_SAVED_QS, qsTiles)
                .putBoolean(KEY_ACTIVE, true)
                .apply()

            step = "écriture accessibilité=vide"
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, "")
            step = "écriture accessibility_enabled=0"
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
            step = "écriture options dév=0"
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0)

            Log.i(TAG, "enable() OK")
            null
        } catch (e: Exception) {
            Log.e(TAG, "enable() ÉCHEC à [$step]", e)
            prefs(ctx).edit().putBoolean(KEY_ACTIVE, false).apply()
            "[$step] ${e.javaClass.simpleName}: ${e.message}"
        }
    }

    fun disable(ctx: Context): String? {
        val cr = ctx.contentResolver
        var step = "init"
        return try {
            val p = prefs(ctx)
            val accServices = p.getString(KEY_SAVED_ACC, "") ?: ""
            val accEnabled = p.getInt(KEY_SAVED_ACC_ENABLED, 1)
            val devOptions = p.getInt(KEY_SAVED_DEV, 1)
            val qsTiles = p.getString(KEY_SAVED_QS, "") ?: ""

            step = "restaure options dév"
            Settings.Global.putInt(cr, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, devOptions)
            step = "restaure accessibilité"
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, accServices)
            Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, accEnabled)
            step = "restaure tuiles"
            if (qsTiles.isNotEmpty()) {
                // Écriture immédiate, puis réécritures différées : après dev=1,
                // Samsung ne ré-enregistre la tuile dév qu'au bout d'un instant et
                // re-dépouille la liste entre-temps. On la réaffirme à 1,2 / 2,5 / 4 s.
                Settings.Secure.putString(cr, QS_TILES, qsTiles)
                val appCr = ctx.applicationContext.contentResolver
                Thread {
                    try {
                        Thread.sleep(1200)
                        Settings.Secure.putString(appCr, QS_TILES, qsTiles)
                        Thread.sleep(1300)
                        Settings.Secure.putString(appCr, QS_TILES, qsTiles)
                        Thread.sleep(1500)
                        Settings.Secure.putString(appCr, QS_TILES, qsTiles)
                    } catch (_: Exception) {
                    }
                }.start()
            }

            p.edit().putBoolean(KEY_ACTIVE, false).apply()
            Log.i(TAG, "disable() OK")
            null
        } catch (e: Exception) {
            Log.e(TAG, "disable() ÉCHEC à [$step]", e)
            "[$step] ${e.javaClass.simpleName}: ${e.message}"
        }
    }
}
