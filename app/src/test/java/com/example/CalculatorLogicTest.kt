package com.example

import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.ui.bmi.BmiCategory
import com.example.ui.bmi.BmiUiState
import com.example.ui.bmi.BmiUnitSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorLogicTest {

    @Test
    fun `evaluator handles operator precedence and decimals cleanly`() {
        val result = ExpressionEvaluator.evaluate("0.1+0.2×5")
        assertTrue(result is EvalResult.Success)
        assertEquals("1.1", (result as EvalResult.Success).formatted)
    }

    @Test
    fun `evaluator handles parentheses and percent`() {
        val result = ExpressionEvaluator.evaluate("(100+50)×20%")
        assertTrue(result is EvalResult.Success)
        assertEquals("30", (result as EvalResult.Success).formatted)
    }

    @Test
    fun `evaluator rejects division by zero`() {
        val result = ExpressionEvaluator.evaluate("42÷0")
        assertTrue(result is EvalResult.Error)
        assertEquals("Cannot divide by zero", (result as EvalResult.Error).message)
    }

    @Test
    fun `bmi calculation works in metric and imperial`() {
        val metric = BmiUiState(
            unitSystem = BmiUnitSystem.METRIC,
            weightKg = 70f,
            heightCm = 175f
        )
        assertEquals(22.86f, metric.bmiValue, 0.1f)
        assertEquals(BmiCategory.NORMAL, metric.category)

        val imperial = BmiUiState(
            unitSystem = BmiUnitSystem.IMPERIAL,
            weightLbs = 220f,
            heightFeet = 5,
            heightInches = 9
        )
        assertEquals(32.5f, imperial.bmiValue, 0.2f)
        assertEquals(BmiCategory.OBESE, imperial.category)
    }
}
