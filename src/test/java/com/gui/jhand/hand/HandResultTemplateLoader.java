package com.gui.jhand.hand;

import com.gui.jhand.core.utils.ChipsUtils;
import org.instancio.Instancio;

import java.math.BigDecimal;
import java.time.Instant;

import static org.instancio.Select.field;

public class HandResultTemplateLoader {

	public static HandResult valid(BigDecimal blindValue) {
		return Instancio.of(HandResult.class).set(field(HandResult::getBlindValue), blindValue).create();
	}

	public static HandResult handWithNetProfitAt(String netProfit, Instant time) {
		return Instancio.of(HandResult.class)
			.set(field(HandResult::getNetProfit), ChipsUtils.of(netProfit))
			.set(field(HandResult::getTime), time)
			.set(field(HandResult::getBlindValue), ChipsUtils.of("0.02"))
			.create();
	}

}
