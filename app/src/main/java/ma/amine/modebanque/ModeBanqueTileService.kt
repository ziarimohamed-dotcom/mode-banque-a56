package ma.amine.modebanque

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class ModeBanqueTileService : TileService() {

    override fun onStartListening() {
        updateTile()
    }

    override fun onClick() {
        if (BankModeController.isActive(this)) {
            BankModeController.disable(this)
            RestoreScheduler.cancel(this)
            Notifier.show(this, "Mode banque désactivé", "Pense à réactiver Sensors Off.")
        } else {
            val err = BankModeController.enable(this)
            if (err == null) {
                RestoreScheduler.schedule(this)
                Notifier.show(
                    this,
                    "Mode banque activé",
                    "Options dév + accessibilité coupées. Ouvre ta banque."
                )
            } else {
                Notifier.show(this, "Échec", err)
            }
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val active = BankModeController.isActive(this)
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (active) "Banque ON" else "Mode Banque"
        tile.updateTile()
    }

    companion object {
        fun requestUpdate(ctx: Context) {
            try {
                requestListeningState(ctx, ComponentName(ctx, ModeBanqueTileService::class.java))
            } catch (_: Exception) {
            }
        }
    }
}
