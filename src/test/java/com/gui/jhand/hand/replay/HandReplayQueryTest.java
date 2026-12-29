package com.gui.jhand.hand.replay;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.HandResultQuery;
import com.gui.jhand.parser.PokerStarsParser;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static com.gui.jhand.hand.HandTemplateLoader.heroAtBB;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.mockito.Mockito.when;

class HandReplayQueryTest extends TestBase {

	@Mock
	private HandResultQuery handResultQuery;

	private HandReplayQuery query;

	@Override
	public void init() {
		query = new HandReplayQuery(handResultQuery);
	}

	@Test
	void should_replay_the_stored_raw_hand() {
		HandResult hand = Instancio.of(HandResult.class)
			.set(field(HandResult::getRawHand), heroAtBB())
			.set(field(HandResult::getBlindValue), ChipsUtils.of("60"))
			.create();
		when(handResultQuery.findByHandId(USER_ID, hand.getHandId())).thenReturn(hand);

		assertThat(query.getReplay(USER_ID, hand.getHandId()))
			.isEqualTo(HandReplay.of(hand, new PokerStarsParser().parse(heroAtBB())));
	}

}
