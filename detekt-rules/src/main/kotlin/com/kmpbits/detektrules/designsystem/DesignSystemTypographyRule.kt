package com.kmpbits.detektrules.designsystem

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtReferenceExpression
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

class DesignSystemTypographyRule : Rule() {

    override val issue = Issue(
        id = "DirectTextStyleUsage",
        severity = Severity.Maintainability,
        description = "Hardcoded TextStyle or .sp values are prohibited. Use MaterialTheme.typography.",
        debt = Debt.FIVE_MINS
    )

    private val allowedSpValues = listOf("0", "0.0", "0f")

    override fun visitReferenceExpression(expression: KtReferenceExpression) {
        super.visitReferenceExpression(expression)

        // Skip import statements — "sp" appears there too
        if (expression.getParentOfType<KtImportDirective>(false) != null) return

        val file = expression.containingKtFile
        if (file.name.contains("Theme") || file.name.contains("Typography")) return

        if (expression.text == "sp") {
            // Team can suppress individual lines with this comment
            if (expression.getLineContents().contains("// design-ignore")) return

            val receiverText = expression.parent.firstChild?.text
            if (receiverText !in allowedSpValues) {
                report(
                    CodeSmell(
                        issue = issue,
                        entity = Entity.from(expression),
                        message = "Hardcoded font size '$receiverText.sp' detected. Use MaterialTheme.typography instead."
                    )
                )
            }
        }
    }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        if (expression.calleeExpression?.text == "TextStyle") {
            val file = expression.containingKtFile
            if (file.name.contains("Theme") || file.name.contains("Typography")) return
            if (expression.getLineContents().contains("// design-ignore")) return

            report(
                CodeSmell(
                    issue = issue,
                    entity = Entity.from(expression),
                    message = "Direct TextStyle(...) constructor is prohibited. Use MaterialTheme.typography instead."
                )
            )
        }
    }

    private fun KtElement.getLineContents(): String {
        val doc = containingFile.viewProvider.document ?: return ""
        val lineNum = doc.getLineNumber(textRange.startOffset)
        val start = doc.getLineStartOffset(lineNum)
        val end = doc.getLineEndOffset(lineNum)
        return doc.charsSequence.subSequence(start, end).toString()
    }
}
