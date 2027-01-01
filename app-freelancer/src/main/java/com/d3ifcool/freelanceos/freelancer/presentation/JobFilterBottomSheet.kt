
package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.freelancer.R
import java.util.Locale

private const val MAX_BUDGET = 10_000_000f

private data class JobSkillOption(
    val value: String,
    @StringRes val labelRes: Int
)

private val availableJobSkills = listOf(
    JobSkillOption("Kotlin", R.string.job_filter_skill_kotlin),
    JobSkillOption("Jetpack Compose", R.string.job_filter_skill_jetpack_compose),
    JobSkillOption("Clean Architecture", R.string.job_filter_skill_clean_architecture),
    JobSkillOption("Room", R.string.job_filter_skill_room),
    JobSkillOption("Figma", R.string.job_filter_skill_figma),
    JobSkillOption("Design System", R.string.job_filter_skill_design_system),
    JobSkillOption("Material 3", R.string.job_filter_skill_material3),
    JobSkillOption("Laravel", R.string.job_filter_skill_laravel),
    JobSkillOption("MySQL", R.string.job_filter_skill_mysql),
    JobSkillOption("WebSocket", R.string.job_filter_skill_websocket),
    JobSkillOption("REST API", R.string.job_filter_skill_rest_api)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobFilterBottomSheet(
    minBudget: Float,
    maxBudget: Float,
    selectedSkills: Set<String>,
    selectedBudgetType: BudgetType?,
    onDismiss: () -> Unit,
    onApply: (Float, Float, Set<String>, BudgetType?) -> Unit
) {
    var draftMinBudget by remember(minBudget) {
        mutableFloatStateOf(minBudget)
    }

    var draftMaxBudget by remember(maxBudget) {
        mutableFloatStateOf(maxBudget)
    }

    var draftSkills by remember(selectedSkills) {
        mutableStateOf(selectedSkills)
    }

    var draftBudgetType by remember(selectedBudgetType) {
        mutableStateOf(selectedBudgetType)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.job_filter_title),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = stringResource(R.string.job_filter_budget_all),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = draftBudgetType == null,
                    onClick = { draftBudgetType = null },
                    label = {
                        Text(stringResource(R.string.job_filter_budget_all))
                    }
                )

                FilterChip(
                    selected = draftBudgetType == BudgetType.FIXED,
                    onClick = { draftBudgetType = BudgetType.FIXED },
                    label = {
                        Text(stringResource(R.string.job_filter_budget_fixed))
                    }
                )

                FilterChip(
                    selected = draftBudgetType == BudgetType.HOURLY,
                    onClick = { draftBudgetType = BudgetType.HOURLY },
                    label = {
                        Text(stringResource(R.string.job_filter_budget_hourly))
                    }
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.job_filter_budget_range),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = stringResource(
                    R.string.job_filter_budget_range_value,
                    formatRupiah(draftMinBudget),
                    formatRupiah(draftMaxBudget)
                )
            )

            RangeSlider(
                value = draftMinBudget..draftMaxBudget,
                onValueChange = { range ->
                    draftMinBudget = range.start
                    draftMaxBudget = range.endInclusive
                },
                valueRange = 0f..MAX_BUDGET,
                steps = 19
            )

            HorizontalDivider()

            Text(
                text = stringResource(R.string.job_filter_skills_title),
                style = MaterialTheme.typography.titleMedium
            )

            availableJobSkills.forEach { skill ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            draftSkills =
                                if (skill.value in draftSkills) {
                                    draftSkills - skill.value
                                } else {
                                    draftSkills + skill.value
                                }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = skill.value in draftSkills,
                        onCheckedChange = { checked ->
                            draftSkills =
                                if (checked) {
                                    draftSkills + skill.value
                                } else {
                                    draftSkills - skill.value
                                }
                        }
                    )

                    Text(
                        text = stringResource(skill.labelRes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        draftMinBudget = 0f
                        draftMaxBudget = MAX_BUDGET
                        draftSkills = emptySet()
                        draftBudgetType = null
                    }
                ) {
                    Text(stringResource(R.string.job_filter_reset))
                }

                Button(
                    onClick = {
                        onApply(
                            draftMinBudget,
                            draftMaxBudget,
                            draftSkills,
                            draftBudgetType
                        )
                        onDismiss()
                    }
                ) {
                    Text(stringResource(R.string.job_filter_apply))
                }
            }
        }
    }
}

private fun formatRupiah(amount: Float): String {
    return String.format(
        Locale.forLanguageTag("id-ID"),
        "Rp %,.0f",
        amount.toDouble()
    )
}

@Preview(
    showBackground = true,
    name = "Job Filter Bottom Sheet"
)
@Composable
private fun JobFilterBottomSheetPreview() {
    GigSyncTheme {
        JobFilterBottomSheet(
            minBudget = 0f,
            maxBudget = MAX_BUDGET,
            selectedSkills = setOf("Kotlin", "Jetpack Compose"),
            selectedBudgetType = null,
            onDismiss = {},
            onApply = { _, _, _, _ -> }
        )
    }
}
