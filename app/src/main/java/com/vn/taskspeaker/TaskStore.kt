package com.vn.taskspeaker
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class TaskItem(val id: Long, val title: String, val dueAt: Long, val started: Boolean = false)
object TaskStore {
    private const val PREF = "vn_tasks"; private const val KEY = "items"
    fun all(c: Context): MutableList<TaskItem> {
        val raw = c.getSharedPreferences(PREF, 0).getString(KEY, "[]") ?: "[]"
        val out = mutableListOf<TaskItem>()
        try { val a = JSONArray(raw); for (i in 0 until a.length()) { val o=a.getJSONObject(i); out.add(TaskItem(o.getLong("id"),o.getString("title"),o.getLong("dueAt"),o.optBoolean("started",false))) } } catch (_: Exception) {}
        return out
    }
    fun save(c: Context, items: List<TaskItem>) {
        val a=JSONArray(); items.forEach { a.put(JSONObject().put("id",it.id).put("title",it.title).put("dueAt",it.dueAt).put("started",it.started)) }
        c.getSharedPreferences(PREF,0).edit().putString(KEY,a.toString()).apply()
    }
}
