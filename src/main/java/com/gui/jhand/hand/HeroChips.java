package com.gui.jhand.hand;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

import static java.math.BigDecimal.ZERO;

@Getter
@ToString
@EqualsAndHashCode
public class HeroChips {

	private BigDecimal startingStack;

	private BigDecimal invested = ZERO;

	private BigDecimal streetInvestment = ZERO;

	private BigDecimal collected = ZERO;

	void startWith(BigDecimal stack) {
		this.startingStack = stack;
	}

	void postDeadMoney(BigDecimal amount) {
		this.invested = this.invested.add(amount);
	}

	void put(BigDecimal amount) {
		this.invested = this.invested.add(amount);
		this.streetInvestment = this.streetInvestment.add(amount);
	}

	void raiseTo(BigDecimal amount) {
		this.invested = this.invested.add(amount.subtract(this.streetInvestment));
		this.streetInvestment = amount;
	}

	void takeBack(BigDecimal amount) {
		this.invested = this.invested.subtract(amount);
	}

	void collect(BigDecimal amount) {
		this.collected = this.collected.add(amount);
	}

	void newStreet() {
		this.streetInvestment = ZERO;
	}

	public BigDecimal netProfit() {
		return this.collected.subtract(this.invested);
	}

}
