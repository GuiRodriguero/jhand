package com.gui.jhand.core.poker;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.core.poker.Rank.ACE;
import static com.gui.jhand.core.poker.Rank.KING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StartingHandTest {

	@Test
	void should_classify_offsuit_hand() {
		assertThat(StartingHand.of(PocketCards.fromHandHistory("Kd As"))).hasToString("AKo")
			.isEqualTo(new StartingHand(ACE, KING, false));
	}

	@Test
	void should_classify_suited_hand() {
		assertThat(StartingHand.of(PocketCards.fromHandHistory("Ks As"))).hasToString("AKs")
			.isEqualTo(new StartingHand(ACE, KING, true));
	}

	@Test
	void should_classify_pair() {
		StartingHand queens = StartingHand.of(PocketCards.fromHandHistory("Qh Qd"));

		assertThat(queens).hasToString("QQ");
		assertThat(queens.isPair()).isTrue();
	}

	@Test
	void should_build_the_169_hands_grid_with_pairs_on_the_diagonal_and_suited_above_it() {
		List<String> grid = StartingHand.grid().stream().map(StartingHand::toString).toList();

		assertThat(grid).hasSize(169).doesNotHaveDuplicates();
		assertThat(grid.subList(0, 13)).containsExactly("AA", "AKs", "AQs", "AJs", "ATs", "A9s", "A8s", "A7s", "A6s",
				"A5s", "A4s", "A3s", "A2s");
		assertThat(grid.subList(13, 16)).containsExactly("AKo", "KK", "KQs");
		assertThat(grid.getLast()).isEqualTo("22");
		assertThat(grid).filteredOn(hand -> hand.endsWith("s")).hasSize(78);
		assertThat(grid).filteredOn(hand -> hand.endsWith("o")).hasSize(78);
	}

	@Test
	void should_throw_illegal_argument_exception_when_high_rank_is_lower() {
		assertThatThrownBy(() -> new StartingHand(KING, ACE, false)).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("The high rank KING is lower than ACE");
	}

	@Test
	void should_throw_illegal_argument_exception_for_a_suited_pair() {
		assertThatThrownBy(() -> new StartingHand(ACE, ACE, true)).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("A pair cannot be suited: ACE");
	}

	@Test
	void should_throw_illegal_argument_exception_without_two_cards() {
		assertThatThrownBy(() -> StartingHand.of(PocketCards.fromHandHistory("As")))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("A starting hand has 2 cards: As");
	}

}
