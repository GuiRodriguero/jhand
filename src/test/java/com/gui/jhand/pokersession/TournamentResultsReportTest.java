package com.gui.jhand.pokersession;

import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.pokersession.TournamentResultsReport.BuyInSummary;
import com.gui.jhand.pokersession.TournamentResultsReport.Point;
import com.gui.jhand.pokersession.TournamentResultsReport.Summary;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class TournamentResultsReportTest {

	@Test
	void should_summarize_the_tournaments_and_break_them_down_by_buy_in() {
		TournamentPokerSession won = tournament("T1", 1, "0.50", "5.67", 1);
		TournamentPokerSession outOfTheMoney = tournament("T2", 2, "0.50", "0.00", 7);
		TournamentPokerSession inTheMoney = tournament("T3", 3, "1.00", "3.70", 2);
		TournamentPokerSession spinWonWithoutPrize = tournament("T4", 4, "0.50", "0.00", 1);

		TournamentResultsReport report = TournamentResultsReport
			.of(List.of(won, outOfTheMoney, inTheMoney, spinWonWithoutPrize));

		assertThat(report.total()).isEqualTo(new Summary(4, ChipsUtils.of("2.50"), ChipsUtils.of("9.37"),
				ChipsUtils.of("6.87"), ChipsUtils.of("274.80"), ChipsUtils.of("75.00"), 2, ChipsUtils.of("1.72")));
		assertThat(report.points()).containsExactly(
				new Point(1, won.getId(), "T1", won.getStartTime(), ChipsUtils.of("5.17"), ChipsUtils.of("5.17")),
				new Point(2, outOfTheMoney.getId(), "T2", outOfTheMoney.getStartTime(), ChipsUtils.of("-0.50"),
						ChipsUtils.of("4.67")),
				new Point(3, inTheMoney.getId(), "T3", inTheMoney.getStartTime(), ChipsUtils.of("2.70"),
						ChipsUtils.of("7.37")),
				new Point(4, spinWonWithoutPrize.getId(), "T4", spinWonWithoutPrize.getStartTime(),
						ChipsUtils.of("-0.50"), ChipsUtils.of("6.87")));
		assertThat(report.byBuyIn()).containsExactly(
				new BuyInSummary(ChipsUtils.of("0.50"),
						new Summary(3, ChipsUtils.of("1.50"), ChipsUtils.of("5.67"), ChipsUtils.of("4.17"),
								ChipsUtils.of("278.00"), ChipsUtils.of("66.67"), 2, ChipsUtils.of("1.39"))),
				new BuyInSummary(ChipsUtils.of("1.00"),
						new Summary(1, ChipsUtils.of("1.00"), ChipsUtils.of("3.70"), ChipsUtils.of("2.70"),
								ChipsUtils.of("270.00"), ChipsUtils.of("100.00"), 0, ChipsUtils.of("2.70"))));
	}

	@Test
	void should_leave_the_roi_empty_for_freerolls() {
		TournamentResultsReport report = TournamentResultsReport.of(List.of(tournament("T1", 1, "0.00", "1.00", 3)));

		assertThat(report.total().roi()).isNull();
		assertThat(report.total().netProfit()).isEqualTo(ChipsUtils.of("1.00"));
	}

	@Test
	void should_report_nothing_without_tournaments() {
		TournamentResultsReport report = TournamentResultsReport.of(List.of());

		assertThat(report).isEqualTo(new TournamentResultsReport(new Summary(0, ZERO, ZERO, ZERO, null, null, 0, null),
				List.of(), List.of()));
	}

	private static TournamentPokerSession tournament(String sessionId, int day, String buyIn, String prize,
			int finishPosition) {
		Instant start = Instant.parse("2026-11-0%dT20:00:00Z".formatted(day));
		return TournamentPokerSession.of(identity(sessionId), 50, start, start.plusSeconds(3600),
				new TournamentResult(ChipsUtils.of(buyIn), ChipsUtils.of(prize), finishPosition, true));
	}

}
