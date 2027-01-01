package com.uzmaba.careloop1.ui.home

import androidx.lifecycle.ViewModel
import com.uzmaba.careloop1.data.DemoHomeRepository
import com.uzmaba.careloop1.data.DoseStatus
import com.uzmaba.careloop1.data.HomeData
import com.uzmaba.careloop1.data.HomeRepository
import com.uzmaba.careloop1.data.Wellbeing
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(
    private val repository: HomeRepository = DemoHomeRepository()
) : ViewModel() {
    val homeData: StateFlow<HomeData> = repository.homeData

    fun markTaken(doseId: String) = repository.setDoseStatus(doseId, DoseStatus.TAKEN)

    fun markSkipped(doseId: String) = repository.setDoseStatus(doseId, DoseStatus.SKIPPED)

    fun undoDose(doseId: String) = repository.setDoseStatus(doseId, DoseStatus.NOT_RECORDED)

    fun saveCheckIn(wellbeing: Wellbeing) = repository.saveCheckIn(wellbeing)
}
