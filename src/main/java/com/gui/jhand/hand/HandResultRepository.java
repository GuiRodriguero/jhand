package com.gui.jhand.hand;

import com.gui.jhand.core.poker.PokerSite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface HandResultRepository extends JpaRepository<HandResult, UUID>, JpaSpecificationExecutor<HandResult> {

	@Override
	@EntityGraph(attributePaths = "session")
	Page<HandResult> findAll(Specification<HandResult> specification, Pageable pageable);

	@EntityGraph(attributePaths = "session")
	Optional<HandResult> findFirstByUserIdAndHandIdOrderByIdAsc(UUID userId, String handId);

	List<HandResult> findAllByUserIdAndSiteAndHandIdIn(UUID userId, PokerSite site, Collection<String> handIds);

	List<HandResult> findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc(UUID userId, UUID sessionId);

	long countBySessionId(UUID sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeAsc(UUID sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeDesc(UUID sessionId);

}
