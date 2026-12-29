package com.gui.jhand.hand;

import com.gui.jhand.pokersession.SessionIdentity;

import java.util.List;

record AnalyzedSession(SessionIdentity identity, SessionCollector collector, List<HandResult> hands) {

	AnalyzedSession {
		hands = List.copyOf(hands);
	}

}
