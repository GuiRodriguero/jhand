package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.StreetBetting;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.action.ActionStreet.FLOP;
import static com.gui.jhand.action.ActionType.*;

@Component
public class PostFlopActionHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(ACTION_BET, ACTION_RAISE, ACTION_CALL, ACTION_CHECK, ACTION_FOLD);
	}

	@Override
	public void handle(Action action, HandState state) {
		if (state.getCurrentStreet() != FLOP) {
			return;
		}

		if (state.isHero(action)) {
			recordHeroDecision(action.getType(), state);
		}

		if (action.getType() == ACTION_BET || action.getType() == ACTION_RAISE) {
			state.recordStreetAggression(action.getPlayerName());
		}
	}

	private void recordHeroDecision(ActionType type, HandState state) {
		StreetBetting betting = state.getStreetBetting();

		if (betting.getAggressions() == 0 && state.isPreFlopAggressor(state.getHeroName())) {
			state.heroHasCbetOpportunity(type == ACTION_BET);
		}

		if (betting.getAggressions() == 1 && state.isPreFlopAggressor(betting.getLastAggressor())) {
			state.heroFacesCbet(type == ACTION_FOLD);
		}
	}

}
