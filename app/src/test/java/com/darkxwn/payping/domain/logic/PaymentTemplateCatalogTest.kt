package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.model.BuiltInCategory
import com.darkxwn.payping.domain.model.PaymentTemplateCatalog
import com.darkxwn.payping.domain.model.ServiceBadgeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PaymentTemplateCatalogTest {

    @Test
    fun `built-in templates json parses cleanly with valid icons and ids`() {
        val candidates = listOf(
            File("src/main/res/raw/payment_templates.json"),
            File("app/src/main/res/raw/payment_templates.json")
        )
        val rawFile = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate payment_templates.json in test working dir")

        val templates = PaymentTemplateCatalog.parseJson(rawFile.readText())
        assertTrue(templates.isNotEmpty())
        assertNotNull(templates.firstOrNull { it.id == "yandex_plus" })
        assertNotNull(templates.firstOrNull { it.id == "telegram_premium" })

        val uniqueIds = templates.map { it.id }.toSet()
        assertEquals(templates.size, uniqueIds.size)

        templates.forEach { template ->
            assertTrue("Missing RU title for ${template.id}", template.titleRu.isNotBlank())
            assertTrue("Missing EN title for ${template.id}", template.titleEn.isNotBlank())
            val badgeKey = template.badgeIconKey
            if (badgeKey != null) {
                val valid = ServiceBadgeCatalog.isStandardIconKey(badgeKey) ||
                    ServiceBadgeCatalog.findByKey(badgeKey) != null
                assertTrue("Invalid badgeIconKey '$badgeKey' on ${template.id}", valid)
            }
            assertTrue(
                "Unknown built-in category '${template.categoryUid}' on ${template.id}",
                BuiltInCategory.entries.any { it.uid == template.categoryUid }
            )
        }
    }
}
