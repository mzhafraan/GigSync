package com.d3ifcool.freelanceos.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusError
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusErrorContainer
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusEscrow
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusEscrowContainer
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusPending
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusPendingContainer
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusSuccess
import com.d3ifcool.freelanceos.core.designsystem.theme.StatusSuccessContainer

enum class BadgeVariant {
    PENDING,
    SUCCESS,
    ERROR,
    ESCROW,
    NEUTRAL
}

@Composable
fun StatusBadge(
    label: String,
    variant: BadgeVariant,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = when (variant) {
        BadgeVariant.PENDING -> StatusPendingContainer to StatusPending
        BadgeVariant.SUCCESS -> StatusSuccessContainer to StatusSuccess
        BadgeVariant.ERROR -> StatusErrorContainer to StatusError
        BadgeVariant.ESCROW -> StatusEscrowContainer to StatusEscrow
        BadgeVariant.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
