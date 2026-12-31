package com.gui.jhand.equity;

import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.evaluator.HandEvaluator.encode;

@Component
final class FlopEquityCalculation implements EquityCalculationStrategy {

	@Override
	public int getSupportedBoardLength() {
		return 3;
	}

	@Override
	public EquityResult calculate(PocketCards hero, PocketCards villain, List<Card> board, List<Card> remaining) {
		EquityCounter counter = new EquityCounter();
		ShowdownEvaluator showdown = new ShowdownEvaluator(hero, villain, board, 2);
		int[] deck = encode(remaining);

		for (int i = 0; i < deck.length - 1; i++) {
			for (int j = i + 1; j < deck.length; j++) {
				counter.add(showdown.evaluate(deck[i], deck[j]));
			}
		}
		return counter.toResult();
	}

}
