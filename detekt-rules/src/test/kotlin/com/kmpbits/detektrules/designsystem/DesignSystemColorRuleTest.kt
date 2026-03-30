package com.kmpbits.detektrules.designsystem

import io.github.detekt.test.utils.compileContentForTest
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class DesignSystemColorRuleTest {

    private val rule = DesignSystemColorRule()

    @Test
    fun `flags Color dot Red`() {
        val code = """
            val color = Color.Red
        """.trimIndent()

        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `allows Color dot Transparent`() {
        val code = """
            val color = Color.Transparent
        """.trimIndent()

        val findings = rule.lint(code)
        assertEquals(0, findings.size)
    }

    @Test
    fun `flags Color constructor call`() {
        val code = """
            val color = Color(0xFFFF0000)
        """.trimIndent()

        val findings = rule.lint(code)
        assertEquals(1, findings.size)
    }

    @Test
    fun `does not flag theme files`() {
        val code = """
            val primary = Color.Red
        """.trimIndent()

        val findings = rule.lint(compileContentForTest(code, "AppThemeColors.kt"))
        assertEquals(0, findings.size)
    }
}
