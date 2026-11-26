package com.vn.taskspeaker
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
class BootReceiver:BroadcastReceiver() {
    override fun onReceive(c:Context,i:Intent) {
        if(i.action==Intent.ACTION_BOOT_COMPLETED) TaskStore.all(c).filter{!it.started && it.dueAt>System.currentTimeMillis()}.forEach{AlarmScheduler.schedule(c,it)}
    }
}
