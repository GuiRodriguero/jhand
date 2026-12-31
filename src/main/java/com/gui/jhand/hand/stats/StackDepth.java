package com.gui.jhand.hand.stats;

import java.math.BigDecimal;

public enum StackDepth {

	UNDER_12_BB, FROM_12_TO_25_BB, FROM_25_TO_40_BB, OVER_40_BB;

	private static final BigDecimal TWELVE = BigDecimal.valueOf(12);

	private static final BigDecimal TWENTY_FIVE = BigDecimal.valueOf(25);

	private static final BigDecimal FORTY = BigDecimal.valueOf(40);

	static StackDepth of(BigDecimal startingStack, BigDecimal blindValue) {
		if (startingStack.compareTo(blindValue.multiply(TWELVE)) < 0) {
			return UNDER_12_BB;
		}
		if (startingStack.compareTo(blindValue.multiply(TWENTY_FIVE)) < 0) {
			return FROM_12_TO_25_BB;
		}
		if (startingStack.compareTo(blindValue.multiply(FORTY)) < 0) {
			return FROM_25_TO_40_BB;
		}
		return OVER_40_BB;
	}

}
