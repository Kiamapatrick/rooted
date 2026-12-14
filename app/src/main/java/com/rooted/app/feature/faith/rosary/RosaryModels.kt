package com.rooted.app.feature.faith.rosary

enum class MysteryType(val title: String, val daysSuggested: String) {
    JOYFUL("Joyful Mysteries", "Monday & Saturday"),
    SORROWFUL("Sorrowful Mysteries", "Tuesday & Friday"),
    GLORIOUS("Glorious Mysteries", "Wednesday & Sunday"),
    LUMINOUS("Luminous Mysteries", "Thursday")
}

data class RosaryMystery(
    val number: Int,
    val title: String,
    val scriptureRef: String,
    val fruit: String,
    val meditation: String
)

data class MysterySet(
    val type: MysteryType,
    val mysteries: List<RosaryMystery>
)

enum class BeadType {
    CRUCIFIX,
    LARGE_BEAD,
    SMALL_BEAD,
    MEDAL
}

data class BeadId(
    val type: BeadType,
    val decadeIndex: Int = 0,
    val beadIndex: Int = 0,
    val key: String
) {
    companion object {
        val CRUCIFIX = BeadId(BeadType.CRUCIFIX, 0, 0, "crucifix")
        val INTRO_OUR_FATHER = BeadId(BeadType.LARGE_BEAD, 0, 0, "intro_of")
        val INTRO_HAIL_MARY_1 = BeadId(BeadType.SMALL_BEAD, 0, 1, "intro_hm_1")
        val INTRO_HAIL_MARY_2 = BeadId(BeadType.SMALL_BEAD, 0, 2, "intro_hm_2")
        val INTRO_HAIL_MARY_3 = BeadId(BeadType.SMALL_BEAD, 0, 3, "intro_hm_3")
        val MEDAL = BeadId(BeadType.MEDAL, 0, 0, "medal")

        fun decadeLargeBead(decadeIndex: Int) = BeadId(
            type = BeadType.LARGE_BEAD,
            decadeIndex = decadeIndex,
            beadIndex = 0,
            key = "decade_${decadeIndex}_of"
        )

        fun decadeSmallBead(decadeIndex: Int, beadIndex: Int) = BeadId(
            type = BeadType.SMALL_BEAD,
            decadeIndex = decadeIndex,
            beadIndex = beadIndex,
            key = "decade_${decadeIndex}_hm_$beadIndex"
        )
    }
}

enum class StepCategory {
    OPENING,
    DECADE_ANNOUNCE,
    DECADE_PRAYER,
    CONCLUSION
}

data class PrayerStep(
    val id: Int,
    val category: StepCategory,
    val title: String,
    val subtitle: String?,
    val text: String,
    val beadId: BeadId,
    val mystery: RosaryMystery? = null,
    val decadeNumber: Int = 0,
    val repetitionIndex: Int = 0,
    val repetitionTotal: Int = 0,
    val isOptional: Boolean = false
)
