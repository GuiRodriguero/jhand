package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PreFlopContextTest extends TestBase {

	private PreFlopContext context;

	@Override
	public void init() {
		context = new PreFlopContext();
	}

	@Test
	void should_start_as_an_unopened_walk() {
		assertThat(context.getRaiseCount()).isZero();
		assertThat(context.isPotOpened()).isFalse();
		assertThat(context.potType()).isEqualTo(PotType.WALK);
	}

	@Test
	void should_record_the_opener_of_an_unopened_pot() {
		context.recordRaise("villain");

		assertThat(context.getOpener()).isEqualTo("villain");
		assertThat(context.isOpenRaiseIntoUnopenedPot()).isTrue();
		assertThat(context.isPotOpened()).isTrue();
		assertThat(context.potType()).isEqualTo(PotType.SINGLE_RAISED);
	}

	@Test
	void should_not_be_an_open_raise_into_an_unopened_pot_after_a_limp() {
		context.recordCall();

		context.recordRaise("villain");

		assertThat(context.isOpenRaiseIntoUnopenedPot()).isFalse();
	}

	@Test
	void should_count_calls_since_the_last_raise() {
		context.recordRaise("villain");
		context.recordCall();
		context.recordCall();

		assertThat(context.getCallsSinceLastRaise()).isEqualTo(2);
	}

	@Test
	void should_keep_the_opener_and_reset_the_calls_on_a_re_raise() {
		context.recordRaise("villain");
		context.recordCall();

		context.recordRaise("hero");

		assertThat(context.getOpener()).isEqualTo("villain");
		assertThat(context.getLastRaiser()).isEqualTo("hero");
		assertThat(context.getRaiseCount()).isEqualTo(2);
		assertThat(context.getCallsSinceLastRaise()).isZero();
		assertThat(context.potType()).isEqualTo(PotType.THREE_BET);
	}

	@Test
	void should_be_a_limped_pot_with_calls_and_no_raise() {
		context.recordCall();

		assertThat(context.potType()).isEqualTo(PotType.LIMPED);
	}

}
