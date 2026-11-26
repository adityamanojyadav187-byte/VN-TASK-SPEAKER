package com.vn.taskspeaker
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
object AlarmScheduler {
    fun schedule(c:Context, task:TaskItem, at:Long=task.dueAt) {
        if(task.started) return
        val am=c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val i=Intent(c,ReminderReceiver::class.java).putExtra("task_id",task.id)
        val p=PendingIntent.getBroadcast(c,task.id.toInt(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p)
        else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p)
    }
    fun cancel(c:Context,id:Long) {
        val i=Intent(c,ReminderReceiver::class.java); val p=PendingIntent.getBroadcast(c,id.toInt(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(p)
    }
}
