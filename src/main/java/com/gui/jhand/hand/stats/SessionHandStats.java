package com.gui.jhand.hand.stats;

import com.gui.jhand.hand.Position;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;

public record SessionHandStats(List<Point> points, HeroStats stats, BigDecimal bbPer100, SessionHand bestHand,
		SessionHand worstHand, List<PositionResult> resultsByPosition) {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private static final Comparator<SessionHand> BY_NET_PROFIT_IN_BB = Comparator.comparing(SessionHand::netProfitInBb);

	public SessionHandStats {
		points = List.copyOf(points);
		resultsByPosition = List.copyOf(resultsByPosition);
	}

	public record Point(String handId, Instant time, BigDecimal netProfit, BigDecimal netProfitInBb,
			BigDecimal cumulativeNetProfit, BigDecimal cumulativeNetProfitInBb, BigDecimal startingStack,
			BigDecimal stackInBb) {

	}

	public record PositionResult(Position position, int hands, BigDecimal netProfit, BigDecimal netProfitInBb) {

	}

	static SessionHandStats of(List<SessionHand> hands) {
		if (hands.isEmpty()) {
			throw new IllegalArgumentException("A session has at least one hand");
		}

		List<Point> points = new ArrayList<>(hands.size());
		BigDecimal profit = ZERO;
		BigDecimal profitInBb = ZERO;

		for (SessionHand hand : hands) {
			profit = profit.add(hand.netProfit());
			profitInBb = profitInBb.add(hand.netProfitInBb());
			points.add(new Point(hand.handId(), hand.time(), hand.netProfit(), hand.netProfitInBb(), profit, profitInBb,
					hand.startingStack(), hand.startingStack().divide(hand.blindValue(), 2, HALF_UP)));
		}

		return new SessionHandStats(points, HeroStats.of(hands),
				profitInBb.multiply(HUNDRED).divide(BigDecimal.valueOf(hands.size()), 2, HALF_UP),
				hands.stream().max(BY_NET_PROFIT_IN_BB).orElseThrow(),
				hands.stream().min(BY_NET_PROFIT_IN_BB).orElseThrow(), byPosition(hands));
	}

	private static List<PositionResult> byPosition(List<SessionHand> hands) {
		Map<Position, PositionResult> results = new EnumMap<>(Position.class);

		for (SessionHand hand : hands) {
			PositionResult current = results.getOrDefault(hand.position(),
					new PositionResult(hand.position(), 0, ZERO, ZERO));
			results.put(hand.position(), new PositionResult(hand.position(), current.hands() + 1,
					current.netProfit().add(hand.netProfit()), current.netProfitInBb().add(hand.netProfitInBb())));
		}

		return List.copyOf(results.values());
	}

}
