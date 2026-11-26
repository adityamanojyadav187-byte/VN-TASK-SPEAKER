package com.vn.taskspeaker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ParsedTask(val title: String, val dueAt: Long)
object TaskTimeParser {
    fun parse(input: String): ParsedTask? {
        val raw=input.trim(); if(raw.isBlank()) return null
        val lower=raw.lowercase(Locale.getDefault()); val c=Calendar.getInstance()
        when { lower.contains("day after tomorrow") -> c.add(Calendar.DAY_OF_YEAR,2)
            lower.contains("tomorrow") || Regex("\\bkal\\b").containsMatchIn(lower) -> c.add(Calendar.DAY_OF_YEAR,1) }
        val re=Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?",RegexOption.IGNORE_CASE)
        val m=re.findAll(raw).lastOrNull { it.groupValues[1].toIntOrNull()?.let { hour -> hour in 1..23 } == true } ?: return null
        var h=m.groupValues[1].toInt(); val min=m.groupValues[2].ifBlank{"0"}.toInt()
        if(min !in 0..59) return null
        when(m.groupValues[3].lowercase()) { "pm" -> if(h<12) h+=12; "am" -> if(h==12) h=0 }
        if(h !in 0..23) return null
        c.set(Calendar.HOUR_OF_DAY,h); c.set(Calendar.MINUTE,min); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0)
        if(c.timeInMillis<=System.currentTimeMillis() && !lower.contains("tomorrow") && !lower.contains("kal") && !lower.contains("day after tomorrow")) return null
        val title=raw.replace(m.value," ").replace(Regex("(?i)day after tomorrow|tomorrow|today|aaj|kal|at|baje|ko")," ").replace(Regex("\\s+")," ").trim().trim(',', '-', ':').ifBlank{"Scheduled task"}
        return ParsedTask(title,c.timeInMillis)
    }
    fun format(t:Long)=SimpleDateFormat("EEE, dd MMM • hh:mm a",Locale.getDefault()).format(t)
}
