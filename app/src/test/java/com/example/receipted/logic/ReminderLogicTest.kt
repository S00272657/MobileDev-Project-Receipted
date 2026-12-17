package com.example.receipted.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReminderLogicTest {

    private val today = LocalDate.of(2026, 12, 17)

    @Test
    fun billReminder_dueIn3Days_reminds() {
        assertEquals("Netflix: Due in 3 days", ReminderLogic.billReminder("Netflix", today.plusDays(3), today))
    }

    @Test
    fun billReminder_dueIn4Days_noReminder() {
        assertNull(ReminderLogic.billReminder("Netflix", today.plusDays(4), today))
    }

    @Test
    fun billReminder_overdue_reminds() {
        assertEquals("Netflix: Overdue", ReminderLogic.billReminder("Netflix", today.minusDays(2), today))
    }

    @Test
    fun trialReminder_endsTomorrow_reminds() {
        assertEquals("Spotify: Trial ends tomorrow", ReminderLogic.trialReminder("Spotify", today.plusDays(1), today))
    }

    @Test
    fun trialReminder_endsIn3Days_noReminder() {
        assertNull(ReminderLogic.trialReminder("Spotify", today.plusDays(3), today))
    }

    @Test
    fun trialReminder_alreadyEnded_noReminder() {
        assertNull(ReminderLogic.trialReminder("Spotify", today.minusDays(1), today))
    }

    @Test
    fun warrantyReminder_endsIn30Days_reminds() {
        assertEquals("Laptop: warranty ends in 30 days", ReminderLogic.warrantyReminder("Laptop", today.plusDays(30), today))
    }

    @Test
    fun warrantyReminder_endsIn31Days_noReminder() {
        assertNull(ReminderLogic.warrantyReminder("Laptop", today.plusDays(31), today))
    }

    @Test
    fun warrantyReminder_expired_noReminder() {
        assertNull(ReminderLogic.warrantyReminder("Laptop", today.minusDays(1), today))
    }
}
