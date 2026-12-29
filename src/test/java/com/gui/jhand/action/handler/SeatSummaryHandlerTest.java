package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionType.SEAT_HAND_RESULT;
import static org.assertj.core.api.Assertions.assertThat;

class SeatSummaryHandlerTest extends TestBase {

	private SeatSummaryHandler handler;

	private HandState state;

	@Override
	public void init() {
		handler = new SeatSummaryHandler();
		state = new HandState("GuiRodri2013");
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(SEAT_HAND_RESULT);
	}

	@Test
	void should_seat_the_player_of_the_summary() {
		handler.handle(ActionTemplateLoader.validGuiSeatResult(), state);

		assertThat(state.positionOf("GuiRodri2013")).isPresent();
	}

}
