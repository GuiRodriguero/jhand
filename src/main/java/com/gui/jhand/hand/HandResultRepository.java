package com.gui.jhand.hand;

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
	Optional<HandResult> findByUserIdAndHandId(UUID userId, String handId);

	List<HandResult> findAllByUserIdAndHandIdIn(UUID userId, Collection<String> handIds);

	List<HandResult> findAllByUserIdAndSessionIdOrderByTimeAscHandIdAsc(UUID userId, UUID sessionId);

	long countBySessionId(UUID sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeAsc(UUID sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeDesc(UUID sessionId);

}
