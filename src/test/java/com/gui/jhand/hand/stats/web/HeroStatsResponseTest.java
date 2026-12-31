package com.gui.jhand.hand.stats.web;

import com.gui.jhand.TestBase;
import com.gui.jhand.hand.stats.HeroStats;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeroStatsResponseTest extends TestBase {

	@Override
	public void init() {
	}

	@Test
	void should_instantiate() {
		HeroStats stats = valid(HeroStats.class);

		assertThat(HeroStatsResponse.of(stats))
			.isEqualTo(new HeroStatsResponse(stats.vpipPercentage(), stats.pfrPercentage(), stats.threeBetPercentage(),
					stats.foldToThreeBetPercentage(), stats.flatCallPercentage(), stats.stealPercentage(),
					stats.foldToStealPercentage(), stats.wentToShowdownPercentage(), stats.wonAtShowdownPercentage(),
					stats.wonWhenSawFlopPercentage(), stats.cbetPercentage(), stats.foldToCbetPercentage(),
					stats.riverCallPercentage(), stats.riverCallWonPercentage()));
	}

}
