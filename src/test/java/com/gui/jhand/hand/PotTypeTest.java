package com.gui.jhand.hand;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.gui.jhand.hand.PotType.*;
import static org.assertj.core.api.Assertions.assertThat;

class PotTypeTest {

	@Test
	void should_be_a_walk_when_nobody_entered_the_pot() {
		assertThat(PotType.of(0, false)).isEqualTo(WALK);
	}

	@Test
	void should_be_limped_when_someone_called_without_any_raise() {
		assertThat(PotType.of(0, true)).isEqualTo(LIMPED);
	}

	@Test
	void should_be_single_raised_with_one_raise() {
		assertThat(PotType.of(1, true)).isEqualTo(SINGLE_RAISED);
	}

	@Test
	void should_be_three_bet_with_two_raises() {
		assertThat(PotType.of(2, true)).isEqualTo(THREE_BET);
	}

	@ParameterizedTest
	@ValueSource(ints = { 3, 4, 7 })
	void should_be_four_bet_plus_with_three_raises_or_more(int raises) {
		assertThat(PotType.of(raises, true)).isEqualTo(FOUR_BET_PLUS);
	}

}
