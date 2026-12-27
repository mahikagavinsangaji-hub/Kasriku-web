package com.example

import com.example.domain.model.BusinessTemplates
import com.example.ui.components.TemplateProductVisuals
import com.example.ui.components.extractTemplateCode
import com.example.ui.components.isTemplateImageUri
import com.example.ui.components.templateImageUri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateProductVisualsTest {

    @Test
    fun allSixteenCategoriesHaveValidStudioDrawables() {
        assertEquals(16, BusinessTemplates.all.size)
        val drawables = mutableSetOf<Int>()
        BusinessTemplates.all.forEach { tpl ->
            val resId = TemplateProductVisuals.categoryDrawableRes(tpl.id)
            assertNotEquals("Missing drawable for template ${tpl.id}", 0, resId)
            drawables.add(resId)
        }
        assertEquals("Each category should have its own distinct studio photo", 16, drawables.size)
    }

    @Test
    fun allTemplateProductsResolveToMatchingInAppArtworkUris() {
        val seenCodes = mutableSetOf<String>()
        var totalProducts = 0
        BusinessTemplates.all.forEach { tpl ->
            assertTrue("Template ${tpl.id} must have products", tpl.items.isNotEmpty())
            tpl.items.forEach { item ->
                totalProducts++
                assertTrue("Duplicate barcode ${item.kodeBarcode}", seenCodes.add(item.kodeBarcode))

                val uri = templateImageUri(item.kodeBarcode)
                assertTrue("URI must start with tpl:// for ${item.kodeBarcode}", isTemplateImageUri(uri))
                assertEquals(item.kodeBarcode.uppercase(), extractTemplateCode(uri))

                val visual = TemplateProductVisuals.resolve(uri, item.namaProduk)
                assertEquals("Template mismatch for ${item.kodeBarcode}", tpl.id, visual.templateId)
                assertNotEquals(0, visual.categoryDrawable)
                assertEquals(TemplateProductVisuals.categoryDrawableRes(tpl.id), visual.categoryDrawable)
                assertNotEquals("Missing product photo for ${item.kodeBarcode} (${item.namaProduk})", 0, visual.productDrawable)
                assertNotEquals(
                    "Product ${item.kodeBarcode} (${item.namaProduk}) fell back to category image instead of a dedicated photo",
                    visual.categoryDrawable,
                    visual.productDrawable
                )
            }
        }
        assertEquals(480, totalProducts)
        assertEquals(480, TemplateProductVisuals.allTemplateCodes().size)
    }

    @Test
    fun templateProductNamesStayPlayPolicySafe() {
        val blocked = listOf("rokok", "vape", "nikotin", "bir ", "wine", "whisky", "vodka", "judi", "togel")
        BusinessTemplates.all.forEach { tpl ->
            tpl.items.forEach { item ->
                val lower = item.namaProduk.lowercase()
                blocked.forEach { term ->
                    assertFalse("Disallowed term '$term' found in '${item.namaProduk}'", term in lower)
                }
            }
        }
    }
}
