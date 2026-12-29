package com.gui.jhand.pokersession;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.utils.ChipsUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;

import java.time.Instant;
import java.util.Optional;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static com.gui.jhand.pokersession.TournamentResult.UNKNOWN_FINISH_POSITION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

class PokerSessionServiceTest extends TestBase {

	@Mock
	private PokerSessionRepository repository;

	private PokerSessionService service;

	@Override
	public void init() {
		service = new PokerSessionService(repository);
	}

	@Test
	void should_save_poker_session() {
		PokerSession session = valid(TournamentPokerSession.class);
		when(repository.findByUserIdAndExternalId(session.getUserId(), session.getExternalId()))
			.thenReturn(Optional.empty());
		when(repository.save(session)).thenReturn(session);

		assertThat(service.save(session)).isEqualTo(session);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).lockUntilTransactionEnds(session.getUserId() + session.getExternalId());
		inOrder.verify(repository).findByUserIdAndExternalId(session.getUserId(), session.getExternalId());
		inOrder.verify(repository).save(session);
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_merge_with_the_stored_session_of_the_same_tournament() {
		Instant start = Instant.ofEpochSecond(1771774381);
		TournamentPokerSession stored = TournamentPokerSession.of(identity("T1"), 80, start.plusSeconds(3600),
				start.plusSeconds(7200), new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(3.70), 2, true));
		TournamentPokerSession imported = TournamentPokerSession.of(identity("T1"), 120, start, start.plusSeconds(7200),
				new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(0), UNKNOWN_FINISH_POSITION, true));
		TournamentPokerSession merged = TournamentPokerSession.of(identity("T1"), 120, start, start.plusSeconds(7200),
				new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(3.70), 2, true));
		when(repository.findByUserIdAndExternalId(imported.getUserId(), "T1")).thenReturn(Optional.of(stored));
		when(repository.save(any(PokerSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

		assertThat(service.save(imported)).isEqualTo(merged);
	}

}
