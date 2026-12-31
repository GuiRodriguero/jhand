package com.gui.jhand.equity;

import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.evaluator.HandEvaluator.encode;

@Component
final class TurnEquityCalculation implements EquityCalculationStrategy {

	@Override
	public int getSupportedBoardLength() {
		return 4;
	}

	@Override
	public EquityResult calculate(PocketCards hero, PocketCards villain, List<Card> board, List<Card> remaining) {
		EquityCounter counter = new EquityCounter();
		ShowdownEvaluator showdown = new ShowdownEvaluator(hero, villain, board, 1);

		for (int riverCard : encode(remaining)) {
			counter.add(showdown.evaluate(riverCard));
		}
		return counter.toResult();
	}

}
