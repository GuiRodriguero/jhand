package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.TournamentResultsReport;
import com.gui.jhand.pokersession.TournamentResultsReport.BuyInSummary;
import com.gui.jhand.pokersession.TournamentResultsReport.Point;
import com.gui.jhand.pokersession.TournamentResultsReport.Summary;
import com.gui.jhand.pokersession.web.TournamentResultsResponse.BuyInResponse;
import com.gui.jhand.pokersession.web.TournamentResultsResponse.PointResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.TestBase.valid;
import static org.assertj.core.api.Assertions.assertThat;

class TournamentResultsResponseTest {

	@Test
	void should_instantiate() {
		Summary total = valid(Summary.class);
		Point point = valid(Point.class);
		BuyInSummary buyIn = valid(BuyInSummary.class);
		Summary perBuyIn = buyIn.summary();

		TournamentResultsResponse response = TournamentResultsResponse
			.of(new TournamentResultsReport(total, List.of(point), List.of(buyIn)));

		assertThat(response)
			.isEqualTo(new TournamentResultsResponse(total.tournaments(), total.totalBuyIn(), total.totalPrize(),
					total.netProfit(), total.roi(), total.itmPercentage(), total.wins(), total.averageNetProfit(),
					List.of(new PointResponse(point.tournamentNumber(), point.sessionId(), point.sessionExternalId(),
							point.startTime(), point.netProfit(), point.cumulativeNetProfit())),
					List.of(new BuyInResponse(buyIn.buyIn(), perBuyIn.tournaments(), perBuyIn.totalPrize(),
							perBuyIn.netProfit(), perBuyIn.roi(), perBuyIn.itmPercentage(), perBuyIn.wins(),
							perBuyIn.averageNetProfit()))));
	}

}
