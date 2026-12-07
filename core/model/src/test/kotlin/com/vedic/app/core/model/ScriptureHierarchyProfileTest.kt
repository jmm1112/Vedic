package com.vedic.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScriptureHierarchyProfileTest {

    @Test
    fun allHierarchyTemplatesProvideNonBlankDivisionAndLeafProfiles() {
        HierarchyTemplate.entries.forEach { template ->
            val profile = template.hierarchyProfile()
            assertEquals(template, profile.template)
            assertTrue(profile.primaryDivisionType.singularLabel.isNotBlank())
            assertTrue(profile.primaryDivisionType.pluralLabel.isNotBlank())
            assertTrue(profile.leafUnitType.singularLabel.isNotBlank())
            assertTrue(profile.hierarchyDescription.isNotBlank())
        }
    }

    @Test
    fun formatsTraditionalSanatanDharmaDivisionsAccurately() {
        val ramayana = HierarchyTemplate.KANDA_SARGA_SHLOKA.hierarchyProfile()
        assertEquals("7 Kandas", ramayana.formatDivisionCount(7))
        assertEquals("1 Shloka", ramayana.formatLeafCount(1))
        assertEquals("Kanda 1", ramayana.formatSectionHeading(1, "kanda"))
        assertEquals("Sarga 4", ramayana.formatSectionHeading(4, "sarga"))

        val rigveda = HierarchyTemplate.MANDALA_SUKTA_MANTRA.hierarchyProfile()
        assertEquals("10 Mandalas", rigveda.formatDivisionCount(10))
        assertEquals("Mandala 1", rigveda.formatShortSectionChip(1, "mandala"))

        val yogaSutra = HierarchyTemplate.PADA_SUTRA.hierarchyProfile()
        assertEquals("4 Padas", yogaSutra.formatDivisionCount(4))
        assertEquals("195 Sutras", yogaSutra.formatLeafCount(195))
        assertEquals("Pada 2", yogaSutra.formatShortSectionChip(2, "pada"))

        val bhagavata = HierarchyTemplate.SKANDHA_ADHYAYA_SHLOKA.hierarchyProfile()
        assertEquals("12 Skandhas", bhagavata.formatDivisionCount(12))
        assertEquals("Skandha 10", bhagavata.formatSectionHeading(10, "skandha"))

        val charaka = HierarchyTemplate.STHANA_ADHYAYA_SHLOKA.hierarchyProfile()
        assertEquals("8 Sthanas", charaka.formatDivisionCount(8))
        assertEquals("Sthana 1", charaka.formatSectionHeading(1, "sthana"))
    }
}
