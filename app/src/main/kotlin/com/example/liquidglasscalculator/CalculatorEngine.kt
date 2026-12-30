package com.example.liquidglasscalculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleUnit {
  DEG,
  RAD
}

object CalculatorEngine {

  private val displayMathContext = MathContext(12, RoundingMode.HALF_UP)
  private const val MAX_FACTORIAL = 170

  fun evaluate(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): String {
    val prepared = prepareExpression(expression)
    if (prepared.isBlank()) return "0"
    return try {
      val result = Parser(prepared, angleUnit).parse()
      if (!result.isFinite()) return "Error"
      formatNumber(result)
    } catch (_: Exception) {
      "Error"
    }
  }

  fun evaluatePreview(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): String? {
    val trimmed = expression.trim()
    if (trimmed.isEmpty()) return null
    val last = trimmed.last()
    if (last in listOf('+', '−', '×', '÷', '-', '*', '/', '^', '(', '.', 'd')) {
      return null
    }
    // Skip preview if it's just a single plain number
    if (trimmed.all { it.isDigit() || it == '.' } ||
      (trimmed.startsWith("-") && trimmed.drop(1).all { it.isDigit() || it == '.' })
    ) {
      return null
    }
    return try {
      val prepared = prepareExpression(trimmed)
      val result = Parser(prepared, angleUnit).parse()
      if (!result.isFinite()) return null
      formatNumber(result)
    } catch (_: Exception) {
      null
    }
  }

  fun evaluateToDouble(expression: String, angleUnit: AngleUnit = AngleUnit.DEG): Double? {
    val prepared = prepareExpression(expression)
    if (prepared.isBlank()) return 0.0
    return try {
      val result = Parser(prepared, angleUnit).parse()
      if (result.isFinite()) result else null
    } catch (_: Exception) {
      null
    }
  }

