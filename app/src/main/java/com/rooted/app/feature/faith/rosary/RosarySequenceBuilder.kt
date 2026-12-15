package com.rooted.app.feature.faith.rosary

object RosarySequenceBuilder {

    fun buildSequence(
        mysterySet: MysterySet,
        includeFatima: Boolean = true
    ): List<PrayerStep> {
        val steps = mutableListOf<PrayerStep>()
        var stepId = 0

        // 1. OPENING
        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.OPENING,
                title = "Sign of the Cross",
                subtitle = "Crucifix",
                text = RosaryPrayers.SIGN_OF_THE_CROSS,
                beadId = BeadId.CRUCIFIX
            )
        )

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.OPENING,
                title = "The Apostles' Creed",
                subtitle = "Crucifix",
                text = RosaryPrayers.APOSTLES_CREED,
                beadId = BeadId.CRUCIFIX
            )
        )

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.OPENING,
                title = "Our Father",
                subtitle = "First Large Bead",
                text = RosaryPrayers.OUR_FATHER,
                beadId = BeadId.INTRO_OUR_FATHER
            )
        )

        val introIntentions = listOf("For Faith", "For Hope", "For Charity")
        for (i in 1..3) {
            val bead = when (i) {
                1 -> BeadId.INTRO_HAIL_MARY_1
                2 -> BeadId.INTRO_HAIL_MARY_2
                else -> BeadId.INTRO_HAIL_MARY_3
            }
            steps.add(
                PrayerStep(
                    id = stepId++,
                    category = StepCategory.OPENING,
                    title = "Hail Mary",
                    subtitle = "Hail Mary · $i of 3 (${introIntentions[i - 1]})",
                    text = RosaryPrayers.HAIL_MARY,
                    beadId = bead,
                    repetitionIndex = i,
                    repetitionTotal = 3
                )
            )
        }

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.OPENING,
                title = "Glory Be",
                subtitle = "Third Hail Mary Bead",
                text = RosaryPrayers.GLORY_BE,
                beadId = BeadId.INTRO_HAIL_MARY_3
            )
        )

        // 2. FIVE DECADES
        for (d in 1..5) {
            val mystery = mysterySet.mysteries.getOrNull(d - 1) ?: RosaryMystery(
                number = d,
                title = "Decade $d",
                scriptureRef = "",
                fruit = "",
                meditation = ""
            )

            // Announce Mystery
            steps.add(
                PrayerStep(
                    id = stepId++,
                    category = StepCategory.DECADE_ANNOUNCE,
                    title = "Decade $d: ${mystery.title}",
                    subtitle = "${mysterySet.type.title} · Mystery $d",
                    text = "Scripture: ${mystery.scriptureRef}\nFruit of the Mystery: ${mystery.fruit}\n\n${mystery.meditation}",
                    beadId = BeadId.decadeLargeBead(d),
                    mystery = mystery,
                    decadeNumber = d
                )
            )

            // Our Father
            steps.add(
                PrayerStep(
                    id = stepId++,
                    category = StepCategory.DECADE_PRAYER,
                    title = "Our Father",
                    subtitle = "Decade $d · Large Bead",
                    text = RosaryPrayers.OUR_FATHER,
                    beadId = BeadId.decadeLargeBead(d),
                    mystery = mystery,
                    decadeNumber = d
                )
            )

            // 10 Hail Marys
            for (h in 1..10) {
                steps.add(
                    PrayerStep(
                        id = stepId++,
                        category = StepCategory.DECADE_PRAYER,
                        title = "Hail Mary",
                        subtitle = "Hail Mary · $h of 10",
                        text = RosaryPrayers.HAIL_MARY,
                        beadId = BeadId.decadeSmallBead(d, h),
                        mystery = mystery,
                        decadeNumber = d,
                        repetitionIndex = h,
                        repetitionTotal = 10
                    )
                )
            }

            // Glory Be
            steps.add(
                PrayerStep(
                    id = stepId++,
                    category = StepCategory.DECADE_PRAYER,
                    title = "Glory Be",
                    subtitle = "Decade $d · Glory Be",
                    text = RosaryPrayers.GLORY_BE,
                    beadId = BeadId.decadeSmallBead(d, 10),
                    mystery = mystery,
                    decadeNumber = d
                )
            )

            // Optional Fatima Prayer
            if (includeFatima) {
                steps.add(
                    PrayerStep(
                        id = stepId++,
                        category = StepCategory.DECADE_PRAYER,
                        title = "Fatima Prayer (Optional)",
                        subtitle = "Decade $d · Optional Prayer",
                        text = RosaryPrayers.FATIMA_PRAYER,
                        beadId = BeadId.decadeSmallBead(d, 10),
                        mystery = mystery,
                        decadeNumber = d,
                        isOptional = true
                    )
                )
            }
        }

        // 3. CONCLUSION
        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.CONCLUSION,
                title = "Hail, Holy Queen",
                subtitle = "Conclusion",
                text = RosaryPrayers.HAIL_HOLY_QUEEN,
                beadId = BeadId.MEDAL
            )
        )

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.CONCLUSION,
                title = "Concluding Dialogue",
                subtitle = "Conclusion",
                text = RosaryPrayers.CONCLUDING_DIALOGUE,
                beadId = BeadId.MEDAL
            )
        )

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.CONCLUSION,
                title = "Concluding Prayer",
                subtitle = "Conclusion",
                text = RosaryPrayers.CONCLUDING_PRAYER,
                beadId = BeadId.MEDAL
            )
        )

        steps.add(
            PrayerStep(
                id = stepId++,
                category = StepCategory.CONCLUSION,
                title = "Sign of the Cross",
                subtitle = "Crucifix",
                text = RosaryPrayers.SIGN_OF_THE_CROSS,
                beadId = BeadId.CRUCIFIX
            )
        )

        return steps
    }
}
