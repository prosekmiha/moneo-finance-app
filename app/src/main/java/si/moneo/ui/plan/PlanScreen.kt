package si.moneo.ui.plan

import si.moneo.ui.theme.Radius
import si.moneo.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import si.moneo.ui.components.rememberStagger
import si.moneo.ui.components.staggerItem
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.moneo.data.db.entity.TransactionType
import si.moneo.ui.MainViewModel
import si.moneo.ui.components.IconBadge
import si.moneo.ui.components.SlimProgress
import si.moneo.ui.components.SoftCard
import si.moneo.ui.formatCents
import si.moneo.ui.millisToLocalDate
import si.moneo.ui.monthOutlook
import si.moneo.ui.relativeDayLabel
import si.moneo.ui.theme.Finance
import si.moneo.ui.theme.Spacing
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Zavihek "Načrt": vse, kar se tiče prihodnjega denarja - cilji varčevanja,
 * ponavljajoča plačila in proračuni. Vsaka kartica pokaže glavno številko in odpre podroben zaslon.
 */
@Composable
fun PlanScreen(
    vm: MainViewModel,
    onOpenGoals: () -> Unit,
    onNewGoal: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenBudgets: () -> Unit,
    contentPadding: PaddingValues,
) {
    val goals by vm.goals.collectAsStateWithLifecycle()
    val rules by vm.activeRules.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val overallBudget by vm.overallBudget.collectAsStateWithLifecycle()
    val hidden by vm.hideBalance.collectAsStateWithLifecycle()
    val colors = Finance.colors
    val today = LocalDate.now()
    val outlook = remember(rules) { monthOutlook(rules, today) }
    fun money(cents: Long) = if (hidden) "•••• €" else formatCents(cents)

    val stagger = rememberStagger()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    si.moneo.ui.components.ScrollToTopOnReselect(si.moneo.Routes.PLAN, listState)
    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = Spacing.screen, end = Spacing.screen, bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        stagger.reset()
        staggerItem(stagger) {
            Column(Modifier.statusBarsPadding().padding(top = Spacing.md, bottom = Spacing.sm)) {
                Text(stringResource(R.string.plan), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.plan_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Povzetek: kaj se bo do konca meseca še samodejno zapisalo
        staggerItem(stagger) {
            SoftCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(Radius.xl), contentPadding = PaddingValues(20.dp)) {
                Text(stringResource(R.string.plan_outgoing), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(money(outlook.recurringExpenseCents), style = MaterialTheme.typography.displaySmall)
                if (outlook.recurringIncomeCents > 0) {
                    Spacer(Modifier.height(Spacing.md))
                    Row {
                        Stat(stringResource(R.string.still_coming_in), money(outlook.recurringIncomeCents), colors.income, Modifier.weight(1f))
                    }
                }
            }
        }

        // Cilji varčevanja
        staggerItem(stagger) {
            val saved = goals.sumOf { it.savedCents }
            val target = goals.sumOf { it.goal.targetCents }
            val nearest = goals.filter { !it.reached }.maxByOrNull { it.progress }
            PlanCard(
                Icons.Rounded.Savings, colors.income, stringResource(R.string.savings_goals),
                value = if (goals.isEmpty()) stringResource(R.string.no_goals_yet) else stringResource(R.string.amount_of, money(saved), money(target)),
                detail = when {
                    goals.isEmpty() -> stringResource(R.string.goals_empty_hint)
                    nearest != null -> stringResource(
                        R.string.goals_nearest, pluralStringResource(R.plurals.goals_count, goals.size, goals.size),
                        nearest.goal.emoji, nearest.goal.title, stringResource(R.string.percent, (nearest.progress * 100).roundToInt()),
                    )
                    else -> stringResource(R.string.all_goals_reached)
                },
                progress = if (target > 0) saved.toFloat() / target else null,
                onClick = if (goals.isEmpty()) onNewGoal else onOpenGoals,
            )
        }

        // Ponavljajoča plačila
        staggerItem(stagger) {
            val active = rules.filter { it.enabled }
            val next = active.minByOrNull { it.nextDueDate }
            PlanCard(
                Icons.Rounded.Autorenew, MaterialTheme.colorScheme.primary, stringResource(R.string.recurring_payments),
                value = if (active.isEmpty()) stringResource(R.string.no_rules) else pluralStringResource(R.plurals.rules_count_plural, active.size, active.size),
                detail = when {
                    next != null -> stringResource(
                        R.string.next_recurring, next.title,
                        (if (next.type == TransactionType.INCOME) "+" else "−") + money(next.amountCents),
                        relativeDayLabel(millisToLocalDate(next.nextDueDate)),
                    )
                    else -> stringResource(R.string.recurring_plan_hint)
                },
                onClick = onOpenRecurring,
            )
        }

        // Proračuni
        staggerItem(stagger) {
            val withBudget = categories.count { (it.monthlyBudgetCents ?: 0) > 0 }
            val b = overallBudget
            PlanCard(
                Icons.Rounded.PieChart, colors.warning, stringResource(R.string.budgets),
                value = if (b != null) stringResource(R.string.amount_of, money(b.spentCents), money(b.budgetCents))
                else if (withBudget > 0) stringResource(R.string.categories_with_budget, pluralStringResource(R.plurals.categories_count, withBudget, withBudget))
                else stringResource(R.string.no_budgets),
                detail = when {
                    b != null -> stringResource(R.string.plan_budget_detail, stringResource(R.string.percent, (b.fraction * 100).roundToInt()), money(b.forecastCents))
                    withBudget > 0 -> stringResource(R.string.plan_set_overall_budget)
                    else -> stringResource(R.string.plan_budget_hint)
                },
                progress = b?.fraction,
                progressColor = when {
                    b == null -> null
                    b.fraction >= 1f -> colors.expense
                    b.fraction >= 0.8f -> colors.warning
                    else -> colors.income
                },
                onClick = onOpenBudgets,
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = color, maxLines = 1)
    }
}

@Composable
private fun PlanCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String,
    detail: String,
    onClick: () -> Unit,
    progress: Float? = null,
    progressColor: Color? = null,
) {
    SoftCard(Modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, tint, size = 44.dp)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    detail, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (progress != null) {
            Spacer(Modifier.height(Spacing.sm))
            SlimProgress(progress.coerceIn(0f, 1f), progressColor ?: tint)
        }
    }
}
