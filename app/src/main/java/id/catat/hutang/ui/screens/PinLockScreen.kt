package id.catat.hutang.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.catat.hutang.ui.components.rememberReducedMotion
import id.catat.hutang.ui.i18n.IndonesianStrings
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import kotlin.math.roundToInt

internal data class PinEntryState(
    val digits: String = "",
    val errorMessage: String? = null
)

internal fun PinEntryState.appendDigit(
    digit: String,
    onPinComplete: (String) -> String?
): PinEntryState {
    if (digits.length >= 4) return this
    val next = digits + digit
    if (next.length < 4) {
        return PinEntryState(digits = next, errorMessage = null)
    }
    val err = onPinComplete(next)
    return PinEntryState(digits = "", errorMessage = err)
}

internal fun PinEntryState.deleteLastDigit(): PinEntryState {
    if (digits.isEmpty()) return this
    return copy(digits = digits.dropLast(1))
}

internal data class PinSetupState(
    val firstPin: String? = null,
    val confirmedPin: String? = null
) {
    val isConfirmStep: Boolean
        get() = firstPin != null && confirmedPin == null
}

internal data class PinSetupStepResult(
    val nextState: PinSetupState,
    val errorMessage: String? = null
)

internal fun PinSetupState.submit(
    pin: String,
    mismatchMessage: String = IndonesianStrings.pinMismatchError
): PinSetupStepResult {
    return when {
        firstPin == null -> PinSetupStepResult(
            nextState = copy(firstPin = pin),
            errorMessage = null
        )
        firstPin == pin -> PinSetupStepResult(
            nextState = copy(confirmedPin = pin),
            errorMessage = null
        )
        else -> PinSetupStepResult(
            nextState = PinSetupState(),
            errorMessage = mismatchMessage
        )
    }
}

@Composable
fun PinEntryScreen(
    title: String,
    subtitle: String,
    canCancel: Boolean = false,
    onCancel: () -> Unit = {},
    showBiometricButton: Boolean = false,
    onBiometricClick: () -> Unit = {},
    externalErrorMessage: String? = null,
    onClearExternalError: () -> Unit = {},
    onPinComplete: (String) -> String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val reducedMotion = rememberReducedMotion()
    var entryState by remember { mutableStateOf(PinEntryState()) }
    var shakeTrigger by remember { mutableStateOf(0) }
    val activeError = entryState.errorMessage ?: externalErrorMessage
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0 && !reducedMotion) {
            shakeOffset.snapTo(0f)
            val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 36))
            }
        }
    }

    val onDigitPress: (String) -> Unit = { d ->
        onClearExternalError()
        val next = entryState.appendDigit(d, onPinComplete)
        if (next.errorMessage != null) {
            shakeTrigger += 1
        }
        entryState = next
    }

    Surface(
        color = colors.canvas,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                ) {
                    repeat(4) { index ->
                        val filled = index < entryState.digits.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) colors.primary else colors.canvas)
                                .border(
                                    width = 1.5.dp,
                                    color = when {
                                        activeError != null -> colors.sisaFg
                                        filled -> colors.primary
                                        else -> colors.inputBorder
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = activeError ?: " ",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.sisaFg,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("BIO", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "BIO" -> if (showBiometricButton) {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(colors.surfaceElevated)
                                                .clickable(role = Role.Button) {
                                                    onClearExternalError()
                                                    onBiometricClick()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Fingerprint,
                                                contentDescription = strings.pinBioButtonDesc,
                                                tint = colors.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(60.dp))
                                    }
                                    "DEL" -> Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(colors.surfaceElevated)
                                            .clickable(role = Role.Button) {
                                                entryState = entryState.deleteLastDigit()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = strings.pinDeleteDigitDesc,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    else -> Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(colors.card)
                                            .clickable(role = Role.Button) { onDigitPress(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (canCancel) {
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text(strings.cancel, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
