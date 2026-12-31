package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static com.gui.jhand.action.ActionStreet.*;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HandStateTest extends TestBase {

	private HandState handState;

	@Override
	public void init() {
		handState = new HandState("hero");
	}

	@Test
	void should_instantiate() {
		assertThat(handState).isEqualTo(new HandState("hero"));
	}

	@Test
	void should_recognize_only_the_hero_actions() {
		assertThat(new HandState("GuiRodri2013").isHero(ActionTemplateLoader.validGui())).isTrue();
		assertThat(handState.isHero(ActionTemplateLoader.validGui())).isFalse();
	}

	@Test
	void should_reset_the_street_investment_on_a_new_street() {
		handState.heroPuts(ChipsUtils.of(400.0));

		handState.updateCurrentStreet(FLOP);

		assertThat(handState.getCurrentStreet()).isEqualTo(FLOP);
		assertThat(handState.getHeroChips().getStreetInvestment()).isEqualByComparingTo(ZERO);
		assertThat(handState.getHeroChips().getInvested()).isEqualTo(ChipsUtils.of(400.0));
	}

	@Test
	void should_reset_the_street_betting_on_a_new_street() {
		handState.recordStreetAggression("villain");

		handState.updateCurrentStreet(TURN);

		assertThat(handState.getStreetBetting()).isEqualTo(new StreetBetting());
	}

	@Test
	void should_set_the_hero_starting_stack() {
		HeroChips expected = new HeroChips();
		expected.startWith(ChipsUtils.of(1500.0));

		handState.setHeroStartingStack(ChipsUtils.of(1500.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_count_the_hero_ante_as_dead_money() {
		HeroChips expected = new HeroChips();
		expected.postDeadMoney(ChipsUtils.of(10.0));

		handState.heroPostsAnte(ChipsUtils.of(10.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_put_the_hero_chips_in_the_pot() {
		HeroChips expected = new HeroChips();
		expected.put(ChipsUtils.of(20.0));

		handState.heroPuts(ChipsUtils.of(20.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_raise_the_hero_to_an_amount() {
		HeroChips expected = new HeroChips();
		expected.put(ChipsUtils.of(20.0));
		expected.raiseTo(ChipsUtils.of(60.0));

		handState.heroPuts(ChipsUtils.of(20.0));
		handState.heroRaisesTo(ChipsUtils.of(60.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_take_back_the_hero_uncalled_bet() {
		HeroChips expected = new HeroChips();
		expected.put(ChipsUtils.of(100.0));
		expected.takeBack(ChipsUtils.of(60.0));

		handState.heroPuts(ChipsUtils.of(100.0));
		handState.heroTakesBackUncalledBet(ChipsUtils.of(60.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_collect_the_hero_winnings() {
		HeroChips expected = new HeroChips();
		expected.collect(ChipsUtils.of(250.0));

		handState.heroCollects(ChipsUtils.of(250.0));

		assertThat(handState.getHeroChips()).isEqualTo(expected);
	}

	@Test
	void should_record_a_pre_flop_raise() {
		PreFlopContext expected = new PreFlopContext();
		expected.recordRaise("villain");

		handState.recordPreFlopRaise("villain");

		assertThat(handState.getPreFlopContext()).isEqualTo(expected);
	}

	@Test
	void should_record_a_pre_flop_call() {
		PreFlopContext expected = new PreFlopContext();
		expected.recordCall();

		handState.recordPreFlopCall();

		assertThat(handState.getPreFlopContext()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_voluntary_pre_flop_money() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.putVoluntarily();

		handState.heroPutsVoluntarilyPreFlop();

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_pre_flop_raise() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.raise();

		handState.heroRaisesPreFlop();

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_acting_first_in_pot() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.actFirstInPot(true);

		handState.heroActsFirstInPot(true);

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_facing_one_raise() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.faceOneRaise(false, true);

		handState.heroFacesOneRaise(false, true);

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_facing_a_lone_open_raise() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.faceLoneOpenRaise(true);

		handState.heroFacesLoneOpenRaise(true);

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_facing_a_three_bet() {
		HeroPreFlopDecisions expected = new HeroPreFlopDecisions();
		expected.faceThreeBet(true);

		handState.heroFacesThreeBet(true);

		assertThat(handState.getHeroPreFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_a_street_aggression() {
		StreetBetting expected = new StreetBetting();
		expected.recordAggression("villain");

		handState.recordStreetAggression("villain");

		assertThat(handState.getStreetBetting()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_cbet_opportunity() {
		HeroPostFlopDecisions expected = new HeroPostFlopDecisions();
		expected.haveCbetOpportunity(true);

		handState.heroHasCbetOpportunity(true);

		assertThat(handState.getHeroPostFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_facing_a_cbet() {
		HeroPostFlopDecisions expected = new HeroPostFlopDecisions();
		expected.faceCbet(true);

		handState.heroFacesCbet(true);

		assertThat(handState.getHeroPostFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_the_hero_facing_a_river_bet() {
		HeroPostFlopDecisions expected = new HeroPostFlopDecisions();
		expected.faceRiverBet(true);

		handState.heroFacesRiverBet(true);

		assertThat(handState.getHeroPostFlop()).isEqualTo(expected);
	}

	@Test
	void should_record_a_summary_seat_with_its_position_and_cards() {
		SummarySeats expected = new SummarySeats();
		expected.add("hero");
		expected.setPosition("hero", Position.BTN);
		expected.setCards("hero", PocketCards.fromHandHistory("As Ad"));

		handState.addSummarySeat("hero");
		handState.setSummaryPosition("hero", Position.BTN);
		handState.setSummaryCards("hero", PocketCards.fromHandHistory("As Ad"));

		assertThat(handState.getSummarySeats()).isEqualTo(expected);
	}

	@Test
	void should_be_the_pre_flop_aggressor_after_the_last_pre_flop_raise() {
		handState.recordPreFlopRaise("villain");
		handState.recordPreFlopRaise("hero");

		assertThat(handState.isPreFlopAggressor("hero")).isTrue();
		assertThat(handState.isPreFlopAggressor("villain")).isFalse();
	}

	@Test
	void should_have_no_pre_flop_aggressor_without_pre_flop_raise() {
		assertThat(handState.isPreFlopAggressor("hero")).isFalse();
	}

	@Test
	void should_get_the_pot_type_from_the_pre_flop_context() {
		handState.recordPreFlopRaise("villain");
		handState.recordPreFlopRaise("hero");

		assertThat(handState.getPotType()).isEqualTo(PotType.THREE_BET);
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
	void should_get_the_hero_position_from_the_summary() {
		seatFourPlayers("villain1", "hero", "villain2", "villain3");

		assertThat(handState.getHeroPosition()).isEqualTo(Position.SB);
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
		handState.heroActsFirstInPot(true);

		assertThat(handState.isStealOpportunity()).isTrue();
		assertThat(handState.isStealAttempt()).isTrue();
	}

	@Test
	void should_not_attempt_a_steal_when_not_raising_first_in_from_a_steal_position() {
		seatFourPlayers("hero", "villain1", "villain2", "villain3");
		handState.heroActsFirstInPot(false);

		assertThat(handState.isStealOpportunity()).isTrue();
		assertThat(handState.isStealAttempt()).isFalse();
	}

	@Test
	void should_not_have_a_steal_opportunity_when_not_first_in_pot() {
		seatFourPlayers("hero", "villain1", "villain2", "villain3");

		assertThat(handState.isStealOpportunity()).isFalse();
		assertThat(handState.isStealAttempt()).isFalse();
	}

	@Test
	void should_not_have_a_steal_opportunity_out_of_a_steal_position() {
		seatFourPlayers("villain1", "villain2", "villain3", "hero");
		handState.heroActsFirstInPot(true);

		assertThat(handState.isStealOpportunity()).isFalse();
		assertThat(handState.isStealAttempt()).isFalse();
	}

	@Test
	void should_fold_to_steal_in_the_blinds_against_a_steal_position_opener() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.recordPreFlopRaise("villain1");
		handState.heroFacesLoneOpenRaise(true);

		assertThat(handState.isFacedSteal()).isTrue();
		assertThat(handState.isFoldedToSteal()).isTrue();
	}

	@Test
	void should_face_steal_without_folding_when_defending_the_blinds() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.recordPreFlopRaise("villain1");
		handState.heroFacesLoneOpenRaise(false);

		assertThat(handState.isFacedSteal()).isTrue();
		assertThat(handState.isFoldedToSteal()).isFalse();
	}

	@Test
	void should_not_face_steal_without_facing_a_lone_open_raise() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.recordPreFlopRaise("villain1");

		assertThat(handState.isFacedSteal()).isFalse();
		assertThat(handState.isFoldedToSteal()).isFalse();
	}

	@Test
	void should_not_face_steal_when_the_opener_is_out_of_a_steal_position() {
		seatFourPlayers("villain1", "villain2", "hero", "villain3");
		handState.recordPreFlopRaise("villain3");
		handState.heroFacesLoneOpenRaise(true);

		assertThat(handState.isFacedSteal()).isFalse();
		assertThat(handState.isFoldedToSteal()).isFalse();
	}

	@Test
	void should_not_face_steal_out_of_the_blinds() {
		seatFourPlayers("villain1", "villain2", "villain3", "hero");
		handState.recordPreFlopRaise("villain1");
		handState.heroFacesLoneOpenRaise(false);

		assertThat(handState.isFacedSteal()).isFalse();
	}

	@Test
	void should_get_net_profit() {
		handState.heroCollects(ChipsUtils.of(1000.0));
		handState.heroPuts(ChipsUtils.of(500.0));

		assertThat(handState.getNetProfit()).isEqualTo(ChipsUtils.of(500.0));
	}

	@Test
	void should_get_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(20.0));
		handState.heroCollects(ChipsUtils.of(1000.0));
		handState.heroPuts(ChipsUtils.of(500.0));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(25.0));
	}

	@Test
	void should_round_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(0.02));
		handState.heroPuts(ChipsUtils.of(0.05));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(-2.5));
	}

	@Test
	void should_round_half_up_net_profit_in_bb() {
		handState.setBlindValue(ChipsUtils.of(600.0));
		handState.heroPuts(ChipsUtils.of(2555.0));

		assertThat(handState.getNetProfitInBb()).isEqualTo(ChipsUtils.of(-4.26));
	}

	@Test
	void should_convert_an_amount_in_bb() {
		handState.setBlindValue(ChipsUtils.of(0.02));

		assertThat(handState.inBb(ChipsUtils.of(1.0))).isEqualTo(ChipsUtils.of(50.0));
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
		handState.heroCollects(ChipsUtils.of(1000.0));

		assertThatThrownBy(handState::getNetProfitInBb).isInstanceOf(BusinessException.class);
	}

	@Test
	void should_find_a_pre_flop_all_in_with_no_board_card() {
		showdownAgainstKings();

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), new Board(List.of())));
	}

	@Test
	void should_find_a_flop_all_in_with_the_flop_cards() {
		showdownAgainstKings();
		handState.setLastActionStreet(FLOP);

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), Board.fromString("2c 7d 9h")));
	}

	@Test
	void should_find_a_turn_all_in_with_the_turn_cards() {
		showdownAgainstKings();
		handState.setLastActionStreet(TURN);

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), Board.fromString("2c 7d 9h Ks")));
	}

	@Test
	void should_not_find_an_all_in_when_the_betting_reached_the_river() {
		showdownAgainstKings();
		handState.setLastActionStreet(RIVER);

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_not_find_an_all_in_without_showdown() {
		showdownAgainstKings();
		handState.setWentToShowdown(false);

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_find_an_all_in_with_an_empty_board_when_no_board_was_dealt() {
		showdownAgainstKings();
		handState.setBoard(null);
		handState.setLastActionStreet(FLOP);

		assertThat(handState.getAllInShowdown()).contains(new AllInShowdown(PocketCards.fromHandHistory("As Ad"),
				PocketCards.fromHandHistory("Kh Kd"), new Board(List.of())));
	}

	@Test
	void should_not_find_an_all_in_when_no_opponent_shows_cards() {
		showdown();

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_not_find_a_multiway_all_in() {
		showdownAgainstKings();
		handState.addSummarySeat("other");
		handState.setSummaryCards("other", PocketCards.fromHandHistory("Qh Qd"));

		assertThat(handState.getAllInShowdown()).isEmpty();
	}

	@Test
	void should_keep_the_actual_result_as_all_in_ev_without_all_in_equity() {
		handState.heroCollects(ChipsUtils.of(1000.0));
		handState.heroPuts(ChipsUtils.of(500.0));

		assertThat(handState.getAllInEvNetProfit(null)).isEqualTo(ChipsUtils.of(500.0));
	}

	@Test
	void should_get_the_all_in_ev_from_the_equity_share_of_the_pot() {
		handState.setTotalPot(ChipsUtils.of(1000.0));
		handState.heroPuts(ChipsUtils.of(500.0));

		assertThat(handState.getAllInEvNetProfit(new BigDecimal("0.8125"))).isEqualTo(ChipsUtils.of(312.5));
	}

	private void showdownAgainstKings() {
		showdown();
		handState.setSummaryCards("villain", PocketCards.fromHandHistory("Kh Kd"));
	}

	private void showdown() {
		handState.setHeroCards(PocketCards.fromHandHistory("As Ad"));
		handState.setBoard(Board.fromString("2c 7d 9h Ks 3s"));
		handState.setWentToShowdown(true);
		handState.addSummarySeat("hero");
		handState.setSummaryCards("hero", PocketCards.fromHandHistory("As Ad"));
		handState.addSummarySeat("villain");
		handState.addSummarySeat("folder");
	}

	private void seatFourPlayers(String button, String smallBlind, String bigBlind, String underTheGun) {
		handState.addSummarySeat(button);
		handState.setSummaryPosition(button, Position.BTN);
		handState.addSummarySeat(smallBlind);
		handState.setSummaryPosition(smallBlind, Position.SB);
		handState.addSummarySeat(bigBlind);
		handState.setSummaryPosition(bigBlind, Position.BB);
		handState.addSummarySeat(underTheGun);
	}

	@ParameterizedTest
	@ValueSource(doubles = { 0.0, -0.02 })
	void should_throw_business_exception_when_blind_value_is_not_positive(double blindValue) {
		handState.setBlindValue(ChipsUtils.of(blindValue));

		assertThatThrownBy(handState::getNetProfitInBb).isInstanceOf(BusinessException.class);
	}

}