  fun smartParenthesis(expression: String): String {
    val openCount = expression.count { it == '(' }
    val closeCount = expression.count { it == ')' }
    val last = expression.trimEnd().lastOrNull()
    return if (openCount > closeCount && last != null &&
      (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%')
    ) {
      ")"
    } else {
      "("
    }
  }

  fun formatNumber(value: Double): String {
    if (!value.isFinite()) return "Error"
    val clean = if (abs(value) < 1e-13) 0.0 else value
    if (clean == 0.0) return "0"

    val absVal = abs(clean)
    return if (absVal >= 1e12 || absVal < 1e-9) {
      val bd = BigDecimal.valueOf(clean).round(MathContext(8, RoundingMode.HALF_UP)).stripTrailingZeros()
      bd.toString()
    } else {
      val bd = BigDecimal.valueOf(clean).round(displayMathContext).stripTrailingZeros()
      val plain = bd.toPlainString()
      if (plain.length > 14) {
        BigDecimal.valueOf(clean).round(MathContext(9, RoundingMode.HALF_UP)).stripTrailingZeros().toString()
      } else {
        plain
      }
    }
  }

  private fun prepareExpression(raw: String): String {
    var s = raw
      .replace('×', '*')
      .replace('÷', '/')
      .replace('−', '-')
      .replace("∛(", "cbrt(")
      .replace("log₂(", "log2(")
      .replace("mod", "%M%") // internal infix marker for modulo so '%' percentage stays untouched
      .replace(" ", "")
      .replace(",", "")

    val open = s.count { it == '(' }
    val close = s.count { it == ')' }
    if (open > close) {
      s += ")".repeat(open - close)
    }
    return s
  }

  private class Parser(
    private val input: String,
    private val angleUnit: AngleUnit
  ) {
    private var pos = 0

    fun parse(): Double {
      val value = parseAddSub()
      if (pos < input.length) {
        throw IllegalArgumentException("Unexpected trailing char '${input[pos]}' at $pos")
      }
      return value
    }

    private fun peek(): Char? = if (pos < input.length) input[pos] else null

    private fun peekAt(offset: Int): Char? =
      if (pos + offset < input.length) input[pos + offset] else null

    private fun consume(): Char = input[pos++]

    private fun match(c: Char): Boolean {
      if (peek() == c) {
        pos++
        return true
      }
      return false
    }

    private fun isModMarkerNext(): Boolean =
      peek() == '%' && peekAt(1) == 'M' && peekAt(2) == '%'

    private fun parseAddSub(): Double {
      var left = parseMulDiv()
      while (true) {
        val op = peek()
        if (op == '+' || op == '-') {
          consume()
          val savedPos = pos
          val (right, wasPercent) = parseMulDivWithPercentFlag()
          left = when {
            op == '+' && wasPercent -> left + (left * right)
            op == '-' && wasPercent -> left - (left * right)
            op == '+' -> left + right
            else -> left - right
          }
          if (pos == savedPos) throw IllegalArgumentException("Expected operand after $op")
        } else {
          break
        }
      }
      return left
    }

    private fun parseMulDivWithPercentFlag(): Pair<Double, Boolean> {
      val startPos = pos
      val value = parseUnaryPowerPostfix()
      val endedWithPercent = pos > startPos && input.getOrNull(pos - 1) == '%' &&
        !isModMarkerNext() &&
        peek() !in listOf('*', '/', '^', '(', 'π', 'e', '√') &&
        !(peek()?.isLetter() == true)
      if (endedWithPercent && (peek() == '+' || peek() == '-' || peek() == ')' || peek() == null)) {
        return value to true
      }
      var left = value
      while (true) {
        val op = peek()
        when {
          isModMarkerNext() -> {
            pos += 3
            val right = parseUnaryPowerPostfix()
            if (right == 0.0) throw ArithmeticException("Modulo by zero")
            left %= right
          }
          op == '*' -> {
            consume()
            left *= parseUnaryPowerPostfix()
          }
          op == '/' -> {
            consume()
            val right = parseUnaryPowerPostfix()
            if (right == 0.0) throw ArithmeticException("Division by zero")
            left /= right
          }
          isImplicitMulStart(op) -> {
            left *= parseUnaryPowerPostfix()
          }
          else -> break
        }
      }
      return left to false
    }

    private fun parseMulDiv(): Double = parseMulDivWithPercentFlag().first

    private fun isImplicitMulStart(c: Char?): Boolean {
      if (c == null) return false
      return c == '(' || c == 'π' || c == '√' || c.isLetter()
    }

    private fun parseUnaryPowerPostfix(): Double {
      return when (peek()) {
        '+' -> {
          consume()
          parseUnaryPowerPostfix()
        }
        '-' -> {
          consume()
          -parseUnaryPowerPostfix()
        }
        else -> parsePower()
      }
    }

    // Right-associative power: 2^3^2 = 2^(3^2) = 512
    private fun parsePower(): Double {
      var base = parsePostfix()
      if (match('^')) {
        val exponent = parseUnaryPowerPostfix()
        base = base.pow(exponent)
      }
      return base
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        if (isModMarkerNext()) break
        when (peek()) {
          '%' -> {
            consume()
            value /= 100.0
          }
          '!' -> {
            consume()
            value = factorial(value)
          }
          else -> break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val c = peek() ?: throw IllegalArgumentException("Unexpected end of expression")
      return when {
        c == '(' -> {
          consume()
          val value = parseAddSub()
          if (!match(')')) throw IllegalArgumentException("Missing closing parenthesis")
          value
        }
        c == 'π' -> {
          consume()
          Math.PI
        }
        c == '√' -> {
          consume()
          val arg = if (match('(')) {
            val v = parseAddSub()
            if (!match(')')) throw IllegalArgumentException("Missing closing parenthesis")
            v
          } else {
            parseUnaryPowerPostfix()
          }
          if (arg < 0.0) throw ArithmeticException("Square root of negative number")
          sqrt(arg)
        }
        c.isDigit() || c == '.' -> parseNumber()
        c.isLetter() -> parseIdentifier()
        else -> throw IllegalArgumentException("Unexpected char '$c'")
      }
    }

    private fun parseNumber(): Double {
      val start = pos
      var dotCount = 0
      while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
        if (input[pos] == '.') dotCount++
        if (dotCount > 1) throw IllegalArgumentException("Invalid number format")
        pos++
      }
      // Support scientific notation like 1.5E-4 or 2e5
      if (pos < input.length && input[pos] == 'E') {
        val saved = pos
        pos++
        if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
        val expStart = pos
        while (pos < input.length && input[pos].isDigit()) pos++
        if (pos == expStart) {
          pos = saved
        }
      }
      val token = input.substring(start, pos)
      return token.toDouble()
    }

    private fun parseIdentifier(): Double {
      val start = pos
      while (pos < input.length && (input[pos].isLetter() || (pos > start && input[pos].isDigit()))) {
        pos++
      }
      val name = input.substring(start, pos).lowercase()
      if (name == "e") return Math.E

      val arg = if (match('(')) {
        val v = parseAddSub()
        if (!match(')')) throw IllegalArgumentException("Missing closing parenthesis")
        v
      } else {
        parseUnaryPowerPostfix()
      }

      return when (name) {
        "sin" -> cleanTrig(sin(toRadians(arg)))
        "cos" -> cleanTrig(cos(toRadians(arg)))
        "tan" -> {
          val rad = toRadians(arg)
          val c = cos(rad)
          if (abs(c) < 1e-12) throw ArithmeticException("Undefined tangent")
          cleanTrig(sin(rad) / c)
        }
        "asin" -> {
          if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
          fromRadians(asin(arg))
        }
        "acos" -> {
          if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error")
          fromRadians(acos(arg))
        }
        "atan" -> fromRadians(atan(arg))
        "sinh" -> cleanTrig(sinh(arg))
        "cosh" -> cleanTrig(cosh(arg))
        "tanh" -> cleanTrig(tanh(arg))
        "ln" -> {
          if (arg <= 0.0) throw ArithmeticException("Domain error")
          ln(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw ArithmeticException("Domain error")
          log10(arg)
        }
        "log2" -> {
          if (arg <= 0.0) throw ArithmeticException("Domain error")
          log2(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw ArithmeticException("Domain error")
          sqrt(arg)
        }
        "cbrt" -> cbrt(arg)
        "abs" -> abs(arg)
        "exp" -> exp(arg)
        else -> throw IllegalArgumentException("Unknown function: $name")
      }
    }

    private fun toRadians(angle: Double): Double =
      if (angleUnit == AngleUnit.DEG) Math.toRadians(angle) else angle

    private fun fromRadians(radians: Double): Double =
      if (angleUnit == AngleUnit.DEG) Math.toDegrees(radians) else radians

    private fun cleanTrig(v: Double): Double = if (abs(v) < 1e-12) 0.0 else v

    private fun factorial(v: Double): Double {
      if (v < 0.0 || v != kotlin.math.floor(v) || v > MAX_FACTORIAL) {
        throw ArithmeticException("Invalid factorial input")
      }
      val n = v.toInt()
      var result = 1.0
      for (i in 2..n) {
        result *= i
      }
      return result
    }
  }
}
