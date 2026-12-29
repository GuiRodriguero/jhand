package com.gui.jhand.parser;

import com.gui.jhand.core.poker.PokerSite;
import com.gui.jhand.action.Action;

import java.util.ArrayList;
import java.util.List;
import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;

public class PokerStarsParser {

	private final List<ParsingRule> rules = PokerStarsParsingRuleFactory.create();

	public PokerSite getSite() {
		return POKERSTARS;
	}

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
