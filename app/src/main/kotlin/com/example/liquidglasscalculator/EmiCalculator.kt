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
  val yearlyBreakdown: List<YearAmortization>,
  val monthlyBreakdown: List<MonthAmortization> = emptyList()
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

@Immutable
data class MonthAmortization(
  val month: Int,
  val emiPaid: Double,
  val principalPaid: Double,
  val interestPaid: Double,
  val endingBalance: Double
)

@Immutable
data class PrepaymentSavingsResult(
  val originalMonths: Int,
  val newMonths: Int,
  val monthsSaved: Int,
  val originalTotalInterest: Double,
  val newTotalInterest: Double,
  val interestSaved: Double,
  val originalTotalPayment: Double,
  val newTotalPayment: Double,
  val extraMonthlyApplied: Double,
  val lumpSumApplied: Double
) {
  val isValid: Boolean get() = originalMonths > 0 && newMonths > 0
}

object EmiCalculator {

  fun calculate(
    principal: Double,
    annualRatePercent: Double,
    tenureMonths: Int,
    includeYearlyBreakdown: Boolean = true,
    includeMonthlyBreakdown: Boolean = false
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
        yearlyBreakdown = emptyList(),
        monthlyBreakdown = emptyList()
      )
    }

    val monthlyRate = annualRatePercent / 12.0 / 100.0
    val emiRaw = computeRawEmi(principal, monthlyRate, tenureMonths)

    val monthlyEmi = round2(emiRaw)
    val totalRepayment = round2(emiRaw * tenureMonths)
    val totalInterest = round2((totalRepayment - principal).coerceAtLeast(0.0))

    val principalFraction = if (totalRepayment > 0.0) {
      (principal / totalRepayment).toFloat().coerceIn(0f, 1f)
    } else {
      1f
    }
    val interestFraction = (1f - principalFraction).coerceIn(0f, 1f)

    val needLoop = includeYearlyBreakdown || includeMonthlyBreakdown
    val yearly = if (includeYearlyBreakdown) mutableListOf<YearAmortization>() else null
    val monthly = if (includeMonthlyBreakdown) mutableListOf<MonthAmortization>() else null

    if (needLoop) {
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
          monthly?.add(
            MonthAmortization(
              month = monthIndex,
              emiPaid = round2(principalForMonth + interestForMonth),
              principalPaid = round2(principalForMonth),
              interestPaid = round2(interestForMonth),
              endingBalance = round2(balance)
            )
          )
        }
        yearly?.add(
          YearAmortization(
            year = yearIndex,
            principalPaid = round2(yearPrincipal),
            interestPaid = round2(yearInterest),
            endingBalance = round2(balance)
          )
        )
        yearIndex++
      }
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
      yearlyBreakdown = yearly ?: emptyList(),
      monthlyBreakdown = monthly ?: emptyList()
    )
  }

  /**
   * Simulates early repayment impact via recurring extra monthly payment and/or a one-time
   * lump-sum prepayment applied at [lumpSumAtMonth] (1-indexed). Keeps standard monthly EMI
   * constant so extra payments directly shorten loan tenure and slash compound interest.
   */
  fun calculatePrepayment(
    principal: Double,
    annualRatePercent: Double,
    tenureMonths: Int,
    extraMonthlyPayment: Double,
    lumpSumAmount: Double,
    lumpSumAtMonth: Int = 1
  ): PrepaymentSavingsResult {
    val baseline = calculate(
      principal = principal,
      annualRatePercent = annualRatePercent,
      tenureMonths = tenureMonths,
      includeYearlyBreakdown = false,
      includeMonthlyBreakdown = false
    )
    if (!baseline.isValid) {
      return PrepaymentSavingsResult(
        originalMonths = 0,
        newMonths = 0,
        monthsSaved = 0,
        originalTotalInterest = 0.0,
        newTotalInterest = 0.0,
        interestSaved = 0.0,
        originalTotalPayment = 0.0,
        newTotalPayment = 0.0,
        extraMonthlyApplied = 0.0,
        lumpSumApplied = 0.0
      )
    }

    val safeExtraMonthly = extraMonthlyPayment.coerceAtLeast(0.0).let { if (it.isFinite()) it else 0.0 }
    val safeLumpSum = lumpSumAmount.coerceAtLeast(0.0).let { if (it.isFinite()) it else 0.0 }
    val safeLumpMonth = lumpSumAtMonth.coerceIn(1, tenureMonths)
    val monthlyRate = annualRatePercent / 12.0 / 100.0
    val baseEmi = computeRawEmi(principal, monthlyRate, tenureMonths)

    var balance = principal
    var month = 0
    var newTotalInterest = 0.0
    var newTotalPaid = 0.0

    while (balance > 0.01 && month < tenureMonths * 2) {
      month++
      val interestForMonth = balance * monthlyRate
      newTotalInterest += interestForMonth

      var scheduledPrincipal = baseEmi - interestForMonth
      if (scheduledPrincipal < 0.0) scheduledPrincipal = 0.0

      var extraPrincipal = safeExtraMonthly
      if (month == safeLumpMonth && safeLumpSum > 0.0) {
        extraPrincipal += safeLumpSum
      }

      var totalPrincipalReduction = scheduledPrincipal + extraPrincipal
      if (totalPrincipalReduction > balance) {
        totalPrincipalReduction = balance
      }

      val actualOutflow = interestForMonth + totalPrincipalReduction
      newTotalPaid += actualOutflow
      balance = (balance - totalPrincipalReduction).coerceAtLeast(0.0)
    }

    val roundedNewInterest = round2(newTotalInterest.coerceAtLeast(0.0))
    val roundedNewPayment = round2(newTotalPaid.coerceAtLeast(baseline.principalAmount))
    val monthsSaved = (tenureMonths - month).coerceAtLeast(0)
    val interestSaved = round2((baseline.totalInterest - roundedNewInterest).coerceAtLeast(0.0))

    return PrepaymentSavingsResult(
      originalMonths = tenureMonths,
      newMonths = month,
      monthsSaved = monthsSaved,
      originalTotalInterest = baseline.totalInterest,
      newTotalInterest = roundedNewInterest,
      interestSaved = interestSaved,
      originalTotalPayment = baseline.totalRepayment,
      newTotalPayment = roundedNewPayment,
      extraMonthlyApplied = safeExtraMonthly,
      lumpSumApplied = safeLumpSum
    )
  }

  private fun computeRawEmi(principal: Double, monthlyRate: Double, tenureMonths: Int): Double {
    if (monthlyRate == 0.0) return principal / tenureMonths
    val factor = (1.0 + monthlyRate).pow(tenureMonths)
    return if (!factor.isFinite() || factor <= 1.0) {
      principal / tenureMonths
    } else {
      principal * monthlyRate * factor / (factor - 1.0)
    }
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

  fun buildPrepaymentShareText(
    principal: Double,
    annualRatePercent: Double,
    prepay: PrepaymentSavingsResult,
    symbol: String
  ): String = buildString {
    appendLine("CALIX — EMI Prepayment Savings")
    appendLine("------------------------------")
    appendLine("Loan: ${formatCurrency(principal, symbol)} @ ${String.format(Locale.US, "%.2f", annualRatePercent)}%")
    appendLine("Extra Monthly: ${formatCurrency(prepay.extraMonthlyApplied, symbol)}")
    appendLine("One-Time Lump Sum: ${formatCurrency(prepay.lumpSumApplied, symbol)}")
    appendLine()
    appendLine("Interest Saved: ${formatCurrency(prepay.interestSaved, symbol)}")
    appendLine("Time Saved: ${prepay.monthsSaved} months (${prepay.newMonths} vs ${prepay.originalMonths} mos)")
    appendLine("New Total Payment: ${formatCurrency(prepay.newTotalPayment, symbol)}")
  }.trim()
}
