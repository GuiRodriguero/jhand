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

	HandResult build(List<Action> actions, String rawHand, SessionType sessionType, String heroName) {
		HandState state = new HandState(heroName);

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
			.sessionType(sessionType)
			.time(state.getTime())
			.heroCards(state.getHeroCards())
			.position(state.getHeroPosition())
			.potType(state.getPotType())
			.blindValue(state.getBlindValue())
			.startingStack(state.getHeroChips().getStartingStack())
			.vpip(state.getHeroPreFlop().isVpip())
			.pfr(state.getHeroPreFlop().isPfr())
			.sawFlop(state.isSawFlop())
			.wentToShowdown(state.isWentToShowdown())
			.threeBetOpportunity(state.getHeroPreFlop().isThreeBetOpportunity())
			.threeBet(state.getHeroPreFlop().isThreeBet())
			.flatCall(state.getHeroPreFlop().isFlatCall())
			.facedThreeBet(state.getHeroPreFlop().isFacedThreeBet())
			.foldedToThreeBet(state.getHeroPreFlop().isFoldedToThreeBet())
			.stealOpportunity(state.isStealOpportunity())
			.stealAttempt(state.isStealAttempt())
			.facedSteal(state.isFacedSteal())
			.foldedToSteal(state.isFoldedToSteal())
			.cbetOpportunity(state.getHeroPostFlop().isCbetOpportunity())
			.cbet(state.getHeroPostFlop().isCbet())
			.facedCbet(state.getHeroPostFlop().isFacedCbet())
			.foldedToCbet(state.getHeroPostFlop().isFoldedToCbet())
			.facedRiverBet(state.getHeroPostFlop().isFacedRiverBet())
			.calledRiverBet(state.getHeroPostFlop().isCalledRiverBet())
			.totalInvested(state.getHeroChips().getInvested())
			.totalCollected(state.getHeroChips().getCollected())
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
