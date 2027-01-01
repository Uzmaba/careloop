package com.uzmaba.careloop1.data

enum class DoseStatus(val label: String) {
    NOT_RECORDED("Not recorded"),
    TAKEN("Taken"),
    SKIPPED("Skipped"),
    MISSED("Missed")
}

data class ScheduledDose(
    val id: String,
    val medicationName: String,
    val doseText: String,
    val timeText: String,
    val status: DoseStatus = DoseStatus.NOT_RECORDED
)

enum class Wellbeing(val label: String) {
    VERY_LOW("Very low"),
    LOW("Low"),
    OKAY("Okay"),
    GOOD("Good"),
    VERY_GOOD("Very good")
}

data class Appointment(val title: String, val whenText: String)

data class HomeData(
    val doses: List<ScheduledDose>,
    val savedCheckIn: Wellbeing? = null,
    val appointment: Appointment? = null
)
