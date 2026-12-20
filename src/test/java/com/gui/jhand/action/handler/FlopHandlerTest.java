package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.Action;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionType.FLOP_CARDS;
import static com.gui.jhand.hand.HandStateTemplateLoader.validGuiFolded;
import static com.gui.jhand.hand.HandStateTemplateLoader.validGuiInHand;
import static org.assertj.core.api.Assertions.assertThat;

class FlopHandlerTest extends TestBase {

	private FlopHandler handler;

	private Action action;

	@Override
	public void init() {
		handler = new FlopHandler();
		action = valid(Action.class);
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(FLOP_CARDS);
	}

	@Test
	void should_mark_flop_as_seen_when_hero_is_in_hand() {
		HandState state = validGuiInHand();

		handler.handle(action, state);

		assertThat(state.isSawFlop()).isTrue();
	}

	@Test
	void should_not_mark_flop_as_seen_when_hero_folded() {
		HandState state = validGuiFolded();

		handler.handle(action, state);

		assertThat(state.isSawFlop()).isFalse();
	}

}
