package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d3ifcool.freelanceos.core.designsystem.component.BadgeVariant
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.StatusBadge
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.model.JobStatus
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.JobRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.freelancer.R
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableFloatStateOf
import java.text.NumberFormat
import java.util.Locale

private const val MAX_BUDGET = 10_000_000f

private data class JobCategory(
    val id: Int?,
    val labelRes: Int
)

private val jobCategories = listOf(
    JobCategory(null, R.string.freelancer_job_feed_category_all),
    JobCategory(1, R.string.freelancer_job_feed_category_mobile),
    JobCategory(2, R.string.freelancer_job_feed_category_web),
    JobCategory(3, R.string.freelancer_job_feed_category_uiux),
    JobCategory(4, R.string.freelancer_job_feed_category_ai),
    JobCategory(5, R.string.freelancer_job_feed_category_writing)
)


@Composable
fun FreelancerJobFeedScreen(
    jobRepository: JobRepository = remember {
        RepositoryProvider.getJobRepository()
    },
    onJobClick: (Long) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSwitchToClientClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedCategoryId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var refreshKey by remember {
        mutableIntStateOf(0)
    }

    var isRefreshing by remember {
        mutableStateOf(false)
    }

    var isFilterSheetOpen by rememberSaveable {
        mutableStateOf(false)
    }

    var minBudget by rememberSaveable {
        mutableFloatStateOf(0f)
    }

    var maxBudget by rememberSaveable {
        mutableFloatStateOf(MAX_BUDGET)
    }

    var selectedSkills by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var selectedBudgetType by rememberSaveable {
        mutableStateOf<BudgetType?>(null)
    }

    val jobsFlow = remember(
        jobRepository,
        searchQuery,
        selectedCategoryId,
        refreshKey
    ) {
        jobRepository.getJobs(
            query = searchQuery,
            categoryId = selectedCategoryId
        )
    }

    val jobs by jobsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val visibleJobs = jobs.filter { job ->
        val matchesBudgetType =
            selectedBudgetType == null ||
                    job.budgetType == selectedBudgetType

        val matchesBudget =
            job.budgetAmount >= minBudget.toDouble() &&
                    job.budgetAmount <= maxBudget.toDouble()

        val matchesSkills =
            selectedSkills.isEmpty() ||
                    job.skills.any { skill ->
                        skill in selectedSkills
                    }

        matchesBudgetType && matchesBudget && matchesSkills
    }

    val hasActiveFilters =
        searchQuery.isNotBlank() ||
                selectedCategoryId != null ||
                selectedSkills.isNotEmpty() ||
                selectedBudgetType != null ||
                minBudget > 0f ||
                maxBudget < MAX_BUDGET

    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) {
            delay(500)
            isRefreshing = false
        }
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(
                    R.string.freelancer_job_feed_title
                ),
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil & Pengaturan Akun"
                        )
                    }
                    if (onSwitchToClientClick != null) {
                        IconButton(onClick = onSwitchToClientClick) {
                            Icon(
                                imageVector = Icons.Default.SwitchAccount,
                                contentDescription = "Beralih ke Dashboard Klien"
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (!isRefreshing) {
                    isRefreshing = true
                    refreshKey++
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                            },
                            label = {
                                Text(
                                    stringResource(
                                        R.string.freelancer_job_feed_search
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                isFilterSheetOpen = true
                            }
                        ) {
                            Text(
                                stringResource(
                                    R.string.freelancer_job_feed_filter
                                )
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = stringResource(
                            R.string.freelancer_job_feed_categories_title
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        jobCategories.forEach { category ->
                            FilterChip(
                                selected =
                                    selectedCategoryId == category.id,
                                onClick = {
                                    selectedCategoryId = category.id
                                },
                                label = {
                                    Text(
                                        stringResource(category.labelRes)
                                    )
                                }
                            )
                        }
                    }
                }

                if (visibleJobs.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(
                                if (hasActiveFilters) {
                                    R.string.freelancer_job_feed_no_match
                                } else {
                                    R.string.freelancer_job_feed_no_jobs
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    item {
                        Text(
                            text = stringResource(
                                R.string.freelancer_job_feed_found_count,
                                visibleJobs.size
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    items(
                        items = visibleJobs,
                        key = { job -> job.id }
                    ) { job ->
                        JobCardItem(
                            job = job,
                            onClick = {
                                onJobClick(job.id)
                            }
                        )
                    }
                }
            }
        }

        if (isFilterSheetOpen) {
            JobFilterBottomSheet(
                minBudget = minBudget,
                maxBudget = maxBudget,
                selectedSkills = selectedSkills,
                selectedBudgetType = selectedBudgetType,
                onDismiss = {
                    isFilterSheetOpen = false
                },
                onApply = { newMinBudget, newMaxBudget, newSkills, newBudgetType ->
                    minBudget = newMinBudget
                    maxBudget = newMaxBudget
                    selectedSkills = newSkills
                    selectedBudgetType = newBudgetType
                }
            )
        }
    }
}

@Composable
fun JobCardItem(
    job: Job,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusLabel = when (job.status) {
        JobStatus.OPEN ->
            stringResource(R.string.freelancer_job_feed_status_open)

        JobStatus.IN_PROGRESS ->
            stringResource(
                R.string.freelancer_job_feed_status_in_progress
            )

        JobStatus.COMPLETED ->
            stringResource(
                R.string.freelancer_job_feed_status_completed
            )

        JobStatus.CLOSED ->
            stringResource(R.string.freelancer_job_feed_status_closed)
    }

    val statusVariant = when (job.status) {
        JobStatus.OPEN -> BadgeVariant.SUCCESS
        JobStatus.IN_PROGRESS -> BadgeVariant.PENDING
        JobStatus.COMPLETED -> BadgeVariant.SUCCESS
        JobStatus.CLOSED -> BadgeVariant.ERROR
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.categoryName
                        ?: stringResource(
                            R.string.freelancer_job_feed_category_fallback
                        ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                StatusBadge(
                    label = statusLabel,
                    variant = statusVariant
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = job.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = job.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(
                            R.string.freelancer_job_feed_budget_amount,
                            formatJobBudgetNumber(job.budgetAmount)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = stringResource(
                            when (job.budgetType) {
                                BudgetType.FIXED ->
                                    R.string.freelancer_job_feed_budget_fixed

                                BudgetType.HOURLY ->
                                    R.string.freelancer_job_feed_budget_hourly
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                job.locationName?.let { locationName ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = stringResource(
                                R.string.freelancer_job_feed_location_content_description
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.height(16.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(4.dp)
                        )

                        Text(
                            text = locationName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun formatJobBudgetNumber(amount: Double): String {
    return NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(amount)
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "SCR-06 Explore Jobs"
)
@Composable
private fun FreelancerJobFeedScreenPreview() {
    GigSyncTheme {
        FreelancerJobFeedScreen(
            jobRepository = FakeJobRepository(
                simulatedDelayMs = 0
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Job Card Item"
)
@Composable
private fun JobCardItemPreview() {
    GigSyncTheme {
        JobCardItem(
            job = Job(
                id = 1L,
                clientId = 1L,
                clientName = "PT Telkom Digital Solusindo",
                title = "Pengembangan Fitur Peta Android GigSync",
                description = "Membangun integrasi peta pada modul Android GigSync.",
                categoryId = 1,
                categoryName = "Mobile Development",
                budgetType = BudgetType.FIXED,
                budgetAmount = 4_500_000.0,
                deadline = "2026-11-06",
                locationName = "Telkom University",
                skills = listOf(
                    "Android",
                    "Kotlin",
                    "Jetpack Compose"
                ),
                status = JobStatus.OPEN,
                proposalsCount = 3
            ),
            onClick = {}
        )
    }
}