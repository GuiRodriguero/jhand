package com.gui.jhand.equity;

import com.gui.jhand.core.poker.Card;
import com.gui.jhand.core.poker.PocketCards;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

import static com.gui.jhand.evaluator.HandEvaluator.encode;

@Component
final class PreFlopEquityCalculation implements EquityCalculationStrategy {

	private static final int RUNOUT_SIZE = 5;

	private final int iterations;

	public PreFlopEquityCalculation(@Value("${poker.monte-carlo.iterations:100000}") int iterations) {
		this.iterations = iterations;
	}

	@Override
	public int getSupportedBoardLength() {
		return 0;
	}

	@Override
	public EquityResult calculate(PocketCards hero, PocketCards villain, List<Card> board, List<Card> remaining) {
		EquityCounter counter = new EquityCounter();
		ShowdownEvaluator showdown = new ShowdownEvaluator(hero, villain, List.of(), RUNOUT_SIZE);
		int[] deck = encode(remaining);
		int[] runout = new int[RUNOUT_SIZE];
		ThreadLocalRandom random = ThreadLocalRandom.current();

		for (int i = 0; i < iterations; i++) {
			drawRunout(deck, runout, random);
			counter.add(showdown.evaluate(runout));
		}

		return counter.toResult();
	}

	static void drawRunout(int[] deck, int[] runout, RandomGenerator random) {
		for (int k = 0; k < runout.length; k++) {
			int j = k + random.nextInt(deck.length - k);
			int swapped = deck[k];
			deck[k] = deck[j];
			deck[j] = swapped;
			runout[k] = deck[k];
		}
	}

}
