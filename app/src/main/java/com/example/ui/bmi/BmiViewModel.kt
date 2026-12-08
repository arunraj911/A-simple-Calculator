package com.example.ui.bmi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.pow
import kotlin.math.roundToInt

enum class BmiUnitSystem {
    METRIC,
    IMPERIAL
}

enum class BmiCategory {
    UNDERWEIGHT,
    NORMAL,
    OVERWEIGHT,
    OBESE
}

data class BmiUiState(
    val unitSystem: BmiUnitSystem = BmiUnitSystem.METRIC,
    val weightKg: Float = 68f,
    val heightCm: Float = 172f,
    val weightLbs: Float = 150f,
    val heightFeet: Int = 5,
    val heightInches: Int = 8
) {
    val bmiValue: Float
        get() {
            val heightMeters = when (unitSystem) {
                BmiUnitSystem.METRIC -> heightCm / 100f
                BmiUnitSystem.IMPERIAL -> ((heightFeet * 12) + heightInches) * 0.0254f
            }.coerceAtLeast(0.5f)

            val kg = when (unitSystem) {
                BmiUnitSystem.METRIC -> weightKg
                BmiUnitSystem.IMPERIAL -> weightLbs * 0.45359237f
            }
            return (kg / heightMeters.pow(2)).coerceIn(5f, 65f)
        }

    val category: BmiCategory
        get() = when {
            bmiValue < 18.5f -> BmiCategory.UNDERWEIGHT
            bmiValue < 25.0f -> BmiCategory.NORMAL
            bmiValue < 30.0f -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }

    val healthyWeightRangeText: String
        get() {
            val heightMeters = when (unitSystem) {
                BmiUnitSystem.METRIC -> heightCm / 100f
                BmiUnitSystem.IMPERIAL -> ((heightFeet * 12) + heightInches) * 0.0254f
            }.coerceAtLeast(0.5f)

            val minKg = 18.5f * heightMeters.pow(2)
            val maxKg = 24.9f * heightMeters.pow(2)

            return when (unitSystem) {
                BmiUnitSystem.METRIC -> "${minKg.roundToInt()} – ${maxKg.roundToInt()} kg"
                BmiUnitSystem.IMPERIAL -> {
                    val minLbs = (minKg / 0.45359237f).roundToInt()
                    val maxLbs = (maxKg / 0.45359237f).roundToInt()
                    "$minLbs – $maxLbs lbs"
                }
            }
        }
}

class BmiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BmiUiState())
    val uiState: StateFlow<BmiUiState> = _uiState.asStateFlow()

    fun setUnitSystem(system: BmiUnitSystem) {
        _uiState.update { current ->
            if (current.unitSystem == system) return@update current
            if (system == BmiUnitSystem.IMPERIAL) {
                val lbs = (current.weightKg / 0.45359237f).roundToInt().toFloat().coerceIn(66f, 440f)
                val totalInches = (current.heightCm / 2.54f).roundToInt().coerceIn(48, 90)
                current.copy(
                    unitSystem = BmiUnitSystem.IMPERIAL,
                    weightLbs = lbs,
                    heightFeet = totalInches / 12,
                    heightInches = totalInches % 12
                )
            } else {
                val kg = (current.weightLbs * 0.45359237f).roundToInt().toFloat().coerceIn(30f, 200f)
                val cm = (((current.heightFeet * 12) + current.heightInches) * 2.54f)
                    .roundToInt().toFloat().coerceIn(120f, 230f)
                current.copy(
                    unitSystem = BmiUnitSystem.METRIC,
                    weightKg = kg,
                    heightCm = cm
                )
            }
        }
    }

    fun updateWeightKg(value: Float) {
        _uiState.update { it.copy(weightKg = value.coerceIn(30f, 200f)) }
    }

    fun updateHeightCm(value: Float) {
        _uiState.update { it.copy(heightCm = value.coerceIn(120f, 230f)) }
    }

    fun updateWeightLbs(value: Float) {
        _uiState.update { it.copy(weightLbs = value.coerceIn(66f, 440f)) }
    }

    fun updateHeightFeet(feet: Int) {
        _uiState.update { it.copy(heightFeet = feet.coerceIn(3, 7)) }
    }

    fun updateHeightInches(inches: Int) {
        _uiState.update { it.copy(heightInches = inches.coerceIn(0, 11)) }
    }
}
