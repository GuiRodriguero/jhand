package com.gui.jhand.hand;

import com.gui.jhand.action.Action;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.parser.PokerStarsParser;
import com.gui.jhand.pokersession.PokerSession;
import com.gui.jhand.pokersession.PokerSessionService;
import com.gui.jhand.pokersession.SessionIdentity;
import com.gui.jhand.pokersession.SessionType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import static com.gui.jhand.action.ActionType.DEALT_TO_HERO;
import static com.gui.jhand.pokersession.PokerSessionUtils.normalizeExternalId;
import static com.gui.jhand.pokersession.SessionType.fromFileName;
import static java.util.stream.Collectors.toMap;

@Service
@AllArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class HandImportService {

	private final HandResultBuilder builder;

	private final HandResultRepository repository;

	private final PokerSessionService pokerSessionService;

	private final PokerStarsParser parser = new PokerStarsParser();

	public void saveAllHandResultsFromFile(UUID userId, String fileContent, String fileName) {
		SessionType sessionType = fromFileName(fileName);
		List<String> rawHands = splitHands(fileContent);
		if (rawHands.isEmpty()) {
			return;
		}

		List<List<Action>> parsedHands = rawHands.stream().map(parser::parse).toList();
		String heroName = heroOf(parsedHands, fileName);
		SessionIdentity identity = new SessionIdentity(userId, parser.getSite(),
				normalizeExternalId(fileName, sessionType), heroName);
		SessionCollector sessionCollector = SessionCollector.of(sessionType, heroName);

		List<HandResult> processedHands = new ArrayList<>();
		for (int i = 0; i < rawHands.size(); i++) {
			List<Action> actions = parsedHands.get(i);
			HandResult result = builder.build(actions, rawHands.get(i), sessionType, heroName);
			processedHands.add(result);
			sessionCollector.accept(actions, result);
		}

		PokerSession session = pokerSessionService
			.save(sessionCollector.toSession(identity, processedHands.size(), null, null));
		saveHands(processedHands, session);

		UUID sessionId = session.getId();
		pokerSessionService
			.save(sessionCollector.toSession(identity, Math.toIntExact(repository.countBySessionId(sessionId)),
					handTime(repository.findFirstBySessionIdOrderByTimeAsc(sessionId)),
					handTime(repository.findFirstBySessionIdOrderByTimeDesc(sessionId))));
	}

	static String heroOf(List<List<Action>> hands, String fileName) {
		return hands.stream()
			.flatMap(List::stream)
			.filter(action -> action.getType() == DEALT_TO_HERO)
			.map(Action::getPlayerName)
			.findFirst()
			.orElseThrow(() -> new BusinessException(
					"Could not find the user's player name in the analysed game %s".formatted(fileName)));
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

	static List<String> splitHands(String fileContent) {
		return Arrays.stream(fileContent.replace("\uFEFF", "").split("(\\r?\\n){2,}"))
			.map(String::trim)
			.filter(rawHand -> !rawHand.isEmpty())
			.toList();
	}

}
