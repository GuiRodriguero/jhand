package com.gui.jhand.core.poker;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public record PocketCards(List<Card> cards) {

	private static final Comparator<Card> BY_RANK_THEN_SUIT_DESCENDING = Comparator
		.comparing(Card::rank, Comparator.comparingInt(Rank::getValue))
		.thenComparing(Card::suit, Comparator.comparingInt(Suit::getValue))
		.reversed();

	public PocketCards {
		cards = cards.stream().sorted(BY_RANK_THEN_SUIT_DESCENDING).toList();
	}

	public static PocketCards fromHandHistory(String cards) {
		return new PocketCards(Arrays.stream(cards.split(" ")).map(Card::fromHandHistory).toList());
	}

	public static PocketCards fromDb(String cards) {
		return fromHandHistory(cards);
	}

	@Override
	public String toString() {
		return cards.stream().map(Card::toString).collect(Collectors.joining(" "));
	}

}