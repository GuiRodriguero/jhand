package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.TournamentResultsReport;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TournamentResultsResponse(int tournaments, BigDecimal totalBuyIn, BigDecimal totalPrize,
		BigDecimal netProfit, BigDecimal roi, BigDecimal itmPercentage, int wins, BigDecimal averageNetProfit,
		List<PointResponse> points, List<BuyInResponse> byBuyIn) {

	public record PointResponse(int tournamentNumber, UUID sessionId, String sessionExternalId, Instant startTime,
			BigDecimal netProfit, BigDecimal cumulativeNetProfit) {

		static PointResponse of(TournamentResultsReport.Point point) {
			return new PointResponse(point.tournamentNumber(), point.sessionId(), point.sessionExternalId(),
					point.startTime(), point.netProfit(), point.cumulativeNetProfit());
		}

	}

	public record BuyInResponse(BigDecimal buyIn, int tournaments, BigDecimal totalPrize, BigDecimal netProfit,
			BigDecimal roi, BigDecimal itmPercentage, int wins, BigDecimal averageNetProfit) {

		static BuyInResponse of(TournamentResultsReport.BuyInSummary buyIn) {
			TournamentResultsReport.Summary summary = buyIn.summary();
			return new BuyInResponse(buyIn.buyIn(), summary.tournaments(), summary.totalPrize(), summary.netProfit(),
					summary.roi(), summary.itmPercentage(), summary.wins(), summary.averageNetProfit());
		}

	}

	static TournamentResultsResponse of(TournamentResultsReport report) {
		TournamentResultsReport.Summary total = report.total();
		return new TournamentResultsResponse(total.tournaments(), total.totalBuyIn(), total.totalPrize(),
				total.netProfit(), total.roi(), total.itmPercentage(), total.wins(), total.averageNetProfit(),
				report.points().stream().map(PointResponse::of).toList(),
				report.byBuyIn().stream().map(BuyInResponse::of).toList());
	}

}
