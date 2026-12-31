package com.gui.jhand.hand.stats;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.hand.stats.SessionHandTemplateLoader.threeBetHand;
import static org.assertj.core.api.Assertions.assertThat;

class VsRaiseDecisionTest extends TestBase {

	@Override
	public void init() {
	}

	@Test
	void should_be_a_three_bet_when_the_hero_re_raised() {
		assertThat(VsRaiseDecision.of(threeBetHand(true, true, false, false, false)))
			.isEqualTo(VsRaiseDecision.THREE_BET);
	}

	@Test
	void should_be_a_flat_when_the_hero_called() {
		assertThat(VsRaiseDecision.of(threeBetHand(true, false, true, false, false))).isEqualTo(VsRaiseDecision.FLAT);
	}

	@Test
	void should_be_a_fold_when_the_hero_neither_called_nor_re_raised() {
		assertThat(VsRaiseDecision.of(threeBetHand(true, false, false, false, false))).isEqualTo(VsRaiseDecision.FOLD);
	}

}
