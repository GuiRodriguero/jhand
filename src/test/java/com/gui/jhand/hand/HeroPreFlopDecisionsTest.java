package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeroPreFlopDecisionsTest extends TestBase {

	private HeroPreFlopDecisions decisions;

	@Override
	public void init() {
		decisions = new HeroPreFlopDecisions();
	}

	@Test
	void should_put_voluntarily_without_raising() {
		decisions.putVoluntarily();

		assertThat(decisions.isVpip()).isTrue();
		assertThat(decisions.isPfr()).isFalse();
	}

	@Test
	void should_count_a_raise_as_vpip_and_pfr() {
		decisions.raise();

		assertThat(decisions.isVpip()).isTrue();
		assertThat(decisions.isPfr()).isTrue();
	}

	@Test
	void should_act_first_in_pot() {
		decisions.actFirstInPot(true);

		assertThat(decisions.isFirstInPot()).isTrue();
		assertThat(decisions.isOpenRaised()).isTrue();
	}

	@Test
	void should_face_one_raise() {
		decisions.faceOneRaise(false, true);

		assertThat(decisions.isThreeBetOpportunity()).isTrue();
		assertThat(decisions.isThreeBet()).isFalse();
		assertThat(decisions.isFlatCall()).isTrue();
	}

	@Test
	void should_face_a_lone_open_raise() {
		decisions.faceLoneOpenRaise(true);

		assertThat(decisions.isFacedLoneOpenRaise()).isTrue();
		assertThat(decisions.isFoldedToLoneOpenRaise()).isTrue();
	}

	@Test
	void should_face_a_three_bet() {
		decisions.faceThreeBet(true);

		assertThat(decisions.isFacedThreeBet()).isTrue();
		assertThat(decisions.isFoldedToThreeBet()).isTrue();
	}

}
