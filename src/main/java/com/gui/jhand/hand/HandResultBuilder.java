package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.action.handler.ActionHandlerRegistry;
import com.gui.jhand.pokersession.SessionType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
class HandResultBuilder {

	private final ActionHandlerRegistry handlers;

	private final HandRankResolver handRankResolver;

	private final AllInEvResolver allInEvResolver;

	HandResult build(List<Action> actions, String rawHand, String sessionId, SessionType sessionType, String heroName) {
		HandState state = new HandState(heroName, sessionId);

		for (Action action : actions) {
			if (action.getStreet() != state.getCurrentStreet()) {
				state.updateCurrentStreet(action.getStreet());
			}

			handlers.getHandlers(action.getType()).forEach(handler -> handler.handle(action, state));
		}

		BigDecimal allInEquity = allInEvResolver.heroEquity(state).orElse(null);
		BigDecimal allInEvNetProfit = state.getAllInEvNetProfit(allInEquity);

		return HandResult.builder()
			.handId(state.getHandId())
			.sessionId(state.getSessionId())
			.sessionType(sessionType)
			.time(state.getTime())
			.heroCards(state.getHeroCards())
			.position(state.getHeroPosition())
			.potType(state.getPotType())
			.blindValue(state.getBlindValue())
			.startingStack(state.getStartingStack())
			.vpip(state.isVpip())
			.pfr(state.isPfr())
			.sawFlop(state.isSawFlop())
			.wentToShowdown(state.isWentToShowdown())
			.threeBetOpportunity(state.isThreeBetOpportunity())
			.threeBet(state.isThreeBet())
			.facedThreeBet(state.isFacedThreeBet())
			.foldedToThreeBet(state.isFoldedToThreeBet())
			.stealOpportunity(state.isStealOpportunity())
			.stealAttempt(state.isStealAttempt())
			.facedSteal(state.isFacedSteal())
			.foldedToSteal(state.isFoldedToSteal())
			.totalInvested(state.getTotalInvested())
			.totalCollected(state.getTotalCollected())
			.netProfit(state.getNetProfit())
			.netProfitInBb(state.getNetProfitInBb())
			.allInEquity(allInEquity)
			.allInEvNetProfit(allInEvNetProfit)
			.allInEvNetProfitInBb(state.inBb(allInEvNetProfit))
			.totalPot(state.getTotalPot())
			.handRank(handRankResolver.calculatedRank(state.getHeroCards(), state.getBoard()))
			.board(state.getBoard())
			.rawHand(rawHand)
			.build();
	}

}
