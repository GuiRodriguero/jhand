package com.gui.jhand.action.handler;

import com.gui.jhand.action.ActionType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ActionHandlerRegistry {

	private final Map<ActionType, List<ActionHandler>> handlers = new EnumMap<>(ActionType.class);

	public ActionHandlerRegistry(List<ActionHandler> availableHandlers) {
		availableHandlers.forEach(handler -> handler.getSupportedTypes()
			.forEach(type -> handlers.computeIfAbsent(type, _ -> new ArrayList<>()).add(handler)));
	}

	public List<ActionHandler> getHandlers(ActionType type) {
		return List.copyOf(handlers.getOrDefault(type, List.of()));
	}

}
