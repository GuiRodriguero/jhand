package com.gui.jhand.action.handler;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.core.poker.PocketCards;
import com.gui.jhand.hand.HandState;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.gui.jhand.action.ActionType.SUMMARY_CARDS;

@Component
public class SummaryCardsHandler implements ActionHandler {

	@Override
	public List<ActionType> getSupportedTypes() {
		return List.of(SUMMARY_CARDS);
	}

	@Override
	public void handle(Action action, HandState state) {
		state.setSummaryCards(action.getPlayerName(), PocketCards.fromHandHistory(action.getMainInformation()));
	}

}
