package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MiniGameGeneratorsTest {

    @Test
    fun numberSequenceFollowsExactPatternAndMemoryMode() {
        val gen = MiniGameGenerators(Random(42))
        repeat(60) { i ->
            val level = (i % 3) + 1
            val q = gen.generateNumberSequence(roundNumber = (i % 10) + 1, level = level)

            assertEquals(9, q.firstNine.size)
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue("Missing answer must be in options", q.missingValue in q.options)
            assertTrue("Options must be positive", q.options.all { it >= 1 })
            assertEquals("Memory mode must be active on level 2+", level >= 2, q.memoryMode)

            val full = q.firstNine + q.missingValue
            when (q.pattern) {
                SequencePattern.FIBONACCI -> {
                    for (idx in 2..9) {
                        assertEquals(full[idx - 1] + full[idx - 2], full[idx])
                    }
                }
                SequencePattern.GROWING_DIFF -> {
                    val d0 = full[1] - full[0]
                    for (idx in 1..9) {
                        assertEquals(d0 + (idx - 1), full[idx] - full[idx - 1])
                    }
                }
            }
        }
    }

    @Test
    fun gridRecallScalesCountWithLevelAndBoundsTo3Through8() {
        val gen = MiniGameGenerators(Random(7))
        assertEquals(3, gen.generateGridRecall(1, 1).targetCount)
        assertEquals(4, gen.generateGridRecall(2, 2).targetCount)
        assertEquals(5, gen.generateGridRecall(3, 3).targetCount)
        assertEquals(8, gen.generateGridRecall(4, 9).targetCount)

        val q = gen.generateGridRecall(1, 2)
        assertEquals(q.targetCount, q.targetCells.size)
        assertTrue(q.targetCells.all { it in 0 until 16 })
    }

    @Test
    fun reverseDigitsMatchesExpectedReverseAndLength() {
        val gen = MiniGameGenerators(Random(99))
        for (level in 1..3) {
            val q = gen.generateReverseDigits(1, level)
            val expectedLen = 3 + (level - 1)
            assertEquals(expectedLen, q.digits.size)
            assertTrue(q.digits.all { it in 0..9 })
            assertEquals(q.digits.reversed().joinToString(""), q.expectedReverse)
        }
    }

    @Test
    fun oddOneOutIsStrictlyUnambiguous() {
        val gen = MiniGameGenerators(Random(2026))
        repeat(100) { i ->
            val level = (i % 3) + 1
            val q = gen.generateOddOneOut(1, level)
            assertEquals(5, q.numbers.size)
            assertEquals(5, q.numbers.toSet().size)
            assertTrue(q.oddValue in q.numbers)
            assertTrue(
                "Generated Odd One Out must be unambiguous: ${q.numbers}, odd=${q.oddValue}, rule=${q.rule}",
                gen.isUnambiguousOddOneOut(q.numbers, q.oddValue, q.rule)
            )
        }
        // Ambiguous case: 2,4,6,8 are even AND <10 while 15 is odd & mult of 3 & mult of 5
        assertFalse(gen.isUnambiguousOddOneOut(listOf(2, 4, 6, 8, 15), 15, OddRule.EVEN))
    }

    @Test
    fun symbolMathHasWholeNumberUniqueSolutionsAnd4Options() {
        val gen = MiniGameGenerators(Random(314))
        repeat(90) { i ->
            val level = (i % 3) + 1
            val q = gen.generateSymbolMath(1, level)
            assertTrue("Must have 2 or 3 equations", q.equations.size in 2..3)
            assertTrue("Answer must be positive whole number", q.answerValue >= 1)
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue("Answer must be included in options", q.answerValue in q.options)
            assertTrue("All options must be positive whole numbers", q.options.all { it >= 1 })
        }
    }

    @Test
    fun flashMathEnforcesLevelRulesWholeDivisionAndPowerPairs() {
        val gen = MiniGameGenerators(Random(777))
        val validPowerPairs = buildSet {
            for (b in 2..9) {
                add(b to 2)
                add(b to 3)
            }
            add(2 to 4)
            add(2 to 5)
        }

        // Level 1: Sum only, 3 numbers, 1.5s
        repeat(25) {
            val q = gen.generateFlashMath(1, 1)
            assertEquals(FlashOp.SUM, q.operation)
            assertEquals(3, q.numbers.size)
            assertEquals(1500L, q.flashDurationMs)
            assertEquals(q.numbers.sum(), q.answerValue)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answerValue in q.options)
        }

        // Level 2: Sum (4), Mul (3), Div (3), 1.2s, no Power
        val l2Ops = mutableSetOf<FlashOp>()
        repeat(60) {
            val q = gen.generateFlashMath(1, 2)
            l2Ops.add(q.operation)
            assertEquals(1200L, q.flashDurationMs)
            assertTrue("Power must not appear on Level 2", q.operation != FlashOp.POWER)
            when (q.operation) {
                FlashOp.SUM -> {
                    assertEquals(4, q.numbers.size)
                    assertEquals(q.numbers.sum(), q.answerValue)
                }
                FlashOp.MULTIPLICATION -> {
                    assertEquals(3, q.numbers.size)
                    assertEquals(q.numbers.reduce { a, b -> a * b }, q.answerValue)
                }
                FlashOp.DIVISION -> {
                    assertEquals(3, q.numbers.size)
                    val (a, b, c) = q.numbers
                    assertEquals("First division must be exact", 0, a % b)
                    assertEquals("Second division must be exact", 0, (a / b) % c)
                    assertEquals((a / b) / c, q.answerValue)
                }
                FlashOp.POWER -> error("Unexpected Power on Level 2")
            }
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answerValue in q.options)
        }
        assertTrue(FlashOp.MULTIPLICATION in l2Ops && FlashOp.DIVISION in l2Ops)

        // Level 3: adds Power, Sum uses 5 nums, 0.8s
        val l3Ops = mutableSetOf<FlashOp>()
        repeat(100) {
            val q = gen.generateFlashMath(1, 3)
            l3Ops.add(q.operation)
            assertEquals(800L, q.flashDurationMs)
            when (q.operation) {
                FlashOp.SUM -> {
                    assertEquals(5, q.numbers.size)
                    assertEquals(q.numbers.sum(), q.answerValue)
                }
                FlashOp.MULTIPLICATION -> {
                    assertEquals(3, q.numbers.size)
                    assertEquals(q.numbers.reduce { a, b -> a * b }, q.answerValue)
                }
                FlashOp.DIVISION -> {
                    assertEquals(3, q.numbers.size)
                    val (a, b, c) = q.numbers
                    assertEquals(0, a % b)
                    assertEquals(0, (a / b) % c)
                    assertEquals((a / b) / c, q.answerValue)
                }
                FlashOp.POWER -> {
                    assertEquals(2, q.numbers.size)
                    val pair = q.numbers[0] to q.numbers[1]
                    assertTrue("Invalid power pair $pair", pair in validPowerPairs)
                    var expected = 1
                    repeat(pair.second) { expected *= pair.first }
                    assertEquals(expected, q.answerValue)
                }
            }
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answerValue in q.options)
        }
        assertTrue(FlashOp.POWER in l3Ops)
    }
}
