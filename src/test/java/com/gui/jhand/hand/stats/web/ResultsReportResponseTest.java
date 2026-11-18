package com.gui.jhand.hand.stats.web;

import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.hand.stats.ResultsReport;
import com.gui.jhand.hand.stats.ResultsReport.Breakdown;
import com.gui.jhand.hand.stats.ResultsReport.Point;
import com.gui.jhand.hand.stats.web.ResultsReportResponse.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResultsReportResponseTest {

	@Test
	void should_instantiate() {
		Point point = new Point(1, "1", Instant.parse("2026-02-01T12:00:00Z"), BigDecimal.ONE, BigDecimal.ONE,
				BigDecimal.ZERO);
		Breakdown<Position> position = new Breakdown<>(Position.BTN, 1, BigDecimal.ONE, BigDecimal.TEN);
		Breakdown<PotType> potType = new Breakdown<>(PotType.THREE_BET, 1, BigDecimal.ONE, BigDecimal.TEN);
		Breakdown<YearMonth> month = new Breakdown<>(YearMonth.of(2026, 2), 1, BigDecimal.ONE, BigDecimal.TEN);
		Breakdown<StartingHand> cell = new Breakdown<>(StartingHand.of(PocketCards.fromHandHistory("Ad Kd")), 1,
				BigDecimal.ONE, BigDecimal.TEN);
		ResultsReport report = new ResultsReport(1, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.TEN,
				List.of(point), List.of(position), List.of(potType), List.of(month), List.of(cell));

		assertThat(ResultsReportResponse.of(report))
			.isEqualTo(new ResultsReportResponse(1, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.TEN,
					List.of(new PointResponse(1, "1", point.time(), BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO)),
					List.of(new PositionResponse("BTN", 1, BigDecimal.ONE, BigDecimal.TEN)),
					List.of(new PotTypeResponse("THREE_BET", 1, BigDecimal.ONE, BigDecimal.TEN)),
					List.of(new MonthResponse("2026-02", 1, BigDecimal.ONE, BigDecimal.TEN)),
					List.of(new HeatmapCellResponse("AKs", 1, BigDecimal.ONE, BigDecimal.TEN))));
	}

}
