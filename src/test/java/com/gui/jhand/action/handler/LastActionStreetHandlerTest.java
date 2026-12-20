package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.action.ActionStreet.TURN;
import static com.gui.jhand.action.ActionType.*;
import static org.assertj.core.api.Assertions.assertThat;

class LastActionStreetHandlerTest {

	private final LastActionStreetHandler handler = new LastActionStreetHandler();

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(ACTION_CALL, ACTION_RAISE, ACTION_BET, ACTION_CHECK,
				ACTION_FOLD);
	}

	@Test
	void should_record_the_street_of_the_action_of_any_player() {
		HandState state = new HandState("hero", "My Session");
		state.updateCurrentStreet(TURN);

		handler.handle(valid(Action.class), state);

		assertThat(state.getLastActionStreet()).isEqualTo(TURN);
	}

}
