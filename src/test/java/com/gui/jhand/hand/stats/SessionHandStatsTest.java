package com.gui.jhand.hand.stats;

import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.stats.SessionHandStats.PositionResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.hand.Position.BB;
import static com.gui.jhand.hand.Position.BTN;
import static com.gui.jhand.hand.stats.SessionHandTemplateLoader.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SessionHandStatsTest {

	@Test
	void should_convert_session_hands_into_session_stats() {
		SessionHand won = sessionHand("1", BTN, "2.00", true, true, "1.00", "50.00");
		SessionHand lost = sessionHand("2", BB, "3.00", true, false, "-0.40", "-20.00");
		SessionHand folded = sessionHand("3", BTN, "2.61", false, false, "0.00", "0.00");

		SessionHandStats stats = SessionHandStats.of(List.of(won, lost, folded));

		assertThat(stats.points()).extracting(SessionHandStats.Point::handId).containsExactly("1", "2", "3");
		assertThat(stats.points()).extracting(SessionHandStats.Point::cumulativeNetProfit)
			.containsExactly(ChipsUtils.of("1.00"), ChipsUtils.of("0.60"), ChipsUtils.of("0.60"));
		assertThat(stats.points()).extracting(SessionHandStats.Point::cumulativeNetProfitInBb)
			.containsExactly(ChipsUtils.of("50.00"), ChipsUtils.of("30.00"), ChipsUtils.of("30.00"));
		assertThat(stats.points()).extracting(SessionHandStats.Point::startingStack)
			.containsExactly(ChipsUtils.of("2.00"), ChipsUtils.of("3.00"), ChipsUtils.of("2.61"));
		assertThat(stats.points()).extracting(SessionHandStats.Point::stackInBb)
			.containsExactly(ChipsUtils.of("100.00"), ChipsUtils.of("150.00"), ChipsUtils.of("130.50"));
		assertThat(stats.vpipPercentage()).isEqualTo(ChipsUtils.of("66.67"));
		assertThat(stats.pfrPercentage()).isEqualTo(ChipsUtils.of("33.33"));
		assertThat(stats.bbPer100()).isEqualTo(ChipsUtils.of("1000.00"));
		assertThat(stats.bestHand()).isEqualTo(won);
		assertThat(stats.worstHand()).isEqualTo(lost);
		assertThat(stats.resultsByPosition()).containsExactly(
				new PositionResult(BTN, 2, ChipsUtils.of("1.00"), ChipsUtils.of("50.00")),
				new PositionResult(BB, 1, ChipsUtils.of("-0.40"), ChipsUtils.of("-20.00")));
	}

	@Test
	void should_calculate_three_bet_and_flat_call_percentages() {
		SessionHand threeBet = threeBetHand(true, true, false, false, false);
		SessionHand calledOpenRaise = threeBetHand(true, false, true, false, false);
		SessionHand foldedOpenRaise = threeBetHand(true, false, false, false, false);
		SessionHand foldedToThreeBet = threeBetHand(false, false, false, true, true);
		SessionHand calledThreeBet = threeBetHand(false, false, false, true, false);
		SessionHand unraisedPot = threeBetHand(false, false, false, false, false);

		SessionHandStats stats = SessionHandStats
			.of(List.of(threeBet, calledOpenRaise, foldedOpenRaise, foldedToThreeBet, calledThreeBet, unraisedPot));

		assertThat(stats.threeBetPercentage()).isEqualTo(ChipsUtils.of("33.33"));
		assertThat(stats.foldToThreeBetPercentage()).isEqualTo(ChipsUtils.of("50.00"));
		assertThat(stats.flatCallPercentage()).isEqualTo(ChipsUtils.of("33.33"));
	}

	@Test
	void should_calculate_steal_percentages() {
		SessionHand stole = stealHand(true, true, false, false);
		SessionHand stoleAgain = stealHand(true, true, false, false);
		SessionHand foldedOnButton = stealHand(true, false, false, false);
		SessionHand foldedToSteal = stealHand(false, false, true, true);
		SessionHand defendedBlind = stealHand(false, false, true, false);
		SessionHand defendedAgain = stealHand(false, false, true, false);
		SessionHand defendedOnceMore = stealHand(false, false, true, false);

		SessionHandStats stats = SessionHandStats.of(List.of(stole, stoleAgain, foldedOnButton, foldedToSteal,
				defendedBlind, defendedAgain, defendedOnceMore));

		assertThat(stats.stealPercentage()).isEqualTo(ChipsUtils.of("66.67"));
		assertThat(stats.foldToStealPercentage()).isEqualTo(ChipsUtils.of("25.00"));
	}

	@Test
	void should_calculate_flop_and_showdown_percentages() {
		SessionHand wonAtShowdown = postFlopHand(true, true, "1.00");
		SessionHand lostAtShowdown = postFlopHand(true, true, "0.00");
		SessionHand wonOnFlop = postFlopHand(true, false, "0.50");
		SessionHand wonOnTurn = postFlopHand(true, false, "0.70");
		SessionHand foldedOnFlop = postFlopHand(true, false, "0.00");
		SessionHand foldedPreFlop = postFlopHand(false, false, "0.00");

		SessionHandStats stats = SessionHandStats
			.of(List.of(wonAtShowdown, lostAtShowdown, wonOnFlop, wonOnTurn, foldedOnFlop, foldedPreFlop));

		assertThat(stats.wentToShowdownPercentage()).isEqualTo(ChipsUtils.of("40.00"));
		assertThat(stats.wonAtShowdownPercentage()).isEqualTo(ChipsUtils.of("50.00"));
		assertThat(stats.wonWhenSawFlopPercentage()).isEqualTo(ChipsUtils.of("60.00"));
	}

	@Test
	void should_leave_flop_and_showdown_percentages_empty_when_hero_folded_pre_flop() {
		SessionHandStats stats = SessionHandStats.of(List.of(postFlopHand(false, false, "0.30")));

		assertThat(stats.wentToShowdownPercentage()).isNull();
		assertThat(stats.wonAtShowdownPercentage()).isNull();
		assertThat(stats.wonWhenSawFlopPercentage()).isNull();
	}

	@Test
	void should_throw_illegal_argument_exception_without_hands() {
		assertThatThrownBy(() -> SessionHandStats.of(List.of())).isInstanceOf(IllegalArgumentException.class)
			.hasMessage("A session has at least one hand");
	}

}
