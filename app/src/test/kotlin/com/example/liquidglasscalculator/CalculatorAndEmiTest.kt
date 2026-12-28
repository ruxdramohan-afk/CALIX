package com.example.liquidglasscalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorAndEmiTest {

  @Test
  fun basicArithmeticAndPrecedence() {
    assertEquals("14", CalculatorEngine.evaluate("2+3×4"))
    assertEquals("20", CalculatorEngine.evaluate("(2+3)×4"))
    assertEquals("0.3", CalculatorEngine.evaluate("0.1+0.2"))
    assertEquals("Error", CalculatorEngine.evaluate("10÷0"))
  }

  @Test
  fun percentageSemantics() {
    assertEquals("0.5", CalculatorEngine.evaluate("50%"))
    assertEquals("220", CalculatorEngine.evaluate("200+10%"))
    assertEquals("180", CalculatorEngine.evaluate("200−10%"))
    assertEquals("20", CalculatorEngine.evaluate("200×10%"))
  }

  @Test
  fun parenthesesAndImplicitMultiplication() {
    assertEquals("14", CalculatorEngine.evaluate("2(3+4)"))
    assertEquals("6", CalculatorEngine.evaluate("(2)(3)"))
    assertEquals("12", CalculatorEngine.evaluate("3(4")) // auto-closes paren
    assertEquals("(", CalculatorEngine.smartParenthesis("2+"))
    assertEquals(")", CalculatorEngine.smartParenthesis("(2+3"))
  }

  @Test
  fun scientificFunctionsAndAngles() {
    assertEquals("0.5", CalculatorEngine.evaluate("sin(30)", AngleUnit.DEG))
    assertEquals("1", CalculatorEngine.evaluate("cos(0)", AngleUnit.DEG))
    assertEquals("1", CalculatorEngine.evaluate("tan(45)", AngleUnit.DEG))
    assertEquals("30", CalculatorEngine.evaluate("asin(0.5)", AngleUnit.DEG))
    assertEquals("0", CalculatorEngine.evaluate("ln(1)"))
    assertEquals("2", CalculatorEngine.evaluate("log(100)"))
    assertEquals("9", CalculatorEngine.evaluate("√(81)"))
    assertEquals("512", CalculatorEngine.evaluate("2^3^2"))
    assertEquals("120", CalculatorEngine.evaluate("5!"))
    assertEquals("Error", CalculatorEngine.evaluate("√(-4)"))
    assertEquals("Error", CalculatorEngine.evaluate("ln(0)"))
  }

  @Test
  fun livePreviewSkipsIncompleteOrPlainNumbers() {
    assertNull(CalculatorEngine.evaluatePreview("42"))
    assertNull(CalculatorEngine.evaluatePreview("12+"))
    assertEquals("24", CalculatorEngine.evaluatePreview("12×2"))
  }

  @Test
  fun emiStandardReducingBalance() {
    // 10,00,000 at 8.5% for 5 years (60 months)
    val res = EmiCalculator.calculate(
      principal = 1_000_000.0,
      annualRatePercent = 8.5,
      tenureMonths = 60
    )
    assertTrue(res.isValid)
    assertEquals(20516.53, res.monthlyEmi, 0.05)
    assertEquals(res.principalAmount + res.totalInterest, res.totalRepayment, 0.05)
    assertEquals(5, res.yearlyBreakdown.size)
    assertEquals(0.0, res.yearlyBreakdown.last().endingBalance, 0.1)
  }

  @Test
  fun emiZeroInterestAndInvalidInputs() {
    val zeroRate = EmiCalculator.calculate(120_000.0, 0.0, 12)
    assertTrue(zeroRate.isValid)
    assertEquals(10_000.0, zeroRate.monthlyEmi, 0.01)
    assertEquals(0.0, zeroRate.totalInterest, 0.01)
    assertEquals(120_000.0, zeroRate.totalRepayment, 0.01)

    val invalid = EmiCalculator.calculate(0.0, 10.0, 12)
    assertEquals(false, invalid.isValid)
    assertEquals(0.0, invalid.monthlyEmi, 0.0)
  }
}
