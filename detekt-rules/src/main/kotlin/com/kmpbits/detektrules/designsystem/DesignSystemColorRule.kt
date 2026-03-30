package com.kmpbits.detektrules.designsystem

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtReferenceExpression

class DesignSystemColorRule : Rule() {

    override val issue = Issue(
        id = "DirectColorUsage",
        severity = Severity.Maintainability,
        description = "Direct use of Color literals is prohibited. Use MaterialTheme.colorScheme.",
        debt = Debt.FIVE_MINS
    )

    override fun visitReferenceExpression(expression: KtReferenceExpression) {
        super.visitReferenceExpression(expression)
        val text = expression.text

        // Catch "Color.Red", "Color.Blue", etc.
        if (text.startsWith("Color.")) {
            val colorName = text.removePrefix("Color.")
            if (colorName != "Transparent" && colorName != "Unspecified") {
                reportViolation(expression, "Direct property access '$text' is prohibited.")
            }
        }

        // Catch bare "Red", "Blue" if imported directly
        val forbiddenColors = listOf("Red", "Blue", "Green", "Yellow", "Cyan", "Magenta")
        if (text in forbiddenColors) {
            reportViolation(expression, "Standard color '$text' is prohibited.")
        }
    }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        // Catch "Color(0xFF...)" constructor calls
        if (expression.calleeExpression?.text == "Color") {
            reportViolation(expression, "Direct Color(...) constructor calls are prohibited.")
        }
    }

    private fun reportViolation(expression: KtElement, message: String) {
        // Don't flag the theme definition files themselves
        val fileName = expression.containingKtFile.name
        if (fileName.contains("Color") || fileName.contains("Theme")) return

        report(
            CodeSmell(
                issue = issue,
                entity = Entity.from(expression),
                message = "$message Use MaterialTheme.colorScheme instead."
            )
        )
    }
}
