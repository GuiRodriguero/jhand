package com.gui.jhand.pokersession;

import java.time.Instant;

public record TournamentResultsCriteria(boolean realMoney, Instant from, Instant to) {
}
