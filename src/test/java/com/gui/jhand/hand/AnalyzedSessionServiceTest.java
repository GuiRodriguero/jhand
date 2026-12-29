package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.pokersession.CashPokerSession;
import com.gui.jhand.pokersession.PokerSession;
import com.gui.jhand.pokersession.PokerSessionService;
import com.gui.jhand.pokersession.SessionIdentity;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gui.jhand.hand.HandResultTemplateLoader.handWithNetProfitAt;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

class AnalyzedSessionServiceTest extends TestBase {

	@Mock
	private HandResultRepository repository;

	@Mock
	private PokerSessionService pokerSessionService;

	@Mock
	private SessionCollector collector;

	private AnalyzedSessionService service;

	@Override
	public void init() {
		service = new AnalyzedSessionService(repository, pokerSessionService);
	}

	@Test
	void should_save_the_session_then_its_hands_then_the_session_with_all_its_stored_hands() {
		Instant firstHandTime = Instant.ofEpochSecond(1771774381);
		Instant lastHandTime = firstHandTime.plusSeconds(60);
		HandResult importedBefore = handWithNetProfitAt("150.25", lastHandTime);
		HandResult newHand = handWithNetProfitAt("-50.10", firstHandTime);
		List<String> handIds = List.of(importedBefore.getHandId(), newHand.getHandId());
		UUID storedId = UUID.randomUUID();
		SessionIdentity identity = identity("session");
		PokerSession initial = valid(CashPokerSession.class);
		PokerSession stored = valid(CashPokerSession.class);
		PokerSession complete = valid(CashPokerSession.class);
		when(collector.toSession(identity, 2, null, null)).thenReturn(initial);
		when(collector.toSession(identity, 3, firstHandTime, lastHandTime)).thenReturn(complete);
		when(pokerSessionService.save(initial)).thenReturn(stored);
		when(repository.findAllByUserIdAndSiteAndHandIdIn(stored.getUserId(), stored.getSite(), handIds))
			.thenReturn(List.of(importedBefore.toBuilder().id(storedId).build()));
		when(repository.countBySessionId(stored.getId())).thenReturn(3L);
		when(repository.findFirstBySessionIdOrderByTimeAsc(stored.getId())).thenReturn(Optional.of(newHand));
		when(repository.findFirstBySessionIdOrderByTimeDesc(stored.getId())).thenReturn(Optional.of(importedBefore));

		service.save(new AnalyzedSession(identity, collector, List.of(importedBefore, newHand)));

		InOrder inOrder = inOrder(repository, pokerSessionService);
		inOrder.verify(pokerSessionService).save(initial);
		inOrder.verify(repository)
			.saveAll(List.of(importedBefore.storedIn(stored, storedId), newHand.storedIn(stored, null)));
		inOrder.verify(pokerSessionService).save(complete);
	}

}
