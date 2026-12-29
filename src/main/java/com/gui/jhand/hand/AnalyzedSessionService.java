package com.gui.jhand.hand;

import com.gui.jhand.pokersession.PokerSession;
import com.gui.jhand.pokersession.PokerSessionService;
import com.gui.jhand.pokersession.SessionIdentity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toMap;

@Service
@AllArgsConstructor
@Transactional(rollbackFor = Exception.class)
class AnalyzedSessionService {

	private final HandResultRepository repository;

	private final PokerSessionService pokerSessionService;

	public void save(AnalyzedSession analyzed) {
		SessionIdentity identity = analyzed.identity();
		SessionCollector collector = analyzed.collector();

		PokerSession session = pokerSessionService
			.save(collector.toSession(identity, analyzed.hands().size(), null, null));
		saveHands(analyzed.hands(), session);

		UUID sessionId = session.getId();
		pokerSessionService.save(collector.toSession(identity, Math.toIntExact(repository.countBySessionId(sessionId)),
				handTime(repository.findFirstBySessionIdOrderByTimeAsc(sessionId)),
				handTime(repository.findFirstBySessionIdOrderByTimeDesc(sessionId))));
	}

	private void saveHands(List<HandResult> hands, PokerSession session) {
		List<String> handIds = hands.stream().map(HandResult::getHandId).toList();
		Map<String, UUID> storedIds = repository
			.findAllByUserIdAndSiteAndHandIdIn(session.getUserId(), session.getSite(), handIds)
			.stream()
			.collect(toMap(HandResult::getHandId, HandResult::getId));

		repository
			.saveAll(hands.stream().map(hand -> hand.storedIn(session, storedIds.get(hand.getHandId()))).toList());
	}

	private static Instant handTime(Optional<HandResult> hand) {
		return hand.map(HandResult::getTime).orElse(null);
	}

}
