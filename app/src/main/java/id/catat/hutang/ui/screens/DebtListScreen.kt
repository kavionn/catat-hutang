package id.catat.hutang.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.DebtSortOption
import id.catat.hutang.ui.DebtStatusFilter
import id.catat.hutang.ui.LedgerTypeFilter
import id.catat.hutang.ui.LedgerViewMode
import id.catat.hutang.ui.ListFilterState
import id.catat.hutang.ui.PersonSummary
import id.catat.hutang.ui.components.DebtProgressBar
import id.catat.hutang.ui.components.DebtRecordCard
import id.catat.hutang.ui.components.EmptyLedgerState
import id.catat.hutang.ui.components.PersonInitialAvatar
import id.catat.hutang.ui.components.StatusTag
import id.catat.hutang.ui.components.TourAnchor
import id.catat.hutang.ui.components.tourAnchor
import id.catat.hutang.ui.i18n.AppStrings
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.FormatUtils

private val StatusToggleChips = listOf(
    DebtStatusFilter.ACTIVE,
    DebtStatusFilter.OVERDUE,
    DebtStatusFilter.SETTLED
)

internal fun buildLedgerSummaryText(
    items: List<DebtWithPayments>,
    people: List<PersonSummary>,
    filter: ListFilterState,
    currency: CurrencyOption,
    strings: AppStrings
): String {
    val activeItems = items.filter { !it.effectiveSettled }
    if (filter.viewMode == LedgerViewMode.PEOPLE) {
        if (people.isEmpty()) {
            return when (filter.status) {
                DebtStatusFilter.SETTLED, DebtStatusFilter.OVERDUE -> strings.ledgerEmptyForStatus(filter.status)
                else -> strings.ledgerEmptyNoContacts
            }
        }
        return strings.peopleStatusSummary(
            peopleCount = people.size,
            recordCount = items.size,
            activeCount = activeItems.size,
            status = filter.status
        )
    }

    if (items.isEmpty()) {
        return when (filter.status) {
            DebtStatusFilter.SETTLED, DebtStatusFilter.OVERDUE -> strings.ledgerEmptyForStatus(filter.status)
            else -> when (filter.typeFilter) {
                LedgerTypeFilter.HUTANG -> strings.ledgerEmptyNoDebt
                LedgerTypeFilter.PIUTANG -> strings.ledgerEmptyNoReceivable
                LedgerTypeFilter.ALL -> strings.ledgerEmptyNoActive
            }
        }
    }

    return when (filter.status) {
        DebtStatusFilter.SETTLED -> {
            val settledTotal = items.sumOf { it.debt.amount }
            strings.settledListSummary(FormatUtils.formatMoney(settledTotal, currency), items.size)
        }
        DebtStatusFilter.OVERDUE -> {
            val overdueTotal = items.sumOf { it.remaining }
            strings.overdueListSummary(FormatUtils.formatMoney(overdueTotal, currency), items.size)
        }
        else -> {
            if (activeItems.isEmpty()) {
                val settledTotal = items.sumOf { it.debt.amount }
                strings.settledListSummary(FormatUtils.formatMoney(settledTotal, currency), items.size)
            } else if (filter.typeFilter == LedgerTypeFilter.ALL) {
                val net = activeItems.filter { it.debt.type == DebtType.PIUTANG }.sumOf { it.remaining } -
                    activeItems.filter { it.debt.type == DebtType.HUTANG }.sumOf { it.remaining }
                val netFormatted = if (net > 0L) "+${FormatUtils.formatMoney(net, currency)}"
                else FormatUtils.formatMoney(net, currency)
                strings.netSummary(netFormatted, activeItems.size)
            } else {
                val activeTotal = activeItems.sumOf { it.remaining }
                strings.totalSummary(FormatUtils.formatMoney(activeTotal, currency), activeItems.size)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtListScreen(
    items: List<DebtWithPayments>,
    people: List<PersonSummary>,
    filter: ListFilterState,
    currency: CurrencyOption,
    onFilterChange: ((ListFilterState) -> ListFilterState) -> Unit,
    onAddClick: (DebtType) -> Unit,
    onItemClick: (Long) -> Unit,
    onPersonClick: (String) -> Unit,
    onQuickPay: (DebtWithPayments) -> Unit,
    onToggleSettled: (Long, Boolean) -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteConfirm: (Long) -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    var showSearch by remember { mutableStateOf(filter.query.isNotBlank()) }
    var showSortSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<DebtWithPayments?>(null) }

    val defaultAddType = when (filter.typeFilter) {
        LedgerTypeFilter.PIUTANG -> DebtType.PIUTANG
        else -> DebtType.HUTANG
    }

    val isSortCustom = filter.sort != DebtSortOption.NEWEST
    val hasActiveFilters = filter.query.isNotBlank() ||
        filter.status != DebtStatusFilter.ALL ||
        filter.typeFilter != LedgerTypeFilter.ALL ||
        isSortCustom

    val summaryText = remember(items, people, filter, currency, strings) {
        buildLedgerSummaryText(
            items = items,
            people = people,
            filter = filter,
            currency = currency,
            strings = strings
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = colors.card,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 6.dp, bottom = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.ledgerTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch && filter.query.isNotEmpty()) {
                                    onFilterChange { it.copy(query = "") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = if (showSearch) strings.ledgerSearchClose else strings.ledgerSearchOpen,
                                tint = if (showSearch || filter.query.isNotBlank()) colors.primary else colors.textSecondary
                            )
                        }
                        IconButton(onClick = { showSortSheet = true }) {
                            val sortDesc = if (isSortCustom) {
                                "${strings.ledgerSortAction}: ${strings.sortOptionLabel(filter.sort)}"
                            } else {
                                strings.ledgerSortAction
                            }
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = sortDesc,
                                    tint = if (isSortCustom) colors.primary else colors.textSecondary
                                )
                                if (isSortCustom) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(colors.primary)
                                    )
                                }
                            }
                        }
                        ViewModeSegmentedToggle(
                            mode = filter.viewMode,
                            onModeChange = { nextMode -> onFilterChange { it.copy(viewMode = nextMode) } },
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .tourAnchor(TourAnchor.LEDGER_VIEW_TOGGLE)
                        )
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = filter.query,
                            onValueChange = { q -> onFilterChange { it.copy(query = q) } },
                            placeholder = { Text(strings.ledgerSearchPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (filter.query.isNotEmpty()) {
                                    IconButton(onClick = { onFilterChange { it.copy(query = "") } }) {
                                        Icon(Icons.Rounded.Close, contentDescription = strings.ledgerClearSearch)
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.inputBorder,
                                cursorColor = colors.primary,
                                focusedLeadingIconColor = colors.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    TypeSegmentedBar(
                        selected = filter.typeFilter,
                        onSelect = { nextType -> onFilterChange { it.copy(typeFilter = nextType) } },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(StatusToggleChips) { statusOption ->
                            val selected = filter.status == statusOption
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onFilterChange { current ->
                                        val nextStatus = if (current.status == statusOption) {
                                            DebtStatusFilter.ALL
                                        } else {
                                            statusOption
                                        }
                                        current.copy(status = nextStatus)
                                    }
                                },
                                label = {
                                    Text(
                                        text = strings.statusFilterLabel(statusOption),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = colors.card,
                                    labelColor = colors.textSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.inputBorder,
                                    selectedBorderColor = colors.primary
                                )
                            )
                        }

                        if (isSortCustom) {
                            item(key = "active_sort") {
                                AssistChip(
                                    onClick = { showSortSheet = true },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.sortOptionLabel(filter.sort),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    border = BorderStroke(1.dp, colors.primary)
                                )
                            }
                        }

                        if (hasActiveFilters) {
                            item(key = "reset_filters") {
                                AssistChip(
                                    onClick = {
                                        onFilterChange { ListFilterState(viewMode = it.viewMode) }
                                        showSearch = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.ledgerResetFilter,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = colors.card,
                                        labelColor = colors.textSecondary
                                    ),
                                    border = BorderStroke(1.dp, colors.inputBorder)
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.divider)

            val isEmptyList = if (filter.viewMode == LedgerViewMode.PEOPLE) people.isEmpty() else items.isEmpty()
            if (isLoading && isEmptyList) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            modifier = Modifier.semantics {
                                contentDescription = strings.loadingLabel
                            }
                        )
                        Text(
                            text = strings.loadingLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            } else if (isEmptyList) {
                val isFiltered = filter.query.isNotBlank() ||
                    filter.status != DebtStatusFilter.ALL ||
                    filter.typeFilter != LedgerTypeFilter.ALL
                EmptyLedgerState(
                    title = if (isFiltered) strings.ledgerEmptyFilteredTitle else strings.ledgerEmptyDefaultTitle,
                    subtitle = if (isFiltered) {
                        strings.ledgerEmptyFilteredSubtitle
                    } else {
                        strings.ledgerEmptyDefaultSubtitle
                    },
                    actionLabel = if (isFiltered) strings.ledgerResetFilter else strings.ledgerNewRecordCta,
                    onAction = {
                        if (isFiltered) {
                            onFilterChange { ListFilterState(viewMode = it.viewMode) }
                            showSearch = false
                        } else {
                            onAddClick(defaultAddType)
                        }
                    },
                    iconTint = colors.primary,
                    actionContainerColor = colors.primary,
                    actionContentColor = colors.onPrimary,
                    modifier = Modifier.weight(1f)
                )
            } else if (filter.viewMode == LedgerViewMode.PEOPLE) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(people, key = { it.personKey }) { person ->
                        PersonSummaryCard(
                            person = person,
                            typeFilter = filter.typeFilter,
                            statusFilter = filter.status,
                            currency = currency,
                            onClick = { onPersonClick(person.personKey) },
                            onOpenRecord = onItemClick,
                            onQuickPay = onQuickPay,
                            onToggleSettled = onToggleSettled,
                            onEditRecord = onEditClick,
                            onDeleteRecord = { pendingDelete = it }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.debt.id }) { item ->
                        DebtRecordCard(
                            item = item,
                            currency = currency,
                            showTypeBadge = filter.typeFilter == LedgerTypeFilter.ALL,
                            onClick = { onItemClick(item.debt.id) },
                            onQuickPay = { onQuickPay(item) },
                            onToggleSettled = { onToggleSettled(item.debt.id, !item.effectiveSettled) },
                            onEdit = { onEditClick(item.debt.id) },
                            onDelete = { pendingDelete = item }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { onAddClick(defaultAddType) },
            shape = RoundedCornerShape(16.dp),
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.ledgerNewRecordCta
            )
        }
    }

    if (showSortSheet) {
        val sortSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            sheetState = sortSheetState,
            containerColor = colors.sheetSurface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.cardBorder) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.ledgerSortSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    DebtSortOption.entries.forEach { option ->
                        val selected = filter.sort == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        onFilterChange { it.copy(sort = option) }
                                        showSortSheet = false
                                    },
                                    role = Role.RadioButton
                                )
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colors.primary,
                                    unselectedColor = colors.textMuted
                                )
                            )
                            Spacer(modifier = Modifier.size(12.dp))
                            Text(
                                text = strings.sortOptionLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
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
                Text(strings.deleteRecordBody(target.debt.personName))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteConfirm(target.debt.id)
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

@Composable
private fun TypeSegmentedBar(
    selected: LedgerTypeFilter,
    onSelect: (LedgerTypeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val isDark = colors.canvas.red < 0.2f
    val trackColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLowest else colors.surfaceElevated
    val activePillColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else colors.card

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = trackColor,
            border = BorderStroke(1.dp, colors.inputBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {}
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LedgerTypeFilter.entries.forEach { option ->
                val isSelected = selected == option
                val textColor = when {
                    !isSelected -> colors.textSecondary
                    option == LedgerTypeFilter.HUTANG -> colors.hutangFg
                    option == LedgerTypeFilter.PIUTANG -> colors.piutangFg
                    else -> colors.textPrimary
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(option) }
                        )
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) activePillColor else Color.Transparent,
                        border = if (isSelected) BorderStroke(1.dp, colors.inputBorder) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = strings.typeFilterLabel(option),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewModeSegmentedToggle(
    mode: LedgerViewMode,
    onModeChange: (LedgerViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val isDark = colors.canvas.red < 0.2f
    val trackColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLowest else colors.surfaceElevated
    val activePillColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else colors.card
    val peopleSelected = mode == LedgerViewMode.PEOPLE
    val peopleDesc = strings.viewModeLabel(LedgerViewMode.PEOPLE)
    val listDesc = strings.viewModeLabel(LedgerViewMode.TRANSACTIONS)

    Box(
        modifier = modifier.heightIn(min = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = trackColor,
            border = BorderStroke(1.dp, colors.inputBorder),
            modifier = Modifier
                .width(92.dp)
                .height(40.dp)
        ) {}
        Row(
            modifier = Modifier
                .selectableGroup()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 44.dp)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = peopleSelected,
                        role = Role.Tab,
                        onClick = { onModeChange(LedgerViewMode.PEOPLE) }
                    )
                    .semantics { contentDescription = peopleDesc }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (peopleSelected) activePillColor else Color.Transparent,
                    border = if (peopleSelected) BorderStroke(1.dp, colors.inputBorder) else null,
                    modifier = Modifier
                        .width(42.dp)
                        .height(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = if (peopleSelected) colors.primary else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .widthIn(min = 44.dp)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = !peopleSelected,
                        role = Role.Tab,
                        onClick = { onModeChange(LedgerViewMode.TRANSACTIONS) }
                    )
                    .semantics { contentDescription = listDesc }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (!peopleSelected) activePillColor else Color.Transparent,
                    border = if (!peopleSelected) BorderStroke(1.dp, colors.inputBorder) else null,
                    modifier = Modifier
                        .width(42.dp)
                        .height(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = null,
                            tint = if (!peopleSelected) colors.primary else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonSummaryCard(
    person: PersonSummary,
    typeFilter: LedgerTypeFilter,
    statusFilter: DebtStatusFilter,
    currency: CurrencyOption,
    onClick: () -> Unit,
    onOpenRecord: (Long) -> Unit,
    onQuickPay: (DebtWithPayments) -> Unit,
    onToggleSettled: (Long, Boolean) -> Unit,
    onEditRecord: (Long) -> Unit,
    onDeleteRecord: (DebtWithPayments) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val todayStart = remember { FormatUtils.startOfDayMillis() }

    if (person.records.size == 1) {
        SingleRecordPersonCard(
            person = person,
            record = person.records.first(),
            currency = currency,
            todayStart = todayStart,
            onOpenContact = onClick,
            onOpenRecord = onOpenRecord,
            onQuickPay = onQuickPay,
            onToggleSettled = onToggleSettled,
            onEditRecord = onEditRecord,
            onDeleteRecord = onDeleteRecord,
            modifier = modifier
        )
        return
    }

    val avatarBg = when {
        typeFilter == LedgerTypeFilter.HUTANG -> colors.hutangBg
        typeFilter == LedgerTypeFilter.PIUTANG -> colors.piutangBg
        person.netPosition < 0L -> colors.hutangBg
        person.netPosition > 0L -> colors.piutangBg
        else -> colors.surfaceElevated
    }
    val avatarFg = when {
        typeFilter == LedgerTypeFilter.HUTANG -> colors.hutangFg
        typeFilter == LedgerTypeFilter.PIUTANG -> colors.piutangFg
        person.netPosition < 0L -> colors.hutangFg
        person.netPosition > 0L -> colors.piutangFg
        else -> colors.textPrimary
    }
    val showBothBuckets = typeFilter == LedgerTypeFilter.ALL &&
        (person.activeHutangCount > 0 && person.activePiutangCount > 0)
    val previewRecords = remember(person.records) { person.records.take(3) }
    val hiddenCount = (person.records.size - previewRecords.size).coerceAtLeast(0)
    val subtitleText = if (statusFilter == DebtStatusFilter.SETTLED) {
        strings.personFilteredSettledSubtitle(person.totalRecords, person.phoneNumber)
    } else {
        strings.personRecordsSubtitle(
            total = person.totalRecords,
            active = person.activeCount,
            phone = person.phoneNumber
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonInitialAvatar(
                    name = person.displayName,
                    bg = avatarBg,
                    fg = avatarFg,
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = person.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.divider)
            Spacer(modifier = Modifier.height(10.dp))

            if (showBothBuckets) {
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
                            color = colors.piutangFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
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
                            color = colors.hutangFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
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
            } else {
                val isHutangFocus = typeFilter == LedgerTypeFilter.HUTANG ||
                    (typeFilter == LedgerTypeFilter.ALL && person.activeHutangTotal > 0L && person.activePiutangTotal == 0L)
                val settledTotal = remember(person.records) { person.records.sumOf { it.debt.amount } }
                val singleLabel = when {
                    person.activeCount == 0 -> strings.totalSettledBucket(person.totalRecords)
                    isHutangFocus -> strings.totalActiveDebt(person.activeHutangCount)
                    else -> strings.totalActiveReceivable(person.activePiutangCount)
                }
                val singleValue = when {
                    person.activeCount == 0 -> FormatUtils.formatMoney(settledTotal, currency)
                    isHutangFocus -> FormatUtils.formatMoney(person.activeHutangTotal, currency)
                    else -> FormatUtils.formatMoney(person.activePiutangTotal, currency)
                }
                val singleLabelColor = when {
                    person.activeCount == 0 -> colors.dibayarFg
                    isHutangFocus -> colors.hutangFg
                    else -> colors.piutangFg
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = singleLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = singleLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = singleValue,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (person.activeCount == 0) colors.dibayarFg else colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (previewRecords.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.divider)
                Spacer(modifier = Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    previewRecords.forEach { rec ->
                        val debt = rec.debt
                        val typeWord = strings.typeWord(debt.type)
                        val showTypePrefix = showBothBuckets || typeFilter == LedgerTypeFilter.ALL
                        val isOverdue = rec.isOverdue(todayStart)
                        val itemTitle = debt.description.ifBlank {
                            FormatUtils.formatShortDate(debt.createdAtMillis, strings.dateLocale)
                        }
                        val dueLine = debt.dueDateMillis?.takeIf { !rec.effectiveSettled }?.let { dueMillis ->
                            strings.duePrefix(FormatUtils.formatShortDate(dueMillis, strings.dateLocale))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenRecord(debt.id) }
                                .heightIn(min = 44.dp)
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (showTypePrefix) {
                                Text(
                                    text = typeWord,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.accentContent(debt.type),
                                    maxLines = 1
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = itemTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (dueLine != null) {
                                    Text(
                                        text = dueLine,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOverdue) colors.sisaFg else colors.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = if (rec.effectiveSettled) strings.settled else FormatUtils.formatMoney(rec.remaining, currency),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (rec.effectiveSettled) colors.dibayarFg else colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (hiddenCount > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.moreRecordsHint(hiddenCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SingleRecordPersonCard(
    person: PersonSummary,
    record: DebtWithPayments,
    currency: CurrencyOption,
    todayStart: Long,
    onOpenContact: () -> Unit,
    onOpenRecord: (Long) -> Unit,
    onQuickPay: (DebtWithPayments) -> Unit,
    onToggleSettled: (Long, Boolean) -> Unit,
    onEditRecord: (Long) -> Unit,
    onDeleteRecord: (DebtWithPayments) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val debt = record.debt
    val isOverdue = record.isOverdue(todayStart)
    val isDueSoon = record.isDueSoon(todayStart, withinDays = 3)
    var menuExpanded by remember { mutableStateOf(false) }

    val createdDate = FormatUtils.formatShortDate(debt.createdAtMillis, strings.dateLocale)
    val subtitleLine = buildString {
        if (debt.description.isNotBlank()) {
            append(debt.description)
            append(" · ")
            append(createdDate)
        } else {
            append(strings.typeWord(debt.type))
            append(" · ")
            append(createdDate)
        }
        if (person.phoneNumber.isNotBlank()) {
            append(" · ")
            append(person.phoneNumber)
        }
    }

    val amountLabel = when {
        record.effectiveSettled -> strings.cardTotalSettled
        debt.type == DebtType.HUTANG -> strings.cardRemainingDebt
        else -> strings.cardRemainingReceivable
    }
    val amountLabelColor = when {
        record.effectiveSettled -> colors.dibayarFg
        else -> colors.accentContent(debt.type)
    }
    val displayAmount = if (record.effectiveSettled) debt.amount else record.remaining
    val displayAmountColor = when {
        record.effectiveSettled -> colors.dibayarFg
        isOverdue -> colors.sisaFg
        else -> colors.textPrimary
    }
    val dueLine = debt.dueDateMillis?.takeIf { !record.effectiveSettled }?.let { dueMillis ->
        strings.duePrefix(FormatUtils.formatShortDate(dueMillis, strings.dateLocale))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenContact),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonInitialAvatar(
                    name = person.displayName,
                    bg = colors.accentContainer(debt.type),
                    fg = colors.accentContent(debt.type),
                    size = 40.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = person.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (record.effectiveSettled) {
                            StatusTag(
                                text = strings.settled,
                                bg = colors.dibayarBg,
                                fg = colors.dibayarFg,
                                icon = Icons.Rounded.CheckCircle
                            )
                        } else if (isOverdue) {
                            StatusTag(
                                text = strings.overdue,
                                bg = colors.sisaBg,
                                fg = colors.sisaFg,
                                icon = Icons.Rounded.EventBusy
                            )
                        } else if (isDueSoon) {
                            StatusTag(
                                text = strings.dueSoon,
                                bg = colors.surfaceElevated,
                                fg = colors.textPrimary,
                                icon = Icons.Rounded.NotificationsActive
                            )
                        }
                    }
                    Text(
                        text = subtitleLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "${strings.detailRecordOptions} ${person.displayName}",
                            tint = colors.textSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = colors.sheetSurface
                    ) {
                        if (!record.effectiveSettled) {
                            DropdownMenuItem(
                                text = { Text(strings.cardAddInstallment) },
                                leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onQuickPay(record)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(if (record.effectiveSettled) strings.cardMarkUnsettled else strings.cardMarkSettled) },
                            leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onToggleSettled(debt.id, !record.effectiveSettled)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.openRecordDetailAction()) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenRecord(debt.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.openContactSummaryAction()) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenContact()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.cardEditRecord) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEditRecord(debt.id)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.delete, color = colors.sisaFg) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.sisaFg) },
                            onClick = {
                                menuExpanded = false
                                onDeleteRecord(record)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                color = colors.divider,
                modifier = Modifier.padding(end = 8.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = amountLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = amountLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (dueLine != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dueLine,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOverdue) colors.sisaFg else colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.size(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatMoney(displayAmount, currency),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = displayAmountColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record.totalPaid > 0L && !record.effectiveSettled) {
                        Text(
                            text = strings.paidInline(FormatUtils.formatMoney(record.totalPaid, currency)),
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (record.totalPaid > 0L && !record.effectiveSettled) {
                Spacer(modifier = Modifier.height(8.dp))
                DebtProgressBar(
                    progress = record.progress,
                    fillColor = colors.accentContent(debt.type),
                    showPercentLabel = true,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}
