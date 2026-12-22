package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.poker.PocketCards;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SummarySeatsTest extends TestBase {

	private SummarySeats seats;

	@Override
	public void init() {
		seats = new SummarySeats();
	}

	@Test
	void should_not_know_the_button_before_its_line() {
		assertThat(seats.getBtnIndex()).isEqualTo(-1);
	}

	@Test
	void should_record_the_button_index_from_its_summary_line() {
		seats.add("villain1", "seat 1: villain1 (small blind) folded before flop");
		seats.add("villain2", "seat 2: villain2 (big blind) folded before flop");
		seats.add("hero", "seat 3: hero (button) folded before flop");

		assertThat(seats.getBtnIndex()).isEqualTo(2);
		assertThat(seats.getLines()).containsOnlyKeys("villain1", "villain2", "hero");
	}

	@Test
	void should_resolve_the_position_of_a_seated_player() {
		seats.add("hero", "seat 1: hero (button) folded before flop");
		seats.add("villain1", "seat 2: villain1 (small blind) folded before flop");
		seats.add("villain2", "seat 3: villain2 (big blind) folded before flop");

		assertThat(seats.positionOf("villain2")).contains(Position.BB);
		assertThat(seats.positionOf("unknown")).isEmpty();
	}

	@Test
	void should_get_the_cards_shown_or_mucked_by_the_opponents_only() {
		seats.add("hero", "seat 1: hero showed [as ad] and won (100)");
		seats.add("villain1", "seat 2: villain1 showed [kh kd] and lost");
		seats.add("villain2", "seat 3: villain2 mucked [qh qd]");
		seats.add("folder", "seat 4: folder folded before flop");

		assertThat(seats.cardsShownByOpponentsOf("hero")).containsExactly(PocketCards.fromHandHistory("Kh Kd"),
				PocketCards.fromHandHistory("Qh Qd"));
	}

	@Test
	void should_not_let_the_lines_be_changed_from_outside() {
		assertThatThrownBy(() -> seats.getLines().put("hero", "line"))
			.isInstanceOf(UnsupportedOperationException.class);
	}

}
