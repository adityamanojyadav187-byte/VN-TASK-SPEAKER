package com.vn.taskspeaker
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
class MarkStartedReceiver:BroadcastReceiver() {
    override fun onReceive(c:Context,i:Intent) {
        val id=i.getLongExtra("task_id",-1L); val items=TaskStore.all(c)
        if(items.none{it.id==id}) return
        TaskStore.save(c,items.map{if(it.id==id) it.copy(started=true) else it})
        AlarmScheduler.cancel(c,id)
        (c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(id.toInt())
    }
}
