package com.example

import com.example.data.curriculum.MensetsuProfileInput
import com.example.data.curriculum.MensetsuScriptGenerator
import com.example.data.curriculum.SswMensetsuBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MensetsuScriptGeneratorTest {

    private val sampleProfileA = MensetsuProfileInput(
        fullName = "リファ・プラタマ",
        nickname = "リファ",
        age = "23",
        city = "バンドン"
    )

    private val sampleProfileB = MensetsuProfileInput(
        fullName = "アディ・サントソ",
        nickname = "アディ",
        age = "25",
        city = "スラバヤ"
    )

    @Test
    fun allSixSectorsGenerateCleanConciseScriptsWithoutPlaceholdersOrHardcodedSmkJft() {
        val placeholders = listOf("{NAME}", "{NICKNAME}", "{AGE}", "{CITY}", "{HOBBY_JP}", "{BG_JP}", "{FAMILY_JP}")

        SswMensetsuBank.templates.forEach { template ->
            val concise = MensetsuScriptGenerator.generate(
                template = template,
                profile = sampleProfileA,
                seed = 123456789L,
                conciseMode = true
            )
            val detail = MensetsuScriptGenerator.generate(
                template = template,
                profile = sampleProfileA,
                seed = 123456789L,
                conciseMode = false
            )

            assertTrue(
                "Variation code should match V-XXXX for ${template.sectorCode}",
                concise.variationCode.startsWith("V-")
            )
            assertTrue(
                "Concise intro should be shorter than detail intro for ${template.sectorCode}",
                concise.intro.jp.length < detail.intro.jp.length
            )
            assertFalse(
                "Concise intro must not hardcode JFT exam boilerplate for ${template.sectorCode}",
                concise.intro.jp.contains("JFT")
            )
            assertFalse(
                "Concise intro must not hardcode 高校を卒業後 SMK boilerplate for ${template.sectorCode}",
                concise.intro.jp.contains("高校を卒業後")
            )

            val allTexts = listOf(
                concise.intro.jp,
                concise.intro.reading,
                concise.intro.romaji,
                concise.intro.meaningId,
                concise.reverseQuestion1.jp,
                concise.reverseQuestion2.jp,
                concise.closing.jp
            ) + concise.qaAnswers.values.flatMap { listOf(it.jp, it.reading, it.romaji, it.meaningId) }

            allTexts.forEach { text ->
                assertTrue("Generated block must not be blank", text.isNotBlank())
                placeholders.forEach { ph ->
                    assertFalse("Unresolved placeholder $ph in $text", text.contains(ph))
                }
            }

            assertNotEquals(
                "Reverse question 1 and 2 must be distinct for ${template.sectorCode}",
                concise.reverseQuestion1.jp,
                concise.reverseQuestion2.jp
            )
            assertEquals(
                "Every QA item must have a generated answer for ${template.sectorCode}",
                template.qaList.size,
                concise.qaAnswers.size
            )
        }
    }

    @Test
    fun distinctSeedsAndUsersProduceUniqueScripts() {
        val template = SswMensetsuBank.templates.first()
        val seeds = (1L..12L).map { it * 987654321L + 17L }

        val uniqueIntros = seeds.map { seed ->
            MensetsuScriptGenerator.generate(template, sampleProfileA, seed, conciseMode = true).intro.jp
        }.toSet()

        assertTrue(
            "Multiple generates should yield diverse non-identical scripts (got ${uniqueIntros.size})",
            uniqueIntros.size >= 5
        )

        val userAScript = MensetsuScriptGenerator.generate(template, sampleProfileA, seed = 424242L, conciseMode = true)
        val userBScript = MensetsuScriptGenerator.generate(template, sampleProfileB, seed = 424242L, conciseMode = true)
        assertNotEquals("Different users must get different scripts", userAScript.intro.jp, userBScript.intro.jp)
    }
}
