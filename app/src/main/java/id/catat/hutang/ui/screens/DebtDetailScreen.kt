package id.catat.hutang.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.DetailUiState
import id.catat.hutang.ui.components.CurrencyVisualTransformation
import id.catat.hutang.ui.components.DebtProgressBar
import id.catat.hutang.ui.components.DebtTypePill
import id.catat.hutang.ui.components.EmptyLedgerState
import id.catat.hutang.ui.components.MetricCellRow
import id.catat.hutang.ui.components.PersonInitialAvatar
import id.catat.hutang.ui.components.ProofImageViewerDialog
import id.catat.hutang.ui.components.StatusTag
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.FormatUtils
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DebtDetailScreen(
    detailState: DetailUiState<DebtWithPayments>,
    currency: CurrencyOption,
    openPaymentSheetImmediately: Boolean,
    onBack: () -> Unit,
    onEditDebt: (Long) -> Unit,
    onToggleSettled: (Long, Boolean) -> Unit,
    onDeleteDebt: (Long) -> Unit,
    onSavePayment: (
        editingPayment: PaymentEntity?,
        debtId: Long,
        amount: Long,
        paidAtMillis: Long,
        paymentMethod: String,
        note: String,
        proofImagePath: String?
    ) -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit,
    onImportProofImage: suspend (Uri) -> String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    if (detailState !is DetailUiState.Ready) {
        Scaffold(
            modifier = modifier,
            containerColor = colors.canvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.card,
                        titleContentColor = colors.textPrimary
                    ),
                    title = { Text(strings.detailTitleFallback) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.back,
                                tint = colors.textPrimary
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (detailState is DetailUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier.semantics {
                            contentDescription = strings.loadingLabel
                        }
                    )
                }
            } else {
                EmptyLedgerState(
                    title = strings.detailNotFoundTitle,
                    subtitle = strings.detailNotFoundSubtitle,
                    actionLabel = strings.back,
                    onAction = onBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
        return
    }

    val detail = detailState.data
    val debt = detail.debt
    val accentFg = colors.accentContent(debt.type)
    val sortedPayments = remember(detail.payments) {
        detail.payments.sortedWith(
            compareByDescending<PaymentEntity> { it.paidAtMillis }.thenByDescending { it.id }
        )
    }
    val hasProofFile = remember(debt.proofImagePath) {
        !debt.proofImagePath.isNullOrBlank() && File(debt.proofImagePath).exists()
    }

    var menuExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var viewingImagePath by remember { mutableStateOf<String?>(null) }
    var showPaymentSheet by remember { mutableStateOf(openPaymentSheetImmediately) }
    var editingPayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var pendingDeletePayment by remember { mutableStateOf<PaymentEntity?>(null) }

    val shareSummary: () -> Unit = {
        val text = strings.shareSummaryText(
            type = debt.type,
            code = debt.code,
            personName = debt.personName,
            amountFormatted = FormatUtils.formatMoney(debt.amount, currency),
            paidFormatted = FormatUtils.formatMoney(detail.totalPaid, currency),
            remainingFormatted = FormatUtils.formatMoney(detail.remaining, currency),
            isSettled = detail.effectiveSettled,
            dueDateFormatted = debt.dueDateMillis?.let { FormatUtils.formatDate(it, strings.dateLocale) },
            description = debt.description
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, strings.detailShareChooser))
    }

    val dialContact: (String) -> Unit = { phone ->
        runCatching {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone.trim())}"))
            context.startActivity(dialIntent)
        }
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
                            text = debt.code,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.back,
                                tint = colors.textPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = shareSummary) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = strings.detailShareSummary,
                                tint = colors.textSecondary
                            )
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = strings.detailRecordOptions,
                                    tint = colors.textSecondary
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = colors.sheetSurface
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.cardEditRecord) },
                                    leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onEditDebt(debt.id)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (detail.effectiveSettled) strings.cardMarkUnsettled else strings.cardMarkSettled) },
                                    leadingIcon = { Icon(Icons.Rounded.CheckCircle, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleSettled(debt.id, !detail.effectiveSettled)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.detailDeleteRecord, color = colors.sisaFg) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = colors.sisaFg) },
                                    onClick = {
                                        menuExpanded = false
                                        showDeleteDialog = true
                                    }
                                )
                            }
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
                ) {
                    HorizontalDivider(color = colors.divider)
                    Button(
                        onClick = {
                            editingPayment = null
                            showPaymentSheet = true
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
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.detailAddPaymentFab,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val todayStart = remember { FormatUtils.startOfDayMillis() }
        val isOverdue = detail.isOverdue(todayStart)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = colors.card,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PersonInitialAvatar(
                                name = debt.personName,
                                bg = colors.accentContainer(debt.type),
                                fg = colors.accentContent(debt.type),
                                size = 42.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = debt.personName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                    DebtTypePill(
                                        type = debt.type,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                    if (detail.effectiveSettled) {
                                        StatusTag(
                                            text = strings.settled,
                                            bg = colors.dibayarBg,
                                            fg = colors.dibayarFg,
                                            icon = Icons.Rounded.CheckCircle,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                    } else if (isOverdue) {
                                        StatusTag(
                                            text = strings.overdue,
                                            bg = colors.sisaBg,
                                            fg = colors.sisaFg,
                                            icon = Icons.Rounded.EventBusy,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )
                                    }
                                }
                                if (debt.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = debt.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = null,
                                            tint = colors.textMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = FormatUtils.formatShortDate(debt.createdAtMillis, strings.dateLocale),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted
                                        )
                                    }
                                    if (debt.dueDateMillis != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = null,
                                                tint = if (isOverdue) colors.sisaFg else accentFg,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = strings.duePrefix(
                                                    FormatUtils.formatShortDate(debt.dueDateMillis, strings.dateLocale)
                                                ),
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = if (isOverdue) colors.sisaFg else colors.textSecondary
                                            )
                                        }
                                    }
                                    if (debt.phoneNumber.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable(role = Role.Button) { dialContact(debt.phoneNumber) }
                                                .padding(vertical = 2.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Phone,
                                                contentDescription = strings.detailContactDialDesc,
                                                tint = colors.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = debt.phoneNumber,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = colors.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        MetricCellRow(
                            amount = debt.amount,
                            paid = detail.totalPaid,
                            remaining = detail.remaining,
                            currency = currency,
                            isOverdue = isOverdue,
                            isSettled = detail.effectiveSettled
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val progressValue = if (detail.effectiveSettled) 1f else detail.progress
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.detailProgressLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            Text(
                                text = if (detail.effectiveSettled) strings.settled else "${(progressValue * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (detail.effectiveSettled) colors.dibayarFg else colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        DebtProgressBar(
                            progress = progressValue,
                            fillColor = if (detail.effectiveSettled) colors.dibayarFg else colors.primary
                        )

                        if (hasProofFile && debt.proofImagePath != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = colors.divider)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewingImagePath = debt.proofImagePath }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = File(debt.proofImagePath),
                                    contentDescription = strings.detailProofTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.detailProofTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = strings.detailProofSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = colors.primary
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = colors.divider)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.detailPaymentHistoryTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = strings.paymentTimes(sortedPayments.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted
                    )
                }
            }

            if (sortedPayments.isEmpty()) {
                item {
                    EmptyLedgerState(
                        title = strings.detailNoPaymentsTitle,
                        subtitle = strings.detailNoPaymentsSubtitle,
                        iconTint = colors.textSecondary,
                        verticalPadding = 6.dp
                    )
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            sortedPayments.forEachIndexed { index, payment ->
                                PaymentHistoryRow(
                                    payment = payment,
                                    currency = currency,
                                    onEdit = {
                                        editingPayment = payment
                                        showPaymentSheet = true
                                    },
                                    onDelete = { pendingDeletePayment = payment },
                                    onViewImage = { viewingImagePath = it }
                                )
                                if (index < sortedPayments.lastIndex) {
                                    HorizontalDivider(
                                        color = colors.divider,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentSheet) {
        PaymentEntrySheet(
            editing = editingPayment,
            remainingAmount = detail.remaining,
            currency = currency,
            onDismiss = {
                showPaymentSheet = false
                editingPayment = null
            },
            onImportProofImage = onImportProofImage,
            onSave = { amount, paidAt, method, note, imagePath ->
                onSavePayment(editingPayment, debt.id, amount, paidAt, method, note, imagePath)
                showPaymentSheet = false
                editingPayment = null
            }
        )
    }

    viewingImagePath?.let { path ->
        ProofImageViewerDialog(
            imagePath = path,
            onDismiss = { viewingImagePath = null }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.ledgerDeleteTitle) },
            text = { Text(strings.deleteRecordBody(debt.personName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteDebt(debt.id)
                    }
                ) { Text(strings.delete, color = colors.sisaFg) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }

    pendingDeletePayment?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeletePayment = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.detailDeletePaymentTitle) },
            text = {
                Text(strings.deletePaymentBody(FormatUtils.formatMoney(target.amount, currency)))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePayment(target)
                        pendingDeletePayment = null
                    }
                ) { Text(strings.delete, color = colors.sisaFg) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePayment = null }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PaymentHistoryRow(
    payment: PaymentEntity,
    currency: CurrencyOption,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewImage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val hasProof = remember(payment.proofImagePath) {
        !payment.proofImagePath.isNullOrBlank() && File(payment.proofImagePath).exists()
    }
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = FormatUtils.formatMoney(payment.amount, currency),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                val metaText = buildString {
                    append(FormatUtils.formatShortDate(payment.paidAtMillis, strings.dateLocale))
                    if (payment.paymentMethod.isNotBlank()) {
                        append(" · ")
                        append(payment.paymentMethod)
                    }
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = strings.detailPaymentOptions,
                        tint = colors.textSecondary
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = colors.sheetSurface
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.detailEditPayment) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.delete, color = colors.sisaFg) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = colors.sisaFg) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }

        if (payment.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = payment.note,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.padding(end = 10.dp)
            )
        }

        if (hasProof && payment.proofImagePath != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button) { onViewImage(payment.proofImagePath) }
                    .heightIn(min = 40.dp)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = strings.detailViewProof,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PaymentEntrySheet(
    editing: PaymentEntity?,
    remainingAmount: Long,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onImportProofImage: suspend (Uri) -> String?,
    onSave: (Long, Long, String, String, String?) -> Unit
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.primary,
        focusedLabelColor = colors.primary,
        unfocusedBorderColor = colors.inputBorder,
        cursorColor = colors.primary
    )
    val scope = rememberCoroutineScope()
    var amountText by remember {
        mutableStateOf(
            editing?.amount?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var paidAtMillis by remember { mutableLongStateOf(editing?.paidAtMillis ?: System.currentTimeMillis()) }
    var methodText by remember { mutableStateOf(editing?.paymentMethod ?: strings.defaultPaymentMethod) }
    var noteText by remember { mutableStateOf(editing?.note ?: "") }
    var proofPath by remember { mutableStateOf(editing?.proofImagePath) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val quickMethods = strings.quickPaymentMethods
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copied = onImportProofImage(uri)
                if (copied != null) proofPath = copied
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.inputBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (editing == null) strings.detailPaymentSheetNew else strings.detailPaymentSheetEdit,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                if (editing == null && remainingAmount > 0L && amountText != remainingAmount.toString()) {
                    TextButton(
                        onClick = {
                            amountText = remainingAmount.toString()
                            errorText = null
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Text(
                            text = strings.fillRemainingLabel(FormatUtils.formatMoney(remainingAmount, currency)),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.primary
                        )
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
                    errorText = null
                },
                label = { Text(strings.paymentAmountLabel(currency.symbol)) },
                prefix = { Text("${currency.symbol} ") },
                singleLine = true,
                visualTransformation = currencyVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                isError = errorText != null,
                supportingText = errorText?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showDatePicker = true }
            ) {
                OutlinedTextField(
                    value = FormatUtils.formatDate(paidAtMillis, strings.dateLocale),
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    label = { Text(strings.detailPaymentDateLabel) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = strings.detailPaymentDatePickDesc
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = colors.textPrimary,
                        disabledBorderColor = colors.inputBorder,
                        disabledLabelColor = colors.textSecondary,
                        disabledTrailingIconColor = colors.textSecondary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(quickMethods) { preset ->
                    val selected = methodText.equals(preset, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { methodText = preset },
                        label = {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary,
                            containerColor = colors.sheetSurface,
                            labelColor = colors.textSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.inputBorder,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            OutlinedTextField(
                value = methodText,
                onValueChange = { methodText = it },
                label = { Text(strings.detailPaymentMethodLabel) },
                placeholder = { Text(strings.detailPaymentMethodPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text(strings.detailPaymentNoteLabel) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (proofPath == null) strings.detailAttachProof else strings.detailChangeProof,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary
                    )
                }
                if (proofPath != null) {
                    IconButton(onClick = { proofPath = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.detailRemoveProof)
                    }
                }
            }

            Button(
                onClick = {
                    val parsed = FormatUtils.parseAmount(amountText)
                    if (parsed == null || parsed <= 0L) {
                        errorText = strings.detailPaymentAmountError
                        return@Button
                    }
                    onSave(parsed, paidAtMillis, methodText.ifBlank { strings.defaultPaymentMethod }, noteText, proofPath)
                },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
            ) {
                Text(strings.detailSavePayment, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = paidAtMillis)
        val pickerColors = DatePickerDefaults.colors(
            containerColor = colors.dialogSurface,
            selectedDayContainerColor = colors.primary,
            selectedDayContentColor = colors.onPrimary,
            todayDateBorderColor = colors.primary,
            todayContentColor = colors.primary,
            selectedYearContainerColor = colors.primary,
            selectedYearContentColor = colors.onPrimary
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = pickerColors,
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { paidAtMillis = it }
                        showDatePicker = false
                    }
                ) { Text(strings.choose, color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = state, colors = pickerColors)
        }
    }
}
