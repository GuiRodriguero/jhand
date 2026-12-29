package com.gui.jhand.hand;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static com.gui.jhand.hand.Position.*;
import static org.assertj.core.api.Assertions.assertThat;

class PositionTest {

	@Test
	void should_be_steal_position_only_for_co_btn_and_sb() {
		assertThat(Arrays.stream(Position.values()).filter(Position::isStealPosition)).containsExactly(BTN, SB, CO);
	}

	@Test
	void should_be_blind_only_for_sb_and_bb() {
		assertThat(Arrays.stream(Position.values()).filter(Position::isBlind)).containsExactly(SB, BB);
	}

}
