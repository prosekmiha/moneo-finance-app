package si.moneo

import org.junit.Assert.assertEquals
import org.junit.Test
import si.moneo.data.db.entity.RecurrenceFrequency
import si.moneo.data.db.entity.RecurringRuleEntity
import si.moneo.data.db.entity.TransactionType
import si.moneo.ui.monthOutlook
import java.time.LocalDate
import java.time.ZoneId

class MonthOutlookTest {

    private val today = LocalDate.of(2026, 10, 15)
    private fun LocalDate.millis() = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Test fun onlyRemainingPaymentsThisMonth() {
        val rules = listOf(
            RecurringRuleEntity(title = "Netflix", type = TransactionType.EXPENSE, amountCents = 1299, frequency = RecurrenceFrequency.MONTHLY, nextDueDate = LocalDate.of(2026, 10, 20).millis(), billingDay = 20),
            // tedensko: 15., 22., 29. oktober
            RecurringRuleEntity(title = "Časopis", type = TransactionType.EXPENSE, amountCents = 300, frequency = RecurrenceFrequency.WEEKLY, nextDueDate = today.millis()),
            // četrtletno: naslednje plačilo šele novembra
            RecurringRuleEntity(title = "Zavarovanje", type = TransactionType.EXPENSE, amountCents = 9000, frequency = RecurrenceFrequency.MONTHLY, interval = 3, nextDueDate = LocalDate.of(2026, 11, 3).millis(), billingDay = 3),
            RecurringRuleEntity(title = "Ustavljena", type = TransactionType.EXPENSE, amountCents = 999, frequency = RecurrenceFrequency.MONTHLY, nextDueDate = LocalDate.of(2026, 10, 25).millis(), enabled = false),
            RecurringRuleEntity(title = "Najemnina", type = TransactionType.EXPENSE, amountCents = 50000, frequency = RecurrenceFrequency.MONTHLY, nextDueDate = LocalDate.of(2026, 10, 31).millis()),
            RecurringRuleEntity(title = "Plača", type = TransactionType.INCOME, amountCents = 200000, frequency = RecurrenceFrequency.MONTHLY, nextDueDate = LocalDate.of(2026, 11, 10).millis()),
            RecurringRuleEntity(title = "Bonus", type = TransactionType.INCOME, amountCents = 10000, frequency = RecurrenceFrequency.MONTHLY, nextDueDate = LocalDate.of(2026, 10, 25).millis()),
        )
        val o = monthOutlook(rules, today)
        assertEquals(1299L + 3 * 300L + 50000L, o.recurringExpenseCents)
        assertEquals(10000L, o.recurringIncomeCents)
    }
}
