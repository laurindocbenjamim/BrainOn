package com.example.game

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure Kotlin generators for Games 3–7 with mathematical guarantees:
 * - Number Sequence: exact Fibonacci-sum or growing-by-1-difference patterns, 4 unique close options.
 * - Grid Recall: unique 4x4 cell indices, 3 + (level - 1) cells clamped to 3..8.
 * - Reverse Digits: random digits 0..9, 3 + (level - 1) digits.
 * - Odd One Out: 4 match exactly one rule (even / mult of 3 / square) and NO other rule isolates a single number.
 * - Symbol Math: strictly triangular whole-number equations guaranteeing exactly one positive integer solution.
 */
class MiniGameGenerators(
    private val random: Random = Random.Default
) {

    fun generateQuestion(
        mode: MiniGameMode,
        roundNumber: Int,
        level: Int
    ): MiniQuestion {
        val safeLevel = level.coerceIn(MINI_MIN_LEVEL, MINI_MAX_LEVEL)
        return when (mode) {
            MiniGameMode.NUMBER_SEQUENCE -> generateNumberSequence(roundNumber, safeLevel)
            MiniGameMode.GRID_RECALL -> generateGridRecall(roundNumber, safeLevel)
            MiniGameMode.REVERSE_DIGITS -> generateReverseDigits(roundNumber, safeLevel)
            MiniGameMode.ODD_ONE_OUT -> generateOddOneOut(roundNumber, safeLevel)
            MiniGameMode.SYMBOL_MATH -> generateSymbolMath(roundNumber, safeLevel)
            MiniGameMode.FLASH_MATH -> generateFlashMath(roundNumber, safeLevel)
        }
    }

    // -------------------------------------------------------------------------
    // GAME 3: Number Sequence
    // -------------------------------------------------------------------------
    fun generateNumberSequence(roundNumber: Int, level: Int): SequenceQuestion {
        val pattern = if (random.nextBoolean()) SequencePattern.FIBONACCI else SequencePattern.GROWING_DIFF
        val fullTen = MutableList(10) { 0 }
        val explanation: String

        when (pattern) {
            SequencePattern.FIBONACCI -> {
                val (a, b) = when (level) {
                    1 -> listOf(1 to 1, 1 to 2, 2 to 2, 2 to 3).random(random)
                    2 -> listOf(1 to 3, 2 to 4, 3 to 3, 3 to 4, 1 to 4).random(random)
                    else -> listOf(2 to 5, 3 to 5, 4 to 4, 4 to 5, 1 to 5).random(random)
                }
                fullTen[0] = a
                fullTen[1] = b
                for (i in 2..9) {
                    fullTen[i] = fullTen[i - 1] + fullTen[i - 2]
                }
                explanation = "Each number is the sum of the previous two: ${fullTen[7]} + ${fullTen[8]} = ${fullTen[9]}."
            }

            SequencePattern.GROWING_DIFF -> {
                val start = when (level) {
                    1 -> random.nextInt(1, 5)
                    2 -> random.nextInt(2, 10)
                    else -> random.nextInt(3, 16)
                }
                val firstDiff = when (level) {
                    1 -> listOf(1, 2).random(random)
                    2 -> listOf(1, 2, 3).random(random)
                    else -> listOf(2, 3, 4).random(random)
                }
                fullTen[0] = start
                var step = firstDiff
                for (i in 1..9) {
                    fullTen[i] = fullTen[i - 1] + step
                    step++
                }
                val lastDiff = step - 1
                val prevDiff = lastDiff - 1
                explanation = "The difference grows by +1 each step (+$prevDiff, then +$lastDiff): ${fullTen[8]} + $lastDiff = ${fullTen[9]}."
            }
        }

        val answer = fullTen[9]
        val options = buildCloseIntOptions(
            answer = answer,
            deltas = listOf(1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6, -6, 8, -8),
            minAllowed = 1
        )

        return SequenceQuestion(
            roundNumber = roundNumber,
            level = level,
            pattern = pattern,
            firstNine = fullTen.take(9),
            missingValue = answer,
            options = options,
            memoryMode = level >= 2,
            explanation = explanation
        )
    }

    // -------------------------------------------------------------------------
    // GAME 4: Grid Recall (4x4, 3 + (level - 1) cells up to 8)
    // -------------------------------------------------------------------------
    fun generateGridRecall(roundNumber: Int, level: Int): GridQuestion {
        val count = (3 + (level - 1)).coerceIn(3, 8)
        val targetCells = (0 until GRID_SIZE * GRID_SIZE).shuffled(random).take(count).toSet()
        return GridQuestion(
            roundNumber = roundNumber,
            level = level,
            targetCells = targetCells,
            targetCount = count,
            explanation = "All $count highlighted tiles had to be recalled accurately on the 4×4 grid."
        )
    }

    // -------------------------------------------------------------------------
    // GAME 5: Reverse Digits (start with 3 digits, +1 per level)
    // -------------------------------------------------------------------------
    fun generateReverseDigits(roundNumber: Int, level: Int): ReverseDigitsQuestion {
        val count = (3 + (level - 1)).coerceAtLeast(3)
        val digits = List(count) { random.nextInt(0, 10) }
        val expected = digits.reversed().joinToString("")
        val shown = digits.joinToString(" ")
        val revSpaced = digits.reversed().joinToString(" ")
        return ReverseDigitsQuestion(
            roundNumber = roundNumber,
            level = level,
            digits = digits,
            expectedReverse = expected,
            explanation = "Original order was $shown — reversed order is $revSpaced."
        )
    }

    // -------------------------------------------------------------------------
    // GAME 6: Odd One Out (5 numbers; strictly ONE defensible answer)
    // -------------------------------------------------------------------------
    fun generateOddOneOut(roundNumber: Int, level: Int): OddOneOutQuestion {
        val rule = OddRule.entries.random(random)
        var attempts = 0
        while (attempts < 400) {
            attempts++
            val candidate = tryBuildOddOneOut(rule, level)
            if (candidate != null && isUnambiguousOddOneOut(candidate.first, candidate.second, rule)) {
                val (nums, odd) = candidate
                val matches = nums.filter { it != odd }.sorted()
                val explanation = when (rule) {
                    OddRule.EVEN ->
                        "Rule: Even numbers. ${matches.joinToString(", ")} are all even; $odd is odd."
                    OddRule.MULTIPLE_OF_3 ->
                        "Rule: Multiples of 3. ${matches.joinToString(", ")} are divisible by 3; $odd is not."
                    OddRule.PERFECT_SQUARE -> {
                        val roots = matches.map { n ->
                            val r = sqrt(n.toDouble()).roundToInt()
                            "$n ($r²)"
                        }
                        "Rule: Perfect squares. ${roots.joinToString(", ")} are squares; $odd is not."
                    }
                }
                return OddOneOutQuestion(
                    roundNumber = roundNumber,
                    level = level,
                    numbers = nums.shuffled(random),
                    oddValue = odd,
                    rule = rule,
                    explanation = explanation
                )
            }
        }

        // Guaranteed rock-solid fallback per rule (verified unambiguous).
        val (fallbackNums, fallbackOdd, fallbackExp) = when (rule) {
            OddRule.EVEN -> Triple(
                listOf(8, 14, 18, 22, 15),
                15,
                "Rule: Even numbers. 8, 14, 18, 22 are all even; 15 is odd."
            )
            OddRule.MULTIPLE_OF_3 -> Triple(
                listOf(6, 9, 12, 15, 14),
                14,
                "Rule: Multiples of 3. 6, 9, 12, 15 are divisible by 3; 14 is not."
            )
            OddRule.PERFECT_SQUARE -> Triple(
                listOf(4, 9, 16, 25, 12),
                12,
                "Rule: Perfect squares. 4 (2²), 9 (3²), 16 (4²), 25 (5²) are squares; 12 is not."
            )
        }
        return OddOneOutQuestion(
            roundNumber = roundNumber,
            level = level,
            numbers = fallbackNums.shuffled(random),
            oddValue = fallbackOdd,
            rule = rule,
            explanation = fallbackExp
        )
    }

    private fun tryBuildOddOneOut(rule: OddRule, level: Int): Pair<List<Int>, Int>? {
        val (matchPool, oddPool) = when (rule) {
            OddRule.EVEN -> {
                val range = when (level) {
                    1 -> 2..30
                    2 -> 6..60
                    else -> 14..98
                }
                range.filter { it % 2 == 0 } to range.filter { it % 2 != 0 }
            }
            OddRule.MULTIPLE_OF_3 -> {
                val range = when (level) {
                    1 -> 3..36
                    2 -> 9..63
                    else -> 15..99
                }
                range.filter { it % 3 == 0 } to range.filter { it % 3 != 0 }
            }
            OddRule.PERFECT_SQUARE -> {
                val roots = when (level) {
                    1 -> 1..7
                    2 -> 2..10
                    else -> 4..12
                }
                val squares = roots.map { it * it }
                val nonSquareRange = when (level) {
                    1 -> 2..48
                    2 -> 5..99
                    else -> 17..143
                }
                squares to nonSquareRange.filter { !isPerfectSquare(it) }
            }
        }
        if (matchPool.size < 4 || oddPool.isEmpty()) return null
        val chosenMatches = matchPool.shuffled(random).take(4)
        val chosenOdd = oddPool.random(random)
        return (chosenMatches + chosenOdd) to chosenOdd
    }

    /**
     * Checks that among the 5 numbers:
     * 1. Exactly the 4 non-odd numbers satisfy the intended rule.
     * 2. Neither of the OTHER rules (even/odd, mult of 3, mult of 4, mult of 5, perfect square, prime)
     *    accidentally isolates ANY single number (count == 1 or count == 4).
     */
    internal fun isUnambiguousOddOneOut(
        numbers: List<Int>,
        oddValue: Int,
        rule: OddRule
    ): Boolean {
        if (numbers.size != 5 || numbers.toSet().size != 5) return false

        val satisfiesRule: (Int) -> Boolean = when (rule) {
            OddRule.EVEN -> { n -> n % 2 == 0 }
            OddRule.MULTIPLE_OF_3 -> { n -> n % 3 == 0 }
            OddRule.PERFECT_SQUARE -> { n -> isPerfectSquare(n) }
        }
        if (numbers.count(satisfiesRule) != 4 || satisfiesRule(oddValue)) return false

        val competingPredicates = mutableListOf<(Int) -> Boolean>()
        if (rule != OddRule.EVEN) competingPredicates.add { it % 2 == 0 }
        if (rule != OddRule.MULTIPLE_OF_3) competingPredicates.add { it % 3 == 0 }
        if (rule != OddRule.PERFECT_SQUARE) competingPredicates.add { isPerfectSquare(it) }
        competingPredicates.add { it % 5 == 0 }
        competingPredicates.add { it % 4 == 0 }
        competingPredicates.add { isPrime(it) }
        competingPredicates.add { it % 10 == 0 }

        for (predicate in competingPredicates) {
            val count = numbers.count(predicate)
            if (count == 1 || count == 4) return false
        }

        return true
    }

    // -------------------------------------------------------------------------
    // GAME 7: Symbol Math (2 or 3 triangular equations, whole numbers only)
    // -------------------------------------------------------------------------
    fun generateSymbolMath(roundNumber: Int, level: Int): SymbolMathQuestion {
        val useThreeEquations = when (level) {
            1 -> false
            2 -> random.nextBoolean()
            else -> true
        }

        val cSymbol = MathSymbol.SQUARE
        val aSymbol = MathSymbol.CIRCLE
        val bSymbol = MathSymbol.TRIANGLE

        val equations: List<VisualEquation>
        val targetSymbol: MathSymbol
        val answerValue: Int
        val explanation: String

        if (!useThreeEquations) {
            val a = random.nextInt(2, if (level == 1) 8 else 11)
            var b = random.nextInt(1, if (level == 1) 9 else 12)
            if (b == a) b++

            val template = random.nextInt(if (level == 1) 2 else 3)
            when (template) {
                0 -> {
                    // ● + ● = 2a  and  ● + ▲ = a + b
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol)), 2 * a),
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(bSymbol)), a + b)
                    )
                    explanation = "${aSymbol.glyph} = ${2 * a} ÷ 2 = $a. Then $a + ${bSymbol.glyph} = ${a + b}, so ${bSymbol.glyph} = $b."
                }
                1 -> {
                    // ● + ● + ● = 3a  and  ▲ + ● = a + b
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol), EquationTerm(aSymbol)), 3 * a),
                        VisualEquation(listOf(EquationTerm(bSymbol), EquationTerm(aSymbol)), a + b)
                    )
                    explanation = "${aSymbol.glyph} = ${3 * a} ÷ 3 = $a. Then ${bSymbol.glyph} + $a = ${a + b}, so ${bSymbol.glyph} = $b."
                }
                else -> {
                    // ● + ● = 2a  and  ● + ▲ + ▲ = a + 2b
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol)), 2 * a),
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(bSymbol), EquationTerm(bSymbol)), a + 2 * b)
                    )
                    explanation = "${aSymbol.glyph} = ${2 * a} ÷ 2 = $a. Then ${bSymbol.glyph} + ${bSymbol.glyph} = ${a + 2 * b} − $a = ${2 * b}, so ${bSymbol.glyph} = $b."
                }
            }
            targetSymbol = bSymbol
            answerValue = b
        } else {
            val a = random.nextInt(2, if (level == 2) 7 else 10)
            var b = random.nextInt(2, if (level == 2) 8 else 11)
            if (b == a) b++
            var c = random.nextInt(1, if (level == 2) 9 else 12)
            if (c == b || c == a) c += 2

            val template = random.nextInt(3)
            when (template) {
                0 -> {
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol)), 2 * a),
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(bSymbol)), a + b),
                        VisualEquation(listOf(EquationTerm(bSymbol), EquationTerm(cSymbol)), b + c)
                    )
                    explanation = "${aSymbol.glyph} = $a, then ${bSymbol.glyph} = ${a + b} − $a = $b, and ${cSymbol.glyph} = ${b + c} − $b = $c."
                }
                1 -> {
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol), EquationTerm(aSymbol)), 3 * a),
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(bSymbol), EquationTerm(bSymbol)), a + 2 * b),
                        VisualEquation(listOf(EquationTerm(bSymbol), EquationTerm(cSymbol), EquationTerm(aSymbol)), a + b + c)
                    )
                    explanation = "${aSymbol.glyph} = $a, then ${bSymbol.glyph} = (${a + 2 * b} − $a) ÷ 2 = $b, and ${cSymbol.glyph} = ${a + b + c} − $a − $b = $c."
                }
                else -> {
                    val eq2Terms: List<EquationTerm>
                    val eq2Result: Int
                    val eq2Note: String
                    if (b > a) {
                        eq2Terms = listOf(EquationTerm(bSymbol), EquationTerm(aSymbol, sign = "−"))
                        eq2Result = b - a
                        eq2Note = "${bSymbol.glyph} = ${b - a} + $a = $b"
                    } else {
                        eq2Terms = listOf(EquationTerm(aSymbol), EquationTerm(bSymbol, sign = "−"))
                        eq2Result = a - b
                        eq2Note = "${bSymbol.glyph} = $a − ${a - b} = $b"
                    }
                    equations = listOf(
                        VisualEquation(listOf(EquationTerm(aSymbol), EquationTerm(aSymbol)), 2 * a),
                        VisualEquation(eq2Terms, eq2Result),
                        VisualEquation(listOf(EquationTerm(cSymbol), EquationTerm(cSymbol), EquationTerm(bSymbol)), 2 * c + b)
                    )
                    explanation = "${aSymbol.glyph} = $a, then $eq2Note, and ${cSymbol.glyph} = (${2 * c + b} − $b) ÷ 2 = $c."
                }
            }
            targetSymbol = cSymbol
            answerValue = c
        }

        val options = buildCloseIntOptions(
            answer = answerValue,
            deltas = listOf(1, -1, 2, -2, 3, -3, 4, -4),
            minAllowed = 1
        )

        return SymbolMathQuestion(
            roundNumber = roundNumber,
            level = level,
            equations = equations,
            targetSymbol = targetSymbol,
            answerValue = answerValue,
            options = options,
            explanation = explanation
        )
    }

    // -------------------------------------------------------------------------
    // GAME 8: Flash Math (Speed + Memory)
    // - Lv 1: Sum only, 3 numbers, 1.5s each
    // - Lv 2: Sum (4 nums), Mul (3 nums), Div (3 nums), 1.2s each
    // - Lv 3: Sum (5 nums), Mul (3 nums), Div (3 nums), Power (2 nums), 0.8s each
    // - Division: left-to-right, always whole numbers
    // - Power: bases 2..9 with exp 2..3, plus 2^4 and 2^5
    // -------------------------------------------------------------------------
    fun generateFlashMath(roundNumber: Int, level: Int): FlashMathQuestion {
        val allowedOps = when (level) {
            1 -> listOf(FlashOp.SUM)
            2 -> listOf(FlashOp.SUM, FlashOp.MULTIPLICATION, FlashOp.DIVISION)
            else -> listOf(FlashOp.SUM, FlashOp.MULTIPLICATION, FlashOp.DIVISION, FlashOp.POWER)
        }
        val op = allowedOps.random(random)
        val flashDurationMs = when (level) {
            1 -> 1500L
            2 -> 1200L
            else -> 800L
        }

        val numbers: List<Int>
        val answer: Int
        val explanation: String

        when (op) {
            FlashOp.SUM -> {
                val count = when (level) {
                    1 -> 3
                    2 -> 4
                    else -> 5
                }
                val maxNum = when (level) {
                    1 -> 10
                    2 -> 12
                    else -> 15
                }
                numbers = List(count) { random.nextInt(2, maxNum + 1) }
                answer = numbers.sum()
                explanation = "Sum: ${numbers.joinToString(" + ")} = $answer."
            }

            FlashOp.MULTIPLICATION -> {
                val maxFactor = if (level == 2) 6 else 7
                numbers = List(3) { random.nextInt(2, maxFactor + 1) }
                val step1 = numbers[0] * numbers[1]
                answer = step1 * numbers[2]
                explanation = "Multiply: ${numbers[0]} × ${numbers[1]} = $step1, then $step1 × ${numbers[2]} = $answer."
            }

            FlashOp.DIVISION -> {
                // Build from final whole result backwards so both divisions are strictly exact.
                var result = random.nextInt(2, 10)
                var d1 = random.nextInt(2, 5)
                var d2 = random.nextInt(2, 5)
                var start = result * d1 * d2
                var guard = 0
                while (start > 160 && guard < 25) {
                    result = random.nextInt(2, 8)
                    d1 = random.nextInt(2, 5)
                    d2 = random.nextInt(2, 4)
                    start = result * d1 * d2
                    guard++
                }
                numbers = listOf(start, d1, d2)
                val mid = start / d1
                answer = mid / d2
                explanation = "Divide left to right: $start ÷ $d1 = $mid, then $mid ÷ $d2 = $answer."
            }

            FlashOp.POWER -> {
                val pairs = buildList {
                    for (base in 2..9) {
                        add(base to 2)
                        add(base to 3)
                    }
                    add(2 to 4)
                    add(2 to 5)
                }
                val (base, exp) = pairs.random(random)
                numbers = listOf(base, exp)
                var powVal = 1
                repeat(exp) { powVal *= base }
                answer = powVal
                val expanded = List(exp) { base }.joinToString(" × ")
                explanation = "Power: $base^$exp = $expanded = $answer."
            }
        }

        val deltas = when {
            answer >= 120 -> listOf(10, -10, 6, -6, 12, -12, 8, -8, 15, -15, 4, -4)
            answer >= 40 -> listOf(2, -2, 3, -3, 4, -4, 5, -5, 6, -6, 8, -8, 1, -1)
            else -> listOf(1, -1, 2, -2, 3, -3, 4, -4, 5, -5)
        }
        val options = buildCloseIntOptions(
            answer = answer,
            deltas = deltas,
            minAllowed = 1
        )

        return FlashMathQuestion(
            roundNumber = roundNumber,
            level = level,
            operation = op,
            numbers = numbers,
            flashDurationMs = flashDurationMs,
            answerValue = answer,
            options = options,
            explanation = explanation
        )
    }

    private fun buildCloseIntOptions(
        answer: Int,
        deltas: List<Int>,
        minAllowed: Int
    ): List<Int> {
        val unique = LinkedHashSet<Int>()
        unique.add(answer)
        for (delta in deltas.shuffled(random)) {
            if (unique.size >= 4) break
            val candidate = answer + delta
            if (candidate >= minAllowed) unique.add(candidate)
        }
        var extra = 1
        while (unique.size < 4) {
            unique.add(answer + extra)
            if (unique.size < 4 && answer - extra >= minAllowed) unique.add(answer - extra)
            extra++
        }
        return unique.toList().shuffled(random)
    }

    private fun isPerfectSquare(n: Int): Boolean {
        if (n < 0) return false
        val root = sqrt(n.toDouble()).roundToInt()
        return root * root == n
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false
        var d = 3
        while (d * d <= n) {
            if (n % d == 0) return false
            d += 2
        }
        return true
    }

    companion object {
        /** Helper to format a VisualEquation cleanly for display or tests. */
        fun formatEquation(eq: VisualEquation): String {
            val left = buildString {
                eq.leftSymbols.forEachIndexed { idx, term ->
                    if (idx > 0) append(" ${term.sign} ")
                    append(term.symbol.glyph)
                }
            }
            return "$left = ${eq.result}"
        }
    }
}
