package com.gui.jhand.hand.stats;

import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.Position;
import org.instancio.Instancio;

import static org.instancio.Select.field;

class SessionHandTemplateLoader {

	static SessionHand sessionHand(String handId, Position position, String startingStack, boolean vpip, boolean pfr,
			String netProfit, String netProfitInBb) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::handId), handId)
			.set(field(SessionHand::position), position)
			.set(field(SessionHand::startingStack), ChipsUtils.of(startingStack))
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::vpip), vpip)
			.set(field(SessionHand::pfr), pfr)
			.set(field(SessionHand::netProfit), ChipsUtils.of(netProfit))
			.set(field(SessionHand::netProfitInBb), ChipsUtils.of(netProfitInBb))
			.create();
	}

	static SessionHand threeBetHand(boolean opportunity, boolean threeBet, boolean flatCall, boolean facedThreeBet,
			boolean foldedToThreeBet) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::threeBetOpportunity), opportunity)
			.set(field(SessionHand::threeBet), threeBet)
			.set(field(SessionHand::flatCall), flatCall)
			.set(field(SessionHand::facedThreeBet), facedThreeBet)
			.set(field(SessionHand::foldedToThreeBet), foldedToThreeBet)
			.create();
	}

	static SessionHand stealHand(boolean opportunity, boolean attempt, boolean facedSteal, boolean foldedToSteal) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::stealOpportunity), opportunity)
			.set(field(SessionHand::stealAttempt), attempt)
			.set(field(SessionHand::facedSteal), facedSteal)
			.set(field(SessionHand::foldedToSteal), foldedToSteal)
			.create();
	}

	static SessionHand cbetHand(boolean opportunity, boolean cbet, boolean facedCbet, boolean foldedToCbet) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::cbetOpportunity), opportunity)
			.set(field(SessionHand::cbet), cbet)
			.set(field(SessionHand::facedCbet), facedCbet)
			.set(field(SessionHand::foldedToCbet), foldedToCbet)
			.create();
	}

	static SessionHand riverHand(boolean facedRiverBet, boolean calledRiverBet, String totalCollected) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::facedRiverBet), facedRiverBet)
			.set(field(SessionHand::calledRiverBet), calledRiverBet)
			.set(field(SessionHand::totalCollected), ChipsUtils.of(totalCollected))
			.create();
	}

	static SessionHand postFlopHand(boolean sawFlop, boolean wentToShowdown, String totalCollected) {
		return Instancio.of(SessionHand.class)
			.set(field(SessionHand::blindValue), ChipsUtils.of("0.02"))
			.set(field(SessionHand::sawFlop), sawFlop)
			.set(field(SessionHand::wentToShowdown), wentToShowdown)
			.set(field(SessionHand::totalCollected), ChipsUtils.of(totalCollected))
			.create();
	}

}
