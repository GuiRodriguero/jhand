package com.gui.jhand.hand.stats.web;

import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.hand.stats.ResultsReport;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

public record ResultsReportResponse(int hands, BigDecimal winLossInBb, BigDecimal wonWithShowdownInBb,
		BigDecimal wonWithoutShowdownInBb, BigDecimal bbPer100, List<PointResponse> points,
		List<PositionResponse> byPosition, List<PotTypeResponse> byPotType, List<MonthResponse> byMonth,
		List<HeatmapCellResponse> heatmap) {

	public record PointResponse(int handNumber, String handId, Instant time, BigDecimal winLossInBb,
			BigDecimal wonWithShowdownInBb, BigDecimal wonWithoutShowdownInBb) {

		static PointResponse of(ResultsReport.Point point) {
			return new PointResponse(point.handNumber(), point.handId(), point.time(), point.winLossInBb(),
					point.wonWithShowdownInBb(), point.wonWithoutShowdownInBb());
		}

	}

	public record PositionResponse(String position, int hands, BigDecimal winLossInBb, BigDecimal bbPer100) {

		static PositionResponse of(ResultsReport.Breakdown<Position> breakdown) {
			return new PositionResponse(breakdown.key().name(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.bbPer100());
		}

	}

	public record PotTypeResponse(String potType, int hands, BigDecimal winLossInBb, BigDecimal bbPer100) {

		static PotTypeResponse of(ResultsReport.Breakdown<PotType> breakdown) {
			return new PotTypeResponse(breakdown.key().name(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.bbPer100());
		}

	}

	public record MonthResponse(String month, int hands, BigDecimal winLossInBb, BigDecimal bbPer100) {

		static MonthResponse of(ResultsReport.Breakdown<YearMonth> breakdown) {
			return new MonthResponse(breakdown.key().toString(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.bbPer100());
		}

	}

	public record HeatmapCellResponse(String hand, int hands, BigDecimal winLossInBb, BigDecimal bbPer100) {

		static HeatmapCellResponse of(ResultsReport.Breakdown<StartingHand> breakdown) {
			return new HeatmapCellResponse(breakdown.key().toString(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.bbPer100());
		}

	}

	static ResultsReportResponse of(ResultsReport report) {
		return new ResultsReportResponse(report.hands(), report.winLossInBb(), report.wonWithShowdownInBb(),
				report.wonWithoutShowdownInBb(), report.bbPer100(),
				report.points().stream().map(PointResponse::of).toList(),
				report.byPosition().stream().map(PositionResponse::of).toList(),
				report.byPotType().stream().map(PotTypeResponse::of).toList(),
				report.byMonth().stream().map(MonthResponse::of).toList(),
				report.heatmap().stream().map(HeatmapCellResponse::of).toList());
	}

}
