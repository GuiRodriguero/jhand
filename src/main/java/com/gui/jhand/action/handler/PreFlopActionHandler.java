package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import com.gui.jhand.hand.PreFlopContext;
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
		PreFlopContext context = state.getPreFlopContext();
		int raises = context.getRaiseCount();

		if (raises == 0 && !context.isPotOpened()) {
			state.heroActsFirstInPot(type == ACTION_RAISE);
		}

		if (raises == 1) {
			state.heroFacesOneRaise(type == ACTION_RAISE, type == ACTION_CALL);

			if (context.isOpenRaiseIntoUnopenedPot() && context.getCallsSinceLastRaise() == 0) {
				state.heroFacesLoneOpenRaise(type == ACTION_FOLD);
			}
		}

		if (raises == 2 && state.getHeroName().equals(context.getOpener())) {
			state.heroFacesThreeBet(type == ACTION_FOLD);
		}
	}

	private void recordAction(Action action, HandState state) {
		if (action.getType() == ACTION_RAISE) {
			state.recordPreFlopRaise(action.getPlayerName());
		}

		if (action.getType() == ACTION_CALL) {
			state.recordPreFlopCall();
		}
	}

}
