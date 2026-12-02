package com.ashadujjaman.akhor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ashadujjaman.akhor.ui.theme.AkhorTheme
import kotlinx.coroutines.launch

@Composable
private fun PinOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String,
) {
    val colors = AkhorTheme.colors
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(raw.filter { it.isDigit() }.take(8))
        },
        placeholder = { Text(label, color = colors.textSecondary) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Hide PIN" else "Show PIN",
                    tint = colors.textSecondary,
                )
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.border,
            focusedContainerColor = colors.background,
            unfocusedContainerColor = colors.background,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}

/**
 * Bottom sheet for turning Private Lock Mode ON or OFF with PIN and Confirm PIN.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockPinSetupOrDisableDialog(
    isEnabling: Boolean,
    onDismiss: () -> Unit,
    onConfirmEnable: suspend (pin: String) -> String?,
    onConfirmDisable: suspend (pin: String) -> Boolean,
) {
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.border) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isEnabling) "Enable Lock Mode" else "Turn Off Lock Mode",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
            Text(
                text = if (isEnabling) {
                    "Set a 4–8 digit PIN to protect your Private books."
                } else {
                    "Enter your PIN and Confirm PIN to turn off Lock Mode."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            PinOutlinedField(
                value = pin,
                onValueChange = { pin = it; errorText = null },
                label = "PIN (4–8 digits)",
                testTag = "lock_pin_input",
            )
            PinOutlinedField(
                value = confirmPin,
                onValueChange = { confirmPin = it; errorText = null },
                label = "Confirm PIN",
                testTag = "lock_confirm_pin_input",
            )
            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.error,
                    modifier = Modifier.testTag("lock_pin_error"),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = { if (!isSubmitting) onDismiss() },
                ) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        when {
                            pin.length !in 4..8 -> errorText = "PIN must be 4 to 8 digits."
                            pin != confirmPin -> errorText = "PIN and Confirm PIN do not match."
                            else -> {
                                isSubmitting = true
                                errorText = null
                                scope.launch {
                                    if (isEnabling) {
                                        val err = onConfirmEnable(pin)
                                        isSubmitting = false
                                        if (err != null) errorText = err else onDismiss()
                                    } else {
                                        val ok = onConfirmDisable(pin)
                                        isSubmitting = false
                                        if (!ok) errorText = "Incorrect PIN. Please try again." else onDismiss()
                                    }
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEnabling) colors.primary else colors.error,
                        contentColor = colors.primaryForeground,
                    ),
                ) {
                    Text(if (isEnabling) "Enable Lock" else "Disable Lock")
                }
            }
        }
    }
}

/**
 * Bottom sheet for changing the existing Lock PIN (Current PIN + New PIN + Confirm PIN).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeLockPinDialog(
    onDismiss: () -> Unit,
    onConfirmChange: suspend (currentPin: String, newPin: String) -> Boolean,
) {
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.border) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Change Lock PIN",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
            PinOutlinedField(
                value = currentPin,
                onValueChange = { currentPin = it; errorText = null },
                label = "Current PIN",
                testTag = "change_lock_current_pin_input",
            )
            PinOutlinedField(
                value = newPin,
                onValueChange = { newPin = it; errorText = null },
                label = "New PIN (4–8 digits)",
                testTag = "change_lock_new_pin_input",
            )
            PinOutlinedField(
                value = confirmPin,
                onValueChange = { confirmPin = it; errorText = null },
                label = "Confirm New PIN",
                testTag = "change_lock_confirm_pin_input",
            )
            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.error,
                    modifier = Modifier.testTag("change_lock_pin_error"),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = { if (!isSubmitting) onDismiss() }) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        when {
                            currentPin.length !in 4..8 -> errorText = "Enter your current PIN."
                            newPin.length !in 4..8 -> errorText = "New PIN must be 4 to 8 digits."
                            newPin != confirmPin -> errorText = "New PIN and Confirm PIN do not match."
                            else -> {
                                isSubmitting = true
                                scope.launch {
                                    val ok = onConfirmChange(currentPin, newPin)
                                    isSubmitting = false
                                    if (!ok) errorText = "Current PIN is incorrect." else onDismiss()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryForeground,
                    ),
                ) {
                    Text("Update PIN")
                }
            }
        }
    }
}

/**
 * Bottom sheet for verifying PIN to unlock the Private category or unlock a locked book.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyPinUnlockDialog(
    title: String = "Unlock Private Category",
    subtitle: String = "Enter your PIN to access locked books.",
    onDismiss: () -> Unit,
    onVerifyPin: suspend (pin: String) -> Boolean,
    onUnlocked: () -> Unit = {},
) {
    val colors = AkhorTheme.colors
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.border) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            PinOutlinedField(
                value = pin,
                onValueChange = { pin = it; errorText = null },
                label = "Enter PIN",
                testTag = "verify_lock_pin_input",
            )
            if (!errorText.isNullOrBlank()) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.error,
                    modifier = Modifier.testTag("verify_lock_pin_error"),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = { if (!isSubmitting) onDismiss() }) {
                    Text("Cancel", color = colors.textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (isSubmitting) return@Button
                        if (pin.length !in 4..8) {
                            errorText = "Enter your 4–8 digit PIN."
                        } else {
                            isSubmitting = true
                            scope.launch {
                                val ok = onVerifyPin(pin)
                                isSubmitting = false
                                if (ok) {
                                    onUnlocked()
                                    onDismiss()
                                } else {
                                    errorText = "Incorrect PIN. Please try again."
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.primaryForeground,
                    ),
                ) {
                    Text("Unlock")
                }
            }
        }
    }
}
