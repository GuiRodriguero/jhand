package com.gui.jhand.hand;

import org.junit.jupiter.api.Test;

import static com.gui.jhand.hand.Position.*;
import static org.assertj.core.api.Assertions.assertThat;

class PositionUtilsTest {

	private static final String SUMMARY_LINE = "GuiRodri2013 folded before Flop (didn't bet)";

	@Test
	void should_resolve_position_explicit() {
		String summaryLine = "GuiRodri2013 (button) folded before Flop (didn't bet)";

		assertThat(PositionUtils.resolvePosition(summaryLine, 4, 1, 5)).isEqualTo(BTN);
	}

	@Test
	void should_resolve_position_utg() {
		assertThat(PositionUtils.resolvePosition(SUMMARY_LINE, 4, 1, 5)).isEqualTo(UTG);
	}

	@Test
	void should_resolve_position_co() {
		assertThat(PositionUtils.resolvePosition(SUMMARY_LINE, 4, 5, 5)).isEqualTo(CO);
	}

	@Test
	void should_resolve_position_mp() {
		assertThat(PositionUtils.resolvePosition(SUMMARY_LINE, 5, 1, 9)).isEqualTo(MP);
	}

}
