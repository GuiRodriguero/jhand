package com.gui.jhand.pokersession;

import java.util.UUID;

import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;

public class SessionIdentityTemplateLoader {

	public static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	public static final String HERO_NAME = "GuiRodri2013";

	public static SessionIdentity identity(String externalId) {
		return new SessionIdentity(USER_ID, POKERSTARS, externalId, HERO_NAME);
	}

}
