package com.gui.jhand.equity;

import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.gui.jhand.equity.EquityEvaluationWinner.resolveWinner;
import static com.gui.jhand.evaluator.HandEvaluator.encode;
import static com.gui.jhand.evaluator.HandEvaluator.score;

// Encodes the known cards once and reuses its arrays in every scenario: one instance per calculation, not thread-safe
final class ShowdownEvaluator {

	private final int[] heroCards;

	private final int[] villainCards;

	private final int runoutSize;

	ShowdownEvaluator(PocketCards hero, PocketCards villain, List<Card> board, int runoutSize) {
		this.heroCards = knownCards(hero, board, runoutSize);
		this.villainCards = knownCards(villain, board, runoutSize);
		this.runoutSize = runoutSize;
	}

	EquityEvaluationWinner evaluate(int... runout) {
		System.arraycopy(runout, 0, heroCards, heroCards.length - runoutSize, runoutSize);
		System.arraycopy(runout, 0, villainCards, villainCards.length - runoutSize, runoutSize);

		return resolveWinner(score(heroCards), score(villainCards));
	}

	private static int[] knownCards(PocketCards pocketCards, List<Card> board, int runoutSize) {
		int[] known = encode(Stream.concat(pocketCards.cards().stream(), board.stream()).toList());
		return Arrays.copyOf(known, known.length + runoutSize);
	}

}
