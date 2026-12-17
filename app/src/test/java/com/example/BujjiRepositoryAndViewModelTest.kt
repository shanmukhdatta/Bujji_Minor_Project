package com.example

import com.example.data.*
import com.example.viewmodel.BujjiViewModel
import com.example.viewmodel.HealthMeasurementPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BujjiRepositoryAndViewModelTest {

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
    fun `repository generates exactly 48 monitoring cycles per day`() {
        val repo = MockSensorDataRepository()
        val cycles = repo.generateDailyCycles(0)
        assertEquals(48, cycles.size)
        assertEquals("12:00 AM", cycles.first().timeLabel)
        assertEquals("11:30 PM", cycles.last().timeLabel)
    }

    @Test
    fun `inactivity penalty escalates across 4 stages and resets on confirmation`() {
        val vm = BujjiViewModel()
        assertEquals(0, vm.uiState.value.sensorSnapshot.consecutiveNoMotionCycles)

        vm.simulateNextCycle()
        assertEquals(InactivityPenaltyStage.OBSERVATION, vm.uiState.value.sensorSnapshot.penaltyStage)

        vm.simulateNextCycle()
        assertEquals(InactivityPenaltyStage.VOICE_CHECK_IN, vm.uiState.value.sensorSnapshot.penaltyStage)

        vm.simulateNextCycle()
        assertEquals(InactivityPenaltyStage.WARNING, vm.uiState.value.sensorSnapshot.penaltyStage)
        assertTrue(vm.uiState.value.showSafetyCheckIn)

        vm.simulateNextCycle()
        assertEquals(InactivityPenaltyStage.CAREGIVER_ALERT, vm.uiState.value.sensorSnapshot.penaltyStage)
        assertTrue(vm.uiState.value.showCaregiverAlert)

        vm.resetInactivityPenalty("I'm Fine")
        assertEquals(0, vm.uiState.value.sensorSnapshot.consecutiveNoMotionCycles)
        assertEquals(InactivityPenaltyStage.NORMAL, vm.uiState.value.sensorSnapshot.penaltyStage)
        assertFalse(vm.uiState.value.showCaregiverAlert)
    }

    @Test
    fun `health measurement starts at finger placement phase`() {
        val vm = BujjiViewModel()
        vm.startHealthMeasurement()
        assertEquals(HealthMeasurementPhase.PLACE_FINGER, vm.uiState.value.measurementPhase)
        vm.cancelHealthMeasurement()
        assertEquals(HealthMeasurementPhase.IDLE, vm.uiState.value.measurementPhase)
    }

    @Test
    fun `assistant supports English Telugu and Hindi suggested prompts`() {
        val repo = MockSensorDataRepository()
        assertEquals(6, repo.getSuggestedPrompts(AppLanguage.ENGLISH).size)
        assertEquals(6, repo.getSuggestedPrompts(AppLanguage.TELUGU).size)
        assertEquals(6, repo.getSuggestedPrompts(AppLanguage.HINDI).size)
    }
}
