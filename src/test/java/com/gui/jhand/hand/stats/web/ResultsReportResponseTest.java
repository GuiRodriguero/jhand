package com.gui.jhand.hand.stats.web;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.hand.stats.HeroStats;
import com.gui.jhand.hand.stats.ResultsReport;
import com.gui.jhand.hand.stats.ResultsReport.Breakdown;
import com.gui.jhand.hand.stats.ResultsReport.Point;
import com.gui.jhand.hand.stats.ResultsReport.VsRaise;
import com.gui.jhand.hand.stats.StackDepth;
import com.gui.jhand.hand.stats.VsRaiseDecision;
import com.gui.jhand.hand.stats.web.ResultsReportResponse.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResultsReportResponseTest {

	private static final HeroStats STATS = TestBase.valid(HeroStats.class);

	@Test
	void should_instantiate() {
		Point point = new Point(1, "1", Instant.parse("2026-02-01T12:00:00Z"), amount(1), amount(2), amount(3),
				amount(4));
		Breakdown<Position> position = new Breakdown<>(Position.BTN, 5, amount(6), amount(7), amount(8), amount(9));
		Breakdown<PotType> potType = new Breakdown<>(PotType.THREE_BET, 10, amount(11), amount(12), amount(13),
				amount(14));
		Breakdown<YearMonth> month = new Breakdown<>(YearMonth.of(2026, 2), 15, amount(16), amount(17), amount(18),
				amount(19));
		Breakdown<StackDepth> stackDepth = new Breakdown<>(StackDepth.UNDER_12_BB, 32, amount(33), amount(34),
				amount(35), amount(36));
		Breakdown<VsRaise> vsRaise = new Breakdown<>(new VsRaise(StackDepth.UNDER_12_BB, VsRaiseDecision.FLAT), 37,
				amount(38), amount(39), amount(40), amount(41));
		Breakdown<StartingHand> cell = new Breakdown<>(StartingHand.of(PocketCards.fromHandHistory("Ad Kd")), 20,
				amount(21), amount(22), amount(23), amount(24));
		ResultsReport report = new ResultsReport(25, amount(26), amount(27), amount(28), amount(29), amount(30),
				amount(31), STATS, List.of(point), List.of(position), List.of(potType), List.of(month),
				List.of(stackDepth), List.of(vsRaise), List.of(cell));

		assertThat(ResultsReportResponse.of(report)).isEqualTo(new ResultsReportResponse(25, amount(26), amount(27),
				amount(28), amount(29), amount(30), amount(31), HeroStatsResponse.of(STATS),
				List.of(new PointResponse(1, "1", point.time(), amount(1), amount(2), amount(3), amount(4))),
				List.of(new PositionResponse("BTN", 5, amount(6), amount(7), amount(8), amount(9))),
				List.of(new PotTypeResponse("THREE_BET", 10, amount(11), amount(12), amount(13), amount(14))),
				List.of(new MonthResponse("2026-02", 15, amount(16), amount(17), amount(18), amount(19))),
				List.of(new StackDepthResponse("UNDER_12_BB", 32, amount(33), amount(34), amount(35), amount(36))),
				List.of(new VsRaiseResponse("UNDER_12_BB", "FLAT", 37, amount(38), amount(39), amount(40), amount(41))),
				List.of(new HeatmapCellResponse("AKs", 20, amount(21), amount(22), amount(23), amount(24)))));
	}

	private static BigDecimal amount(int value) {
		return BigDecimal.valueOf(value);
	}

}
