package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.Position;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.action.ActionType.SUMMARY_POSITION;

@Component
public class SummaryPositionHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(SUMMARY_POSITION);
	}

	@Override
	public void handle(Action action, HandState state) {
		state.setSummaryPosition(action.getPlayerName(), Position.valueOf(action.getMainInformation()));
	}

}
