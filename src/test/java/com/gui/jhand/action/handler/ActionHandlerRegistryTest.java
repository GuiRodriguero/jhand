package com.gui.jhand.action.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static com.gui.jhand.action.ActionType.ACTION_FOLD;
import static com.gui.jhand.action.ActionType.DEALT_TO_HERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ActionHandlerRegistryTest {

	private ActionHandler handler;

	private ActionHandler otherHandler;

	private ActionHandlerRegistry registry;

	@BeforeEach
	void setUp() {
		handler = Mockito.mock(ActionHandler.class);
		otherHandler = Mockito.mock(ActionHandler.class);
		when(handler.getSupportedTypes()).thenReturn(List.of(DEALT_TO_HERO));
		when(otherHandler.getSupportedTypes()).thenReturn(List.of(DEALT_TO_HERO));

		registry = new ActionHandlerRegistry(List.of(handler, otherHandler));
	}

	@Test
	void should_get_every_handler_of_a_type_in_registration_order() {
		assertThat(registry.getHandlers(DEALT_TO_HERO)).containsExactly(handler, otherHandler);
	}

	@Test
	void should_get_no_handler_for_unhandled_type() {
		assertThat(registry.getHandlers(ACTION_FOLD)).isEmpty();
	}

}
