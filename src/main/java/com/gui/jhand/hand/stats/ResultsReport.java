package com.gui.jhand.hand.stats;

import com.gui.jhand.core.poker.StartingHand;
import com.gui.jhand.hand.HandOutcome;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.PotType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;
import static java.util.stream.Collectors.*;

public record ResultsReport(int hands, BigDecimal winLossInBb, BigDecimal wonWithShowdownInBb,
		BigDecimal wonWithoutShowdownInBb, BigDecimal bbPer100, List<Point> points,
		List<Breakdown<Position>> byPosition, List<Breakdown<PotType>> byPotType, List<Breakdown<YearMonth>> byMonth,
		List<Breakdown<StartingHand>> heatmap) {

	static final int MAX_POINTS = 1000;

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	public ResultsReport {
		points = List.copyOf(points);
		byPosition = List.copyOf(byPosition);
		byPotType = List.copyOf(byPotType);
		byMonth = List.copyOf(byMonth);
		heatmap = List.copyOf(heatmap);
	}

	public record Point(int handNumber, String handId, Instant time, BigDecimal winLossInBb,
			BigDecimal wonWithShowdownInBb, BigDecimal wonWithoutShowdownInBb) {

	}

	public record Breakdown<K>(K key, int hands, BigDecimal winLossInBb, BigDecimal bbPer100) {

	}

	static ResultsReport of(List<HandOutcome> hands, ZoneId zone) {
		List<Point> points = new ArrayList<>(hands.size());
		BigDecimal winLoss = ZERO;
		BigDecimal withShowdown = ZERO;
		BigDecimal withoutShowdown = ZERO;

		for (HandOutcome hand : hands) {
			winLoss = winLoss.add(hand.netProfitInBb());
			if (hand.wentToShowdown()) {
				withShowdown = withShowdown.add(hand.netProfitInBb());
			}
			else {
				withoutShowdown = withoutShowdown.add(hand.netProfitInBb());
			}
			points
				.add(new Point(points.size() + 1, hand.handId(), hand.time(), winLoss, withShowdown, withoutShowdown));
		}

		return new ResultsReport(hands.size(), winLoss, withShowdown, withoutShowdown, bbPer100(winLoss, hands.size()),
				sample(points), breakdown(hands, HandOutcome::position, () -> new EnumMap<>(Position.class)),
				breakdown(hands, HandOutcome::potType, () -> new EnumMap<>(PotType.class)),
				breakdown(hands, hand -> YearMonth.from(hand.time().atZone(zone)), TreeMap::new), heatmap(hands));
	}

	private static List<Breakdown<StartingHand>> heatmap(List<HandOutcome> hands) {
		Map<StartingHand, Breakdown<StartingHand>> played = breakdown(
				hands.stream().filter(hand -> hand.heroCards() != null).toList(),
				hand -> StartingHand.of(hand.heroCards()), HashMap::new)
			.stream()
			.collect(toMap(Breakdown::key, Function.identity()));

		return StartingHand.grid()
			.stream()
			.map(startingHand -> played.getOrDefault(startingHand, new Breakdown<>(startingHand, 0, ZERO, null)))
			.toList();
	}

	private static List<Point> sample(List<Point> points) {
		int size = points.size();
		if (size <= MAX_POINTS) {
			return points;
		}
		return IntStream.range(0, MAX_POINTS)
			.mapToObj(index -> points.get((int) ((long) index * (size - 1) / (MAX_POINTS - 1))))
			.toList();
	}

	private static <K> List<Breakdown<K>> breakdown(List<HandOutcome> hands, Function<HandOutcome, K> key,
			Supplier<Map<K, List<BigDecimal>>> map) {
		return hands.stream()
			.collect(groupingBy(key, map, mapping(HandOutcome::netProfitInBb, toList())))
			.entrySet()
			.stream()
			.map(entry -> {
				BigDecimal winLoss = entry.getValue().stream().reduce(ZERO, BigDecimal::add);
				return new Breakdown<>(entry.getKey(), entry.getValue().size(), winLoss,
						bbPer100(winLoss, entry.getValue().size()));
			})
			.toList();
	}

	private static BigDecimal bbPer100(BigDecimal winLoss, int hands) {
		if (hands == 0) {
			return null;
		}
		return winLoss.multiply(HUNDRED).divide(BigDecimal.valueOf(hands), 2, HALF_UP);
	}

}
