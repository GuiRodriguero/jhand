package com.gui.jhand.hand.stats;

import com.gui.jhand.hand.HeroDecisions;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

import static java.math.RoundingMode.HALF_UP;

public record HeroStats(BigDecimal vpipPercentage, BigDecimal pfrPercentage, BigDecimal threeBetPercentage,
		BigDecimal foldToThreeBetPercentage, BigDecimal flatCallPercentage, BigDecimal stealPercentage,
		BigDecimal foldToStealPercentage, BigDecimal wentToShowdownPercentage, BigDecimal wonAtShowdownPercentage,
		BigDecimal wonWhenSawFlopPercentage, BigDecimal cbetPercentage, BigDecimal foldToCbetPercentage,
		BigDecimal riverCallPercentage, BigDecimal riverCallWonPercentage) {

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

	private static final Predicate<HeroDecisions> EVERY_HAND = _ -> true;

	static HeroStats of(List<? extends HeroDecisions> hands) {
		return new HeroStats(percentage(hands, EVERY_HAND, HeroDecisions::vpip),
				percentage(hands, EVERY_HAND, HeroDecisions::pfr),
				percentage(hands, HeroDecisions::threeBetOpportunity, HeroDecisions::threeBet),
				percentage(hands, HeroDecisions::facedThreeBet, HeroDecisions::foldedToThreeBet),
				percentage(hands, HeroDecisions::threeBetOpportunity, HeroDecisions::flatCall),
				percentage(hands, HeroDecisions::stealOpportunity, HeroDecisions::stealAttempt),
				percentage(hands, HeroDecisions::facedSteal, HeroDecisions::foldedToSteal),
				percentage(hands, HeroDecisions::sawFlop, HeroDecisions::wentToShowdown),
				percentage(hands, HeroDecisions::wentToShowdown, HeroDecisions::wonPot),
				percentage(hands, HeroDecisions::sawFlop, HeroDecisions::wonPot),
				percentage(hands, HeroDecisions::cbetOpportunity, HeroDecisions::cbet),
				percentage(hands, HeroDecisions::facedCbet, HeroDecisions::foldedToCbet),
				percentage(hands, HeroDecisions::facedRiverBet, HeroDecisions::calledRiverBet),
				percentage(hands, HeroDecisions::calledRiverBet, HeroDecisions::wonPot));
	}

	private static BigDecimal percentage(List<? extends HeroDecisions> hands, Predicate<HeroDecisions> opportunity,
			Predicate<HeroDecisions> taken) {
		List<? extends HeroDecisions> opportunities = hands.stream().filter(opportunity).toList();
		if (opportunities.isEmpty()) {
			return null;
		}
		long count = opportunities.stream().filter(taken).count();
		return BigDecimal.valueOf(count).multiply(HUNDRED).divide(BigDecimal.valueOf(opportunities.size()), 2, HALF_UP);
	}

}
