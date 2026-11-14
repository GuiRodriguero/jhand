package com.gui.jhand.parser;

import com.gui.jhand.action.Action;

import java.util.List;

public class PokerStarsParser {

	private final List<ParsingRule> rules = PokerStarsParsingRuleFactory.create();

	public List<Action> parse(String rawHand) {
		ParserContext context = new ParserContext();
		return rawHand.lines()
			.map(line -> rules.stream()
				.map(rule -> rule.tryMatch(line, context))
				.filter(actions -> !actions.isEmpty())
				.findFirst()
				.orElse(List.of()))
			.flatMap(List::stream)
			.toList();
	}

}
