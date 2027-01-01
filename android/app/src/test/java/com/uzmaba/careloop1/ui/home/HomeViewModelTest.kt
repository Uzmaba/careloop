package com.uzmaba.careloop1.ui.home

import com.uzmaba.careloop1.data.DoseStatus
import com.uzmaba.careloop1.data.Wellbeing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeViewModelTest {
    private val viewModel = HomeViewModel()
    private fun doses() = viewModel.homeData.value.doses

    @Test
    fun dosesStartAsNotRecorded() {
        assertEquals(listOf(DoseStatus.NOT_RECORDED, DoseStatus.NOT_RECORDED), doses().map { it.status })
    }

    @Test
    fun markingOneDoseLeavesTheOtherUnchanged() {
        viewModel.markTaken("demo-1")
        assertEquals(DoseStatus.TAKEN, doses()[0].status)
        assertEquals(DoseStatus.NOT_RECORDED, doses()[1].status)
    }

    @Test
    fun skippedDoseCanBeUndone() {
        viewModel.markSkipped("demo-2")
        assertEquals(DoseStatus.SKIPPED, doses()[1].status)
        viewModel.undoDose("demo-2")
        assertEquals(DoseStatus.NOT_RECORDED, doses()[1].status)
    }

    @Test
    fun checkInCanBeSavedAndChanged() {
        assertNull(viewModel.homeData.value.savedCheckIn)
        viewModel.saveCheckIn(Wellbeing.OKAY)
        viewModel.saveCheckIn(Wellbeing.GOOD)
        assertEquals(Wellbeing.GOOD, viewModel.homeData.value.savedCheckIn)
    }
}
