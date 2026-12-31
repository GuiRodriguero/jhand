package com.gui.jhand.hand.stats;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class StackDepthTest extends TestBase {

	@Override
	public void init() {
	}

	@ParameterizedTest
	@CsvSource({ "1199, UNDER_12_BB", "1200, FROM_12_TO_25_BB", "2499, FROM_12_TO_25_BB", "2500, FROM_25_TO_40_BB",
			"3999, FROM_25_TO_40_BB", "4000, OVER_40_BB" })
	void should_classify_the_starting_stack_in_big_blinds(double startingStack, StackDepth expected) {
		assertThat(StackDepth.of(ChipsUtils.of(startingStack), ChipsUtils.of(100.0))).isEqualTo(expected);
	}

}
