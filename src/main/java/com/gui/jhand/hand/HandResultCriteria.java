package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PokerSite;
import com.gui.jhand.pokersession.SessionType;

import java.time.Instant;

public record HandResultCriteria(SessionType sessionType, Instant from, Instant to, Position position, PokerSite site) {
}
