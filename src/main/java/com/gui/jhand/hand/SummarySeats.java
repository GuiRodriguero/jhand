package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PocketCards;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.gui.jhand.hand.PositionUtils.resolvePosition;

@ToString
@EqualsAndHashCode
public class SummarySeats {

	private static final Pattern SHOWN_CARDS = Pattern.compile("(?:showed|mucked) \\[(.+?)]");

	private final Map<String, String> lines = new LinkedHashMap<>();

	@Getter
	private int btnIndex = -1;

	void add(String playerName, String summaryLine) {
		if (summaryLine.contains("(button)")) {
			this.btnIndex = this.lines.size();
		}
		this.lines.put(playerName, summaryLine);
	}

	public Map<String, String> getLines() {
		return Collections.unmodifiableMap(this.lines);
	}

	public Optional<Position> positionOf(String playerName) {
		List<String> players = new ArrayList<>(this.lines.keySet());
		int index = players.indexOf(playerName);
		if (index < 0) {
			return Optional.empty();
		}
		return Optional.of(resolvePosition(this.lines.get(playerName), index, this.btnIndex, players.size()));
	}

	List<PocketCards> cardsShownByOpponentsOf(String heroName) {
		return this.lines.entrySet()
			.stream()
			.filter(seat -> !seat.getKey().equals(heroName))
			.map(seat -> SHOWN_CARDS.matcher(seat.getValue()))
			.filter(Matcher::find)
			.map(matcher -> PocketCards.fromHandHistory(matcher.group(1)))
			.toList();
	}

}
