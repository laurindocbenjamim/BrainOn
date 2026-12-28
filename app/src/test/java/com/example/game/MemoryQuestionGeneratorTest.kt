package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemoryQuestionGeneratorTest {

    @Test
    fun numbersSessionGenerates25ValidQuestionsWith7UniqueOptions() {
        val generator = MemoryQuestionGenerator(Random(1234))
        val session = generator.generateSession(GameMode.NUMBERS)

        assertEquals(25, session.size)
        session.forEach { q ->
            assertTrue("Length ${q.length} out of bounds", q.length in 6..9)
            assertTrue("Target must be digits only: ${q.targetCode}", q.targetCode.all { it.isDigit() })
            assertEquals("Expected 7 options", 7, q.options.size)
            assertEquals("Options must be unique", 7, q.options.toSet().size)
            assertTrue("Target must be included in options", q.targetCode in q.options)
            assertTrue("All options must share length", q.options.all { it.length == q.length })
            assertTrue("All options must be digits only", q.options.all { opt -> opt.all { it.isDigit() } })
        }
    }

    @Test
    fun alphanumericSessionGenerates25MixedQuestionsWith7UniqueOptions() {
        val generator = MemoryQuestionGenerator(Random(5678))
        val session = generator.generateSession(GameMode.ALPHANUMERIC)

        assertEquals(25, session.size)
        session.forEach { q ->
            assertTrue("Length ${q.length} out of bounds", q.length in 6..9)
            assertTrue("Target must contain digits: ${q.targetCode}", q.targetCode.any { it.isDigit() })
            assertTrue("Target must contain letters: ${q.targetCode}", q.targetCode.any { it.isLetter() })
            assertEquals("Expected 7 options", 7, q.options.size)
            assertEquals("Options must be unique", 7, q.options.toSet().size)
            assertTrue("Target must be included in options", q.targetCode in q.options)
            assertTrue("All options must share length", q.options.all { it.length == q.length })
        }
    }

    @Test
    fun rankTierMapsScoresCorrectly() {
        assertEquals(RankTier.GRANDMASTER, RankTier.fromScore(25))
        assertEquals(RankTier.GRANDMASTER, RankTier.fromScore(23))
        assertEquals(RankTier.CIPHER_ACE, RankTier.fromScore(22))
        assertEquals(RankTier.SHARP_MIND, RankTier.fromScore(14))
        assertEquals(RankTier.RISING_RECALL, RankTier.fromScore(9))
        assertEquals(RankTier.WARM_UP, RankTier.fromScore(8))
    }
}
