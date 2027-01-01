
package com.d3ifcool.freelanceos.client.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.PrimaryButton
import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import com.d3ifcool.freelanceos.core.network.repository.JobRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pilihan kategori lowongan.
 *
 * PENTING:
 * ID di bawah merupakan contoh. Sesuaikan dengan ID kategori
 * yang benar dari backend GigSync.
 */
 data class JobCategoryOption(
    val id: Int,
    val name: String
)

private val jobCategories = listOf(
    JobCategoryOption(1, "Pengembangan Mobile"),
    JobCategoryOption(2, "Pengembangan Web"),
    JobCategoryOption(3, "UI/UX Design"),
    JobCategoryOption(4, "Desain Grafis"),
    JobCategoryOption(5, "Data Science"),
    JobCategoryOption(6, "Digital Marketing"),
    JobCategoryOption(7, "Penulisan Konten"),
    JobCategoryOption(8, "Video Editing")
)

@Composable
fun PostJobScreen(
    jobRepository: JobRepository = remember {
        RepositoryProvider.getJobRepository()
    },
    onBackClick: () -> Unit = {},
    onJobCreated: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    var currentStep by remember {
        mutableIntStateOf(1)
    }

    var title by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf(jobCategories.first())
    }

    var skills by remember {
        mutableStateOf("Kotlin, Jetpack Compose")
    }

    var budget by remember {
        mutableStateOf("")
    }

    var deadline by remember {
        mutableStateOf("2026-12-31")
    }

    var description by remember {
        mutableStateOf("")
    }

    var locationName by remember {
        mutableStateOf("Telkom University, Bandung")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var submitError by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = "Buat Lowongan (Langkah $currentStep dari 3)",
                canNavigateBack = true,
                onNavigateBack = {
                    if (isLoading) {
                        return@GigSyncTopBar
                    }

                    if (currentStep > 1) {
                        currentStep--
                    } else {
                        onBackClick()
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when (currentStep) {
                1 -> Step1InfoDasar(
                    title = title,
                    onTitleChange = { title = it },
                    selectedCategory = selectedCategory,
                    onCategoryChange = { selectedCategory = it },
                    skills = skills,
                    onSkillsChange = { skills = it },
                    onNextClick = {
                        currentStep = 2
                        submitError = null
                    },
                    modifier = Modifier.weight(1f)
                )

                2 -> Step2AnggaranDeadline(
                    budget = budget,
                    onBudgetChange = { budget = it },
                    deadline = deadline,
                    onDeadlineChange = { deadline = it },
                    onBackClick = {
                        currentStep = 1
                        submitError = null
                    },
                    onNextClick = {
                        currentStep = 3
                        submitError = null
                    },
                    modifier = Modifier.weight(1f)
                )

                3 -> Step3ReviewAndPublish(
                    title = title,
                    category = selectedCategory.name,
                    skills = skills,
                    budget = budget,
                    deadline = deadline,
                    description = description,
                    onDescriptionChange = { description = it },
                    locationName = locationName,
                    onLocationNameChange = { locationName = it },
                    isLoading = isLoading,
                    submitError = submitError,
                    onBackClick = {
                        if (!isLoading) {
                            currentStep = 2
                            submitError = null
                        }
                    },
                    onSubmitClick = {
                        if (isLoading) return@Step3ReviewAndPublish

                        val parsedBudget = budget.toDoubleOrNull()

                        val validationError = when {
                            title.isBlank() ->
                                "Judul pekerjaan wajib diisi."

                            parsedBudget == null || parsedBudget <= 0.0 ->
                                "Masukkan anggaran yang valid."

                            !isValidDate(deadline) ->
                                "Deadline harus menggunakan format YYYY-MM-DD yang valid."

                            description.isBlank() ->
                                "Deskripsi pekerjaan wajib diisi."

                            else -> null
                        }

                        if (validationError != null) {
                            submitError = validationError
                            return@Step3ReviewAndPublish
                        }

                        coroutineScope.launch {
                            isLoading = true
                            submitError = null

                            try {
                                jobRepository.createJob(
                                    CreateJobRequest(
                                        title = title.trim(),
                                        description = description.trim(),
                                        categoryId = selectedCategory.id,
                                        budgetType = BudgetType.FIXED,
                                        budgetAmount = parsedBudget!!,
                                        deadline = deadline,
                                        latitude = -6.9740,
                                        longitude = 107.6305,
                                        locationName = locationName.trim()
                                    )
                                )

                                onJobCreated()
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                submitError = exception.message
                                    ?: "Gagal membuat lowongan. Silakan coba lagi."
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun isValidDate(value: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) {
        return false
    }

    return try {
        val formatter = java.time.format.DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(
                java.time.format.ResolverStyle.STRICT
            )

        java.time.LocalDate.parse(value, formatter)
        true
    } catch (_: Exception) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step1InfoDasar(
    title: String,
    onTitleChange: (String) -> Unit,
    selectedCategory: JobCategoryOption,
    onCategoryChange: (JobCategoryOption) -> Unit,
    skills: String,
    onSkillsChange: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var categoryMenuExpanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Informasi Dasar",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = {
                Text("Judul Pekerjaan")
            },
            placeholder = {
                Text("Contoh: Buat Aplikasi Android E-Commerce")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = title.isBlank()
        )

        // Dropdown kategori Material 3.
        ExposedDropdownMenuBox(
            expanded = categoryMenuExpanded,
            onExpandedChange = {
                categoryMenuExpanded = !categoryMenuExpanded
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedCategory.name,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Kategori Pekerjaan")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = categoryMenuExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = categoryMenuExpanded,
                onDismissRequest = {
                    categoryMenuExpanded = false
                }
            ) {
                jobCategories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(category.name)
                        },
                        onClick = {
                            onCategoryChange(category)
                            categoryMenuExpanded = false
                        },
                        contentPadding =
                            ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        OutlinedTextField(
            value = skills,
            onValueChange = onSkillsChange,
            label = {
                Text("Tag Keahlian / Skills")
            },
            placeholder = {
                Text("Contoh: Kotlin, Android, UI/UX")
            },
            supportingText = {
                Text("Pisahkan setiap keahlian dengan koma.")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrimaryButton(
            text = "Lanjut ke Anggaran (Langkah 2)",
            onClick = onNextClick,
            enabled = title.isNotBlank()
        )
    }
}

@Composable
fun Step2AnggaranDeadline(
    budget: String,
    onBudgetChange: (String) -> Unit,
    deadline: String,
    onDeadlineChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedBudget = budget.toDoubleOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Anggaran dan Deadline",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = budget,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    onBudgetChange(input)
                }
            },
            label = {
                Text("Nominal Anggaran (Rp)")
            },
            placeholder = {
                Text("Contoh: 5000000")
            },
            supportingText = {
                Text("Masukkan angka saja tanpa titik atau koma.")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = budget.isNotBlank() &&
                    (parsedBudget == null || parsedBudget <= 0.0)
        )

        OutlinedTextField(
            value = deadline,
            onValueChange = onDeadlineChange,
            label = {
                Text("Batas Waktu")
            },
            placeholder = {
                Text("YYYY-MM-DD")
            },
            supportingText = {
                Text("Gunakan format tahun-bulan-tanggal.")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = deadline.isNotBlank() && !isValidDate(deadline)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier.weight(1f)
            ) {
                Text("Kembali")
            }

            PrimaryButton(
                text = "Lanjut (Langkah 3)",
                onClick = onNextClick,
                enabled = parsedBudget != null &&
                        parsedBudget > 0.0 &&
                        isValidDate(deadline),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun Step3ReviewAndPublish(
    title: String,
    category: String,
    skills: String,
    budget: String,
    deadline: String,
    description: String,
    onDescriptionChange: (String) -> Unit,
    locationName: String,
    onLocationNameChange: (String) -> Unit,
    isLoading: Boolean,
    submitError: String?,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Tinjau dan Publikasikan",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Ringkasan Lowongan",
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Judul: $title")
                Text("Kategori: $category")
                Text("Keahlian: $skills")
                Text("Anggaran: Rp $budget")
                Text("Deadline: $deadline")
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = {
                Text("Deskripsi Pekerjaan Lengkap")
            },
            placeholder = {
                Text("Jelaskan detail kebutuhan proyek...")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 8,
            isError = description.isBlank()
        )

        OutlinedTextField(
            value = locationName,
            onValueChange = onLocationNameChange,
            label = {
                Text("Lokasi Proyek / Kantor")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (submitError != null) {
            Text(
                text = submitError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBackClick,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Kembali")
            }

            PrimaryButton(
                text = "Publikasikan Lowongan",
                onClick = onSubmitClick,
                isLoading = isLoading,
                enabled = description.isNotBlank() &&
                        locationName.isNotBlank() &&
                        !isLoading,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
