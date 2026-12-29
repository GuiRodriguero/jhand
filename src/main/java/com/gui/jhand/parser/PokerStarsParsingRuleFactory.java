package com.gui.jhand.parser;

import com.gui.jhand.action.Action;
import com.gui.jhand.core.utils.ChipsUtils;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.gui.jhand.action.ActionStreet.*;
import static com.gui.jhand.action.ActionType.*;
import static java.math.BigDecimal.ZERO;
import static lombok.AccessLevel.PRIVATE;
import static org.springframework.util.StringUtils.hasText;

@NoArgsConstructor(access = PRIVATE)
class PokerStarsParsingRuleFactory {

	private static final Pattern TOURNAMENT_BUY_IN_PATTERN = Pattern
		.compile("Tournament #\\d+, (\\$?[\\d.]+(?:\\+\\$?[\\d.]+)*)");

	private static final Pattern SUMMARY_CARDS_PATTERN = Pattern.compile("(?:showed|mucked) \\[(.+?)]");

	private static final ZoneId ET_ZONE = ZoneId.of("America/New_York");

	private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd H:mm:ss");

	static List<ParsingRule> create() {
		List<ParsingRule> rules = new ArrayList<>();

		rules.add(new ParsingRule(Pattern.compile(
				"^PokerStars Hand #(\\d+): (?:.*?\\(\\$?[\\d.]+/\\$?([\\d.]+)[^)]*\\))?.*\\[(\\d{4}/\\d{2}/\\d{2} \\d{1,2}:\\d{2}:\\d{2}) ET]"),
				(m, ctx, line) -> {
					List<Action> actions = new ArrayList<>();
					actions.add(Action.of(HEADER, ctx.getCurrentStreet(), null, m.group(1), ZERO, line));
					actions.add(Action.of(TIME, ctx.getCurrentStreet(), null, toUtc(m.group(3)), ZERO, line));
					actions.add(Action.of(BIG_BLIND_LEVEL, ctx.getCurrentStreet(), null, m.group(2),
							ChipsUtils.of(m.group(2)), line));

					Matcher buyIn = TOURNAMENT_BUY_IN_PATTERN.matcher(line);
					if (buyIn.find()) {
						actions.add(Action.of(TOURNAMENT_BUY_IN, ctx.getCurrentStreet(), null, buyIn.group(1),
								sumBuyIn(buyIn.group(1)), line));
					}
					return actions;
				}));

		rules.add(new ParsingRule(Pattern.compile("^Table '([^']+)'(?: (\\d+)-max)?(?: Seat #(\\d+) is the button)?"),
				(m, ctx, line) -> {
					List<Action> actions = new ArrayList<>();
					actions.add(Action.of(TABLE_INFO, ctx.getCurrentStreet(), null, m.group(1), ZERO, line));

					if (m.group(2) != null) {
						actions.add(Action.of(TABLE_SIZE, ctx.getCurrentStreet(), null, m.group(2), ZERO, line));
					}
					if (m.group(3) != null) {
						actions.add(Action.of(BUTTON_SEAT, ctx.getCurrentStreet(), null, m.group(3), ZERO, line));
					}
					return actions;
				}));

		rules.add(new ParsingRule(Pattern.compile("^Seat (\\d+): (.*?) \\(\\$?([\\d.]+) in chips.*?\\)"),
				(m, ctx, line) -> List.of(Action.of(SEAT_INFO, ctx.getCurrentStreet(), m.group(2), m.group(1),
						ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): posts the ante (\\$?)([\\d.]+)"),
				(m, ctx, line) -> List.of(Action.of(POST_ANTE, ctx.getCurrentStreet(), m.group(1),
						"posts the ante " + m.group(2) + m.group(3), ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): posts small blind (\\$?)([\\d.]+)"),
				(m, ctx, line) -> List.of(Action.of(POST_SMALL_BLIND, ctx.getCurrentStreet(), m.group(1),
						"posts small blind " + m.group(2) + m.group(3), ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): posts big blind (\\$?)([\\d.]+)"),
				(m, ctx, line) -> List.of(Action.of(POST_BIG_BLIND, ctx.getCurrentStreet(), m.group(1),
						"posts big blind " + m.group(2) + m.group(3), ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^Dealt to (.*?) \\[(.*?)]"), (m, ctx, line) -> List
			.of(Action.of(DEALT_TO_HERO, ctx.getCurrentStreet(), m.group(1), m.group(2), ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): calls (\\$?)([\\d.]+)(?: and is all-in)?"),
				(m, ctx, line) -> List.of(Action.of(ACTION_CALL, ctx.getCurrentStreet(), m.group(1),
						"calls " + m.group(2) + m.group(3), ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): raises (\\$?)([\\d.]+) to (\\$?)([\\d.]+)"),
				(m, ctx, line) -> List.of(Action.of(ACTION_RAISE, ctx.getCurrentStreet(), m.group(1),
						"raises " + m.group(2) + m.group(3) + " to " + m.group(4) + m.group(5),
						ChipsUtils.of(m.group(5)), line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): bets (\\$?)([\\d.]+)(?: and is all-in)?"),
				(m, ctx, line) -> List.of(Action.of(ACTION_BET, ctx.getCurrentStreet(), m.group(1),
						"bets " + m.group(2) + m.group(3), ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^\\*\\*\\* FLOP \\*\\*\\* \\[(.*?)]"), (m, ctx, line) -> {
			ctx.changeCurrentStreetTo(FLOP);
			return List.of(Action.of(FLOP_CARDS, ctx.getCurrentStreet(), null, m.group(1), ZERO, line));
		}));

		rules.add(new ParsingRule(Pattern.compile("^\\*\\*\\* TURN \\*\\*\\* \\[.*?] \\[(.*?)]"), (m, ctx, line) -> {
			ctx.changeCurrentStreetTo(TURN);
			return List.of(Action.of(TURN_CARDS, ctx.getCurrentStreet(), null, m.group(1), ZERO, line));
		}));

		rules.add(new ParsingRule(Pattern.compile("^\\*\\*\\* RIVER \\*\\*\\* \\[.*?] \\[(.*?)]"), (m, ctx, line) -> {
			ctx.changeCurrentStreetTo(RIVER);
			return List.of(Action.of(RIVER_CARDS, ctx.getCurrentStreet(), null, m.group(1), ZERO, line));
		}));

		rules.add(new ParsingRule(Pattern.compile("^\\*\\*\\* SHOW DOWN \\*\\*\\*$"), (m, ctx, line) -> {
			ctx.changeCurrentStreetTo(SHOWDOWN);
			return List.of(Action.of(SHOWDOWN_HEADER, ctx.getCurrentStreet(), null, null, ZERO, line));
		}));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): shows \\[(.*?)] (.*)"),
				(m, ctx, line) -> List.of(Action.of(CARDS_SHOWN, ctx.getCurrentStreet(), m.group(1),
						"shows [" + m.group(2) + "] " + m.group(3), ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): mucks hand$"), (m, ctx, line) -> List
			.of(Action.of(CARDS_MUCKED, ctx.getCurrentStreet(), m.group(1), "mucks hand", ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?) collected (\\$?)([\\d.]+) from (?:(.*) )?pot"),
				(m, ctx, line) -> {
					String potType = m.group(4) == null ? "" : m.group(4) + " ";
					return List.of(Action.of(COLLECTED_POT, ctx.getCurrentStreet(), m.group(1),
							"collected " + m.group(2) + m.group(3) + " from " + potType + "pot",
							ChipsUtils.of(m.group(3)), line));
				}));

		rules.add(new ParsingRule(
				Pattern.compile("^(.+?) wins the tournament(?: and receives \\$?([\\d.]+))? - congratulations!"),
				(m, ctx, line) -> List.of(Action.of(TOURNAMENT_FINISH, ctx.getCurrentStreet(), m.group(1), "1",
						ChipsUtils.of(m.group(2)), line))));

		rules.add(new ParsingRule(Pattern.compile(
				"^(.+?) finished the tournament(?: in (\\d+)(?:st|nd|rd|th) place)?(?: and received \\$?([\\d.]+?))?\\.?$"),
				(m, ctx, line) -> List.of(Action.of(TOURNAMENT_FINISH, ctx.getCurrentStreet(), m.group(1), m.group(2),
						ChipsUtils.of(m.group(3)), line))));

		rules.add(new ParsingRule(Pattern.compile("^\\*\\*\\* SUMMARY \\*\\*\\*"), (m, ctx, line) -> {
			ctx.changeCurrentStreetTo(SUMMARY);
			return List.of(Action.of(SUMMARY_HEADER, ctx.getCurrentStreet(), null, null, ZERO, line));
		}));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): folds"), (m, ctx, line) -> List
			.of(Action.of(ACTION_FOLD, ctx.getCurrentStreet(), m.group(1), "folds", ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^(.*?): checks$"), (m, ctx, line) -> List
			.of(Action.of(ACTION_CHECK, ctx.getCurrentStreet(), m.group(1), "checks", ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^Uncalled bet \\((\\$?)([\\d.]+)\\) returned to (.*)"),
				(m, ctx, line) -> List.of(Action.of(UNCALLED_BET_RETURNED, ctx.getCurrentStreet(), m.group(3),
						m.group(1) + m.group(2), ChipsUtils.of(m.group(2)), line))));

		rules.add(new ParsingRule(Pattern.compile("^Total pot (\\$?)([\\d.]+)(?: \\| Rake (\\d+))?"),
				(m, ctx, line) -> List.of(Action.of(TOTAL_POT, ctx.getCurrentStreet(), null,
						"Total pot " + m.group(1) + m.group(2), ChipsUtils.of(m.group(2)), line))));

		rules.add(new ParsingRule(Pattern.compile("^Board \\[(.*?)]"),
				(m, ctx, line) -> List.of(Action.of(BOARD, ctx.getCurrentStreet(), null, m.group(1), ZERO, line))));

		rules.add(new ParsingRule(Pattern.compile("^Seat (\\d+): (.*?) (?:\\((.*?)\\) )?(.*?)(?: with (?:a )?(.*))?$"),
				(m, ctx, line) -> {
					List<Action> actions = new ArrayList<>();

					String playerName = m.group(2);
					String resultDescription = m.group(4);

					actions.add(Action.of(SEAT_HAND_RESULT, ctx.getCurrentStreet(), playerName,
							resultDescription.trim(), ZERO, line));

					summaryPosition(line).ifPresent(position -> actions
						.add(Action.of(SUMMARY_POSITION, ctx.getCurrentStreet(), playerName, position, ZERO, line)));

					Matcher cards = SUMMARY_CARDS_PATTERN.matcher(line);
					if (cards.find()) {
						actions.add(Action.of(SUMMARY_CARDS, ctx.getCurrentStreet(), playerName, cards.group(1), ZERO,
								line));
					}

					String handRankText = m.group(5);
					if (hasText(handRankText)) {
						actions.add(Action.of(HAND_RANK, ctx.getCurrentStreet(), playerName, handRankText.trim(), ZERO,
								line));
					}

					return actions;
				}));

		return rules;
	}

	private static String toUtc(String easternTime) {
		return LocalDateTime.parse(easternTime, TIME_FORMATTER).atZone(ET_ZONE).toInstant().toString();
	}

	private static Optional<String> summaryPosition(String line) {
		if (line.contains("(button)")) {
			return Optional.of("BTN");
		}
		if (line.contains("(small blind)")) {
			return Optional.of("SB");
		}
		if (line.contains("(big blind)")) {
			return Optional.of("BB");
		}
		return Optional.empty();
	}

	private static BigDecimal sumBuyIn(String buyIn) {
		return Arrays.stream(buyIn.split("\\+"))
			.map(part -> ChipsUtils.of(part.replace("$", "")))
			.reduce(ZERO, BigDecimal::add);
	}

}
