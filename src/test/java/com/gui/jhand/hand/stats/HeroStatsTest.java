package com.gui.jhand.hand.stats;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.gui.jhand.hand.Position.BB;
import static com.gui.jhand.hand.Position.BTN;
import static com.gui.jhand.hand.stats.SessionHandTemplateLoader.*;
import static org.assertj.core.api.Assertions.assertThat;

class HeroStatsTest extends TestBase {

	@Override
	public void init() {
	}

	@Test
	void should_calculate_vpip_and_pfr_over_every_hand() {
		HeroStats stats = HeroStats.of(List.of(sessionHand("1", BTN, "2.00", true, true, "1.00", "50.00"),
				sessionHand("2", BB, "3.00", true, false, "-0.40", "-20.00"),
				sessionHand("3", BTN, "2.61", false, false, "0.00", "0.00")));

		assertThat(stats.vpipPercentage()).isEqualTo(ChipsUtils.of("66.67"));
		assertThat(stats.pfrPercentage()).isEqualTo(ChipsUtils.of("33.33"));
	}

	@Test
	void should_calculate_three_bet_and_flat_call_percentages() {
		HeroStats stats = HeroStats
			.of(List.of(threeBetHand(true, true, false, false, false), threeBetHand(true, false, true, false, false),
					threeBetHand(true, false, false, false, false), threeBetHand(false, false, false, true, true),
					threeBetHand(false, false, false, true, false), threeBetHand(false, false, false, false, false)));

		assertThat(stats.threeBetPercentage()).isEqualTo(ChipsUtils.of("33.33"));
		assertThat(stats.foldToThreeBetPercentage()).isEqualTo(ChipsUtils.of("50.00"));
		assertThat(stats.flatCallPercentage()).isEqualTo(ChipsUtils.of("33.33"));
	}

	@Test
	void should_calculate_steal_percentages() {
		HeroStats stats = HeroStats.of(List.of(stealHand(true, true, false, false), stealHand(true, true, false, false),
				stealHand(true, false, false, false), stealHand(false, false, true, true),
				stealHand(false, false, true, false), stealHand(false, false, true, false),
				stealHand(false, false, true, false)));

		assertThat(stats.stealPercentage()).isEqualTo(ChipsUtils.of("66.67"));
		assertThat(stats.foldToStealPercentage()).isEqualTo(ChipsUtils.of("25.00"));
	}

	@Test
	void should_calculate_flop_and_showdown_percentages() {
		HeroStats stats = HeroStats.of(List.of(postFlopHand(true, true, "1.00"), postFlopHand(true, true, "0.00"),
				postFlopHand(true, false, "0.50"), postFlopHand(true, false, "0.70"), postFlopHand(true, false, "0.00"),
				postFlopHand(false, false, "0.00")));

		assertThat(stats.wentToShowdownPercentage()).isEqualTo(ChipsUtils.of("40.00"));
		assertThat(stats.wonAtShowdownPercentage()).isEqualTo(ChipsUtils.of("50.00"));
		assertThat(stats.wonWhenSawFlopPercentage()).isEqualTo(ChipsUtils.of("60.00"));
	}

	@Test
	void should_calculate_cbet_percentages() {
		HeroStats stats = HeroStats.of(List.of(cbetHand(true, true, false, false), cbetHand(true, false, false, false),
				cbetHand(true, true, false, false), cbetHand(false, false, true, true),
				cbetHand(false, false, true, false)));

		assertThat(stats.cbetPercentage()).isEqualTo(ChipsUtils.of("66.67"));
		assertThat(stats.foldToCbetPercentage()).isEqualTo(ChipsUtils.of("50.00"));
	}

	@Test
	void should_calculate_river_call_percentages() {
		HeroStats stats = HeroStats.of(List.of(riverHand(true, true, "1.00"), riverHand(true, true, "0.00"),
				riverHand(true, false, "0.00"), riverHand(true, false, "0.00"), riverHand(false, false, "0.50")));

		assertThat(stats.riverCallPercentage()).isEqualTo(ChipsUtils.of("50.00"));
		assertThat(stats.riverCallWonPercentage()).isEqualTo(ChipsUtils.of("50.00"));
	}

	@Test
	void should_leave_every_percentage_empty_without_hands() {
		assertThat(HeroStats.of(List.of())).isEqualTo(
				new HeroStats(null, null, null, null, null, null, null, null, null, null, null, null, null, null));
	}

	@Test
	void should_leave_a_percentage_empty_without_opportunity() {
		HeroStats stats = HeroStats.of(List.of(postFlopHand(false, false, "0.30")));

		assertThat(stats.wentToShowdownPercentage()).isNull();
		assertThat(stats.wonAtShowdownPercentage()).isNull();
		assertThat(stats.wonWhenSawFlopPercentage()).isNull();
	}

}
