package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.Position;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionType.SUMMARY_POSITION;
import static org.assertj.core.api.Assertions.assertThat;

class SummaryPositionHandlerTest extends TestBase {

	private SummaryPositionHandler handler;

	private HandState state;

	@Override
	public void init() {
		handler = new SummaryPositionHandler();
		state = new HandState("GuiRodri2013");
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(SUMMARY_POSITION);
	}

	@Test
	void should_set_the_explicit_position_of_the_player() {
		state.addSummarySeat("GuiRodri2013");

		handler.handle(ActionTemplateLoader.validGuiSummaryPosition("BB"), state);

		assertThat(state.getHeroPosition()).isEqualTo(Position.BB);
	}

}
