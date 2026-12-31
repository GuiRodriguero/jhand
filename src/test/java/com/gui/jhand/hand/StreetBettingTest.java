package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StreetBettingTest extends TestBase {

	private StreetBetting betting;

	@Override
	public void init() {
		betting = new StreetBetting();
	}

	@Test
	void should_count_the_aggressions_and_keep_the_last_aggressor() {
		betting.recordAggression("villain");
		betting.recordAggression("hero");

		assertThat(betting.getAggressions()).isEqualTo(2);
		assertThat(betting.getLastAggressor()).isEqualTo("hero");
	}

	@Test
	void should_reset_on_a_new_street() {
		betting.recordAggression("villain");

		betting.newStreet();

		assertThat(betting).isEqualTo(new StreetBetting());
	}

}
