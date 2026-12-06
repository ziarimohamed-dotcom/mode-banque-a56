package ma.amine.modebanque

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object Notifier {
    private const val CHANNEL = "mode_banque"
    private const val ID = 42

    fun show(ctx: Context, title: String, text: String) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Mode Banque", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val builder = android.app.Notification.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
        nm.notify(ID, builder.build())
    }
}
