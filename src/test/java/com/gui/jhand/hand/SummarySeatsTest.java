package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.poker.PocketCards;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.hand.Position.*;
import static org.assertj.core.api.Assertions.assertThat;

class SummarySeatsTest extends TestBase {

	private SummarySeats seats;

	@Override
	public void init() {
		seats = new SummarySeats();
	}

	@Test
	void should_use_the_explicit_position_of_a_player() {
		seatPlayers("btn", "sb", "bb");

		assertThat(seats.positionOf("bb")).contains(BB);
	}

	@Test
	void should_infer_the_positions_from_the_distance_to_the_button() {
		seatPlayers("btn", "sb", "bb", "utg", "mp", "co");

		assertThat(seats.positionOf("utg")).contains(UTG);
		assertThat(seats.positionOf("mp")).contains(MP);
		assertThat(seats.positionOf("co")).contains(CO);
	}

	@Test
	void should_have_no_position_for_a_player_out_of_the_summary() {
		seatPlayers("btn", "sb", "bb");

		assertThat(seats.positionOf("unknown")).isEmpty();
	}

	@Test
	void should_get_the_cards_of_a_player() {
		seats.setCards("villain", PocketCards.fromHandHistory("Kh Kd"));

		assertThat(seats.cardsOf("villain")).contains(PocketCards.fromHandHistory("Kh Kd"));
		assertThat(seats.cardsOf("folder")).isEmpty();
	}

	@Test
	void should_get_the_cards_shown_by_the_opponents_only() {
		List.of("hero", "villain1", "villain2", "folder").forEach(seats::add);
		seats.setCards("hero", PocketCards.fromHandHistory("As Ad"));
		seats.setCards("villain1", PocketCards.fromHandHistory("Kh Kd"));
		seats.setCards("villain2", PocketCards.fromHandHistory("Qh Qd"));

		assertThat(seats.cardsShownByOpponentsOf("hero")).containsExactly(PocketCards.fromHandHistory("Kh Kd"),
				PocketCards.fromHandHistory("Qh Qd"));
	}

	private void seatPlayers(String button, String smallBlind, String bigBlind, String... others) {
		List.of(button, smallBlind, bigBlind).forEach(seats::add);
		List.of(others).forEach(seats::add);
		seats.setPosition(button, BTN);
		seats.setPosition(smallBlind, SB);
		seats.setPosition(bigBlind, BB);
	}

}
