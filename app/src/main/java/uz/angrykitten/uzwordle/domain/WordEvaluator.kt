package uz.angrykitten.uzwordle.domain

import uz.angrykitten.uzwordle.domain.model.TileState
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Evaluates a guess against the target word following official Wordle rules.
 * Now works with simple Strings (5 characters each).
 *
 * Algorithm:
 * 1. First pass: mark exact matches (Correct/green)
 * 2. Second pass: mark partial matches (Present/yellow), consuming available letters
 * 3. Remaining: mark as Absent (gray)
 */
@Singleton
class WordEvaluator @Inject constructor() {

    fun evaluate(guess: String, target: String): List<TileState> {
        require(guess.length == 5 && target.length == 5) {
            "Both guess and target must be 5 characters"
        }

        val result = MutableList<TileState>(5) { TileState.Empty }
        val targetRemaining = target.toCharArray()
        val guessProcessed = BooleanArray(5)

        // Pass 1: Exact matches
        for (i in 0..4) {
            if (guess[i] == target[i]) {
                result[i] = TileState.Correct(guess[i])
                targetRemaining[i] = '\u0000'
                guessProcessed[i] = true
            }
        }

        // Pass 2: Partial matches
        for (i in 0..4) {
            if (guessProcessed[i]) continue

            val matchIndex = targetRemaining.indexOf(guess[i])
            if (matchIndex != -1) {
                result[i] = TileState.Present(guess[i])
                targetRemaining[matchIndex] = '\u0000'
            } else {
                result[i] = TileState.Absent(guess[i])
            }
        }

        return result
    }
}
