package com.gui.jhand.pokersession;

import com.gui.jhand.core.poker.PokerSite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

interface PokerSessionRepository extends JpaRepository<PokerSession, UUID> {

	@Query(value = "select 1 from pg_advisory_xact_lock(hashtextextended(:key, 0))", nativeQuery = true)
	Integer lockUntilTransactionEnds(String key);

	Page<PokerSession> findAllByUserId(UUID userId, Pageable pageable);

	Page<PokerSession> findAllByUserIdAndType(UUID userId, SessionType type, Pageable pageable);

	Optional<PokerSession> findByUserIdAndId(UUID userId, UUID id);

	Optional<PokerSession> findByUserIdAndSiteAndExternalId(UUID userId, PokerSite site, String externalId);

	Optional<PokerSession> findFirstByUserIdAndSiteAndHeroNameNot(UUID userId, PokerSite site, String heroName);

}
