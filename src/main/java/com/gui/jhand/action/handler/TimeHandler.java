package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

import static com.gui.jhand.action.ActionType.TIME;

@Component
public class TimeHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(TIME);
	}

	@Override
	public void handle(Action action, HandState state) {
		state.setTime(Instant.parse(action.getMainInformation()));
	}

}
