package uz.angrykitten.uzwordle.data.repository

import android.content.Context
import uz.angrykitten.uzwordle.core.NormalizationUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads and stores the word list from a single TXT file.
 * Provides List<String> for random selection and HashSet<String> for O(1) validation.
 */
@Singleton
class WordRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var wordList: List<String> = emptyList()
    private var wordSet: HashSet<String> = hashSetOf()
    private var isLoaded = false

    suspend fun initialize() {
        if (isLoaded) return
        withContext(Dispatchers.IO) {
            val words = loadWordsFromAsset("words_5.txt")
            wordList = words
            wordSet = HashSet(words)
            isLoaded = true
        }
    }

    fun getRandomWord(): String {
        require(wordList.isNotEmpty()) { "Word list not loaded" }
        return wordList.random()
    }

    fun isValidWord(word: String): Boolean {
        val normalized = NormalizationUtils.normalize(word)
        return normalized.length == 5 && normalized in wordSet
    }

    fun getWordCount(): Int = wordList.size

    private fun loadWordsFromAsset(filename: String): List<String> {
        return try {
            context.assets.open(filename).bufferedReader().useLines { lines ->
                lines.map { NormalizationUtils.normalize(it) }
                    .filter { it.isNotBlank() && it.length == 5 }
                    .toList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
