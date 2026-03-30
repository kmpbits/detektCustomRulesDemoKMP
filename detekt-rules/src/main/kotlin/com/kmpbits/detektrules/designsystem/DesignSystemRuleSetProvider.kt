package com.kmpbits.detektrules.designsystem

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

class DesignSystemRuleSetProvider : RuleSetProvider {

    override val ruleSetId: String = "design-system-rules"

    override fun instance(config: Config): RuleSet {
        return RuleSet(
            id = ruleSetId,
            rules = listOf(
                DesignSystemColorRule(),
                DesignSystemTypographyRule(),
                DesignSystemSpacingRule(config.subConfig("DesignSystemSpacingRule"))
            )
        )
    }
}
