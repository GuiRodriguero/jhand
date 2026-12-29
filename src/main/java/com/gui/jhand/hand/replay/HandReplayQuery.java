package com.gui.jhand.hand.replay;

import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.HandResultQuery;
import com.gui.jhand.parser.PokerStarsParser;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class HandReplayQuery {

	private final HandResultQuery handResultQuery;

	private final PokerStarsParser parser = new PokerStarsParser();

	public HandReplay getReplay(UUID userId, String handId) {
		HandResult hand = handResultQuery.findByHandId(userId, handId);
		return HandReplay.of(hand, parser.parse(hand.getRawHand()));
	}

}
