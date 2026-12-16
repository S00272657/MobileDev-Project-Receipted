package com.example.receipted.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.receipted.MainActivity
import com.example.receipted.R

object ReminderNotifications {

    private const val CHANNEL_ID = "reminders"
    private const val NOTIFICATION_ID = 1

    // android needs a channel before any notification can show, it's what the user sees in the app's notification settings
    fun createChannel(context: Context) {
        val channel =
            NotificationChannel(CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Bills due, trials ending and warranties running out"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    // android13+ needs the user to allow notifications
    fun hasPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true //no need
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    // one notification listing every reminder, tapping it opens the app
    @SuppressLint("MissingPermission")   // permission is checked on the first line
    fun show(context: Context, messages: List<String>) {
        if (!hasPermission(context)) return

        val intent = Intent(context, MainActivity::class.java)    //intent: what happens when notification is tapped
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val title = if (messages.size == 1) "1 reminder" else "${messages.size} reminders"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_receipt)
            .setContentTitle(title)
            .setContentText(messages[0])
            .setStyle(NotificationCompat.BigTextStyle().bigText(messages.joinToString("\n")))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}