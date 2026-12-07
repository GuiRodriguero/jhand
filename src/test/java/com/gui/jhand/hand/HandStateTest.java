package com.gui.jhand.hand;

import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static com.gui.jhand.action.ActionStreet.*;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HandStateTest {

	private HandState handState;

	@BeforeEach
	void setUp() {
		handState = new HandState("hero", "My Session");
	}

	@Test
	void should_instantiate() {
		assertThat(handState).isEqualTo(new HandState("hero", "My Session"));
	}

	@Test
	void should_update_current_street() {
		HandState expected = new HandState("hero", "My Session");
		expected.addCurrentStreetInvestment(ZERO);

		handState.updateCurrentStreet(expected.getCurrentStreet());

		assertThat(handState).isEqualTo(expected);
	}

	@Test
	void should_add_total_invested() {
		HandState expected = new HandState("hero", "My Session");
		expected.addTotalInvested(expected.getTotalInvested().add(ChipsUtils.of(200.0)));

		handState.addTotalInvested(ChipsUtils.of(200.0));

		assertThat(handState).isEqualTo(expected);
	}

	@Test
	void should_add_current_street_investment() {
		HandState expected = new HandState("hero", "My Session");
		expected.addCurrentStreetInvestment(expected.getCurrentStreetInvestment().add(ChipsUtils.of(400.0)));

		handState.addCurrentStreetInvestment(ChipsUtils.of(400.0));

		assertThat(handState).isEqualTo(expected);
	}

	@Test
	void should_add_total_collected() {
		HandState expected = new HandState("hero", "My Session");
		expected.addTotalCollected(expected.getTotalCollected().add(ChipsUtils.of(300.0)));

		handState.addTotalCollected(ChipsUtils.of(300.0));

		assertThat(handState).isEqualTo(expected);
	}

	@Test
	void should_subtract_total_invested() {
		HandState expected = new HandState("hero", "My Session");
		expected.addTotalInvested(expected.getTotalInvested().subtract(ChipsUtils.of(700.0)));

		handState.subtractTotalInvested(ChipsUtils.of(700.0));

		assertThat(handState).isEqualTo(expected);
	}

	@Test
	void should_be_in_hand_when_dealt_and_not_folded() {
		handState.setHeroCards(PocketCards.fromHandHistory("As Kd"));

		assertThat(handState.isHeroInHand()).isTrue();
	}

	@Test
	void should_not_be_in_hand_after_folding() {
		handState.setHeroCards(PocketCards.fromHandHistory("As Kd"));
		handState.setHeroFolded(true);

		assertThat(handState.isHeroInHand()).isFalse();
	}

	@Test
	void should_not_be_in_hand_when_not_dealt() {
		assertThat(handState.isHeroInHand()).isFalse();
	}

	@Test
	void should_resolve_the_position_of_any_player_from_the_summary() {
		seatFourPlayers("villain1", "hero", "villain2", "villain3");

		assertThat(handState.positionOf("villain1")).contains(Position.BTN);
		assertThat(handState.positionOf("villain3")).contains(Position.UTG);
		assertThat(handState.positionOf("unknown")).isEmpty();
		assertThat(handState.positionOf(null)).isEmpty();
	}

	@Test
	void should_throw_business_exception_when_hero_has_no_summary_line() {
		handState.setHandId("123");

		assertThatThrownBy(handState::getHeroPosition).isInstanceOf(BusinessException.class)
			.hasMessage("Hand 123 has no summary line for the hero");
	}

	@Test
	void should_attempt_a_steal_when_opening_first_in_from_a_steal_position() {
		seatFourPlayers("hero", "villain1", "villain2", "villain3");
		handState.setHeroFirstInPot(true);
		handState.setHeroOpenRaised(true);

		assertThat(handState.isStealOpportunity()).isTrue();
		assertThat(handState.isStealAttempt()).isTrue();
	}

	@Test
	void should_not_have_a_steal_opportunity_out_of_a_steal_position() {
		seatFourPlayers("villain1", "villain2", "villain3", "hero");
		handState.setHeroFirstInPot(true);
		handState.setHeroOpenRaised(true);

		assertThat(handState.isStealOpportunity()).isFalse();
		assertThat(handState.isStealAttempt()).isFalse();
	}

	@Test
	void should_fold_to_steal_in_the_blinds_against_a_steal_position_opener() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.setPreFlopOpener("villain1");
		handState.setHeroFacedLoneOpenRaise(true);
		handState.setHeroFoldedToLoneOpenRaise(true);

		assertThat(handState.isFacedSteal()).isTrue();
		assertThat(handState.isFoldedToSteal()).isTrue();
	}

	@Test
	void should_not_face_steal_when_the_opener_is_out_of_a_steal_position() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.setPreFlopOpener("villain3");
		handState.setHeroFacedLoneOpenRaise(true);
		handState.setHeroFoldedToLoneOpenRaise(true);

		assertThat(handState.isFacedSteal()).isFalse();
		assertThat(handState.isFoldedToSteal()).isFalse();
	}

	@Test
	void should_not_face_steal_out_of_the_blinds() {
		seatFourPlayers("villain1", "villain2", "villain3", "hero");
		handState.setPreFlopOpener("villain1");
		handState.setHeroFacedLoneOpenRaise(true);

		assertThat(handState.isFacedSteal()).isFalse();
	}

	@Test
	void should_get_net_profit() {
		handState.addTotalCollected(ChipsUtils.of(1000.0));
		handState.addTotalInvested(ChipsUtils.of(500.0));

		assertThat(handState.getNetProfit()).isEqualTo(ChipsUtils.of(500.0));
	}

	@Test
	void should_get_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(20.0));
		handState.addTotalCollected(ChipsUtils.of(1000.0));
		handState.addTotalInvested(ChipsUtils.of(500.0));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(25.0));
	}

	@Test
	void should_round_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(0.02));
		handState.addTotalInvested(ChipsUtils.of(0.05));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(-2.5));
	}

	@Test
	void should_round_half_up_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(600.0));
		handState.addTotalInvested(ChipsUtils.of(2555.0));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(-4.26));
	}

	@Test
	void should_throw_business_exception_when_blind_value_is_null() {
		handState.setHandId("123");
		handState.setBlindValue(null);

		assertThatThrownBy(handState::getNetProfitInBb).isInstanceOf(BusinessException.class)
			.hasMessage("Hand 123 has no valid big blind value: null");
	}

	@Test
	void should_throw_business_exception_when_blind_value_is_default_zero() {
		handState.addTotalCollected(ChipsUtils.of(1000.0));

		assertThatThrownBy(handState::getNetProfitInBb).isInstanceOf(BusinessException.class);
	}

	@Test
	void should_find_a_pre_flop_all_in_with_no_board_card() {
		showdownAgainst("villain showed [kh kd] and lost");

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), new Board(List.of())));
	}

	@Test
	void should_find_a_flop_all_in_with_the_flop_cards() {
		showdownAgainst("villain showed [kh kd] and lost");
		handState.setLastActionStreet(FLOP);

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), Board.fromString("2c 7d 9h")));
	}

	@Test
	void should_find_a_turn_all_in_with_the_turn_cards_against_mucked_cards() {
		showdownAgainst("villain mucked [kh kd]");
		handState.setLastActionStreet(TURN);

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), Board.fromString("2c 7d 9h Ks")));
	}

	@Test
	void should_not_find_an_all_in_when_the_betting_reached_the_river() {
		showdownAgainst("villain showed [kh kd] and lost");
		handState.setLastActionStreet(RIVER);

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_not_find_an_all_in_without_showdown() {
		showdownAgainst("villain showed [kh kd] and lost");
		handState.setWentToShowdown(false);

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_not_find_a_multiway_all_in() {
		showdownAgainst("villain showed [kh kd] and lost");
		handState.addSummaryLine("other", "seat 3: other showed [qh qd] and lost");

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_keep_the_actual_result_as_all_in_ev_without_all_in_equity() {
		handState.addTotalCollected(ChipsUtils.of(1000.0));
		handState.addTotalInvested(ChipsUtils.of(500.0));

		assertThat(handState.getAllInEvNetProfit(null)).isEqualTo(ChipsUtils.of(500.0));
	}

	@Test
	void should_get_the_all_in_ev_from_the_equity_share_of_the_pot() {
		handState.setTotalPot(ChipsUtils.of(1000.0));
		handState.addTotalInvested(ChipsUtils.of(500.0));

		assertThat(handState.getAllInEvNetProfit(new BigDecimal("0.8125"))).isEqualTo(ChipsUtils.of(312.5));
	}

	private void showdownAgainst(String villainResult) {
		handState.setHeroCards(PocketCards.fromHandHistory("As Ad"));
		handState.setBoard(Board.fromString("2c 7d 9h Ks 3s"));
		handState.setWentToShowdown(true);
		handState.addSummaryLine("hero", "seat 1: hero showed [as ad] and won (100)");
		handState.addSummaryLine("villain", "seat 2: " + villainResult);
		handState.addSummaryLine("folder", "seat 3: folder folded before flop");
	}

	private void seatFourPlayers(String button, String smallBlind, String bigBlind, String underTheGun) {
		handState.addSummaryLine(button, button + " (button) folded before flop");
		handState.addSummaryLine(smallBlind, smallBlind + " (small blind) folded before flop");
		handState.addSummaryLine(bigBlind, bigBlind + " (big blind) folded before flop");
		handState.addSummaryLine(underTheGun, underTheGun + " folded before flop");
		handState.setBtnIndex(0);
	}

	@ParameterizedTest
	@ValueSource(doubles = { 0.0, -0.02 })
	void should_throw_business_exception_when_blind_value_is_not_positive(double blindValue) {
		handState.setBlindValue(ChipsUtils.of(blindValue));

		assertThatThrownBy(handState::getNetProfitInBb).isInstanceOf(BusinessException.class);
	}

}
