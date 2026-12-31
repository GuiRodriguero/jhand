package com.gui.jhand.equity;

import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.evaluator.HandEvaluator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.equity.EquityEvaluationWinner.*;
import static org.assertj.core.api.Assertions.assertThat;

class ShowdownEvaluatorTest {

	private final PocketCards hero = PocketCards.fromHandHistory("Ah Kd");

	private final PocketCards villain = PocketCards.fromHandHistory("Qc Qd");

	@Test
	void should_evaluate_hero_win_with_complete_board() {
		assertThat(new ShowdownEvaluator(hero, villain, Board.fromString("Ad Ks 7s 4d 2s").cards(), 0).evaluate())
			.isEqualTo(HERO);
	}

	@Test
	void should_evaluate_villain_win_with_runout() {
		assertThat(new ShowdownEvaluator(hero, villain, Board.fromString("7s 4d 2s").cards(), 2)
			.evaluate(encoded("Qs 3h"))).isEqualTo(VILLAIN);
	}

	@Test
	void should_evaluate_tie_when_board_plays() {
		assertThat(new ShowdownEvaluator(hero, villain, List.of(), 5).evaluate(encoded("As Ks Qs Js Ts")))
			.isEqualTo(TIE);
	}

	@Test
	void should_forget_the_previous_runout() {
		ShowdownEvaluator showdown = new ShowdownEvaluator(hero, villain, Board.fromString("7s 4d 2s").cards(), 2);
		showdown.evaluate(encoded("Qs 3h"));

		assertThat(showdown.evaluate(encoded("Ad 3h"))).isEqualTo(HERO);
	}

	private static int[] encoded(String cards) {
		return HandEvaluator.encode(Board.fromString(cards).cards());
	}

}
