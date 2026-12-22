package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionTemplateLoader;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.HandStateTemplateLoader;
import org.instancio.Instancio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.gui.jhand.action.ActionType.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class InvestmentHandlerTest {

	private InvestmentHandler handler;

	private Action action;

	private HandState state;

	@BeforeEach
	void setUp() {
		handler = new InvestmentHandler();
		action = Instancio.of(Action.class).create();
		state = Instancio.of(HandState.class).create();
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(POST_SMALL_BLIND, POST_BIG_BLIND, ACTION_CALL,
				ACTION_BET);
	}

	@Test
	void should_handle() {
		action = ActionTemplateLoader.validGuiPostSmallBlind();
		state = HandStateTemplateLoader.validGuiPreFlop();

		boolean isVpipBeforeHandle = state.getHeroPreFlop().isVpip();
		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal currentStreetInvestedBeforeHandle = state.getHeroChips().getStreetInvestment();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroChips().getStreetInvestment())
			.isEqualTo(currentStreetInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroPreFlop().isVpip()).isEqualTo(isVpipBeforeHandle);
	}

	@Test
	void should_handle_with_vpip() {
		action = ActionTemplateLoader.validGuiCall();
		state = HandStateTemplateLoader.validGuiPreFlop();

		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal currentStreetInvestedBeforeHandle = state.getHeroChips().getStreetInvestment();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroChips().getStreetInvestment())
			.isEqualTo(currentStreetInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroPreFlop().isVpip()).isTrue();
	}

	@Test
	void should_handle_big_blind() {
		action = ActionTemplateLoader.validGuiPostBigBlind();
		state = HandStateTemplateLoader.validGuiPreFlopVpipFalse();

		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal currentStreetInvestedBeforeHandle = state.getHeroChips().getStreetInvestment();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroChips().getStreetInvestment())
			.isEqualTo(currentStreetInvestedBeforeHandle.add(action.getAmount()));
		assertThat(state.getHeroPreFlop().isVpip()).isFalse();
	}

	@Test
	void should_not_handle() {
		state = HandStateTemplateLoader.validHeroDifferentFromAction(action.getPlayerName());

		boolean isVpipBeforeHandle = state.getHeroPreFlop().isVpip();
		BigDecimal totalInvestedBeforeHandle = state.getHeroChips().getInvested();
		BigDecimal currentStreetInvestedBeforeHandle = state.getHeroChips().getStreetInvestment();

		assertThatCode(() -> handler.handle(action, state)).doesNotThrowAnyException();
		assertThat(state.getHeroChips().getInvested()).isEqualTo(totalInvestedBeforeHandle);
		assertThat(state.getHeroChips().getStreetInvestment()).isEqualTo(currentStreetInvestedBeforeHandle);
		assertThat(state.getHeroPreFlop().isVpip()).isEqualTo(isVpipBeforeHandle);
	}

}
