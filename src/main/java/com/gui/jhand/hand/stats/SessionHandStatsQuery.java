package com.gui.jhand.hand.stats;

import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.HandResultQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class SessionHandStatsQuery {

	private final HandResultQuery handResultQuery;

	public SessionHandStats getStats(UUID userId, UUID sessionId) {
		List<HandResult> hands = handResultQuery.findAllBySessionId(userId, sessionId);

		if (hands.isEmpty()) {
			throw new ResourceNotFoundException("Session %s not found".formatted(sessionId));
		}

		return SessionHandStats.of(hands.stream().map(SessionHand::of).toList());
	}

}
