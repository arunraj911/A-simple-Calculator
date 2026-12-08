package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface EvalResult {
    data class Success(val value: BigDecimal, val formatted: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

object ExpressionEvaluator {

    private val mathContext = MathContext(15, RoundingMode.HALF_UP)

    fun evaluate(rawExpression: String): EvalResult {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(",", "")
            .replace(" ", "")

        if (cleaned.isBlank()) {
            return EvalResult.Error("")
        }

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Error("")
            val parser = Parser(tokens)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                EvalResult.Error("Invalid expression")
            } else {
                EvalResult.Success(result, formatNumber(result))
            }
        } catch (e: ArithmeticException) {
            EvalResult.Error("Cannot divide by zero")
        } catch (_: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    fun formatNumber(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }

        val absVal = normalized.abs()
        if (absVal > BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-7"))) {
            val sciFormat = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return sciFormat.format(normalized)
        }

        val rounded = normalized.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
        val plain = rounded.toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val negative = intPart.startsWith("-")
        val digitsOnly = if (negative) intPart.substring(1) else intPart
        val grouped = digitsOnly.reversed().chunked(3).joinToString(",").reversed()
        val signedInt = if (negative) "-$grouped" else grouped

        return if (parts.size == 2) {
            "$signedInt.${parts[1]}"
        } else {
            signedInt
        }
    }

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Op(val char: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw IllegalArgumentException("Multiple decimals")
                        i++
                    }
                    val numStr = input.substring(start, i)
                    if (numStr == ".") throw IllegalArgumentException("Lone decimal")
                    val normalizedNum = if (numStr.startsWith(".")) "0$numStr" else numStr
                    tokens.add(Token.Number(BigDecimal(normalizedNum)))
                    continue
                }
                c == '(' -> {
                    // Implicit multiplication: 2(3) or )(
                    val prev = tokens.lastOrNull()
                    if (prev is Token.Number || prev is Token.RParen || prev is Token.Percent) {
                        tokens.add(Token.Op('*'))
                    }
                    tokens.add(Token.LParen)
                }
                c == ')' -> tokens.add(Token.RParen)
                c == '%' -> tokens.add(Token.Percent)
                c == '+' || c == '-' || c == '*' || c == '/' -> tokens.add(Token.Op(c))
                else -> throw IllegalArgumentException("Unexpected char: $c")
            }
            i++
        }
        return tokens
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (pos < tokens.size) {
                val token = tokens[pos]
                if (token is Token.Op && (token.char == '+' || token.char == '-')) {
                    pos++
                    val right = parseTerm()
                    left = if (token.char == '+') {
                        left.add(right, mathContext)
                    } else {
                        left.subtract(right, mathContext)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): BigDecimal {
            var left = parseUnary()
            while (pos < tokens.size) {
                val token = tokens[pos]
                if (token is Token.Op && (token.char == '*' || token.char == '/')) {
                    pos++
                    val right = parseUnary()
                    left = if (token.char == '*') {
                        left.multiply(right, mathContext)
                    } else {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Division by zero")
                        }
                        left.divide(right, mathContext)
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): BigDecimal {
            if (pos < tokens.size) {
                val token = tokens[pos]
                if (token is Token.Op && token.char == '-') {
                    pos++
                    return parseUnary().negate()
                }
                if (token is Token.Op && token.char == '+') {
                    pos++
                    return parseUnary()
                }
            }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var value = parsePrimary()
            while (pos < tokens.size && tokens[pos] is Token.Percent) {
                pos++
                value = value.divide(BigDecimal(100), mathContext)
            }
            return value
        }

        private fun parsePrimary(): BigDecimal {
            if (pos >= tokens.size) throw IllegalArgumentException("Unexpected end")
            return when (val token = tokens[pos]) {
                is Token.Number -> {
                    pos++
                    // Implicit multiplication if followed directly by '(' handled in tokenize
                    token.value
                }
                is Token.LParen -> {
                    pos++
                    val inner = parseExpression()
                    if (pos >= tokens.size || tokens[pos] !is Token.RParen) {
                        throw IllegalArgumentException("Missing closing paren")
                    }
                    pos++
                    inner
                }
                else -> throw IllegalArgumentException("Unexpected token: $token")
            }
        }
    }
}
