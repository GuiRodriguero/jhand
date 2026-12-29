package com.gui.jhand.pokersession;

import jakarta.persistence.criteria.Predicate;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
class PokerSessionSpecification {

	static Specification<PokerSession> withFilter(UUID userId, PokerSessionFilter filter) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			predicates.add(cb.equal(root.get("userId"), userId));
			if (filter.type() != null) {
				predicates.add(cb.equal(root.get("type"), filter.type()));
			}
			if (filter.site() != null) {
				predicates.add(cb.equal(root.get("site"), filter.site()));
			}
			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

}
