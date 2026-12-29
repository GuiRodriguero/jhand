package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.HandStateTemplateLoader;
import org.instancio.Instancio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.gui.jhand.action.ActionType.POST_ANTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class PostAnteHandlerTest {

	private PostAnteHandler handler;

	private Action action;

	private HandState state;

	@BeforeEach
	void setUp() {
		handler = new PostAnteHandler();
		action = Instancio.of(Action.class).create();
		state = Instancio.of(HandState.class).create();
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(POST_ANTE);
	}

	@Test
	void should_handle() {
		action = ActionTemplateLoader.validGui();
		state = HandStateTemplateLoader.validGui();

		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(action.getAmount()));
	}

	@Test
	void should_not_handle_when_player_is_different() {
		state = HandStateTemplateLoader.validHeroDifferentFromAction(action.getPlayerName());

		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle);
	}

}
