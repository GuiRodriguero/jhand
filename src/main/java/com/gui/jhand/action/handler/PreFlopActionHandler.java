package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static com.gui.jhand.action.ActionType.*;

@Component
public class PreFlopActionHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(ACTION_CALL, ACTION_RAISE, ACTION_FOLD);
	}

	@Override
	public void handle(Action action, HandState state) {
		if (state.getCurrentStreet() != PRE_FLOP) {
			return;
		}

		if (state.getHeroName().equals(action.getPlayerName())) {
			recordHeroDecision(action.getType(), state);
		}

		recordAction(action, state);
	}

	private void recordHeroDecision(ActionType type, HandState state) {
		int raises = state.getPreFlopRaiseCount();

		if (raises == 0 && !state.isPreFlopPotOpened()) {
			state.setHeroFirstInPot(true);
			state.setHeroOpenRaised(type == ACTION_RAISE);
		}

		if (raises == 1) {
			state.setThreeBetOpportunity(true);
			state.setThreeBet(type == ACTION_RAISE);

			if (state.isOpenRaiseIntoUnopenedPot() && state.getPreFlopCallsSinceLastRaise() == 0) {
				state.setHeroFacedLoneOpenRaise(true);
				state.setHeroFoldedToLoneOpenRaise(type == ACTION_FOLD);
			}
		}

		if (raises == 2 && state.getHeroName().equals(state.getPreFlopOpener())) {
			state.setFacedThreeBet(true);
			state.setFoldedToThreeBet(type == ACTION_FOLD);
		}
	}

	private void recordAction(Action action, HandState state) {
		if (action.getType() == ACTION_RAISE) {
			if (state.getPreFlopRaiseCount() == 0) {
				state.setPreFlopOpener(action.getPlayerName());
				state.setOpenRaiseIntoUnopenedPot(!state.isPreFlopPotOpened());
			}
			state.setPreFlopRaiseCount(state.getPreFlopRaiseCount() + 1);
			state.setPreFlopCallsSinceLastRaise(0);
			state.setPreFlopPotOpened(true);
		}

		if (action.getType() == ACTION_CALL) {
			state.setPreFlopCallsSinceLastRaise(state.getPreFlopCallsSinceLastRaise() + 1);
			state.setPreFlopPotOpened(true);
		}
	}

}
