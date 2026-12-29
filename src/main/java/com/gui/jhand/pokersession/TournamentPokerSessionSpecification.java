package com.gui.jhand.pokersession;

import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
class TournamentPokerSessionSpecification {

	static Specification<TournamentPokerSession> withCriteria(UUID userId, TournamentResultsCriteria criteria) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			predicates.add(cb.equal(root.get("userId"), userId));
			predicates.add(cb.equal(root.get("realMoney"), criteria.realMoney()));

			if (criteria.from() != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), criteria.from()));
			}

			if (criteria.to() != null) {
				predicates.add(cb.lessThan(root.get("startTime"), criteria.to()));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

}
