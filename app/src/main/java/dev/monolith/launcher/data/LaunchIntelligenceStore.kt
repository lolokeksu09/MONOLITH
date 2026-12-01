package dev.monolith.launcher.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

/** Dedicated bounded opt-in history. Existing launch counters remain independent. */
internal class LaunchIntelligenceStore(context: Context) {
    private val prefs = context.getSharedPreferences("monolith_intelligence", Context.MODE_PRIVATE)

    fun read(now: Long = System.currentTimeMillis()): List<LaunchEvent> {
        val raw = prefs.getString("events", null) ?: return emptyList()
        val parsed = runCatching {
            val array = JSONArray(raw)
            (maxOf(0, array.length() - MAX_INTELLIGENCE_EVENTS) until array.length()).mapNotNull { i ->
                val row = array.optJSONObject(i) ?: return@mapNotNull null
                LaunchEvent(row.optString("id"), row.optLong("at", 0), row.optInt("slot", -1),
                    row.optString("shortcut", "").takeIf { it.isNotBlank() && it.length <= 1024 },
                    row.optBoolean("endsSession", false),
                    row.optBoolean("fromSearch", false))
            }
        }.getOrDefault(emptyList())
        val retained = retainLaunchEvents(parsed, now)
        if (retained != parsed || parsed.isEmpty()) write(retained)
        return retained
    }

    fun write(events: List<LaunchEvent>) {
        prefs.edit {
            if (events.isEmpty()) remove("events") else {
                val array = JSONArray()
                events.takeLast(MAX_INTELLIGENCE_EVENTS).forEach { event ->
                    val row = JSONObject().put("id", event.appId)
                        .put("at", event.atMillis).put("slot", event.timeSlot)
                    event.shortcutId?.takeIf { it.isNotBlank() && it.length <= 1024 }?.let {
                        row.put("shortcut", it)
                    }
                    if (event.endsSession) row.put("endsSession", true)
                    if (event.fromSearch && event.shortcutId == null) row.put("fromSearch", true)
                    array.put(row)
                }
                putString("events", array.toString())
            }
        }
    }
}
