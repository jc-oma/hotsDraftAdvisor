package com.jcdevelopment.hotsdraftadviser

import org.junit.Assert.assertEquals
import org.junit.Test

class FindClosestMatchUnitTest {

    private val candidates = listOf(
        "Abathur", "Alarak", "Alexstrasza", "Ana", "Anduin", "Anubarak", "Artanis", "Arthas",
        "Auriel", "Azmodan", "Blaze", "Brightwing", "Cassia", "Chen", "Chogall", "Deathwing",
        "Chromie", "DVA", "Deckard", "Dehaka", "Diablo", "ETC", "Falstad", "Fenix", "Chogall",
        "Mei", "Garrosh", "Gazlowe", "Genji", "Greymane", "Guldan", "Hanzo", "Hogger",
        "Illidan", "Imperius", "Jaina", "Johanna", "Junkrat", "Kaelthas", "Kelthuzad",
        "Kerrigan", "Kharazim", "Leoric", "Lili", "Li-Ming", "Lt. Morales", "Lúcio",
        "Lunara", "Maiev", "Malganis", "Malfurion", "Malthael", "Medivh", "Mephisto",
        "Muradin", "Murky", "Nazeebo", "Nova", "Orphea", "Qhira", "Probius", "Ragnaros",
        "Raynor", "Rehgar", "Rexxar", "Samuro", "Sergeant Hammer", "Sonya", "Stitches",
        "Stukov", "Sylvanas", "Tassadar", "The Butcher", "The Lost Vikings", "Thrall",
        "Tracer", "Tychus", "Tyrael", "Tyrande", "Uther", "Valeera", "Valla", "Varian",
        "Whitemane", "Xul", "Yrel", "Zagara", "Zarya", "Zeratul", "Zuljin", "Xalatath",
        "WÄHLT", "PICKING", "ELIGIENDO"
    )

    @Test
    fun findClosestMatch_theButcher_matchesTheButcher() {
        val target = listOf("the", "butcher")
        val match = findClosestMatch(target, candidates)

        assertEquals("The Butcher", match.first)
    }

    @Test
    fun findClosestMatch_theLostVikings_matchesTheLostVikings() {
        val target = listOf("the", "lost", "vikings")
        val match = findClosestMatch(target, candidates)

        assertEquals("The Lost Vikings", match.first)
    }

    @Test
    fun findClosestMatch_theLostVikingsPartialOcr_matchesTheLostVikings() {
        val target = listOf("the", "lost", "vi..")
        val match = findClosestMatch(target, candidates)

        assertEquals("The Lost Vikings", match.first)
    }

    @Test
    fun findClosestMatch_singleWord_matchesValla() {
        val target = listOf("valla")
        val match = findClosestMatch(target, candidates)

        assertEquals("Valla", match.first)
    }
}
