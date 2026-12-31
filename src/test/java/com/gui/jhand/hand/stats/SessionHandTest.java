package com.gui.jhand.hand.stats;

import com.gui.jhand.hand.HandResult;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.TestBase.valid;
import static com.gui.jhand.hand.stats.SessionHandTemplateLoader.postFlopHand;
import static org.assertj.core.api.Assertions.assertThat;

class SessionHandTest {

	@Test
	void should_instantiate_from_hand_result() {
		HandResult hand = valid(HandResult.class);

		assertThat(SessionHand.of(hand)).isEqualTo(new SessionHand(hand.getHandId(), hand.getTime(),
				hand.getHeroCards(), hand.getPosition(), hand.getStartingStack(), hand.getBlindValue(), hand.isVpip(),
				hand.isPfr(), hand.isThreeBetOpportunity(), hand.isThreeBet(), hand.isFlatCall(),
				hand.isFacedThreeBet(), hand.isFoldedToThreeBet(), hand.isStealOpportunity(), hand.isStealAttempt(),
				hand.isFacedSteal(), hand.isFoldedToSteal(), hand.isCbetOpportunity(), hand.isCbet(),
				hand.isFacedCbet(), hand.isFoldedToCbet(), hand.isFacedRiverBet(), hand.isCalledRiverBet(),
				hand.isSawFlop(), hand.isWentToShowdown(), hand.getTotalCollected(), hand.getNetProfit(),
				hand.getNetProfitInBb(), hand.getHandRank()));
	}

	@Test
	void should_have_won_the_pot_when_collected_chips() {
		assertThat(postFlopHand(true, true, "0.01").wonPot()).isTrue();
	}

	@Test
	void should_not_have_won_the_pot_without_collecting() {
		assertThat(postFlopHand(true, true, "0.00").wonPot()).isFalse();
	}

}
