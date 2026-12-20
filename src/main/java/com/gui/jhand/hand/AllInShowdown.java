package com.gui.jhand.hand;

import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.poker.PocketCards;

public record AllInShowdown(PocketCards heroCards, PocketCards villainCards, Board board) {
}
