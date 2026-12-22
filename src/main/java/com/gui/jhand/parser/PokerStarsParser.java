package com.gui.jhand.parser;

import com.gui.jhand.action.Action;

import java.util.ArrayList;
import java.util.List;

public class PokerStarsParser {

	private final List<ParsingRule> rules = PokerStarsParsingRuleFactory.create();

	public List<Action> parse(String rawHand) {
		List<Action> actions = new ArrayList<>();
		ParserContext context = new ParserContext();

		for (String line : rawHand.split("\\r?\\n")) {
			line = line.strip();
			for (ParsingRule rule : rules) {
				List<Action> matchedActions = rule.toActions(line, context);
				if (!matchedActions.isEmpty()) {
					actions.addAll(matchedActions);
					break;
				}
			}
		}

		return actions;
	}

}
