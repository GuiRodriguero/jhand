package com.gui.jhand.pokersession;

import com.gui.jhand.core.poker.PokerSite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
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

	@Query("""
			select new com.gui.jhand.pokersession.PlayerAccount(s.site, s.heroName, count(s), coalesce(sum(s.handCount), 0))
			from PokerSession s where s.userId = :userId
			group by s.site, s.heroName order by s.site, s.heroName""")
	List<PlayerAccount> findAllAccountsByUserId(UUID userId);

}
