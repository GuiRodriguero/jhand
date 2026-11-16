package com.gui.jhand.core.utils;

import com.gui.jhand.core.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.gui.jhand.core.utils.ChipsUtils.inBb;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChipsUtilsTest {

	@Test
	void should_generate_big_decimal_from_string() {
		assertThat(ChipsUtils.of("800")).isEqualTo(new BigDecimal("800").setScale(2, HALF_UP));
	}

	@Test
	void should_generate_big_decimal_from_empty_string() {
		assertThat(ChipsUtils.of(" ")).isEqualTo(ZERO.setScale(2, HALF_UP));
	}

	@Test
	void should_generate_big_decimal_from_null_string() {
		assertThat(ChipsUtils.of(null)).isEqualTo(ZERO.setScale(2, HALF_UP));
	}

	@Test
	void should_generate_big_decimal_from_double() {
		assertThat(ChipsUtils.of(800.0)).isEqualTo(BigDecimal.valueOf(800.0).setScale(2, HALF_UP));
	}

	@Test
	void should_return_amount_in_bb() {
		assertThat(inBb(BigDecimal.valueOf(800.0), BigDecimal.valueOf(10.0)))
			.isEqualTo(BigDecimal.valueOf(80.0).setScale(2, HALF_UP));
	}

	@Test
	void should_throw_exception_when_returning_amount_in_bb_for_null_amount() {
		assertThatThrownBy(() -> inBb(null, BigDecimal.valueOf(10.0))).isInstanceOf(BusinessException.class)
			.hasMessage("Amount of chips cannot be null");
	}

}
