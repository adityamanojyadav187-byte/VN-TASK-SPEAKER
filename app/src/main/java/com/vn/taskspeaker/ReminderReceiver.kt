package com.vn.taskspeaker
import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import java.util.Locale

class ReminderReceiver: BroadcastReceiver() {
    override fun onReceive(c:Context, intent:Intent) {
        val id=intent.getLongExtra("task_id",-1L)
        val task=TaskStore.all(c).firstOrNull { it.id==id && !it.started } ?: return
        val nm=c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel="vn_reminders"
        if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(NotificationChannel(channel,"Task reminders",NotificationManager.IMPORTANCE_HIGH))
        val si=Intent(c,MarkStartedReceiver::class.java).putExtra("task_id",id)
        val sp=PendingIntent.getBroadcast(c,(id+100000).toInt(),si,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(c,channel) else Notification.Builder(c)
        val n=builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("VN reminder")
            .setContentText(task.title).setStyle(Notification.BigTextStyle().bigText("It's time: ${task.title}"))
            .addAction(Notification.Action.Builder(null,"I HAVE STARTED",sp).build()).setAutoCancel(true)
            .setPriority(Notification.PRIORITY_HIGH).build()
        nm.notify(id.toInt(),n)
        val pending=goAsync()
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(c) { status ->
            if(status==TextToSpeech.SUCCESS) {
                engine.language=Locale.getDefault()
                engine.speak("Reminder. ${task.title}",TextToSpeech.QUEUE_FLUSH,null,"vn-$id")
            }
            AlarmScheduler.schedule(c,task,System.currentTimeMillis()+300000L)
            pending.finish()
        }
    }
}
