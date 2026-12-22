package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.HandStateTemplateLoader;
import org.instancio.Instancio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.gui.jhand.action.ActionType.ACTION_RAISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class RaiseHandlerTest {

	private RaiseHandler handler;

	private Action action;

	private HandState state;

	@BeforeEach
	void setUp() {
		handler = new RaiseHandler();
		action = Instancio.of(Action.class).create();
		state = Instancio.of(HandState.class).create();
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(ACTION_RAISE);
	}

	@Test
	void should_handle() {
		action = ActionTemplateLoader.validGuiRaise();
		state = HandStateTemplateLoader.validGuiFlop();

		boolean isPfrBeforeHandle = state.getHeroPreFlop().isPfr();
		boolean isVpipBeforeHandle = state.getHeroPreFlop().isVpip();
		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal actualCost = action.getAmount().subtract(state.getHeroChips().getStreetInvestment());

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(actualCost));
		assertThat(state.getHeroChips().getStreetInvestment()).isEqualTo(action.getAmount());
		assertThat(state.getHeroPreFlop().isPfr()).isEqualTo(isPfrBeforeHandle);
		assertThat(state.getHeroPreFlop().isVpip()).isEqualTo(isVpipBeforeHandle);
	}

	@Test
	void should_handle_pfr() {
		action = ActionTemplateLoader.validGuiRaise();
		state = HandStateTemplateLoader.validGuiPreFlop();

		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal actualCost = action.getAmount().subtract(state.getHeroChips().getStreetInvestment());

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(actualCost));
		assertThat(state.getHeroChips().getStreetInvestment()).isEqualTo(action.getAmount());
		assertThat(state.getHeroPreFlop().isPfr()).isTrue();
		assertThat(state.getHeroPreFlop().isVpip()).isTrue();
	}

	@Test
	void should_not_handle_when_player_is_different() {
		state = HandStateTemplateLoader.validHeroDifferentFromAction(action.getPlayerName());

		boolean isPfrBeforeHandle = state.getHeroPreFlop().isPfr();
		boolean isVpipBeforeHandle = state.getHeroPreFlop().isVpip();
		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal currentStreetInvestedBeforeHandle = state.getHeroChips().getStreetInvestment();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle);
		assertThat(state.getHeroChips().getStreetInvestment()).isEqualTo(currentStreetInvestedBeforeHandle);
		assertThat(state.getHeroPreFlop().isPfr()).isEqualTo(isPfrBeforeHandle);
		assertThat(state.getHeroPreFlop().isVpip()).isEqualTo(isVpipBeforeHandle);
	}

}
