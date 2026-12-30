package id.catat.hutang.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.DetailUiState
import id.catat.hutang.ui.LedgerTypeFilter
import id.catat.hutang.ui.PersonSummary
import id.catat.hutang.ui.components.DebtRecordCard
import id.catat.hutang.ui.components.EmptyLedgerState
import id.catat.hutang.ui.components.PersonInitialAvatar
import id.catat.hutang.ui.components.StatusTag
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    personState: DetailUiState<PersonSummary>,
    currency: CurrencyOption,
    onBack: () -> Unit,
    onAddForPerson: (DebtType, String, String) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onQuickPay: (DebtWithPayments) -> Unit,
    onToggleSettled: (Long, Boolean) -> Unit,
    onEditDebt: (Long) -> Unit,
    onDeleteDebt: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var typeFilter by remember { mutableStateOf(LedgerTypeFilter.ALL) }
    var pendingDelete by remember { mutableStateOf<DebtWithPayments?>(null) }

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
                            text = strings.personDetailTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                    }
                )
                HorizontalDivider(color = colors.divider)
            }
        }
    ) { innerPadding ->
        if (personState is DetailUiState.Loading) {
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
            return@Scaffold
        }
        if (personState !is DetailUiState.Ready) {
            EmptyLedgerState(
                title = strings.personNotFoundTitle,
                subtitle = strings.personNotFoundSubtitle,
                actionLabel = strings.back,
                onAction = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            return@Scaffold
        }

        val person = personState.data
        val visibleRecords = remember(person.records, typeFilter) {
            when (typeFilter) {
                LedgerTypeFilter.ALL -> person.records
                LedgerTypeFilter.HUTANG -> person.records.filter { it.debt.type == DebtType.HUTANG }
                LedgerTypeFilter.PIUTANG -> person.records.filter { it.debt.type == DebtType.PIUTANG }
            }
        }
        val hasBothTypes = remember(person.records) {
            person.records.any { it.debt.type == DebtType.HUTANG } &&
                person.records.any { it.debt.type == DebtType.PIUTANG }
        }
        val net = person.netPosition
        val netFormatted = if (net > 0L) "+${FormatUtils.formatMoney(net, currency)}"
        else FormatUtils.formatMoney(net, currency)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(color = colors.card, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PersonInitialAvatar(
                                name = person.displayName,
                                bg = when {
                                    net < 0L -> colors.hutangBg
                                    net > 0L -> colors.piutangBg
                                    else -> colors.surfaceElevated
                                },
                                fg = when {
                                    net < 0L -> colors.hutangFg
                                    net > 0L -> colors.piutangFg
                                    else -> colors.textPrimary
                                },
                                size = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = person.displayName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (person.overdueCount > 0) {
                                        StatusTag(
                                            text = strings.overdueShortBadge(person.overdueCount),
                                            bg = colors.sisaBg,
                                            fg = colors.sisaFg,
                                            icon = Icons.Rounded.EventBusy
                                        )
                                    }
                                }
                                if (person.phoneNumber.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(role = Role.Button) { dialContact(person.phoneNumber) }
                                            .padding(vertical = 2.dp),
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
                                            text = person.phoneNumber,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = colors.primary
                                        )
                                    }
                                }
                                Text(
                                    text = strings.personDetailTxSubtitle(person.totalRecords, person.activeCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = colors.divider)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = strings.personNetLabel(person.displayName),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = netFormatted,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (net < 0L) colors.sisaFg else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.activeReceivableBucket(person.activePiutangCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.piutangFg
                                )
                                Text(
                                    text = FormatUtils.formatMoney(person.activePiutangTotal, currency),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(colors.divider)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.activeDebtBucket(person.activeHutangCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.hutangFg
                                )
                                Text(
                                    text = FormatUtils.formatMoney(person.activeHutangTotal, currency),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onAddForPerson(DebtType.HUTANG, person.displayName, person.phoneNumber)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, colors.inputBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colors.card,
                                    contentColor = colors.textPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(strings.debtWord, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = {
                                    onAddForPerson(DebtType.PIUTANG, person.displayName, person.phoneNumber)
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(strings.receivableWord, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                HorizontalDivider(color = colors.divider)
            }

            if (hasBothTypes) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LedgerTypeFilter.entries.forEach { option ->
                            val selected = typeFilter == option
                            FilterChip(
                                selected = selected,
                                onClick = { typeFilter = option },
                                label = { Text(strings.typeFilterLabel(option)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary,
                                    selectedLabelColor = colors.onPrimary,
                                    containerColor = colors.card,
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
                }
            }

            item {
                Text(
                    text = "${strings.personRecordsListPrefix} (${visibleRecords.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            items(visibleRecords, key = { it.debt.id }) { item ->
                DebtRecordCard(
                    item = item,
                    currency = currency,
                    showTypeBadge = true,
                    showAvatar = false,
                    onClick = { onOpenDetail(item.debt.id) },
                    onQuickPay = { onQuickPay(item) },
                    onToggleSettled = { onToggleSettled(item.debt.id, !item.effectiveSettled) },
                    onEdit = { onEditDebt(item.debt.id) },
                    onDelete = { pendingDelete = item },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.dialogSurface,
            title = { Text(strings.ledgerDeleteTitle) },
            text = {
                Text(strings.deletePersonRecordBody(target.debt.code, target.debt.personName))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDebt(target.debt.id)
                        pendingDelete = null
                    }
                ) {
                    Text(strings.delete, color = colors.sisaFg)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            }
        )
    }
}
