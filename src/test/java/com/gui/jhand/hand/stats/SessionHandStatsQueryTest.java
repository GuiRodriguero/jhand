package com.gui.jhand.hand.stats;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.HandResultQuery;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;
import java.util.UUID;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class SessionHandStatsQueryTest extends TestBase {

	private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-00000000000a");

	@Mock
	private HandResultQuery handResultQuery;

	private SessionHandStatsQuery query;

	@Override
	public void init() {
		query = new SessionHandStatsQuery(handResultQuery);
	}

	@Test
	void should_get_stats() {
		HandResult hand = valid(HandResult.class);
		when(handResultQuery.findAllBySessionId(USER_ID, SESSION_ID)).thenReturn(List.of(hand));

		assertThat(query.getStats(USER_ID, SESSION_ID)).isEqualTo(SessionHandStats.of(List.of(SessionHand.of(hand))));
	}

	@Test
	void should_throw_resource_not_found_exception_when_session_has_no_hands() {
		when(handResultQuery.findAllBySessionId(USER_ID, SESSION_ID)).thenReturn(List.of());

		assertThatThrownBy(() -> query.getStats(USER_ID, SESSION_ID)).isInstanceOf(ResourceNotFoundException.class)
			.hasMessage("Session %s not found".formatted(SESSION_ID));
	}

}
