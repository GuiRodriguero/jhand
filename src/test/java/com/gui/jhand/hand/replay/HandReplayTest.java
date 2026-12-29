package com.gui.jhand.hand.replay;

import com.gui.jhand.action.ActionType;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.replay.HandReplay.*;
import com.gui.jhand.parser.PokerStarsParser;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.gui.jhand.action.ActionStreet.*;
import static com.gui.jhand.action.ActionType.*;
import static com.gui.jhand.core.poker.PocketCards.fromHandHistory;
import static com.gui.jhand.hand.HandResultTemplateLoader.valid;
import static com.gui.jhand.hand.HandTemplateLoader.*;
import static com.gui.jhand.hand.Position.*;
import static org.assertj.core.api.Assertions.assertThat;

class HandReplayTest {

	private static final String HERO = "GuiRodri2013";

	private final PokerStarsParser parser = new PokerStarsParser();

	@Test
	void should_replay_every_street_of_the_hand() {
		HandResult hand = valid(chips("60"));

		HandReplay replay = HandReplay.of(hand, parser.parse(heroAtBB()));

		assertThat(replay).isEqualTo(new HandReplay(hand.getHandId(), hand.getSession().getId(),
				hand.getSession().getExternalId(), hand.getSessionType(), hand.getTime(), ChipsUtils.of("60"), 4, 2,
				List.of(new Seat(1, HERO, BB, chips("2870"), chips("47.83"), fromHandHistory("9c 2c"), true, true),
						new Seat(2, "villain1", BTN, chips("1130"), chips("18.83"), null, false, true)),
				List.of(new Street(PRE_FLOP, null, null, chips("0"),
						List.of(step("villain1", BTN, POST_SMALL_BLIND, "30", "0.50", "30", "1100"),
								step(HERO, BB, POST_BIG_BLIND, "60", "1.00", "90", "2810"),
								step("villain1", BTN, ACTION_CALL, "30", "0.50", "120", "1070"),
								check(HERO, BB, "120", "2810"))),
						new Street(FLOP, Board.fromString("Qc 6c 6h"), Board.fromString("Qc 6c 6h"), chips("120"),
								List.of(check(HERO, BB, "120", "2810"), check("villain1", BTN, "120", "1070"))),
						new Street(TURN, Board.fromString("Th"), Board.fromString("Qc 6c 6h Th"), chips("120"),
								List.of(check(HERO, BB, "120", "2810"), check("villain1", BTN, "120", "1070"))),
						new Street(RIVER, Board.fromString("7c"), Board.fromString("Qc 6c 6h Th 7c"), chips("120"),
								List.of(step(HERO, BB, ACTION_BET, "120", "2.00", "240", "2690"),
										new Step("villain1", BTN, ACTION_FOLD, BigDecimal.ZERO, chips("0.00"), false,
												chips("240"), chips("1070")),
										step(HERO, BB, UNCALLED_BET_RETURNED, "120", "2.00", "120", "2810")))),
				List.of(new Result(HERO, BB, chips("120"), chips("60"), chips("1.00"), fromHandHistory("9c 2c")),
						new Result("villain1", BTN, chips("0"), chips("-60"), chips("-1.00"), null)),
				new HeroSummary(hand.getPotType(), hand.getTotalPot(), hand.getStartingStack(), hand.getTotalInvested(),
						hand.getHandRank(), hand.getAllInEquity(), hand.getAllInEvNetProfit(), hand.isVpip(),
						hand.isPfr(), hand.isThreeBet(), hand.isFoldedToThreeBet(), hand.isStealAttempt(),
						hand.isFoldedToSteal(), hand.isWentToShowdown())));
	}

	@Test
	void should_charge_only_the_raise_increment_over_the_street_investment() {
		HandReplay replay = HandReplay.of(valid(chips("150")), parser.parse(heroAtSB()));

		assertThat(replay.streets().getFirst().actions()).containsSubsequence(
				step(HERO, SB, ACTION_RAISE, "450", "3.00", "675", "823"),
				new Step("villain3", BB, ACTION_CALL, chips("187"), chips("1.25"), true, chips("862"), chips("0")),
				step(HERO, SB, UNCALLED_BET_RETURNED, "113", "0.75", "749", "936"));
	}

	@Test
	void should_split_side_pots_into_each_player_result() {
		HandReplay replay = HandReplay.of(valid(chips("20")), parser.parse(validWithSidePot()));

		assertThat(replay.results()).containsExactly(
				new Result("villain1", MP, chips("0"), chips("-3"), chips("-0.15"), null),
				new Result("villain2", CO, chips("0"), chips("-3"), chips("-0.15"), null),
				new Result("villain3", BTN, chips("0"), chips("-3"), chips("-0.15"), null),
				new Result("villain4", SB, chips("0"), chips("-13"), chips("-0.65"), null),
				new Result("villain5", BB, chips("2224"), chips("750"), chips("37.50"), fromHandHistory("As Ah")),
				new Result(HERO, UTG, chips("2263"), chips("769"), chips("38.45"), fromHandHistory("Ad Ac")),
				new Result("villain6", MP, chips("0"), chips("-1494"), chips("-74.70"), fromHandHistory("Qd Kh")),
				new Result("villain7", MP, chips("0"), chips("-3"), chips("-0.15"), null));
	}

	@Test
	void should_show_mucked_cards_from_the_summary() {
		HandReplay replay = HandReplay.of(valid(chips("350")), parser.parse(villainMucksAtShowdown()));

		assertThat(replay.results()).filteredOn(result -> result.playerName().equals("villain8"))
			.extracting(Result::cards)
			.containsExactly(fromHandHistory("7c Td"));
	}

	@Test
	void should_keep_a_player_sitting_out_at_the_table_without_dealing_in() {
		HandReplay replay = HandReplay.of(valid(chips("0.02")), parser.parse(cashWithPlayerSittingOut()));

		assertThat(replay.seats()).extracting(Seat::seat).containsExactly(1, 2, 3, 4, 5, 6);
		assertThat(replay.seats())
			.contains(new Seat(4, "villain6", null, chips("1.60"), chips("80.00"), null, false, false));
		assertThat(replay.results()).extracting(Result::playerName)
			.containsExactly("villain1", "villain2", "villain3", HERO, "villain5");
	}

	private static Step step(String player, Position position, ActionType type, String amount, String amountInBb,
			String potAfter, String stackAfter) {
		return new Step(player, position, type, chips(amount), chips(amountInBb), false, chips(potAfter),
				chips(stackAfter));
	}

	private static Step check(String player, Position position, String potAfter, String stackAfter) {
		return new Step(player, position, ACTION_CHECK, BigDecimal.ZERO, chips("0.00"), false, chips(potAfter),
				chips(stackAfter));
	}

	private static BigDecimal chips(String amount) {
		return ChipsUtils.of(amount);
	}

}
