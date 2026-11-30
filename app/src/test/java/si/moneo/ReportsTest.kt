package si.moneo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.moneo.data.db.entity.RecurrenceFrequency
import si.moneo.data.db.entity.RecurringRuleEntity
import si.moneo.data.db.entity.TransactionSource
import si.moneo.data.db.entity.TransactionType
import si.moneo.ui.TransactionUi
import si.moneo.ui.buildYearReview
import si.moneo.ui.overallBudget
import si.moneo.ui.upcomingPayments
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId

class ReportsTest {

    private val today = LocalDate.of(2026, 9, 15)
    private fun LocalDate.millis() = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun tx(
        cents: Long, date: LocalDate, type: TransactionType = TransactionType.EXPENSE,
        subscription: String? = null, rule: String? = null,
    ) = TransactionUi(
        uid = "$cents-$date-$type", type = type, amountCents = cents, date = date, comment = "",
        categoryUid = null, categoryTitle = null, categoryColor = null, accountUid = null, accountTitle = null,
        source = TransactionSource.MANUAL, confirmed = true, subscriptionUid = subscription, recurringRuleUid = rule,
    )

    private fun rule(title: String, next: LocalDate, enabled: Boolean = true, end: LocalDate? = null, type: TransactionType = TransactionType.EXPENSE) =
        RecurringRuleEntity(
            title = title, type = type, amountCents = 1000, frequency = RecurrenceFrequency.MONTHLY,
            nextDueDate = next.millis(), enabled = enabled, endDate = end?.millis(),
        )

    @Test fun upcomingWithinSevenDaysOnly() {
        val rules = listOf(
            rule("Spotify", today.plusDays(20)),
            rule("Plača", today.plusDays(5), type = TransactionType.INCOME),
            rule("Netflix", today.plusDays(2)),
            rule("Ustavljena", today.plusDays(1), enabled = false),
            rule("Končana", today.plusDays(3), end = today),
        )
        val up = upcomingPayments(rules, today)
        // Spotify predaleč, ustavljena in končana se ne pokažeta; po datumu
        assertEquals(listOf("Netflix", "Plača"), up.map { it.title })
        assertEquals(TransactionType.INCOME, up.last().type)
    }

    @Test fun overallBudgetForecast() {
        val b = overallBudget(listOf(tx(30000, today), tx(99999, today.minusMonths(1))), 100000, today)!!
        assertEquals(30000, b.spentCents)
        assertEquals(60000, b.forecastCents) // 15. v mesecu s 30 dnevi -> dvakratnik
        assertNull(overallBudget(emptyList(), null, today))
    }

    @Test fun yearReviewTotals() {
        val txs = listOf(
            tx(200000, LocalDate.of(2026, 1, 10), TransactionType.INCOME),
            tx(50000, LocalDate.of(2026, 3, 5)),
            tx(20000, LocalDate.of(2026, 5, 5)),
            tx(1299, LocalDate.of(2026, 5, 17), subscription = "s1"),
            tx(700, LocalDate.of(2026, 6, 1), rule = "r1"),
            tx(40000, LocalDate.of(2025, 3, 5)),
        )
        val r = buildYearReview(txs, emptyList(), 2026, today)
        assertEquals(200000, r.incomeCents)
        assertEquals(71999, r.expenseCents)
        assertEquals(Month.MARCH, r.mostExpensiveMonth!!.month.month)
        assertEquals(Month.JUNE, r.cheapestMonth!!.month.month)
        // nekdanje naročnine + ponavljajoča plačila
        assertEquals(1999, r.recurringCents)
        assertEquals(50000, r.biggestExpense!!.amountCents)
        assertTrue(r.expenseDeltaPct!! > 0)
        assertEquals(listOf(2026, 2025), r.availableYears)
    }
}
