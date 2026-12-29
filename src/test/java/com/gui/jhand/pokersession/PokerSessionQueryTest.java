package com.gui.jhand.pokersession;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.HERO_NAME;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionType.CASH_GAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

class PokerSessionQueryTest extends TestBase {

	private static final UUID UNKNOWN_ID = UUID.fromString("00000000-0000-0000-0000-00000000dead");

	@Mock
	private PokerSessionRepository repository;

	private PokerSessionQuery query;

	private Pageable pageable;

	private Page<PokerSession> page;

	@Override
	public void init() {
		query = new PokerSessionQuery(repository);
		pageable = PageRequest.of(0, 20);
		page = new PageImpl<>(List.of(valid(TournamentPokerSession.class)), pageable, 1);
	}

	@Test
	void should_find_all_sessions_when_type_is_absent() {
		when(repository.findAllByUserId(USER_ID, pageable)).thenReturn(page);

		assertThat(query.findAllSessions(USER_ID, null, pageable)).isEqualTo(page);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findAllByUserId(USER_ID, pageable);
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_find_the_player_accounts_of_the_user() {
		List<PlayerAccount> accounts = List.of(new PlayerAccount(POKERSTARS, HERO_NAME, 3L, 120L));
		when(repository.findAllAccountsByUserId(USER_ID)).thenReturn(accounts);

		assertThat(query.findAllAccounts(USER_ID)).isEqualTo(accounts);
	}

	@Test
	void should_find_sessions_by_type() {
		page = new PageImpl<>(List.of(valid(CashPokerSession.class)), pageable, 1);
		when(repository.findAllByUserIdAndType(USER_ID, CASH_GAME, pageable)).thenReturn(page);

		assertThat(query.findAllSessions(USER_ID, CASH_GAME, pageable)).isEqualTo(page);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findAllByUserIdAndType(USER_ID, CASH_GAME, pageable);
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_find_session_by_id() {
		PokerSession session = valid(TournamentPokerSession.class);
		when(repository.findByUserIdAndId(USER_ID, session.getId())).thenReturn(Optional.of(session));

		assertThat(query.findById(USER_ID, session.getId())).isEqualTo(session);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findByUserIdAndId(USER_ID, session.getId());
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_throw_not_found_exception_when_session_does_not_exist() {
		when(repository.findByUserIdAndId(USER_ID, UNKNOWN_ID)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> query.findById(USER_ID, UNKNOWN_ID)).isInstanceOf(ResourceNotFoundException.class)
			.hasMessage("Session %s not found".formatted(UNKNOWN_ID));

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findByUserIdAndId(USER_ID, UNKNOWN_ID);
		inOrder.verifyNoMoreInteractions();
	}

}
