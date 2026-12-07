package com.ashadujjaman.akhor.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ashadujjaman.akhor.data.remote.DeviceSessionDto
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import kotlinx.coroutines.launch

@Composable
fun DeviceManagementDialog(
    isLockEnabled: Boolean,
    onDismiss: () -> Unit,
    onLoadDevices: suspend () -> Result<List<DeviceSessionDto>>,
    onRemoveDevice: suspend (deviceId: String, pin: String?) -> Result<Unit>,
) {
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()

    var devices by remember { mutableStateOf<List<DeviceSessionDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pinPromptTarget by remember { mutableStateOf<DeviceSessionDto?>(null) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var removingId by remember { mutableStateOf<String?>(null) }

    fun reload() {
        scope.launch {
            isLoading = true
            errorMessage = null
            onLoadDevices()
                .onSuccess { devices = it }
                .onFailure { errorMessage = it.localizedMessage ?: "Failed to load devices." }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    if (pinPromptTarget != null) {
        val target = pinPromptTarget!!
        AlertDialog(
            onDismissRequest = {
                pinPromptTarget = null
                pinInput = ""
                pinError = null
            },
            title = { Text("Remove Mobile Device") },
            text = {
                Column {
                    Text("Enter your Lock PIN to sign out ${target.deviceName}.")
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Lock PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pinError?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = it, color = colors.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = pinInput.length >= 4 && removingId == null,
                    onClick = {
                        removingId = target.deviceId
                        pinError = null
                        scope.launch {
                            onRemoveDevice(target.deviceId, pinInput.trim())
                                .onSuccess {
                                    devices = devices.filterNot { it.deviceId == target.deviceId }
                                    pinPromptTarget = null
                                    pinInput = ""
                                }
                                .onFailure {
                                    pinError = "Invalid PIN or failed to remove device."
                                }
                            removingId = null
                        }
                    },
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pinPromptTarget = null
                    pinInput = ""
                    pinError = null
                }) {
                    Text("Cancel")
                }
            },
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Device Management",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Signed-in browsers & mobile devices",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = colors.primary)
                        }
                    }
                    errorMessage != null -> {
                        Text(text = errorMessage!!, color = colors.error, style = MaterialTheme.typography.bodySmall)
                    }
                    devices.isEmpty() -> {
                        Text(
                            text = "No active devices found.",
                            color = colors.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 340.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(devices, key = { it.deviceId }) { d ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceElevated,
                                    border = BorderStroke(1.dp, colors.border),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = if (d.platform == "ANDROID") {
                                                Icons.Rounded.PhoneAndroid
                                            } else {
                                                Icons.Rounded.Computer
                                            },
                                            contentDescription = null,
                                            tint = colors.primary,
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = d.deviceName,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary,
                                            )
                                            Text(
                                                text = if (d.isCurrent) "Current Device" else d.platform,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (d.isCurrent) colors.primary else colors.textSecondary,
                                            )
                                        }
                                        if (!d.isCurrent) {
                                            IconButton(
                                                enabled = removingId == null,
                                                onClick = {
                                                    if (d.platform == "ANDROID" && isLockEnabled) {
                                                        pinPromptTarget = d
                                                    } else {
                                                        removingId = d.deviceId
                                                        scope.launch {
                                                            onRemoveDevice(d.deviceId, null)
                                                                .onSuccess {
                                                                    devices = devices.filterNot { it.deviceId == d.deviceId }
                                                                }
                                                                .onFailure {
                                                                    errorMessage = "Could not remove device."
                                                                }
                                                            removingId = null
                                                        }
                                                    }
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove",
                                                    tint = colors.error,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
