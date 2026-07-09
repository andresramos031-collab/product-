package com.cardcheck.app.data

import kotlinx.coroutines.flow.Flow

data class SearchMatch(
    val card: ProductCard,
    val matchedLine: String
)

class ProductCardRepository(private val dao: ProductCardDao) {

    fun observeAll(): Flow<List<ProductCard>> = dao.observeAll()

    suspend fun getById(id: Long): ProductCard? = dao.getById(id)

    suspend fun addCard(
        companyName: String,
        distributorName: String,
        imagePath: String,
        ocrText: String
    ): Long = dao.insert(
        ProductCard(
            companyName = companyName,
            distributorName = distributorName,
            imagePath = imagePath,
            ocrText = ocrText
        )
    )

    suspend fun delete(card: ProductCard) = dao.delete(card)

    /**
     * Searches every saved card's OCR text for [query] and returns one match per
     * card that contains it, along with the specific line the product was found on.
     */
    fun search(cards: List<ProductCard>, query: String): List<SearchMatch> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()

        return cards.mapNotNull { card ->
            val line = card.ocrText.lineSequence()
                .firstOrNull { it.contains(needle, ignoreCase = true) }
            if (line != null) SearchMatch(card, line.trim()) else null
        }
    }
}
