package com.example.game

import kotlin.random.Random

/**
 * Generates 25 memory questions for either pure numeric (6–9 digits) or
 * mixed alphanumeric (6–9 chars with both digits and letters) rounds.
 *
 * Each round creates 6 unique near-miss distractors of the exact same length
 * so players must rely on real visual-working memory rather than scanning length.
 */
class MemoryQuestionGenerator(
    private val random: Random = Random.Default
) {
    private val allDigits = "0123456789"
    private val leadingDigits = "123456789"
    // Omit I and O to keep uppercase letters visually unmistakable against 1 and 0.
    private val safeLetters = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private val safeDigits = "23456789"

    fun generateSession(mode: GameMode, total: Int = TOTAL_QUESTIONS): List<MemoryQuestion> {
        val lengths = buildLengthSchedule(total)
        val usedTargets = mutableSetOf<String>()

        return lengths.mapIndexed { index, length ->
            var target = generateTarget(mode, length)
            var attempts = 0
            while (target in usedTargets && attempts < 20) {
                target = generateTarget(mode, length)
                attempts++
            }
            usedTargets.add(target)

            val distractors = generateDistractors(target, mode, OPTIONS_COUNT - 1)
            val options = (distractors + target).shuffled(random)
            MemoryQuestion(
                roundIndex = index + 1,
                targetCode = target,
                options = options
            )
        }
    }

    private fun buildLengthSchedule(total: Int): List<Int> {
        if (total == TOTAL_QUESTIONS) {
            // Balanced coverage of 6, 7, 8, and 9 lengths with gentle progression.
            val early = listOf(6, 6, 6, 7, 7, 6, 7, 6).shuffled(random)
            val middle = listOf(7, 7, 8, 7, 8, 8, 6, 8, 7).shuffled(random)
            val late = listOf(8, 9, 8, 9, 9, 8, 9, 9).shuffled(random)
            return early + middle + late
        }
        return List(total) { random.nextInt(MIN_CODE_LENGTH, MAX_CODE_LENGTH + 1) }
    }

    private fun generateTarget(mode: GameMode, length: Int): String {
        return when (mode) {
            GameMode.NUMBERS -> buildString(length) {
                append(leadingDigits[random.nextInt(leadingDigits.length)])
                repeat(length - 1) {
                    append(allDigits[random.nextInt(allDigits.length)])
                }
            }

            GameMode.ALPHANUMERIC -> {
                // Always include at least 2 digits and at least 2 letters.
                val digitCount = random.nextInt(2, length - 1).coerceIn(2, length - 2)
                val letterCount = length - digitCount
                val chars = MutableList(length) { ' ' }
                val indices = (0 until length).shuffled(random)

                repeat(digitCount) { i ->
                    chars[indices[i]] = safeDigits[random.nextInt(safeDigits.length)]
                }
                repeat(letterCount) { i ->
                    chars[indices[digitCount + i]] = safeLetters[random.nextInt(safeLetters.length)]
                }
                chars.joinToString("")
            }
        }
    }

    private fun generateDistractors(
        target: String,
        mode: GameMode,
        count: Int
    ): List<String> {
        val unique = LinkedHashSet<String>()
        var attempts = 0

        while (unique.size < count && attempts < 200) {
            attempts++
            val candidate = when (attempts % 4) {
                0 -> swapAdjacent(target)
                1 -> substituteOne(target, mode)
                2 -> substituteTwo(target, mode)
                else -> swapAnyTwo(target)
            }
            if (candidate != target) {
                unique.add(candidate)
            }
        }

        // Guaranteed fallback to fill all slots if target has repeated characters.
        while (unique.size < count) {
            val fallback = generateTarget(mode, target.length)
            if (fallback != target) unique.add(fallback)
        }

        return unique.toList()
    }

    private fun swapAdjacent(source: String): String {
        val chars = source.toCharArray()
        val pos = random.nextInt(0, chars.size - 1)
        val tmp = chars[pos]
        chars[pos] = chars[pos + 1]
        chars[pos + 1] = tmp
        return String(chars)
    }

    private fun swapAnyTwo(source: String): String {
        val chars = source.toCharArray()
        val a = random.nextInt(chars.size)
        var b = random.nextInt(chars.size)
        if (b == a) b = (a + 1) % chars.size
        val tmp = chars[a]
        chars[a] = chars[b]
        chars[b] = tmp
        return String(chars)
    }

    private fun substituteOne(source: String, mode: GameMode): String {
        val chars = source.toCharArray()
        val pos = random.nextInt(chars.size)
        chars[pos] = pickReplacementChar(chars[pos], pos, mode)
        return String(chars)
    }

    private fun substituteTwo(source: String, mode: GameMode): String {
        val chars = source.toCharArray()
        val positions = (chars.indices).shuffled(random).take(2)
        for (pos in positions) {
            chars[pos] = pickReplacementChar(chars[pos], pos, mode)
        }
        return String(chars)
    }

    private fun pickReplacementChar(current: Char, position: Int, mode: GameMode): Char {
        val pool = when (mode) {
            GameMode.NUMBERS -> if (position == 0) leadingDigits else allDigits
            GameMode.ALPHANUMERIC -> if (current.isDigit()) safeDigits else safeLetters
        }
        var next = pool[random.nextInt(pool.length)]
        var guard = 0
        while (next == current && guard < 10) {
            next = pool[random.nextInt(pool.length)]
            guard++
        }
        return next
    }
}
