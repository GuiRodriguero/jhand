package com.gui.jhand.pokersession;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;

import static com.gui.jhand.pokersession.TournamentOutcome.OUT_OF_THE_MONEY;
import static com.gui.jhand.pokersession.TournamentOutcome.WINNER;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public record TournamentResultsReport(Summary total, List<Point> points, List<BuyInSummary> byBuyIn) {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	public TournamentResultsReport {
		points = List.copyOf(points);
		byBuyIn = List.copyOf(byBuyIn);
	}

	public record Summary(int tournaments, BigDecimal totalBuyIn, BigDecimal totalPrize, BigDecimal netProfit,
			BigDecimal roi, BigDecimal itmPercentage, int wins, BigDecimal averageNetProfit) {

		static Summary of(List<TournamentPokerSession> tournaments) {
			int count = tournaments.size();
			BigDecimal totalBuyIn = sum(tournaments, TournamentPokerSession::getBuyIn);
			BigDecimal netProfit = sum(tournaments, TournamentPokerSession::getNetProfit);
			long inTheMoney = tournaments.stream()
				.filter(tournament -> tournament.getOutcome() != OUT_OF_THE_MONEY)
				.count();
			long wins = tournaments.stream().filter(tournament -> tournament.getOutcome() == WINNER).count();

			return new Summary(count, totalBuyIn, sum(tournaments, TournamentPokerSession::getPrize), netProfit,
					ratio(netProfit.multiply(HUNDRED), totalBuyIn),
					ratio(BigDecimal.valueOf(inTheMoney).multiply(HUNDRED), BigDecimal.valueOf(count)), (int) wins,
					ratio(netProfit, BigDecimal.valueOf(count)));
		}

	}

	public record Point(int tournamentNumber, UUID sessionId, String sessionExternalId, Instant startTime,
			BigDecimal netProfit, BigDecimal cumulativeNetProfit) {

	}

	public record BuyInSummary(BigDecimal buyIn, Summary summary) {

	}

	static TournamentResultsReport of(List<TournamentPokerSession> tournaments) {
		List<Point> points = new ArrayList<>(tournaments.size());
		BigDecimal cumulative = ZERO;

		for (TournamentPokerSession tournament : tournaments) {
			cumulative = cumulative.add(tournament.getNetProfit());
			points.add(new Point(points.size() + 1, tournament.getId(), tournament.getExternalId(),
					tournament.getStartTime(), tournament.getNetProfit(), cumulative));
		}

		List<BuyInSummary> byBuyIn = tournaments.stream()
			.collect(groupingBy(TournamentPokerSession::getBuyIn, TreeMap::new, toList()))
			.entrySet()
			.stream()
			.map(entry -> new BuyInSummary(entry.getKey(), Summary.of(entry.getValue())))
			.toList();

		return new TournamentResultsReport(Summary.of(tournaments), points, byBuyIn);
	}

	private static BigDecimal sum(List<TournamentPokerSession> tournaments,
			Function<TournamentPokerSession, BigDecimal> amount) {
		return tournaments.stream().map(amount).reduce(ZERO, BigDecimal::add);
	}

	private static BigDecimal ratio(BigDecimal value, BigDecimal total) {
		return total.signum() == 0 ? null : value.divide(total, 2, HALF_UP);
	}

}
