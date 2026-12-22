package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionType.SEAT_HAND_RESULT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

class SeatSummaryHandlerTest {

	private SeatSummaryHandler handler;

	private HandState state;

	@BeforeEach
	void setUp() {
		handler = new SeatSummaryHandler();
		state = new HandState("GuiRodri2013", "My Session");
		state.addSummaryLine("villain1", "villain1 folded before flop");
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(SEAT_HAND_RESULT);
	}

	@Test
	void should_record_the_summary_line_of_the_player() {
		Action action = ActionTemplateLoader.validGuiSeatResultAtBB();

		handler.handle(action, state);

		assertThat(state.getSummarySeats().getLines()).containsExactly(entry("villain1", "villain1 folded before flop"),
				entry("GuiRodri2013", "guirodri2013 (big blind) folded on the flop"));
		assertThat(state.getSummarySeats().getBtnIndex()).isEqualTo(-1);
	}

	@Test
	void should_record_the_button_index() {
		handler.handle(ActionTemplateLoader.validGuiSeatResultAtBtn(), state);

		assertThat(state.getSummarySeats().getBtnIndex()).isEqualTo(1);
	}

}
