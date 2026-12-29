package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.hand.web.HandResultFilter;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

class HandResultQueryTest extends TestBase {

	private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-00000000000a");

	@Mock
	private HandResultRepository repository;

	private HandResultQuery query;

	@Override
	public void init() {
		query = new HandResultQuery(repository);
	}

	@Test
	void should_get_hands_paginated() {
		HandResultFilter filter = valid(HandResultFilter.class);
		List<HandResult> validHands = List.of(valid(HandResult.class));
		Pageable pageable = Pageable.unpaged();
		Page<HandResult> page = new PageImpl<>(validHands);

		when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

		assertThat(query.getHandsPaginated(USER_ID, filter, pageable)).isEqualTo(page);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findAll(any(Specification.class), any(Pageable.class));
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_find_all_hands_of_a_session() {
		List<HandResult> hands = List.of(valid(HandResult.class));
		when(repository.findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc(USER_ID, SESSION_ID)).thenReturn(hands);

		assertThat(query.findAllBySessionId(USER_ID, SESSION_ID)).isEqualTo(hands);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc(USER_ID, SESSION_ID);
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_find_the_outcomes_of_the_hands_matching_the_criteria() {
		List<HandOutcome> outcomes = List.of(valid(HandOutcome.class));
		when(repository.findBy(any(Specification.class), any())).thenReturn(outcomes);

		assertThat(query.findAllOutcomes(USER_ID, valid(HandResultCriteria.class))).isEqualTo(outcomes);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findBy(any(Specification.class), any());
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_find_hand_by_id() {
		HandResult hand = valid(HandResult.class);
		when(repository.findFirstByUserIdAndHandIdOrderByIdAsc(USER_ID, hand.getHandId()))
			.thenReturn(Optional.of(hand));

		assertThat(query.findByHandId(USER_ID, hand.getHandId())).isEqualTo(hand);

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findFirstByUserIdAndHandIdOrderByIdAsc(USER_ID, hand.getHandId());
		inOrder.verifyNoMoreInteractions();
	}

	@Test
	void should_throw_not_found_exception_when_hand_does_not_exist() {
		when(repository.findFirstByUserIdAndHandIdOrderByIdAsc(USER_ID, "Unknown")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> query.findByHandId(USER_ID, "Unknown")).isInstanceOf(ResourceNotFoundException.class)
			.hasMessage("Hand Unknown not found");

		InOrder inOrder = inOrder(repository);
		inOrder.verify(repository).findFirstByUserIdAndHandIdOrderByIdAsc(USER_ID, "Unknown");
		inOrder.verifyNoMoreInteractions();
	}

}
