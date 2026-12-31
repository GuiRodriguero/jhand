package com.gui.jhand.evaluator;

import com.gui.jhand.core.poker.Card;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;

import static com.gui.jhand.evaluator.HandEvaluatorTables.FIVE_UNIQUE_CARDS_COMBINATIONS;
import static com.gui.jhand.evaluator.HandEvaluatorTables.FLUSH_TABLE;
import static com.gui.jhand.evaluator.HandEvaluatorUtils.allSuitsAreEqual;
import static com.gui.jhand.evaluator.HandEvaluatorUtils.getPrimeRepresentation;
import static com.gui.jhand.evaluator.SenzeeHash.find;
import static java.lang.Integer.MAX_VALUE;
import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public class HandEvaluator {

	private static final int[][] SEVEN_CARDS_COMBINATIONS = { { 0, 1, 2, 3, 4 }, { 0, 1, 2, 3, 5 }, { 0, 1, 2, 3, 6 },
			{ 0, 1, 2, 4, 5 }, { 0, 1, 2, 4, 6 }, { 0, 1, 2, 5, 6 }, { 0, 1, 3, 4, 5 }, { 0, 1, 3, 4, 6 },
			{ 0, 1, 3, 5, 6 }, { 0, 1, 4, 5, 6 }, { 0, 2, 3, 4, 5 }, { 0, 2, 3, 4, 6 }, { 0, 2, 3, 5, 6 },
			{ 0, 2, 4, 5, 6 }, { 0, 3, 4, 5, 6 }, { 1, 2, 3, 4, 5 }, { 1, 2, 3, 4, 6 }, { 1, 2, 3, 5, 6 },
			{ 1, 2, 4, 5, 6 }, { 1, 3, 4, 5, 6 }, { 2, 3, 4, 5, 6 } };

	private static final int[][] SIX_CARDS_COMBINATIONS = { { 0, 1, 2, 3, 4 }, { 0, 1, 2, 3, 5 }, { 0, 1, 2, 4, 5 },
			{ 0, 1, 3, 4, 5 }, { 0, 2, 3, 4, 5 }, { 1, 2, 3, 4, 5 } };

	public static HandEvaluationResult eval(Card[] cardsToEval) {
		if (cardsToEval == null) {
			throw new IllegalArgumentException("Cards to evaluate cannot be null");
		}
		return HandEvaluationResult.of(score(encode(Arrays.asList(cardsToEval))));
	}

	public static int[] encode(List<Card> cards) {
		return cards.stream().mapToInt(HandEvaluatorUtils::convertCard).toArray();
	}

	public static int score(int[] encodedCards) {
		return switch (encodedCards.length) {
			case 5 ->
				evalFiveCards(encodedCards[0], encodedCards[1], encodedCards[2], encodedCards[3], encodedCards[4]);
			case 6 -> extractBestScoreFromCards(encodedCards, SIX_CARDS_COMBINATIONS);
			case 7 -> extractBestScoreFromCards(encodedCards, SEVEN_CARDS_COMBINATIONS);
			default ->
				throw new IllegalArgumentException("Invalid number of cards to evaluate, should be either 5, 6 or 7");
		};
	}

	private static int evalFiveCards(int c1, int c2, int c3, int c4, int c5) {
		int q = (c1 | c2 | c3 | c4 | c5) >>> 16;

		if (allSuitsAreEqual(c1, c2, c3, c4, c5)) {
			return FLUSH_TABLE[q];
		}

		short uniqueScore = FIVE_UNIQUE_CARDS_COMBINATIONS[q];
		if (uniqueScore != 0) { // Straights and High Cards
			return uniqueScore;
		}

		int product = getPrimeRepresentation(c1) * getPrimeRepresentation(c2) * getPrimeRepresentation(c3)
				* getPrimeRepresentation(c4) * getPrimeRepresentation(c5);
		return find(product);
	}

	private static int extractBestScoreFromCards(int[] cards, int[][] combinations) {
		int bestScore = MAX_VALUE;
		for (int[] combo : combinations) {
			int score = evalFiveCards(cards[combo[0]], cards[combo[1]], cards[combo[2]], cards[combo[3]],
					cards[combo[4]]);

			if (score < bestScore) {
				bestScore = score;
			}
		}

		return bestScore;
	}

}
