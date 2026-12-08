package com.example.ui.calculator

import androidx.lifecycle.ViewModel
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalcHistoryItem(
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val history: List<CalcHistoryItem> = emptyList()
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val operators = setOf('+', '−', '×', '÷')

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            // Prevent multiple leading zeros in the same number segment
            val updated = if (base == "0" && digit != ".") digit else base + digit
            recalculate(state.copy(expression = updated, justEvaluated = false, errorMessage = null))
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val lastSegment = base.takeLastWhile { it.isDigit() || it == '.' }
            if (lastSegment.contains('.')) return@update state
            val toAppend = if (lastSegment.isEmpty()) "0." else "."
            val updated = if (base.lastOrNull() == ')') "$base×0." else base + toAppend
            recalculate(state.copy(expression = updated, justEvaluated = false, errorMessage = null))
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) {
                return@update if (op == "−") {
                    recalculate(state.copy(expression = "−", justEvaluated = false, errorMessage = null))
                } else {
                    state
                }
            }

            val lastChar = base.last()
            val updated = when {
                lastChar in operators -> {
                    // Replace previous operator unless it's unary minus after another operator
                    if (base.length >= 2 && base[base.length - 2] in operators) {
                        base
                    } else {
                        base.dropLast(1) + op
                    }
                }
                lastChar == '(' -> if (op == "−") "$base−" else base
                else -> base + op
            }
            recalculate(state.copy(expression = updated, justEvaluated = false, errorMessage = null))
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) return@update state
            val lastChar = base.last()
            if (lastChar.isDigit() || lastChar == ')') {
                recalculate(state.copy(expression = "$base%", justEvaluated = false, errorMessage = null))
            } else {
                state
            }
        }
    }

    fun onParenthesisToggle() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val last = base.lastOrNull()

            val nextChar = when {
                base.isEmpty() || last in operators || last == '(' -> "("
                openCount > closeCount && (last?.isDigit() == true || last == ')' || last == '%') -> ")"
                else -> "("
            }
            recalculate(state.copy(expression = base + nextChar, justEvaluated = false, errorMessage = null))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(expression = "", livePreview = "", errorMessage = null, justEvaluated = false)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val updated = state.expression.dropLast(1)
            recalculate(state.copy(expression = updated, justEvaluated = false, errorMessage = null))
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isBlank()) return@update state

            val balanced = autoCloseParens(expr)
            when (val eval = ExpressionEvaluator.evaluate(balanced)) {
                is EvalResult.Success -> {
                    val plainResult = eval.formatted.replace(",", "")
                    val newItem = CalcHistoryItem(expression = balanced, result = eval.formatted)
                    val updatedHistory = (listOf(newItem) + state.history).distinct().take(20)
                    state.copy(
                        expression = plainResult,
                        livePreview = "",
                        errorMessage = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }
                is EvalResult.Error -> {
                    state.copy(errorMessage = eval.message.ifBlank { "Invalid expression" })
                }
            }
        }
    }

    fun onHistoryItemClick(item: CalcHistoryItem) {
        _uiState.update { state ->
            val plain = item.result.replace(",", "")
            recalculate(
                state.copy(
                    expression = plain,
                    justEvaluated = false,
                    errorMessage = null
                )
            )
        }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun autoCloseParens(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return if (open > close) expr + ")".repeat(open - close) else expr
    }

    private fun recalculate(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isBlank()) {
            return state.copy(livePreview = "", errorMessage = null)
        }

        // Only preview if expression contains an operator, percent, or parentheses
        val hasCalculation = expr.drop(1).any { it in operators || it == '%' || it == '(' }
        if (!hasCalculation) {
            return state.copy(livePreview = "")
        }

        val balanced = autoCloseParens(expr)
        return when (val eval = ExpressionEvaluator.evaluate(balanced)) {
            is EvalResult.Success -> state.copy(livePreview = eval.formatted, errorMessage = null)
            is EvalResult.Error -> {
                // Only surface divide-by-zero live; incomplete trailing ops just stay quiet
                val divZero = if (eval.message == "Cannot divide by zero") eval.message else null
                state.copy(livePreview = "", errorMessage = divZero)
            }
        }
    }
}
