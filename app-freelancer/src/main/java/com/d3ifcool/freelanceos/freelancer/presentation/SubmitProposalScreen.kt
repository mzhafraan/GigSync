
package com.d3ifcool.freelanceos.freelancer.presentation

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.PrimaryButton
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.freelancer.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private const val MIN_ESTIMATED_DAYS = 1
private const val MAX_ESTIMATED_DAYS = 365
private const val PLATFORM_FEE_RATE = 0.10

@Composable
fun SubmitProposalScreen(
    jobId: Long,
    proposalRepository: ProposalRepository = remember {
        RepositoryProvider.getProposalRepository()
    },
    onNavigateBack: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var bidAmountText by rememberSaveable {
        mutableStateOf("")
    }

    var estimatedDays by rememberSaveable {
        mutableIntStateOf(7)
    }

    var coverLetter by rememberSaveable {
        mutableStateOf("")
    }

    var isLoading by rememberSaveable {
        mutableStateOf(false)
    }

    var submitError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var bidAmountError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var coverLetterError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var attachmentUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var attachmentName by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val bidAmount = bidAmountText.toDoubleOrNull() ?: 0.0
    val platformFee = bidAmount * PLATFORM_FEE_RATE
    val netAmount = bidAmount - platformFee

    val fallbackPortfolioFileName =
        stringResource(R.string.submit_proposal_file_fallback)

    val invalidBidMessage =
        stringResource(R.string.submit_proposal_validation_bid)

    val invalidDaysMessage =
        stringResource(R.string.submit_proposal_validation_days)

    val emptyCoverLetterMessage =
        stringResource(R.string.submit_proposal_validation_cover_letter)

    val genericSubmitError =
        stringResource(R.string.submit_proposal_generic_error)

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Sebagian provider tidak mendukung persistable permission.
            }

            attachmentUri = uri.toString()

            attachmentName = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                val nameIndex =
                    cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)

                if (cursor.moveToFirst() && nameIndex >= 0) {
                    cursor.getString(nameIndex)
                } else {
                    null
                }
            } ?: uri.lastPathSegment
                ?.substringAfterLast('/')
                    ?: fallbackPortfolioFileName
        }
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(R.string.submit_proposal_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.submit_proposal_heading
                ),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Tentukan harga dan durasi pengerjaan yang realistis untuk proyek ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Nominal penawaran: hanya menerima digit.
            OutlinedTextField(
                value = bidAmountText,
                onValueChange = { input ->
                    if (input.length <= 15 && input.all(Char::isDigit)) {
                        bidAmountText = input
                        bidAmountError = null
                        submitError = null
                    }
                },
                label = {
                    Text(
                        stringResource(
                            R.string.submit_proposal_bid_amount_label
                        )
                    )
                },
                supportingText = {
                    Text("Masukkan nominal dalam Rupiah tanpa titik atau simbol.")
                },
                isError = bidAmountError != null,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            if (bidAmountError != null) {
                Text(
                    text = bidAmountError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Ringkasan biaya platform dan pendapatan bersih.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                R.string.submit_proposal_platform_fee_label
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = formatProposalNumber(platformFee)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                R.string.submit_proposal_net_income_label
                            ),
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = formatProposalNumber(netAmount),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Perhitungan menggunakan asumsi biaya platform 10%.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Estimasi pengerjaan: input hari dengan kontrol plus/minus.
            Text(
                text = "Estimasi pengerjaan",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Berapa hari yang kamu perlukan untuk menyelesaikan proyek?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (estimatedDays > MIN_ESTIMATED_DAYS) {
                            estimatedDays--
                            submitError = null
                        }
                    },
                    enabled = estimatedDays > MIN_ESTIMATED_DAYS &&
                            !isLoading,
                    modifier = Modifier.semantics {
                        contentDescription = "Kurangi estimasi hari"
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = null
                    )
                }

                OutlinedTextField(
                    value = estimatedDays.toString(),
                    onValueChange = { input ->
                        if (
                            input.isNotEmpty() &&
                            input.length <= 3 &&
                            input.all(Char::isDigit)
                        ) {
                            input.toIntOrNull()?.let { days ->
                                if (days in MIN_ESTIMATED_DAYS..MAX_ESTIMATED_DAYS) {
                                    estimatedDays = days
                                    submitError = null
                                }
                            }
                        } else if (input.isEmpty()) {
                            // Nilai tetap valid; input kosong ditolak.
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .semantics {
                            contentDescription = "Estimasi pengerjaan dalam hari"
                        },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.titleLarge
                )

                IconButton(
                    onClick = {
                        if (estimatedDays < MAX_ESTIMATED_DAYS) {
                            estimatedDays++
                            submitError = null
                        }
                    },
                    enabled = estimatedDays < MAX_ESTIMATED_DAYS &&
                            !isLoading,
                    modifier = Modifier.semantics {
                        contentDescription = "Tambah estimasi hari"
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                }
            }

            Text(
                text = "Minimal 1 hari, maksimal 365 hari.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Surat pengajuan.
            OutlinedTextField(
                value = coverLetter,
                onValueChange = { input ->
                    if (input.length <= 3000) {
                        coverLetter = input
                        coverLetterError = null
                        submitError = null
                    }
                },
                label = {
                    Text(
                        stringResource(
                            R.string.submit_proposal_cover_letter_label
                        )
                    )
                },
                placeholder = {
                    Text(
                        "Jelaskan pendekatan kerja, pengalaman yang relevan, dan alasan kamu cocok untuk proyek ini."
                    )
                },
                supportingText = {
                    Text("${coverLetter.length}/3000 karakter")
                },
                isError = coverLetterError != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(12.dp)
            )

            if (coverLetterError != null) {
                Text(
                    text = coverLetterError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Lampiran portofolio tetap opsional.
            Text(
                text = stringResource(
                    R.string.submit_proposal_portfolio_title
                ),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Tambahkan portofolio yang relevan untuk mendukung proposalmu (opsional).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    filePickerLauncher.launch(
                        arrayOf("application/pdf", "image/*")
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(
                    text = if (attachmentUri == null) {
                        stringResource(
                            R.string.submit_proposal_select_portfolio
                        )
                    } else {
                        stringResource(
                            R.string.submit_proposal_replace_portfolio
                        )
                    }
                )
            }

            attachmentName?.let { name ->
                Text(
                    text = stringResource(
                        R.string.submit_proposal_selected_file,
                        name
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                TextButton(
                    onClick = {
                        attachmentUri = null
                        attachmentName = null
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        stringResource(
                            R.string.submit_proposal_remove_file
                        )
                    )
                }
            }

            submitError?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            PrimaryButton(
                text = stringResource(
                    R.string.submit_proposal_submit_button
                ),
                isLoading = isLoading,
                onClick = {
                    if (isLoading) return@PrimaryButton

                    val parsedBidAmount = bidAmountText.toDoubleOrNull()

                    bidAmountError = when {
                        parsedBidAmount == null ||
                                !parsedBidAmount.isFinite() ||
                                parsedBidAmount <= 0.0 -> invalidBidMessage
                        else -> null
                    }

                    coverLetterError = when {
                        coverLetter.isBlank() -> emptyCoverLetterMessage
                        coverLetter.trim().length < 20 ->
                            "Surat pengajuan minimal 20 karakter."
                        else -> null
                    }

                    val validationMessage = when {
                        jobId <= 0L ->
                            "ID proyek tidak valid."
                        bidAmountError != null ->
                            bidAmountError
                        estimatedDays !in MIN_ESTIMATED_DAYS..MAX_ESTIMATED_DAYS ->
                            invalidDaysMessage
                        coverLetterError != null ->
                            coverLetterError
                        else -> null
                    }

                    if (validationMessage != null) {
                        submitError = validationMessage
                        return@PrimaryButton
                    }

                    submitError = null

                    coroutineScope.launch {
                        isLoading = true

                        try {
                            val request = SubmitProposalRequest(
                                bidAmount = parsedBidAmount!!,
                                estimatedDays = estimatedDays,
                                coverLetter = coverLetter.trim(),
                                attachmentUrl = attachmentUri
                            )

                            val result = proposalRepository.submitProposal(
                                jobId,
                                request
                            )

                            result
                                .onSuccess {
                                    onSubmitSuccess()
                                }
                                .onFailure { exception ->
                                    submitError = exception.message
                                        ?: genericSubmitError
                                }
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            submitError = exception.localizedMessage
                                ?: genericSubmitError
                        } finally {
                            isLoading = false
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun formatProposalNumber(amount: Double): String {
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
    name = "SCR-09 Submit Proposal"
)
@Composable
private fun SubmitProposalScreenPreview() {
    GigSyncTheme {
        SubmitProposalScreen(
            jobId = 1L,
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            )
        )
    }
}
