package com.mat.matatu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mat.matatu.ui.theme.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.ChevronRight

// ─── Shared Top AppBar ──────────────────────────────────────────

@Composable
fun TopAppBarMaT(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaTSurface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.ArrowBack, null, tint = MaTTextPrimary)
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(Modifier.weight(1f)) {
            Text(title, color = MaTTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = MaTGreen, fontSize = 12.sp)
            }
        }

        // MaT logo badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaTGreen.copy(alpha = 0.15f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("MaT", color = MaTGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
    }

    Divider(color = MaTBorder, thickness = 0.5.dp)
}

// ─── Text Field ──────────────────────────────────────────────────

@Composable
fun MaTTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector? = null,
    isError: Boolean = false,
    errorMsg: String = "",
    enabled: Boolean = true
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = if (icon != null) {
                { Icon(icon, null, tint = if (isError) MaTRed else MaTGreen) }
            } else null,
            isError = isError,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = matTextFieldColors()
        )
        if (isError && errorMsg.isNotBlank()) {
            Text(
                errorMsg,
                color = MaTRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@Composable
fun matTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor     = MaTGreen,
    unfocusedBorderColor   = MaTBorder,
    focusedLabelColor      = MaTGreen,
    unfocusedLabelColor    = MaTTextSecondary,
    focusedTextColor       = MaTTextPrimary,
    unfocusedTextColor     = MaTTextPrimary,
    cursorColor            = MaTGreen,
    errorBorderColor       = MaTRed,
    errorLabelColor        = MaTRed,
    disabledTextColor      = MaTTextSecondary.copy(alpha = 0.5f),
    disabledBorderColor    = MaTBorder.copy(alpha = 0.4f),
    disabledLabelColor     = MaTTextSecondary.copy(alpha = 0.5f)
)

// ─── Section Label ──────────────────────────────────────────────

@Composable
fun SectionLabel(text: String) {
    Text(
        text,
        color = MaTTextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

// ─── Action Card ─────────────────────────────────────────────────

@Composable
fun ActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaTSurface)
            .then(Modifier.padding(0.dp)), // border handled below
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Use a clickable Surface
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            color = Color.Transparent,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaTSurface)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = MaTTextSecondary, fontSize = 13.sp)
                }
                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}