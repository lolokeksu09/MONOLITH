package dev.monolith.launcher.data

import android.content.Context
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HiddenAppsStoreTest {
    @Test fun largeLegacySetAndValidEntriesSurviveReadAndWrite() {
        val context = RuntimeEnvironment.getApplication()
        val prefs = context.getSharedPreferences("monolith_hidden_apps", Context.MODE_PRIVATE)
        val ids = (0..2048).map { "pkg/Activity$it" }.toSet()
        val store = HiddenAppsStore(context)
        store.write(ids)
        assertEquals(ids, HiddenAppsStore(context).read())
        val added = hideApp(ids, "pkg/Extra")
        store.write(added)
        assertEquals(added, HiddenAppsStore(context).read())
        val raw = JSONArray().put("pkg/Valid").put(42).put(org.json.JSONObject.NULL)
            .put("").put("x".repeat(513)).put("pkg/Second").toString()
        prefs.edit().putString("ids", raw).commit()
        assertEquals(setOf("pkg/Valid", "pkg/Second"), store.read())
        assertEquals(raw, prefs.getString("ids", null))
    }
}
