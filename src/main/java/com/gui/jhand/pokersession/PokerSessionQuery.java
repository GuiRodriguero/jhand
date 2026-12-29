package com.gui.jhand.pokersession;

import com.gui.jhand.core.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.gui.jhand.pokersession.PokerSessionSpecification.withFilter;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class PokerSessionQuery {

	private final PokerSessionRepository repository;

	public Page<PokerSession> findAllSessions(UUID userId, PokerSessionFilter filter, Pageable pageable) {
		return repository.findAll(withFilter(userId, filter), pageable);
	}

	public List<PlayerAccount> findAllAccounts(UUID userId) {
		return repository.findAllAccountsByUserId(userId);
	}

	public PokerSession findById(UUID userId, UUID sessionId) {
		return repository.findByUserIdAndId(userId, sessionId)
			.orElseThrow(() -> new ResourceNotFoundException("Session %s not found".formatted(sessionId)));
	}

}
