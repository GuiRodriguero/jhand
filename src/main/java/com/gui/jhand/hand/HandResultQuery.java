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

import static com.gui.jhand.hand.HandResultSpecification.withCriteria;
import static com.gui.jhand.hand.HandResultSpecification.withFilters;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class HandResultQuery {

	private static final Sort BY_TIME_AND_HAND_ID = Sort.by("time", "handId");

	private final HandResultRepository repository;

	public Page<HandResult> getHandsPaginated(HandResultFilter filter, Pageable pageable) {
		return repository.findAll(withFilters(filter), pageable);
	}

	public List<HandResult> findAllBySessionId(String sessionId) {
		return repository.findAllBySessionIdOrderByTimeAscHandIdAsc(sessionId);
	}

	public List<HandOutcome> findAllOutcomes(HandResultCriteria criteria) {
		return repository.findBy(withCriteria(criteria),
				query -> query.as(HandOutcome.class).sortBy(BY_TIME_AND_HAND_ID).all());
	}

	public HandResult findById(String handId) {
		return repository.findById(handId)
			.orElseThrow(() -> new ResourceNotFoundException("Hand %s not found".formatted(handId)));
	}

}
