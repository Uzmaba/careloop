package com.uzmaba.careloop1.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The UI depends on this interface, so Room or the API can replace the demo data later. */
interface HomeRepository {
    val homeData: StateFlow<HomeData>
    fun setDoseStatus(doseId: String, status: DoseStatus)
    fun saveCheckIn(wellbeing: Wellbeing)
}

/** Synthetic data held in memory. It resets when the app process restarts. */
class DemoHomeRepository : HomeRepository {
    private val _homeData = MutableStateFlow(
        HomeData(
            doses = listOf(
                ScheduledDose("demo-1", "Demo Medication A", "1 tablet", "8:00 AM"),
                ScheduledDose("demo-2", "Demo Medication B", "1 capsule", "8:00 PM")
            ),
            appointment = Appointment("Demo clinic visit", "Next week, 11:00 AM")
        )
    )
    override val homeData: StateFlow<HomeData> = _homeData.asStateFlow()

    override fun setDoseStatus(doseId: String, status: DoseStatus) {
        _homeData.update { data ->
            data.copy(doses = data.doses.map { if (it.id == doseId) it.copy(status = status) else it })
        }
    }

    override fun saveCheckIn(wellbeing: Wellbeing) {
        _homeData.update { it.copy(savedCheckIn = wellbeing) }
    }
}
