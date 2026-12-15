package com.rooted.app

import androidx.compose.ui.unit.Density
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.feature.faith.rosary.BeadId
import com.rooted.app.feature.faith.rosary.BeadType
import com.rooted.app.feature.faith.rosary.MysteryType
import com.rooted.app.feature.faith.rosary.RosaryLayout
import com.rooted.app.feature.faith.rosary.RosaryMysteries
import com.rooted.app.feature.faith.rosary.RosaryPrayers
import com.rooted.app.feature.faith.rosary.RosarySequenceBuilder
import com.rooted.app.feature.faith.rosary.RosaryViewModel
import com.rooted.app.feature.faith.rosary.StepCategory
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RosaryFakeClock(private val dayOfWeek: DayOfWeek) : ClockProvider {
    override fun today(): LocalDate {
        var date = LocalDate.of(2026, 3, 23) // Monday
        while (date.dayOfWeek != dayOfWeek) {
            date = date.plusDays(1)
        }
        return date
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RosaryTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun openingPrayerOrder_isCorrect() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val openingSteps = sequence.filter { it.category == StepCategory.OPENING }

        assertEquals(7, openingSteps.size)
        assertEquals("Sign of the Cross", openingSteps[0].title)
        assertEquals(RosaryPrayers.SIGN_OF_THE_CROSS, openingSteps[0].text)

        assertEquals("The Apostles' Creed", openingSteps[1].title)
        assertEquals(RosaryPrayers.APOSTLES_CREED, openingSteps[1].text)

        assertEquals("Our Father", openingSteps[2].title)
        assertEquals(RosaryPrayers.OUR_FATHER, openingSteps[2].text)

        assertEquals("Hail Mary", openingSteps[3].title)
        assertEquals("Hail Mary", openingSteps[4].title)
        assertEquals("Hail Mary", openingSteps[5].title)

        assertEquals("Glory Be", openingSteps[6].title)
        assertEquals(RosaryPrayers.GLORY_BE, openingSteps[6].text)
        assertEquals(BeadId.INTRO_HAIL_MARY_3, openingSteps[6].beadId)
    }

    @Test
    fun introductoryHailMarys_countIsThree() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val introHailMarys = sequence.filter {
            it.category == StepCategory.OPENING && it.title == "Hail Mary"
        }

        assertEquals(3, introHailMarys.size)
        assertEquals(1, introHailMarys[0].repetitionIndex)
        assertEquals(3, introHailMarys[0].repetitionTotal)
        assertEquals(2, introHailMarys[1].repetitionIndex)
        assertEquals(3, introHailMarys[2].repetitionIndex)
    }

    @Test
    fun exactlyFiveDecades_presentInSequence() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val decadeNumbers = sequence.map { it.decadeNumber }.filter { it in 1..5 }.toSet()

        assertEquals(setOf(1, 2, 3, 4, 5), decadeNumbers)
    }

    @Test
    fun eachDecade_containsOneOurFatherAndTenHailMarys() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)

        for (d in 1..5) {
            val decadeSteps = sequence.filter { it.decadeNumber == d && it.category == StepCategory.DECADE_PRAYER }

            val ourFathers = decadeSteps.filter { it.title == "Our Father" }
            assertEquals("Decade $d Our Father count", 1, ourFathers.size)

            val hailMarys = decadeSteps.filter { it.title == "Hail Mary" }
            assertEquals("Decade $d Hail Mary count", 10, hailMarys.size)

            // Verify Hail Mary repetition indexing 1..10
            hailMarys.forEachIndexed { idx, step ->
                assertEquals(idx + 1, step.repetitionIndex)
                assertEquals(10, step.repetitionTotal)
            }
        }
    }

    @Test
    fun totalBeadsInRosaryMapping_matchesPhysicalCounts() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val allBeadIds = sequence.map { it.beadId }.toSet()

        val largeBeadIds = allBeadIds.filter { it.type == BeadType.LARGE_BEAD }
        val smallBeadIds = allBeadIds.filter { it.type == BeadType.SMALL_BEAD }

        // 6 Our Father large beads (1 intro + 5 decade)
        assertEquals(6, largeBeadIds.size)

        // 53 Hail Mary small beads (3 intro + 50 decade)
        assertEquals(53, smallBeadIds.size)
    }

    @Test
    fun gloryBe_followsEachDecade() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = false)

        for (d in 1..5) {
            val decadeSteps = sequence.filter { it.decadeNumber == d }
            val lastDecadeStep = decadeSteps.last()

            assertEquals("Glory Be", lastDecadeStep.title)
            assertEquals(RosaryPrayers.GLORY_BE, lastDecadeStep.text)
        }
    }

    @Test
    fun optionalFatimaPrayers_handledCorrectly() {
        // With Fatima
        val withFatima = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val fatimaSteps = withFatima.filter { it.isOptional }

        assertEquals(5, fatimaSteps.size)
        fatimaSteps.forEach { step ->
            assertTrue(step.title.contains("Fatima"))
            assertEquals(RosaryPrayers.FATIMA_PRAYER, step.text)
            assertEquals(BeadId.decadeSmallBead(step.decadeNumber, 10), step.beadId)
        }

        // Without Fatima
        val withoutFatima = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = false)
        val noFatimaSteps = withoutFatima.filter { it.isOptional }

        assertEquals(0, noFatimaSteps.size)
        assertEquals(withFatima.size - 5, withoutFatima.size)
    }

    @Test
    fun closingPrayers_appearInCorrectOrder() {
        val sequence = RosarySequenceBuilder.buildSequence(RosaryMysteries.JOYFUL, includeFatima = true)
        val closingSteps = sequence.filter { it.category == StepCategory.CONCLUSION }

        assertEquals(4, closingSteps.size)
        assertEquals("Hail, Holy Queen", closingSteps[0].title)
        assertEquals(RosaryPrayers.HAIL_HOLY_QUEEN, closingSteps[0].text)

        assertEquals("Concluding Dialogue", closingSteps[1].title)
        assertEquals(RosaryPrayers.CONCLUDING_DIALOGUE, closingSteps[1].text)

        assertEquals("Concluding Prayer", closingSteps[2].title)
        assertEquals(RosaryPrayers.CONCLUDING_PRAYER, closingSteps[2].text)

        assertEquals("Sign of the Cross", closingSteps[3].title)
        assertEquals(RosaryPrayers.SIGN_OF_THE_CROSS, closingSteps[3].text)
    }

    @Test
    fun weekdaySuggestedMysteries_areCorrect() {
        assertEquals(MysteryType.JOYFUL, RosaryMysteries.suggestedMysteryType(DayOfWeek.MONDAY))
        assertEquals(MysteryType.SORROWFUL, RosaryMysteries.suggestedMysteryType(DayOfWeek.TUESDAY))
        assertEquals(MysteryType.GLORIOUS, RosaryMysteries.suggestedMysteryType(DayOfWeek.WEDNESDAY))
        assertEquals(MysteryType.LUMINOUS, RosaryMysteries.suggestedMysteryType(DayOfWeek.THURSDAY))
        assertEquals(MysteryType.SORROWFUL, RosaryMysteries.suggestedMysteryType(DayOfWeek.FRIDAY))
        assertEquals(MysteryType.JOYFUL, RosaryMysteries.suggestedMysteryType(DayOfWeek.SATURDAY))
        assertEquals(MysteryType.GLORIOUS, RosaryMysteries.suggestedMysteryType(DayOfWeek.SUNDAY))
    }

    @Test
    fun verticalOrderOfHangingSection_matchesSection1() {
        val expectedOrder = listOf(
            BeadId.CRUCIFIX,
            BeadId.INTRO_OUR_FATHER,
            BeadId.INTRO_HAIL_MARY_1,
            BeadId.INTRO_HAIL_MARY_2,
            BeadId.INTRO_HAIL_MARY_3,
            BeadId.decadeLargeBead(1),
            BeadId.MEDAL
        )

        assertEquals(expectedOrder, RosaryLayout.STEM_ORDER_UPWARDS)

        val density = Density(2.0f, 1.0f)
        val layout = RosaryLayout.calculateLayout(363f * 2.0f, 420f * 2.0f, density)

        // Check Y positions decrease monotonically going UP
        val yPositions = expectedOrder.map { layout.spots[it]!!.center.y }
        for (i in 0 until yPositions.size - 1) {
            assertTrue(
                "Y at $i (${yPositions[i]}) should be greater than Y at ${i+1} (${yPositions[i+1]})",
                yPositions[i] > yPositions[i + 1]
            )
        }
    }

    @Test
    fun walkingTheLoop_givesOrderInSection1() {
        val expectedLoop = mutableListOf<BeadId>().apply {
            for (h in 1..10) add(BeadId.decadeSmallBead(1, h))
            add(BeadId.decadeLargeBead(2))
            for (h in 1..10) add(BeadId.decadeSmallBead(2, h))
            add(BeadId.decadeLargeBead(3))
            for (h in 1..10) add(BeadId.decadeSmallBead(3, h))
            add(BeadId.decadeLargeBead(4))
            for (h in 1..10) add(BeadId.decadeSmallBead(4, h))
            add(BeadId.decadeLargeBead(5))
            for (h in 1..10) add(BeadId.decadeSmallBead(5, h))
        }

        assertEquals(expectedLoop, RosaryLayout.LOOP_ORDER)

        // Loop has 4 large beads (decades 2, 3, 4, 5) + 50 small beads
        val largeInLoop = RosaryLayout.LOOP_ORDER.filter { it.type == BeadType.LARGE_BEAD }
        assertEquals(4, largeInLoop.size)
        assertEquals(
            listOf(
                BeadId.decadeLargeBead(2),
                BeadId.decadeLargeBead(3),
                BeadId.decadeLargeBead(4),
                BeadId.decadeLargeBead(5)
            ),
            largeInLoop
        )
    }

    @Test
    fun everyBeadId_inEveryMysterySet_hasPosition() {
        val density = Density(2.0f, 1.0f)
        val layout = RosaryLayout.calculateLayout(363f * 2.0f, 420f * 2.0f, density)

        for (set in RosaryMysteries.ALL_SETS) {
            for (fatima in listOf(true, false)) {
                val sequence = RosarySequenceBuilder.buildSequence(set, includeFatima = fatima)
                for (step in sequence) {
                    assertNotNull("Position for ${step.beadId.key} must exist", layout.spots[step.beadId])
                }
            }
        }
    }

    @Test
    fun noOverlapsAtBothWidths() {
        val density = Density(2.0f, 1.0f)
        val widthsDp = listOf(312f, 363f)
        val heightDp = 420f

        for (widthDp in widthsDp) {
            val layout = RosaryLayout.calculateLayout(widthDp * 2.0f, heightDp * 2.0f, density)
            val spotsList = layout.spots.values.toList()

            for (i in 0 until spotsList.size) {
                for (j in i + 1 until spotsList.size) {
                    val a = spotsList[i]
                    val b = spotsList[j]

                    val distance = hypot(a.center.x - b.center.x, a.center.y - b.center.y)
                    val minDistance = a.radius + b.radius

                    assertTrue(
                        "Overlapping beads at width ${widthDp}dp: ${a.beadId.key} and ${b.beadId.key}. " +
                            "Distance: $distance, Min required: $minDistance",
                        distance >= minDistance - 0.001f
                    )
                }
            }
        }
    }

    @Test
    fun togglingFatimaInDecade3_keepsSamePrayer_bothWays() = runTest {
        val clock = RosaryFakeClock(DayOfWeek.MONDAY)
        val viewModel = RosaryViewModel(clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Advance to Decade 3, Hail Mary 5 of 10
        val targetIndex = viewModel.uiState.value.steps.indexOfFirst {
            it.decadeNumber == 3 && it.title == "Hail Mary" && it.repetitionIndex == 5
        }
        repeat(targetIndex) {
            viewModel.nextStep()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val initialStep = viewModel.uiState.value.currentStep
        assertEquals(3, initialStep.decadeNumber)
        assertEquals("Hail Mary", initialStep.title)
        assertEquals(5, initialStep.repetitionIndex)
        assertTrue(viewModel.uiState.value.includeFatima)

        // Toggle Fatima OFF
        viewModel.toggleFatima(false)
        testDispatcher.scheduler.advanceUntilIdle()

        val afterToggleOff = viewModel.uiState.value.currentStep
        assertFalse(viewModel.uiState.value.includeFatima)
        assertEquals(3, afterToggleOff.decadeNumber)
        assertEquals("Hail Mary", afterToggleOff.title)
        assertEquals(5, afterToggleOff.repetitionIndex)

        // Toggle Fatima back ON
        viewModel.toggleFatima(true)
        testDispatcher.scheduler.advanceUntilIdle()

        val afterToggleOn = viewModel.uiState.value.currentStep
        assertTrue(viewModel.uiState.value.includeFatima)
        assertEquals(3, afterToggleOn.decadeNumber)
        assertEquals("Hail Mary", afterToggleOn.title)
        assertEquals(5, afterToggleOn.repetitionIndex)

        collectJob.cancel()
    }

    @Test
    fun viewModelNavigation_reachesProperCompletionState() = runTest {
        val clock = RosaryFakeClock(DayOfWeek.MONDAY)
        val viewModel = RosaryViewModel(clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        testDispatcher.scheduler.advanceUntilIdle()

        // Default setup for Monday should be Joyful
        assertEquals(MysteryType.JOYFUL, viewModel.uiState.value.selectedType)
        assertEquals(0, viewModel.uiState.value.currentStepIndex)
        assertFalse(viewModel.uiState.value.isCompleted)

        val totalSteps = viewModel.uiState.value.steps.size

        // Advance through all steps to the end
        repeat(totalSteps - 1) {
            viewModel.nextStep()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(totalSteps - 1, viewModel.uiState.value.currentStepIndex)
        assertTrue(viewModel.uiState.value.isCompleted)

        // Previous step
        viewModel.previousStep()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(totalSteps - 2, viewModel.uiState.value.currentStepIndex)
        assertFalse(viewModel.uiState.value.isCompleted)

        // Restart
        viewModel.restart()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.currentStepIndex)
        assertFalse(viewModel.uiState.value.isCompleted)

        collectJob.cancel()
    }
}
