package com.gui.jhand.hand.stats.web;

import com.gui.jhand.hand.stats.HeroStats;

import java.math.BigDecimal;

public record HeroStatsResponse(BigDecimal vpipPercentage, BigDecimal pfrPercentage, BigDecimal threeBetPercentage,
		BigDecimal foldToThreeBetPercentage, BigDecimal flatCallPercentage, BigDecimal stealPercentage,
		BigDecimal foldToStealPercentage, BigDecimal wentToShowdownPercentage, BigDecimal wonAtShowdownPercentage,
		BigDecimal wonWhenSawFlopPercentage, BigDecimal cbetPercentage, BigDecimal foldToCbetPercentage,
		BigDecimal riverCallPercentage, BigDecimal riverCallWonPercentage) {

	static HeroStatsResponse of(HeroStats stats) {
		return new HeroStatsResponse(stats.vpipPercentage(), stats.pfrPercentage(), stats.threeBetPercentage(),
				stats.foldToThreeBetPercentage(), stats.flatCallPercentage(), stats.stealPercentage(),
				stats.foldToStealPercentage(), stats.wentToShowdownPercentage(), stats.wonAtShowdownPercentage(),
				stats.wonWhenSawFlopPercentage(), stats.cbetPercentage(), stats.foldToCbetPercentage(),
				stats.riverCallPercentage(), stats.riverCallWonPercentage());
	}

}
