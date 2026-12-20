package com.gui.jhand.hand;

import com.gui.jhand.core.poker.HandRank;
import com.gui.jhand.hand.web.HandResultFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.springframework.util.StringUtils.hasText;

class HandResultSpecification {

	static Specification<HandResult> withFilters(HandResultFilter filter) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (hasText(filter.handId())) {
				predicates.add(cb.equal(root.get("handId"), filter.handId()));
			}

			if (hasText(filter.sessionId())) {
				predicates.add(cb.equal(root.get("sessionId"), filter.sessionId()));
			}

			if (filter.sessionType() != null) {
				predicates.add(cb.equal(root.get("sessionType"), filter.sessionType()));
			}

			if (hasText(filter.heroCards())) {
				Arrays.stream(filter.heroCards().trim().split("\\s+"))
					.forEach(card -> predicates.add(cb.like(root.get("heroCards").as(String.class), "%" + card + "%")));
			}

			if (hasText(filter.handRank())) {
				predicates.add(cb.equal(root.get("handRank"), HandRank.valueOf(filter.handRank())));
			}

			if (filter.position() != null) {
				predicates.add(cb.equal(root.get("position"), filter.position()));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

	static Specification<HandResult> withCriteria(HandResultCriteria criteria) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (criteria.sessionType() != null) {
				predicates.add(cb.equal(root.get("sessionType"), criteria.sessionType()));
			}

			if (criteria.from() != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("time"), criteria.from()));
			}

			if (criteria.to() != null) {
				predicates.add(cb.lessThan(root.get("time"), criteria.to()));
			}

			if (criteria.position() != null) {
				predicates.add(cb.equal(root.get("position"), criteria.position()));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

}
