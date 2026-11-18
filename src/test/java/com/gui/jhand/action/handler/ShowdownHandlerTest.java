package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.HandStateTemplateLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.action.ActionType.SHOWDOWN_HEADER;
import static org.assertj.core.api.Assertions.assertThat;

class ShowdownHandlerTest {

	private ShowdownHandler handler;

	private Action action;

	@BeforeEach
	void setUp() {
		handler = new ShowdownHandler();
		action = valid(Action.class);
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(SHOWDOWN_HEADER);
	}

	@Test
	void should_mark_showdown_when_hero_is_in_hand() {
		HandState state = HandStateTemplateLoader.validGuiInHand();

		handler.handle(action, state);

		assertThat(state.isWentToShowdown()).isTrue();
	}

	@Test
	void should_not_mark_showdown_when_hero_folded() {
		HandState state = HandStateTemplateLoader.validGuiFolded();

		handler.handle(action, state);

		assertThat(state.isWentToShowdown()).isFalse();
	}

}
