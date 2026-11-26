package com.vn.taskspeaker
import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity:Activity() {
    private lateinit var input:EditText; private lateinit var list:LinearLayout
    private lateinit var empty:TextView; private lateinit var count:TextView
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_main)
        input=findViewById(R.id.etTask); list=findViewById(R.id.taskContainer); empty=findViewById(R.id.tvEmpty); count=findViewById(R.id.tvCount)
        findViewById<Button>(R.id.btnAdd).setOnClickListener{addTask()}
        findViewById<Button>(R.id.btnVoice).setOnClickListener{voice()}
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS),9)
        render()
    }
    private fun voice() {
        val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN").putExtra(RecognizerIntent.EXTRA_PROMPT,"Say your task and time")
        try{startActivityForResult(i,71)}catch(_:Exception){Toast.makeText(this,"No speech recognition service is available.",Toast.LENGTH_LONG).show()}
    }
    @Deprecated("Compatibility with Android speech recognizer")
    override fun onActivityResult(r:Int,result:Int,data:Intent?) {
        super.onActivityResult(r,result,data)
        if(r==71 && result==RESULT_OK) input.setText(data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty())
    }
    private fun addTask() {
        val p=TaskTimeParser.parse(input.text.toString())
        if(p==null){Toast.makeText(this,"Add a future time, e.g. Today at 9:30 PM buy Colgate.",Toast.LENGTH_LONG).show();return}
        val task=TaskItem(System.currentTimeMillis(),p.title,p.dueAt)
        val all=TaskStore.all(this); all.add(task); TaskStore.save(this,all); AlarmScheduler.schedule(this,task)
        input.text.clear(); render(); exactAlarmPermission()
        Toast.makeText(this,"Saved: ${TaskTimeParser.format(task.dueAt)}",Toast.LENGTH_LONG).show()
    }
    private fun exactAlarmPermission() {
        if(Build.VERSION.SDK_INT>=31) {
            val am=getSystemService(ALARM_SERVICE) as AlarmManager
            if(!am.canScheduleExactAlarms()) try{startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:$packageName")))}catch(_:Exception){}
        }
    }
    private fun render() {
        list.removeAllViews(); val tasks=TaskStore.all(this).sortedBy{it.dueAt}; count.text="${tasks.count{!it.started}} active"; empty.visibility=if(tasks.isEmpty()) View.VISIBLE else View.GONE
        tasks.forEach { task ->
            val v=LayoutInflater.from(this).inflate(R.layout.item_task,list,false)
            v.findViewById<TextView>(R.id.taskTitle).text=task.title
            v.findViewById<TextView>(R.id.taskTime).text=(if(task.started) "STARTED • " else "REMINDER • ")+TaskTimeParser.format(task.dueAt)
            val b=v.findViewById<Button>(R.id.btnStarted); b.isEnabled=!task.started; b.text=if(task.started)"STARTED" else "I HAVE STARTED"
            b.setOnClickListener{TaskStore.save(this,TaskStore.all(this).map{if(it.id==task.id)it.copy(started=true)else it});AlarmScheduler.cancel(this,task.id);render()}
            v.findViewById<Button>(R.id.btnDelete).setOnClickListener{AlarmScheduler.cancel(this,task.id);TaskStore.save(this,TaskStore.all(this).filterNot{it.id==task.id});render()}
            list.addView(v)
        }
    }
    override fun onResume(){super.onResume();if(::list.isInitialized)render()}
}
