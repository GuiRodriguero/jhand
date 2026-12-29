package com.gui.jhand.pokersession;

import java.util.UUID;

public class SessionIdentityTemplateLoader {

	public static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	public static SessionIdentity identity(String externalId) {
		return new SessionIdentity(USER_ID, externalId, "GuiRodri2013");
	}

}
