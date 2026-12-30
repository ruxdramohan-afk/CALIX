package com.example.liquidglasscalculator

import androidx.compose.runtime.Immutable
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

@Immutable
data class EmiResult(
  val monthlyEmi: Double,
  val totalInterest: Double,
  val totalRepayment: Double,
  val principalAmount: Double,
  val tenureMonths: Int,
  val annualRatePercent: Double,
  val principalFraction: Float,
  val interestFraction: Float,
  val yearlyBreakdown: List<YearAmortization>
) {
  val isValid: Boolean get() = principalAmount > 0.0 && tenureMonths > 0
}

@Immutable
data class YearAmortization(
  val year: Int,
  val principalPaid: Double,
  val interestPaid: Double,
  val endingBalance: Double
)

object EmiCalculator {

  fun calculate(
    principal: Double,
    annualRatePercent: Double,
    tenureMonths: Int,
    includeBreakdown: Boolean = true
  ): EmiResult {
    if (principal <= 0.0 || !principal.isFinite() ||
      annualRatePercent < 0.0 || !annualRatePercent.isFinite() ||
      tenureMonths <= 0
    ) {
      return EmiResult(
        monthlyEmi = 0.0,
        totalInterest = 0.0,
        totalRepayment = 0.0,
        principalAmount = 0.0,
        tenureMonths = 0,
        annualRatePercent = 0.0,
        principalFraction = 1f,
        interestFraction = 0f,
        yearlyBreakdown = emptyList()
      )
    }

    val emiRaw: Double
    val monthlyRate = annualRatePercent / 12.0 / 100.0

    emiRaw = if (monthlyRate == 0.0) {
      principal / tenureMonths
    } else {
      val factor = (1.0 + monthlyRate).pow(tenureMonths)
      if (!factor.isFinite() || factor <= 1.0) {
        principal / tenureMonths
      } else {
        principal * monthlyRate * factor / (factor - 1.0)
      }
    }

    val monthlyEmi = round2(emiRaw)
    val totalRepayment = round2(emiRaw * tenureMonths)
    val totalInterest = round2((totalRepayment - principal).coerceAtLeast(0.0))

    val principalFraction = if (totalRepayment > 0.0) {
      (principal / totalRepayment).toFloat().coerceIn(0f, 1f)
    } else {
      1f
    }
    val interestFraction = (1f - principalFraction).coerceIn(0f, 1f)

    // Yearly reducing-balance amortization schedule (computed on demand when expanded)
    val yearly = if (!includeBreakdown) {
      emptyList()
    } else {
      val list = mutableListOf<YearAmortization>()
      var balance = principal
      var monthIndex = 0
      var yearIndex = 1
      while (monthIndex < tenureMonths && balance > 0.01) {
        var yearPrincipal = 0.0
        var yearInterest = 0.0
        val monthsThisYear = minOf(12, tenureMonths - monthIndex)
        repeat(monthsThisYear) {
          val interestForMonth = balance * monthlyRate
          var principalForMonth = emiRaw - interestForMonth
          if (principalForMonth > balance) {
            principalForMonth = balance
          }
          yearInterest += interestForMonth
          yearPrincipal += principalForMonth
          balance = (balance - principalForMonth).coerceAtLeast(0.0)
          monthIndex++
        }
        list.add(
          YearAmortization(
            year = yearIndex,
            principalPaid = round2(yearPrincipal),
            interestPaid = round2(yearInterest),
            endingBalance = round2(balance)
          )
        )
        yearIndex++
      }
      list
    }

    return EmiResult(
      monthlyEmi = monthlyEmi,
      totalInterest = totalInterest,
      totalRepayment = totalRepayment,
      principalAmount = round2(principal),
      tenureMonths = tenureMonths,
      annualRatePercent = annualRatePercent,
      principalFraction = principalFraction,
      interestFraction = interestFraction,
      yearlyBreakdown = yearly
    )
  }

  fun round2(value: Double): Double {
    if (!value.isFinite()) return 0.0
    return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
  }

  private val inFormatter = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
  }
  private val usFormatter = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getNumberInstance(Locale.US)
  }

  fun formatCurrency(amount: Double, symbol: String, showDecimals: Boolean = false): String {
    val nf = (if (symbol == "₹") inFormatter.get() else usFormatter.get())
      ?: NumberFormat.getNumberInstance(Locale.US)
    nf.minimumFractionDigits = if (showDecimals) 2 else 0
    nf.maximumFractionDigits = if (showDecimals) 2 else 0
    return "$symbol${nf.format(if (showDecimals) amount else kotlin.math.round(amount))}"
  }

  fun buildShareText(result: EmiResult, symbol: String): String {
    val years = result.tenureMonths / 12
    val remMonths = result.tenureMonths % 12
    val tenureText = buildString {
      if (years > 0) append("$years yr${if (years > 1) "s" else ""}")
      if (years > 0 && remMonths > 0) append(" ")
      if (remMonths > 0 || years == 0) append("$remMonths mo${if (remMonths != 1) "s" else ""}")
    }
    return buildString {
      appendLine("CALIX — EMI Calculation Summary")
      appendLine("-------------------------------")
      appendLine("Loan Amount: ${formatCurrency(result.principalAmount, symbol)}")
      appendLine("Interest Rate: ${String.format(Locale.US, "%.2f", result.annualRatePercent)}% p.a.")
      appendLine("Tenure: $tenureText (${result.tenureMonths} months)")
      appendLine()
      appendLine("Monthly EMI: ${formatCurrency(result.monthlyEmi, symbol, showDecimals = true)}")
      appendLine("Total Interest: ${formatCurrency(result.totalInterest, symbol)}")
      appendLine("Total Repayment: ${formatCurrency(result.totalRepayment, symbol)}")
    }.trim()
  }
}
