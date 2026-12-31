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

public record ResultsReport(int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb, BigDecimal wonWithShowdownInBb,
		BigDecimal wonWithoutShowdownInBb, BigDecimal bbPer100, BigDecimal evBbPer100, HeroStats stats,
		List<Point> points, List<Breakdown<Position>> byPosition, List<Breakdown<PotType>> byPotType,
		List<Breakdown<YearMonth>> byMonth, List<Breakdown<StackDepth>> byStackDepth, List<Breakdown<VsRaise>> vsRaise,
		List<Breakdown<StartingHand>> heatmap) {

	static final int MAX_POINTS = 1000;

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private static final Comparator<VsRaise> BY_DEPTH_AND_DECISION = Comparator.comparing(VsRaise::stackDepth)
		.thenComparing(VsRaise::decision);

	public ResultsReport {
		points = List.copyOf(points);
		byPosition = List.copyOf(byPosition);
		byPotType = List.copyOf(byPotType);
		byMonth = List.copyOf(byMonth);
		byStackDepth = List.copyOf(byStackDepth);
		vsRaise = List.copyOf(vsRaise);
		heatmap = List.copyOf(heatmap);
	}

	public record Point(int handNumber, String handId, Instant time, BigDecimal winLossInBb, BigDecimal allInEvInBb,
			BigDecimal wonWithShowdownInBb, BigDecimal wonWithoutShowdownInBb) {

	}

	public record VsRaise(StackDepth stackDepth, VsRaiseDecision decision) {

	}

	public record Breakdown<K>(K key, int hands, BigDecimal winLossInBb, BigDecimal allInEvInBb, BigDecimal bbPer100,
			BigDecimal evBbPer100) {

		static <K> Breakdown<K> of(K key, List<HandOutcome> hands) {
			BigDecimal winLoss = sum(hands, HandOutcome::netProfitInBb);
			BigDecimal allInEv = sum(hands, HandOutcome::allInEvNetProfitInBb);
			return new Breakdown<>(key, hands.size(), winLoss, allInEv, per100(winLoss, hands.size()),
					per100(allInEv, hands.size()));
		}

	}

	static ResultsReport of(List<HandOutcome> hands, ZoneId zone) {
		List<Point> points = new ArrayList<>(hands.size());
		BigDecimal winLoss = ZERO;
		BigDecimal allInEv = ZERO;
		BigDecimal withShowdown = ZERO;
		BigDecimal withoutShowdown = ZERO;

		for (HandOutcome hand : hands) {
			winLoss = winLoss.add(hand.netProfitInBb());
			allInEv = allInEv.add(hand.allInEvNetProfitInBb());
			if (hand.wentToShowdown()) {
				withShowdown = withShowdown.add(hand.netProfitInBb());
			}
			else {
				withoutShowdown = withoutShowdown.add(hand.netProfitInBb());
			}
			points.add(new Point(points.size() + 1, hand.handId(), hand.time(), winLoss, allInEv, withShowdown,
					withoutShowdown));
		}

		return new ResultsReport(hands.size(), winLoss, allInEv, withShowdown, withoutShowdown,
				per100(winLoss, hands.size()), per100(allInEv, hands.size()), HeroStats.of(hands), sample(points),
				breakdown(hands, HandOutcome::position, () -> new EnumMap<>(Position.class)),
				breakdown(hands, HandOutcome::potType, () -> new EnumMap<>(PotType.class)),
				breakdown(hands, hand -> YearMonth.from(hand.time().atZone(zone)), TreeMap::new),
				breakdown(hands, ResultsReport::stackDepth, () -> new EnumMap<>(StackDepth.class)),
				breakdown(hands.stream().filter(HandOutcome::threeBetOpportunity).toList(),
						hand -> new VsRaise(stackDepth(hand), VsRaiseDecision.of(hand)),
						() -> new TreeMap<>(BY_DEPTH_AND_DECISION)),
				heatmap(hands));
	}

	private static StackDepth stackDepth(HandOutcome hand) {
		return StackDepth.of(hand.startingStack(), hand.blindValue());
	}

	private static List<Breakdown<StartingHand>> heatmap(List<HandOutcome> hands) {
		Map<StartingHand, Breakdown<StartingHand>> played = breakdown(
				hands.stream().filter(hand -> hand.heroCards() != null).toList(),
				hand -> StartingHand.of(hand.heroCards()), HashMap::new)
			.stream()
			.collect(toMap(Breakdown::key, Function.identity()));

		return StartingHand.grid()
			.stream()
			.map(startingHand -> played.getOrDefault(startingHand, Breakdown.of(startingHand, List.of())))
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
			Supplier<Map<K, List<HandOutcome>>> map) {
		return hands.stream()
			.collect(groupingBy(key, map, toList()))
			.entrySet()
			.stream()
			.map(entry -> Breakdown.of(entry.getKey(), entry.getValue()))
			.toList();
	}

	private static BigDecimal sum(List<HandOutcome> hands, Function<HandOutcome, BigDecimal> amount) {
		return hands.stream().map(amount).reduce(ZERO, BigDecimal::add);
	}

	private static BigDecimal per100(BigDecimal amount, int hands) {
		if (hands == 0) {
			return null;
		}
		return amount.multiply(HUNDRED).divide(BigDecimal.valueOf(hands), 2, HALF_UP);
	}

}
