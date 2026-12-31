package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeroPostFlopDecisionsTest extends TestBase {

	private HeroPostFlopDecisions decisions;

	@Override
	public void init() {
		decisions = new HeroPostFlopDecisions();
	}

	@Test
	void should_have_a_cbet_opportunity() {
		decisions.haveCbetOpportunity(true);

		assertThat(decisions.isCbetOpportunity()).isTrue();
		assertThat(decisions.isCbet()).isTrue();
	}

	@Test
	void should_face_a_cbet() {
		decisions.faceCbet(true);

		assertThat(decisions.isFacedCbet()).isTrue();
		assertThat(decisions.isFoldedToCbet()).isTrue();
	}

	@Test
	void should_face_a_river_bet() {
		decisions.faceRiverBet(true);

		assertThat(decisions.isFacedRiverBet()).isTrue();
		assertThat(decisions.isCalledRiverBet()).isTrue();
	}

}
