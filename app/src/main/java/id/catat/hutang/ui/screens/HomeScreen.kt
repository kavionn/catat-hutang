package id.catat.hutang.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.HomeSummary
import id.catat.hutang.ui.LedgerTypeFilter
import id.catat.hutang.ui.components.PersonInitialAvatar
import id.catat.hutang.ui.components.StatusTag
import id.catat.hutang.ui.components.TourAnchor
import id.catat.hutang.ui.components.tourAnchor
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LocalLedgerColors
import id.catat.hutang.util.FormatUtils

@Composable
fun HomeScreen(
    summary: HomeSummary,
    currency: CurrencyOption,
    isLoading: Boolean = false,
    onOpenLedger: (LedgerTypeFilter) -> Unit,
    onOpenUpcoming: () -> Unit = { onOpenLedger(LedgerTypeFilter.ALL) },
    onAddDebt: (DebtType) -> Unit,
    onOpenDetail: (Long) -> Unit,
    scrollToTopTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val todayStart = summary.todayStartMillis
    val listState = rememberLazyListState()

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > 0) {
            listState.scrollToItem(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 2.dp)
                ) {
                    Text(
                        text = strings.homeGreeting(summary.currentHourOfDay),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (summary.activeTotalCount == 0) {
                            strings.homeNoActiveSummary
                        } else {
                            strings.activeRecordsCount(summary.activeTotalCount)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
            }

            item {
                HeroBalanceCard(
                    summary = summary,
                    currency = currency,
                    onOpenPiutang = { onOpenLedger(LedgerTypeFilter.PIUTANG) },
                    onOpenHutang = { onOpenLedger(LedgerTypeFilter.HUTANG) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (!isLoading && summary.hasAnyRecords) {
                item {
                    HomeQuickAddRow(
                        onAddDebt = { onAddDebt(DebtType.HUTANG) },
                        onAddReceivable = { onAddDebt(DebtType.PIUTANG) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .tourAnchor(TourAnchor.HOME_ADD_BUTTON)
                    )
                }
            }

            if (summary.upcomingItems.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SectionHeaderRow(
                            title = strings.homeUpcomingTitle,
                            actionLabel = strings.homeSeeAll,
                            onAction = onOpenUpcoming
                        )
                        GroupedCompactRecordList(
                            items = summary.upcomingItems,
                            currency = currency,
                            todayStart = todayStart,
                            onOpenDetail = onOpenDetail
                        )
                    }
                }
            }

            if (summary.recentItems.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SectionHeaderRow(
                            title = strings.homeRecentTitle,
                            actionLabel = strings.homeOpenLedger,
                            onAction = { onOpenLedger(LedgerTypeFilter.ALL) }
                        )
                        GroupedCompactRecordList(
                            items = summary.recentItems,
                            currency = currency,
                            todayStart = todayStart,
                            onOpenDetail = onOpenDetail
                        )
                    }
                }
            } else if (!isLoading && !summary.hasAnyRecords) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = strings.homeEmptyTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.homeEmptySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tourAnchor(TourAnchor.HOME_ADD_BUTTON),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onAddDebt(DebtType.HUTANG) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    border = BorderStroke(1.dp, colors.inputBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = colors.textPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = strings.homeAddDebt,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onAddDebt(DebtType.PIUTANG) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = strings.homeAddReceivable,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
private fun HomeQuickAddRow(
    onAddDebt: () -> Unit,
    onAddReceivable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HomeQuickAddButton(
            label = strings.homeAddDebt,
            icon = Icons.Rounded.ArrowDownward,
            badgeBg = colors.hutangBg,
            badgeFg = colors.hutangFg,
            onClick = onAddDebt,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        HomeQuickAddButton(
            label = strings.homeAddReceivable,
            icon = Icons.Rounded.ArrowUpward,
            badgeBg = colors.piutangBg,
            badgeFg = colors.piutangFg,
            onClick = onAddReceivable,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun HomeQuickAddButton(
    label: String,
    icon: ImageVector,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroBalanceCard(
    summary: HomeSummary,
    currency: CurrencyOption,
    onOpenPiutang: () -> Unit,
    onOpenHutang: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val net = summary.netPosition
    val formattedNet = when {
        net > 0L -> "+${FormatUtils.formatMoney(net, currency)}"
        else -> FormatUtils.formatMoney(net, currency)
    }
    val showRatioBar = summary.activePiutangTotal > 0L && summary.activeHutangTotal > 0L
    val totalExposure = summary.activePiutangTotal + summary.activeHutangTotal
    val piutangRatio = if (showRatioBar && totalExposure > 0L) {
        (summary.activePiutangTotal.toFloat() / totalExposure.toFloat()).coerceIn(0.05f, 0.95f)
    } else {
        0f
    }
    val hutangRatio = if (showRatioBar && totalExposure > 0L) {
        (1f - piutangRatio).coerceIn(0.05f, 0.95f)
    } else {
        0f
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.homeNetPositionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                if (summary.overdueCount > 0) {
                    StatusTag(
                        text = strings.overdueBadge(summary.overdueCount),
                        bg = colors.sisaBg,
                        fg = colors.sisaFg,
                        icon = Icons.Rounded.EventBusy
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formattedNet,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (net < 0L) colors.sisaFg else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (showRatioBar) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.progressTrack),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(piutangRatio)
                            .fillMaxHeight()
                            .background(colors.piutangFg)
                    )
                    Box(
                        modifier = Modifier
                            .weight(hutangRatio)
                            .fillMaxHeight()
                            .background(colors.hutangFg)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.divider)
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .tourAnchor(TourAnchor.HOME_HERO_BREAKDOWN),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroBreakdownColumn(
                    label = strings.receivableBucket(summary.activePiutangCount),
                    amount = FormatUtils.formatMoney(summary.activePiutangTotal, currency),
                    labelColor = colors.piutangFg,
                    onClick = onOpenPiutang,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(colors.divider)
                )
                HeroBreakdownColumn(
                    label = strings.debtBucket(summary.activeHutangCount),
                    amount = FormatUtils.formatMoney(summary.activeHutangTotal, currency),
                    labelColor = colors.hutangFg,
                    onClick = onOpenHutang,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroBreakdownColumn(
    label: String,
    amount: String,
    labelColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .heightIn(min = 52.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        TextButton(
            onClick = onAction,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primary
            )
        }
    }
}

@Composable
private fun GroupedCompactRecordList(
    items: List<DebtWithPayments>,
    currency: CurrencyOption,
    todayStart: Long,
    onOpenDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                CompactRecordRow(
                    item = item,
                    currency = currency,
                    todayStart = todayStart,
                    onClick = { onOpenDetail(item.debt.id) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        color = colors.divider,
                        modifier = Modifier.padding(start = 62.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactRecordRow(
    item: DebtWithPayments,
    currency: CurrencyOption,
    todayStart: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val debt = item.debt
    val overdue = item.isOverdue(todayStart)
    val dueSoon = item.isDueSoon(todayStart, withinDays = 7)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PersonInitialAvatar(
            name = debt.personName,
            bg = colors.accentContainer(debt.type),
            fg = colors.accentContent(debt.type),
            size = 36.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = debt.personName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val infoLine = when {
                overdue && debt.dueDateMillis != null ->
                    strings.dueOverdueLine(FormatUtils.formatShortDate(debt.dueDateMillis, strings.dateLocale))
                dueSoon && debt.dueDateMillis != null ->
                    strings.dueSoonLine(FormatUtils.formatShortDate(debt.dueDateMillis, strings.dateLocale))
                debt.description.isNotBlank() -> debt.description
                else -> strings.recordedDateLine(FormatUtils.formatShortDate(debt.createdAtMillis, strings.dateLocale))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (overdue) {
                    Icon(
                        imageVector = Icons.Rounded.EventBusy,
                        contentDescription = null,
                        tint = colors.sisaFg,
                        modifier = Modifier.size(12.dp)
                    )
                } else if (dueSoon) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = infoLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) colors.sisaFg else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (item.effectiveSettled) strings.settled else FormatUtils.formatMoney(item.remaining, currency),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = when {
                    item.effectiveSettled -> colors.dibayarFg
                    overdue -> colors.sisaFg
                    else -> colors.textPrimary
                },
                maxLines = 1
            )
            Text(
                text = strings.typeWord(debt.type),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = colors.accentContent(debt.type),
                maxLines = 1
            )
        }
    }
}
