package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PocketCards;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.*;

import static com.gui.jhand.hand.Position.*;

@ToString
@EqualsAndHashCode
public class SummarySeats {

	private final List<String> players = new ArrayList<>();

	private final Map<String, Position> explicitPositions = new HashMap<>();

	private final Map<String, PocketCards> cards = new HashMap<>();

	private int btnIndex = -1;

	public void add(String playerName) {
		this.players.add(playerName);
	}

	public void setPosition(String playerName, Position position) {
		this.explicitPositions.put(playerName, position);
		if (position == BTN) {
			this.btnIndex = this.players.indexOf(playerName);
		}
	}

	public void setCards(String playerName, PocketCards cards) {
		this.cards.put(playerName, cards);
	}

	public Optional<Position> positionOf(String playerName) {
		int index = this.players.indexOf(playerName);
		if (index < 0) {
			return Optional.empty();
		}
		return Optional.of(this.explicitPositions.getOrDefault(playerName, inferPosition(index)));
	}

	public Optional<PocketCards> cardsOf(String playerName) {
		return Optional.ofNullable(this.cards.get(playerName));
	}

	List<PocketCards> cardsShownByOpponentsOf(String heroName) {
		return this.players.stream()
			.filter(player -> !player.equals(heroName))
			.map(this::cardsOf)
			.flatMap(Optional::stream)
			.toList();
	}

	private Position inferPosition(int playerIndex) {
		int playerCount = this.players.size();
		int distanceFromBtn = (playerIndex - this.btnIndex + playerCount) % playerCount;

		if (distanceFromBtn == 3) {
			return UTG;
		}

		if (distanceFromBtn == playerCount - 1) {
			return CO;
		}

		return MP;
	}

}
