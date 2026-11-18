package com.gui.jhand.core.poker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public record StartingHand(Rank high, Rank low, boolean suited) {

	private static final List<Rank> RANKS_DESCENDING = Arrays.stream(Rank.values())
		.sorted(Comparator.comparingInt(Rank::getValue).reversed())
		.toList();

	private static final List<StartingHand> GRID = buildGrid();

	public StartingHand {
		if (high.getValue() < low.getValue()) {
			throw new IllegalArgumentException("The high rank %s is lower than %s".formatted(high, low));
		}
		if (high == low && suited) {
			throw new IllegalArgumentException("A pair cannot be suited: " + high);
		}
	}

	public static StartingHand of(PocketCards pocketCards) {
		List<Card> cards = pocketCards.cards();
		if (cards.size() != 2) {
			throw new IllegalArgumentException("A starting hand has 2 cards: " + pocketCards);
		}
		Card high = cards.getFirst();
		Card low = cards.getLast();
		return new StartingHand(high.rank(), low.rank(), high.suit() == low.suit());
	}

	public static List<StartingHand> grid() {
		return GRID;
	}

	public boolean isPair() {
		return this.high == this.low;
	}

	@Override
	public String toString() {
		String ranks = this.high.getSymbol() + this.low.getSymbol();
		if (isPair()) {
			return ranks;
		}
		return ranks + (this.suited ? "s" : "o");
	}

	private static List<StartingHand> buildGrid() {
		List<StartingHand> grid = new ArrayList<>(RANKS_DESCENDING.size() * RANKS_DESCENDING.size());
		for (int row = 0; row < RANKS_DESCENDING.size(); row++) {
			for (int column = 0; column < RANKS_DESCENDING.size(); column++) {
				Rank rowRank = RANKS_DESCENDING.get(row);
				Rank columnRank = RANKS_DESCENDING.get(column);
				if (row <= column) {
					grid.add(new StartingHand(rowRank, columnRank, row < column));
				}
				else {
					grid.add(new StartingHand(columnRank, rowRank, false));
				}
			}
		}
		return List.copyOf(grid);
	}

}
