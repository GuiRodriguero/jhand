package com.gui.jhand.hand;

import com.gui.jhand.equity.EquityCalculator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

import static java.math.RoundingMode.HALF_UP;

@Component
@AllArgsConstructor
class AllInEvResolver {

	private final EquityCalculator equityCalculator;

	Optional<BigDecimal> heroEquity(HandState state) {
		return state.getAllInShowdown()
			.map(showdown -> equityCalculator.calculate(showdown.heroCards(), showdown.villainCards(),
					showdown.board()))
			.map(result -> BigDecimal.valueOf(result.heroEquity()).setScale(4, HALF_UP));
	}

}
