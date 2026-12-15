package com.example.servmanager.presentation.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.servmanager.R
import com.example.servmanager.presentation.utils.BiometricHelper
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.ErrorBanner
import com.example.servmanager.ui.theme.components.PrimaryPillButton

@Composable
fun BiometricUnlockScreen(
    onUnlocked: () -> Unit,
    onUsePasswordClick: () -> Unit
) {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun triggerBiometric() {
        errorMessage = null
        if (BiometricHelper.canAuthenticate(context)) {
            BiometricHelper.showPrompt(
                context = context,
                onSuccess = onUnlocked,
                onError = { msg -> errorMessage = msg }
            )
        } else {
            onUnlocked()
        }
    }

    LaunchedEffect(Unit) {
        triggerBiometric()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (errorMessage != null) {
            ErrorBanner(message = errorMessage!!)
        }

        Spacer(modifier = Modifier.height(48.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                imageVector = Icons.Outlined.Dns,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.biometric_lock_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.biometric_lock_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.weight(1f))

        Icon(
            imageVector = Icons.Outlined.Fingerprint,
            contentDescription = stringResource(R.string.cd_fingerprint),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(50))
                .clickable { triggerBiometric() }
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        PrimaryPillButton(
            text = stringResource(R.string.action_unlock_biometrics),
            leadingIcon = Icons.Outlined.Fingerprint,
            onClick = { triggerBiometric() }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.action_login_with_password),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = ServManagerTheme.colors.textBrand,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onUsePasswordClick() }
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}