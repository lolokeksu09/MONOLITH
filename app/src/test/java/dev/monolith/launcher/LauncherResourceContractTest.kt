package dev.monolith.launcher

import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LauncherResourceContractTest {
    private fun localizedResources(language: String): Resources {
        val app = RuntimeEnvironment.getApplication()
        val config = Configuration(app.resources.configuration)
        config.setLocale(Locale.forLanguageTag(language))
        return app.createConfigurationContext(config).resources
    }

    @Test fun applicationCountUsesEnglishAndRussianQuantityRules() {
        val en = localizedResources("en")
        assertEquals("1 application", en.getQuantityString(R.plurals.apps_count, 1, 1))
        assertEquals("2 applications", en.getQuantityString(R.plurals.apps_count, 2, 2))
        val ru = localizedResources("ru")
        for ((count, expected) in listOf(1 to "1 приложение", 2 to "2 приложения",
            5 to "5 приложений", 11 to "11 приложений", 21 to "21 приложение",
            22 to "22 приложения", 0 to "0 приложений")) {
            assertEquals(expected, ru.getQuantityString(R.plurals.apps_count, count, count))
        }
    }

    @Test fun backupResourcesExcludeEveryDomainFromCloudAndDeviceTransfer() {
        val app = RuntimeEnvironment.getApplication()
        val expected = setOf("root", "file", "database", "sharedpref", "external",
            "device_root", "device_file", "device_database", "device_sharedpref")
        fun exclusions(id: Int): Map<String, Set<String>> {
            val result = mutableMapOf<String, MutableSet<String>>()
            val parser = app.resources.getXml(id)
            var scope = ""
            try {
                while (parser.eventType != XmlPullParser.END_DOCUMENT) {
                    if (parser.eventType == XmlPullParser.START_TAG) {
                        when (parser.name) {
                            "cloud-backup", "device-transfer", "full-backup-content" -> scope = parser.name
                            "exclude" -> {
                                assertEquals(".", parser.getAttributeValue(null, "path"))
                                assertTrue(scope.isNotEmpty())
                                result.getOrPut(scope) { mutableSetOf() }
                                    .add(requireNotNull(parser.getAttributeValue(null, "domain")))
                            }
                            "include" -> error("Local launcher data must not be included")
                        }
                    }
                    parser.next()
                }
            } finally {
                parser.close()
            }
            return result
        }
        assertEquals(mapOf("cloud-backup" to expected, "device-transfer" to expected),
            exclusions(R.xml.data_extraction_rules))
        assertEquals(mapOf("full-backup-content" to expected), exclusions(R.xml.backup_rules_legacy))
    }
}
