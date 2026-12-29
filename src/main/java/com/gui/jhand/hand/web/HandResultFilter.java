package com.gui.jhand.hand.web;

import com.gui.jhand.core.poker.PokerSite;
import com.gui.jhand.hand.Position;
import com.gui.jhand.pokersession.SessionType;

import java.util.UUID;

public record HandResultFilter(String handId, UUID sessionId, String sessionExternalId, SessionType sessionType,
		String heroCards, String handRank, Position position, PokerSite site) {
}
