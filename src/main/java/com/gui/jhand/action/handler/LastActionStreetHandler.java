package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.action.ActionType.*;

@Component
public class LastActionStreetHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(ACTION_CALL, ACTION_RAISE, ACTION_BET, ACTION_CHECK, ACTION_FOLD);
	}

	@Override
	public void handle(Action action, HandState state) {
		state.setLastActionStreet(state.getCurrentStreet());
	}

}
