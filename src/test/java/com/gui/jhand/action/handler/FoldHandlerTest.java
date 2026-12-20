package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.Action;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionTemplateLoader.validGui;
import static com.gui.jhand.action.ActionType.ACTION_FOLD;
import static com.gui.jhand.hand.HandStateTemplateLoader.validGuiInHand;
import static com.gui.jhand.hand.HandStateTemplateLoader.validHeroDifferentFromAction;
import static org.assertj.core.api.Assertions.assertThat;

class FoldHandlerTest extends TestBase {

	private FoldHandler handler;

	private Action action;

	@Override
	public void init() {
		handler = new FoldHandler();
		action = validGui();
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(ACTION_FOLD);
	}

	@Test
	void should_mark_hero_as_folded() {
		HandState state = validGuiInHand();

		handler.handle(action, state);

		assertThat(state.isHeroFolded()).isTrue();
	}

	@Test
	void should_not_handle_when_player_is_different() {
		HandState state = validHeroDifferentFromAction(action.getPlayerName());
		state.setHeroFolded(false);

		handler.handle(action, state);

		assertThat(state.isHeroFolded()).isFalse();
	}

}
