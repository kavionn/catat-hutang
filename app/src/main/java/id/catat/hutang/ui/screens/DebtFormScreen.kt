package id.catat.hutang.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.ContactSuggestion
import id.catat.hutang.ui.components.CurrencyVisualTransformation
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.FormatUtils
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormScreen(
    initialType: DebtType,
    editingDebt: DebtEntity?,
    prefillName: String = "",
    prefillPhone: String = "",
    contactSuggestions: List<ContactSuggestion> = emptyList(),
    currency: CurrencyOption,
    reminderHour: Int,
    reminderMinute: Int,
    onBack: () -> Unit,
    onImportProofImage: suspend (android.net.Uri) -> String?,
    onSubmit: (
        type: DebtType,
        personName: String,
        phoneNumber: String,
        amount: Long,
        description: String,
        createdAtMillis: Long,
        dueDateMillis: Long?,
        reminderEnabled: Boolean,
        proofImagePath: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var type by remember(editingDebt?.id) { mutableStateOf(editingDebt?.type ?: initialType) }
    var personName by remember(editingDebt?.id, prefillName) {
        mutableStateOf(editingDebt?.personName ?: prefillName)
    }
    var phoneNumber by remember(editingDebt?.id, prefillPhone) {
        mutableStateOf(editingDebt?.phoneNumber ?: prefillPhone)
    }
    var amountText by remember(editingDebt?.id) {
        mutableStateOf(
            editingDebt?.amount?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var description by remember(editingDebt?.id) { mutableStateOf(editingDebt?.description ?: "") }
    var createdAtMillis by remember(editingDebt?.id) {
        mutableLongStateOf(editingDebt?.createdAtMillis ?: System.currentTimeMillis())
    }
    var dueDateMillis by remember(editingDebt?.id) { mutableStateOf(editingDebt?.dueDateMillis) }
    var reminderEnabled by remember(editingDebt?.id) { mutableStateOf(editingDebt?.reminderEnabled ?: false) }
    var proofImagePath by remember(editingDebt?.id) { mutableStateOf(editingDebt?.proofImagePath) }
    var showOptionalDetails by remember(editingDebt?.id) {
        mutableStateOf(
            editingDebt?.let {
                it.phoneNumber.isNotBlank() || it.description.isNotBlank() || !it.proofImagePath.isNullOrBlank()
            } ?: prefillPhone.isNotBlank()
        )
    }

    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showCreatedPicker by remember { mutableStateOf(false) }
    var showDuePicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(editingDebt) {
        if (editingDebt != null) {
            type = editingDebt.type
            personName = editingDebt.personName
            phoneNumber = editingDebt.phoneNumber
            amountText = editingDebt.amount.takeIf { it > 0L }?.toString() ?: ""
            description = editingDebt.description
            createdAtMillis = editingDebt.createdAtMillis
            dueDateMillis = editingDebt.dueDateMillis
            reminderEnabled = editingDebt.reminderEnabled
            proofImagePath = editingDebt.proofImagePath
            if (editingDebt.phoneNumber.isNotBlank() ||
                editingDebt.description.isNotBlank() ||
                !editingDebt.proofImagePath.isNullOrBlank()
            ) {
                showOptionalDetails = true
            }
        }
    }

    val hasUnsavedChanges = remember(
        editingDebt,
        prefillName,
        prefillPhone,
        initialType,
        type,
        personName,
        phoneNumber,
        amountText,
        description,
        dueDateMillis,
        reminderEnabled,
        proofImagePath
    ) {
        if (editingDebt == null) {
            personName.trim() != prefillName.trim() ||
                phoneNumber.trim() != prefillPhone.trim() ||
                amountText.isNotBlank() ||
                description.isNotBlank() ||
                dueDateMillis != null ||
                proofImagePath != null
        } else {
            type != editingDebt.type ||
                personName.trim() != editingDebt.personName.trim() ||
                phoneNumber.trim() != editingDebt.phoneNumber.trim() ||
                amountText != (editingDebt.amount.takeIf { it > 0L }?.toString() ?: "") ||
                description.trim() != editingDebt.description.trim() ||
                dueDateMillis != editingDebt.dueDateMillis ||
                reminderEnabled != editingDebt.reminderEnabled ||
                proofImagePath != editingDebt.proofImagePath
        }
    }

    val attemptBack: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardDialog = true
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            reminderEnabled = false
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onImportProofImage(uri)
                if (copied != null) proofImagePath = copied
            }
        }
    }

    val filteredSuggestions = remember(contactSuggestions, personName, editingDebt?.id) {
        if (editingDebt != null) {
            emptyList()
        } else {
            val q = FormatUtils.personKey(personName)
            contactSuggestions.filter { suggestion ->
                if (q.isEmpty()) {
                    true
                } else {
                    suggestion.personKey.contains(q) && suggestion.personKey != q
                }
            }.take(5)
        }
    }

    val screenTitle = when {
        editingDebt != null -> strings.formTitleEdit(type)
        else -> strings.formTitleCreate
    }
    val personLabel = if (type == DebtType.HUTANG) strings.formLenderLabel else strings.formBorrowerLabel
    val accentBg = colors.accentContainer(type)
    val accentFg = colors.accentContent(type)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        focusedLabelColor = colors.primary,
        unfocusedBorderColor = colors.inputBorder,
        cursorColor = colors.primary
    )
    val quickIncrements = remember(currency) {
        if (currency == CurrencyOption.IDR) {
            listOf(50_000L to "+50rb", 100_000L to "+100rb", 500_000L to "+500rb")
        } else {
            listOf(10L to "+10", 50L to "+50", 100L to "+100")
        }
    }
    val proofFileExists = remember(proofImagePath) {
        !proofImagePath.isNullOrBlank() && File(proofImagePath!!).exists()
    }

    Scaffold(
        modifier = modifier,
        containerColor = colors.canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.card,
                        titleContentColor = colors.textPrimary
                    ),
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = attemptBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.back,
                                tint = colors.textPrimary
                            )
                        }
                    }
                )
                HorizontalDivider(color = colors.divider)
            }
        },
        bottomBar = {
            Surface(color = colors.card) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    HorizontalDivider(color = colors.divider)
                    Button(
                        onClick = {
                            val trimmedName = personName.trim()
                            val parsedAmount = FormatUtils.parseAmount(amountText)
                            if (trimmedName.isEmpty()) {
                                nameError = strings.formNameRequiredError
                            }
                            if (parsedAmount == null || parsedAmount <= 0L) {
                                amountError = strings.formAmountPositiveError
                            }
                            if (trimmedName.isEmpty() || parsedAmount == null || parsedAmount <= 0L) return@Button
                            onSubmit(
                                type,
                                trimmedName,
                                phoneNumber.trim(),
                                parsedAmount,
                                description.trim(),
                                createdAtMillis,
                                dueDateMillis,
                                reminderEnabled && dueDateMillis != null,
                                proofImagePath
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .heightIn(min = 44.dp)
                    ) {
                        Text(
                            text = when {
                                editingDebt != null -> strings.formSaveChanges
                                type == DebtType.HUTANG -> strings.formSaveDebt
                                else -> strings.formSaveReceivable
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceElevated)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                listOf(DebtType.HUTANG, DebtType.PIUTANG).forEach { option ->
                    val selected = type == option
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) colors.accentContainer(option) else Color.Transparent,
                        border = if (selected) BorderStroke(1.dp, colors.cardBorder) else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Tab) { type = option }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = strings.typeWord(option),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) colors.accentContent(option) else colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            val currencyVisualTransformation = remember(currency) {
                CurrencyVisualTransformation(currency)
            }
            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    amountText = CurrencyVisualTransformation.sanitizeDigits(raw)
                    amountError = null
                },
                label = {
                    Text(if (type == DebtType.HUTANG) strings.formAmountDebtLabel else strings.formAmountReceivableLabel)
                },
                placeholder = {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textMuted
                    )
                },
                prefix = {
                    Text(
                        text = "${currency.symbol} ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textSecondary
                    )
                },
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    color = colors.textPrimary
                ),
                singleLine = true,
                visualTransformation = currencyVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = amountError != null,
                supportingText = amountError?.let { { Text(it) } },
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickIncrements.forEach { (delta, label) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentBg,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                val current = FormatUtils.parseAmount(amountText) ?: 0L
                                val next = (current + delta).coerceAtMost(999_999_999_999L)
                                amountText = next.toString()
                                amountError = null
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = accentFg
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = personName,
                onValueChange = {
                    personName = it
                    nameError = null
                },
                label = { Text(personLabel) },
                placeholder = { Text(strings.formNamePlaceholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (filteredSuggestions.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(filteredSuggestions, key = { it.personKey }) { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(role = Role.Button) {
                                    personName = suggestion.displayName
                                    nameError = null
                                    if (phoneNumber.isBlank() && suggestion.phoneNumber.isNotBlank()) {
                                        phoneNumber = suggestion.phoneNumber
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = suggestion.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    DatePickerField(
                        label = strings.formLoanDateLabel,
                        value = FormatUtils.formatShortDate(createdAtMillis, strings.dateLocale),
                        placeholder = "",
                        clearDateDesc = strings.formClearDateDesc,
                        onPickClick = { showCreatedPicker = true }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    DatePickerField(
                        label = strings.formDueDateLabel,
                        value = dueDateMillis?.let { FormatUtils.formatShortDate(it, strings.dateLocale) } ?: "",
                        placeholder = strings.formDueDatePlaceholder,
                        clearDateDesc = strings.formClearDateDesc,
                        onClearClick = if (dueDateMillis != null) {
                            {
                                dueDateMillis = null
                                reminderEnabled = false
                            }
                        } else {
                            null
                        },
                        onPickClick = { showDuePicker = true }
                    )
                }
            }

            // Show reminder switch only when a due date is selected
            AnimatedVisibility(visible = dueDateMillis != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (reminderEnabled) colors.primary else colors.textSecondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.formReminderTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = strings.reminderTimeHint(FormatUtils.formatTime(reminderHour, reminderMinute)),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { checked ->
                            reminderEnabled = checked
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.primary
                        )
                    )
                }
            }

            // Collapsible Optional Details Section
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.card,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showOptionalDetails = !showOptionalDetails }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.formOptionalDetailsLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showOptionalDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = colors.textSecondary
                        )
                    }

                    AnimatedVisibility(visible = showOptionalDetails) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = colors.divider)

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                label = { Text(strings.formPhoneLabel) },
                                placeholder = { Text(strings.formPhonePlaceholder) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text(strings.formDescLabel) },
                                placeholder = { Text(strings.formDescPlaceholder) },
                                minLines = 2,
                                maxLines = 4,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Button) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (proofFileExists && proofImagePath != null) {
                                    AsyncImage(
                                        model = File(proofImagePath!!),
                                        contentDescription = strings.formProofAttachedTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (proofImagePath == null) strings.formProofOptionalTitle else strings.formProofAttachedTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (proofImagePath == null) strings.formProofPickHint else strings.formProofReplaceHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                if (proofImagePath != null) {
                                    IconButton(onClick = { proofImagePath = null }) {
                                        Icon(Icons.Rounded.Close, contentDescription = strings.detailRemoveProof)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.formDiscardTitle) },
            text = { Text(strings.formDiscardBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(strings.formDiscardConfirm, color = colors.sisaFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(strings.formKeepEditing, color = colors.textPrimary)
                }
            }
        )
    }

    val datePickerColors = DatePickerDefaults.colors(
        containerColor = colors.dialogSurface,
        selectedDayContainerColor = colors.primary,
        selectedDayContentColor = colors.onPrimary,
        todayDateBorderColor = colors.primary,
        todayContentColor = colors.primary,
        selectedYearContainerColor = colors.primary,
        selectedYearContentColor = colors.onPrimary
    )

    if (showCreatedPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = createdAtMillis)
        DatePickerDialog(
            onDismissRequest = { showCreatedPicker = false },
            colors = datePickerColors,
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { createdAtMillis = it }
                        showCreatedPicker = false
                    }
                ) { Text(strings.choose, color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showCreatedPicker = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = state, colors = datePickerColors)
        }
    }

    if (showDuePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = dueDateMillis ?: (System.currentTimeMillis() + 7 * 86_400_000L)
        )
        DatePickerDialog(
            onDismissRequest = { showDuePicker = false },
            colors = datePickerColors,
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { dueDateMillis = it }
                        showDuePicker = false
                    }
                ) { Text(strings.choose, color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDuePicker = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = state, colors = datePickerColors)
        }
    }
}

@Composable
private fun DatePickerField(
    label: String,
    value: String,
    placeholder: String,
    clearDateDesc: String,
    onPickClick: () -> Unit,
    onClearClick: (() -> Unit)? = null
) {
    val colors = LocalLedgerColors.current
    val isShowingPlaceholder = value.isEmpty() && placeholder.isNotEmpty()
    val displayValue = value.ifEmpty { placeholder }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onPickClick)
    ) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            enabled = false,
            readOnly = true,
            singleLine = true,
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onClearClick != null) {
                        IconButton(onClick = onClearClick) {
                            Icon(Icons.Rounded.Close, contentDescription = clearDateDesc)
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = label,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = if (isShowingPlaceholder) colors.textMuted else colors.textPrimary,
                disabledBorderColor = colors.inputBorder,
                disabledLabelColor = colors.textSecondary,
                disabledPlaceholderColor = colors.textMuted,
                disabledTrailingIconColor = colors.textSecondary
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
