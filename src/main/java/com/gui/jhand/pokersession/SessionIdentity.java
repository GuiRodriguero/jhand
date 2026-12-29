package com.gui.jhand.pokersession;

import com.gui.jhand.core.poker.PokerSite;

import java.util.UUID;

public record SessionIdentity(UUID userId, PokerSite site, String externalId, String heroName) {

}
