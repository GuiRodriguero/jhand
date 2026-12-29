package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.PlayerAccount;

public record PlayerAccountResponse(String site, String heroName, long sessions, long hands) {

	static PlayerAccountResponse of(PlayerAccount account) {
		return new PlayerAccountResponse(account.site().name(), account.heroName(), account.sessions(),
				account.hands());
	}

}
