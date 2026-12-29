package com.gui.jhand.pokersession;

import com.gui.jhand.core.poker.PokerSite;

public record PlayerAccount(PokerSite site, String heroName, Long sessions, Long hands) {

}
