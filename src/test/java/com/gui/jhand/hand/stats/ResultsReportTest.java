package com.gui.jhand.hand.stats;

import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.HandOutcome;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.hand.stats.ResultsReport.Breakdown;
import com.gui.jhand.hand.stats.ResultsReport.Point;
import com.gui.jhand.hand.stats.ResultsReport.VsRaise;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.IntStream;

import static com.gui.jhand.hand.Position.BB;
import static com.gui.jhand.hand.Position.BTN;
import static com.gui.jhand.hand.PotType.SINGLE_RAISED;
import static com.gui.jhand.hand.PotType.THREE_BET;
import static com.gui.jhand.hand.stats.StackDepth.OVER_40_BB;
import static com.gui.jhand.hand.stats.StackDepth.UNDER_12_BB;
import static com.gui.jhand.hand.stats.VsRaiseDecision.FLAT;
import static com.gui.jhand.hand.stats.VsRaiseDecision.FOLD;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class ResultsReportTest {

	private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

	@Test
	void should_accumulate_win_loss_and_all_in_ev_split_by_showdown() {
		HandOutcome luckyAllIn = hand("1", "2026-02-01T01:00:00Z", BTN, THREE_BET, "10.00", "6.00", true);
		HandOutcome lostWithoutShowdown = hand("2", "2026-02-10T12:00:00Z", BB, SINGLE_RAISED, "-4.00", "-4.00", false);
		HandOutcome wonWithoutShowdown = hand("3", "2026-02-11T12:00:00Z", BTN, SINGLE_RAISED, "2.00", "2.00", false);

		ResultsReport report = ResultsReport.of(List.of(luckyAllIn, lostWithoutShowdown, wonWithoutShowdown),
				SAO_PAULO);

		assertThat(report.hands()).isEqualTo(3);
		assertThat(report.winLossInBb()).isEqualTo(ChipsUtils.of("8.00"));
		assertThat(report.allInEvInBb()).isEqualTo(ChipsUtils.of("4.00"));
		assertThat(report.wonWithShowdownInBb()).isEqualTo(ChipsUtils.of("10.00"));
		assertThat(report.wonWithoutShowdownInBb()).isEqualTo(ChipsUtils.of("-2.00"));
		assertThat(report.bbPer100()).isEqualTo(ChipsUtils.of("266.67"));
		assertThat(report.evBbPer100()).isEqualTo(ChipsUtils.of("133.33"));
		assertThat(report.stats())
			.isEqualTo(HeroStats.of(List.of(luckyAllIn, lostWithoutShowdown, wonWithoutShowdown)));
		assertThat(report.points()).containsExactly(
				new Point(1, "1", luckyAllIn.time(), ChipsUtils.of("10.00"), ChipsUtils.of("6.00"),
						ChipsUtils.of("10.00"), ZERO),
				new Point(2, "2", lostWithoutShowdown.time(), ChipsUtils.of("6.00"), ChipsUtils.of("2.00"),
						ChipsUtils.of("10.00"), ChipsUtils.of("-4.00")),
				new Point(3, "3", wonWithoutShowdown.time(), ChipsUtils.of("8.00"), ChipsUtils.of("4.00"),
						ChipsUtils.of("10.00"), ChipsUtils.of("-2.00")));
		assertThat(report.byPosition()).containsExactly(
				new Breakdown<>(BTN, 2, ChipsUtils.of("12.00"), ChipsUtils.of("8.00"), ChipsUtils.of("600.00"),
						ChipsUtils.of("400.00")),
				new Breakdown<>(BB, 1, ChipsUtils.of("-4.00"), ChipsUtils.of("-4.00"), ChipsUtils.of("-400.00"),
						ChipsUtils.of("-400.00")));
		assertThat(report.byPotType()).containsExactly(
				new Breakdown<>(SINGLE_RAISED, 2, ChipsUtils.of("-2.00"), ChipsUtils.of("-2.00"),
						ChipsUtils.of("-100.00"), ChipsUtils.of("-100.00")),
				new Breakdown<>(THREE_BET, 1, ChipsUtils.of("10.00"), ChipsUtils.of("6.00"), ChipsUtils.of("1000.00"),
						ChipsUtils.of("600.00")));
		assertThat(report.byMonth()).containsExactly(
				new Breakdown<>(YearMonth.of(2026, 1), 1, ChipsUtils.of("10.00"), ChipsUtils.of("6.00"),
						ChipsUtils.of("1000.00"), ChipsUtils.of("600.00")),
				new Breakdown<>(YearMonth.of(2026, 2), 2, ChipsUtils.of("-2.00"), ChipsUtils.of("-2.00"),
						ChipsUtils.of("-100.00"), ChipsUtils.of("-100.00")));
	}

	@Test
	void should_sample_points_keeping_the_first_and_the_last_hand() {
		List<HandOutcome> hands = IntStream.rangeClosed(1, 2500)
			.mapToObj(number -> hand(String.valueOf(number), "2026-02-01T12:00:00Z", BTN, SINGLE_RAISED, "1.00", "1.00",
					false))
			.toList();

		ResultsReport report = ResultsReport.of(hands, ZoneOffset.UTC);

		assertThat(report.hands()).isEqualTo(2500);
		assertThat(report.points()).hasSize(ResultsReport.MAX_POINTS);
		assertThat(report.points().getFirst().handNumber()).isEqualTo(1);
		assertThat(report.points().getLast().handNumber()).isEqualTo(2500);
		assertThat(report.points().getLast().winLossInBb()).isEqualTo(report.winLossInBb());
		assertThat(report.points()).extracting(Point::handNumber).isSorted().doesNotHaveDuplicates();
	}

	@Test
	void should_fill_the_heatmap_with_every_starting_hand_in_grid_order() {
		HandOutcome aceKingOffsuit = hand("1", "As Kd", "10.00");
		HandOutcome kingAceOffsuit = hand("2", "Kh Ac", "-4.00");
		HandOutcome queens = hand("3", "Qh Qd", "2.00");
		HandOutcome withoutCards = outcome("4", Instant.parse("2026-02-01T12:00:00Z"), BTN, SINGLE_RAISED, null,
				ChipsUtils.of(1500.0), ChipsUtils.of("1.00"), ChipsUtils.of("1.00"), false);

		ResultsReport report = ResultsReport.of(List.of(aceKingOffsuit, kingAceOffsuit, queens, withoutCards),
				ZoneOffset.UTC);

		assertThat(report.heatmap()).extracting(Breakdown::key).isEqualTo(StartingHand.grid());
		assertThat(cell(report, "AKo")).isEqualTo(new Breakdown<>(cell(report, "AKo").key(), 2, ChipsUtils.of("6.00"),
				ChipsUtils.of("6.00"), ChipsUtils.of("300.00"), ChipsUtils.of("300.00")));
		assertThat(cell(report, "QQ")).isEqualTo(new Breakdown<>(cell(report, "QQ").key(), 1, ChipsUtils.of("2.00"),
				ChipsUtils.of("2.00"), ChipsUtils.of("200.00"), ChipsUtils.of("200.00")));
		assertThat(cell(report, "AA")).isEqualTo(new Breakdown<>(cell(report, "AA").key(), 0, ZERO, ZERO, null, null));
		assertThat(report.heatmap().stream().mapToInt(Breakdown::hands).sum()).isEqualTo(3);
	}

	@Test
	void should_break_down_by_starting_stack_depth_in_big_blinds() {
		HandOutcome shortStack = stackHand("1", 1100.0, "3.00");
		HandOutcome anotherShortStack = stackHand("2", 900.0, "-1.00");
		HandOutcome deepStack = stackHand("3", 5000.0, "-4.00");

		ResultsReport report = ResultsReport.of(List.of(shortStack, deepStack, anotherShortStack), ZoneOffset.UTC);

		assertThat(report.byStackDepth()).containsExactly(
				new Breakdown<>(StackDepth.UNDER_12_BB, 2, ChipsUtils.of("2.00"), ChipsUtils.of("2.00"),
						ChipsUtils.of("100.00"), ChipsUtils.of("100.00")),
				new Breakdown<>(StackDepth.OVER_40_BB, 1, ChipsUtils.of("-4.00"), ChipsUtils.of("-4.00"),
						ChipsUtils.of("-400.00"), ChipsUtils.of("-400.00")));
	}

	@Test
	void should_break_down_the_decisions_facing_one_raise_by_stack_depth() {
		HandOutcome deepFold = vsRaiseHand("1", 5000.0, false, false, "-1.00");
		HandOutcome shortThreeBet = vsRaiseHand("2", 1000.0, true, false, "3.00");
		HandOutcome shortFlat = vsRaiseHand("3", 1000.0, false, true, "-2.00");
		HandOutcome anotherShortThreeBet = vsRaiseHand("4", 900.0, true, false, "1.00");
		HandOutcome unraised = stackHand("5", 1000.0, "5.00");

		ResultsReport report = ResultsReport
			.of(List.of(deepFold, shortThreeBet, shortFlat, anotherShortThreeBet, unraised), ZoneOffset.UTC);

		assertThat(report.vsRaise()).containsExactly(
				new Breakdown<>(new VsRaise(UNDER_12_BB, FLAT), 1, ChipsUtils.of("-2.00"), ChipsUtils.of("-2.00"),
						ChipsUtils.of("-200.00"), ChipsUtils.of("-200.00")),
				new Breakdown<>(new VsRaise(UNDER_12_BB, VsRaiseDecision.THREE_BET), 2, ChipsUtils.of("4.00"),
						ChipsUtils.of("4.00"), ChipsUtils.of("200.00"), ChipsUtils.of("200.00")),
				new Breakdown<>(new VsRaise(OVER_40_BB, FOLD), 1, ChipsUtils.of("-1.00"), ChipsUtils.of("-1.00"),
						ChipsUtils.of("-100.00"), ChipsUtils.of("-100.00")));
	}

	@Test
	void should_report_nothing_without_hands() {
		ResultsReport report = ResultsReport.of(List.of(), ZoneOffset.UTC);

		assertThat(report).isEqualTo(new ResultsReport(0, ZERO, ZERO, ZERO, ZERO, null, null,
				new HeroStats(null, null, null, null, null, null, null, null, null, null, null, null, null, null),
				List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				StartingHand.grid().stream().map(hand -> new Breakdown<>(hand, 0, ZERO, ZERO, null, null)).toList()));
	}

	private static Breakdown<StartingHand> cell(ResultsReport report, String startingHand) {
		return report.heatmap()
			.stream()
			.filter(cell -> cell.key().toString().equals(startingHand))
			.findFirst()
			.orElseThrow();
	}

	private static HandOutcome hand(String handId, String heroCards, String netProfitInBb) {
		return outcome(handId, Instant.parse("2026-02-01T12:00:00Z"), BTN, SINGLE_RAISED,
				PocketCards.fromHandHistory(heroCards), ChipsUtils.of(1500.0), ChipsUtils.of(netProfitInBb),
				ChipsUtils.of(netProfitInBb), false);
	}

	private static HandOutcome hand(String handId, String time, Position position, PotType potType,
			String netProfitInBb, String allInEvNetProfitInBb, boolean wentToShowdown) {
		return outcome(handId, Instant.parse(time), position, potType, PocketCards.fromHandHistory("As Kd"),
				ChipsUtils.of(1500.0), ChipsUtils.of(netProfitInBb), ChipsUtils.of(allInEvNetProfitInBb),
				wentToShowdown);
	}

	private static HandOutcome stackHand(String handId, double startingStack, String netProfitInBb) {
		return outcome(handId, Instant.parse("2026-02-01T12:00:00Z"), BTN, SINGLE_RAISED,
				PocketCards.fromHandHistory("As Kd"), ChipsUtils.of(startingStack), ChipsUtils.of(netProfitInBb),
				ChipsUtils.of(netProfitInBb), false);
	}

	private static HandOutcome vsRaiseHand(String handId, double startingStack, boolean threeBet, boolean flatCall,
			String netProfitInBb) {
		return new HandOutcome(handId, Instant.parse("2026-02-01T12:00:00Z"), BTN, SINGLE_RAISED,
				PocketCards.fromHandHistory("As Kd"), ChipsUtils.of(startingStack), ChipsUtils.of(100.0),
				ChipsUtils.of(netProfitInBb), ChipsUtils.of(netProfitInBb), ZERO, threeBet || flatCall, threeBet, true,
				threeBet, flatCall, false, false, false, false, false, false, false, false, false, false, false, false,
				false, false);
	}

	private static HandOutcome outcome(String handId, Instant time, Position position, PotType potType,
			PocketCards heroCards, BigDecimal startingStack, BigDecimal netProfitInBb, BigDecimal allInEvNetProfitInBb,
			boolean wentToShowdown) {
		return new HandOutcome(handId, time, position, potType, heroCards, startingStack, ChipsUtils.of(100.0),
				netProfitInBb, allInEvNetProfitInBb, ZERO, false, false, false, false, false, false, false, false,
				false, false, false, false, false, false, false, false, false, wentToShowdown, wentToShowdown);
	}

}
