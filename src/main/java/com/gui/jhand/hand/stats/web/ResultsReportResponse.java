package com.gui.jhand.hand.stats.web;

import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;
import com.gui.jhand.hand.stats.ResultsReport;
import com.gui.jhand.hand.stats.ResultsReport.Breakdown;
import com.gui.jhand.hand.stats.ResultsReport.VsRaise;
import com.gui.jhand.hand.stats.StackDepth;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

public record ResultsReportResponse(int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
		BigDecimal wonWithShowdownInBb, BigDecimal wonWithoutShowdownInBb, BigDecimal bbPer100, BigDecimal evBbPer100,
		HeroStatsResponse stats, List<PointResponse> points, List<PositionResponse> byPosition,
		List<PotTypeResponse> byPotType, List<MonthResponse> byMonth, List<StackDepthResponse> byStackDepth,
		List<VsRaiseResponse> vsRaise, List<HeatmapCellResponse> heatmap) {

	public record PointResponse(int handNumber, String handId, Instant time, BigDecimal winLossInBb,
			BigDecimal allInEvInBb, BigDecimal wonWithShowdownInBb, BigDecimal wonWithoutShowdownInBb) {

		static PointResponse of(ResultsReport.Point point) {
			return new PointResponse(point.handNumber(), point.handId(), point.time(), point.winLossInBb(),
					point.allInEvInBb(), point.wonWithShowdownInBb(), point.wonWithoutShowdownInBb());
		}

	}

	public record PositionResponse(String position, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal bbPer100, BigDecimal evBbPer100) {

		static PositionResponse of(Breakdown<Position> breakdown) {
			return new PositionResponse(breakdown.key().name(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.allInEvInBb(), breakdown.bbPer100(), breakdown.evBbPer100());
		}

	}

	public record PotTypeResponse(String potType, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal bbPer100, BigDecimal evBbPer100) {

		static PotTypeResponse of(Breakdown<PotType> breakdown) {
			return new PotTypeResponse(breakdown.key().name(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.allInEvInBb(), breakdown.bbPer100(), breakdown.evBbPer100());
		}

	}

	public record MonthResponse(String month, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal bbPer100, BigDecimal evBbPer100) {

		static MonthResponse of(Breakdown<YearMonth> breakdown) {
			return new MonthResponse(breakdown.key().toString(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.allInEvInBb(), breakdown.bbPer100(), breakdown.evBbPer100());
		}

	}

	public record StackDepthResponse(String stackDepth, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal bbPer100, BigDecimal evBbPer100) {

		static StackDepthResponse of(Breakdown<StackDepth> breakdown) {
			return new StackDepthResponse(breakdown.key().name(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.allInEvInBb(), breakdown.bbPer100(), breakdown.evBbPer100());
		}

	}

	public record VsRaiseResponse(String stackDepth, String decision, int hands, BigDecimal winLossInBb,
			BigDecimal allInEvInBb, BigDecimal bbPer100, BigDecimal evBbPer100) {

		static VsRaiseResponse of(Breakdown<VsRaise> breakdown) {
			return new VsRaiseResponse(breakdown.key().stackDepth().name(), breakdown.key().decision().name(),
					breakdown.hands(), breakdown.winLossInBb(), breakdown.allInEvInBb(), breakdown.bbPer100(),
					breakdown.evBbPer100());
		}

	}

	public record HeatmapCellResponse(String hand, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal bbPer100, BigDecimal evBbPer100) {

		static HeatmapCellResponse of(Breakdown<StartingHand> breakdown) {
			return new HeatmapCellResponse(breakdown.key().toString(), breakdown.hands(), breakdown.winLossInBb(),
					breakdown.allInEvInBb(), breakdown.bbPer100(), breakdown.evBbPer100());
		}

	}

	static ResultsReportResponse of(ResultsReport report) {
		return new ResultsReportResponse(report.hands(), report.winLossInBb(), report.allInEvInBb(),
				report.wonWithShowdownInBb(), report.wonWithoutShowdownInBb(), report.bbPer100(), report.evBbPer100(),
				HeroStatsResponse.of(report.stats()), report.points().stream().map(PointResponse::of).toList(),
				report.byPosition().stream().map(PositionResponse::of).toList(),
				report.byPotType().stream().map(PotTypeResponse::of).toList(),
				report.byMonth().stream().map(MonthResponse::of).toList(),
				report.byStackDepth().stream().map(StackDepthResponse::of).toList(),
				report.vsRaise().stream().map(VsRaiseResponse::of).toList(),
				report.heatmap().stream().map(HeatmapCellResponse::of).toList());
	}

}
