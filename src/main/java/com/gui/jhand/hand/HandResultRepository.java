package com.gui.jhand.hand;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

interface HandResultRepository extends JpaRepository<HandResult, String>, JpaSpecificationExecutor<HandResult> {

	List<HandResult> findAllBySessionIdOrderByTimeAscHandIdAsc(String sessionId);

	long countBySessionId(String sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeAsc(String sessionId);

	Optional<HandResult> findFirstBySessionIdOrderByTimeDesc(String sessionId);

}
