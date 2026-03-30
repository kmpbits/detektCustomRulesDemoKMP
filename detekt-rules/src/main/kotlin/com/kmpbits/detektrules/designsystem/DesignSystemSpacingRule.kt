package com.kmpbits.detektrules.designsystem

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtReferenceExpression
import org.jetbrains.kotlin.psi.psiUtil.getParentOfType

class DesignSystemSpacingRule(config: Config = Config.empty) : Rule(config) {

    override val issue = Issue(
        id = "DirectSpacingUsage",
        severity = Severity.Maintainability,
        description = "Hardcoded .dp values are prohibited. Use spacing tokens.",
        debt = Debt.FIVE_MINS
    )

    // Falls back to this list if nothing is defined in detekt.yml
    private val allowedValues: List<String>
        get() = valueOrDefault("allowedValues", listOf("0", "0.0", "0f", "1", "1f"))

    override fun visitReferenceExpression(expression: KtReferenceExpression) {
        super.visitReferenceExpression(expression)

        if (expression.getParentOfType<KtImportDirective>(false) != null) return

        val file = expression.containingKtFile
        if (file.name.contains("Theme") || file.name.contains("Dimensions")) return

        if (expression.text == "dp") {
            if (expression.getLineContents().contains("// design-ignore")) return

            val receiverText = expression.parent.firstChild?.text
            if (receiverText !in allowedValues) {
                report(
                    CodeSmell(
                        issue = issue,
                        entity = Entity.from(expression),
                        message = "Hardcoded spacing '$receiverText.dp' detected. Use spacing tokens instead."
                    )
                )
            }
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
