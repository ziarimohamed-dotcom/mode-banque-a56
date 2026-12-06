package ma.amine.modebanque

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Déclenché par l'alarme : remet l'appareil en mode normal s'il est resté en mode banque. */
class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (BankModeController.isActive(ctx)) {
            BankModeController.disable(ctx)
            Notifier.show(
                ctx,
                "Mode banque désactivé (auto)",
                "Pense à réactiver Sensors Off."
            )
            ModeBanqueTileService.requestUpdate(ctx)
        }
    }
}
