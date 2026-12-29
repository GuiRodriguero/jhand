package com.gui.jhand.hand;

import com.gui.jhand.core.exception.ResourceNotFoundException;
import com.gui.jhand.hand.web.HandResultFilter;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.gui.jhand.hand.HandResultSpecification.withCriteria;
import static com.gui.jhand.hand.HandResultSpecification.withFilters;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class HandResultQuery {

	private static final Sort BY_TIME_AND_HAND_ID = Sort.by("time", "handId");

	private final HandResultRepository repository;

	public Page<HandResult> getHandsPaginated(UUID userId, HandResultFilter filter, Pageable pageable) {
		return repository.findAll(withFilters(userId, filter), pageable);
	}

	public List<HandResult> findAllBySessionId(UUID userId, UUID sessionId) {
		return repository.findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc(userId, sessionId);
	}

	public List<HandOutcome> findAllOutcomes(UUID userId, HandResultCriteria criteria) {
		return repository.findBy(withCriteria(userId, criteria),
				query -> query.as(HandOutcome.class).sortBy(BY_TIME_AND_HAND_ID).all());
	}

	public HandResult findByHandId(UUID userId, String handId) {
		return repository.findFirstByUserIdAndHandIdOrderByIdAsc(userId, handId)
			.orElseThrow(() -> new ResourceNotFoundException("Hand %s not found".formatted(handId)));
	}

}
