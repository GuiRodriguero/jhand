package com.gui.jhand.hand.replay;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionStreet;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.core.poker.Board;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.hand.HandResult;
import com.gui.jhand.hand.Position;
import com.gui.jhand.hand.replay.HandReplay.Result;
import com.gui.jhand.hand.replay.HandReplay.Seat;
import com.gui.jhand.hand.replay.HandReplay.Step;
import com.gui.jhand.hand.replay.HandReplay.Street;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static com.gui.jhand.action.ActionStreet.*;
import static com.gui.jhand.action.ActionType.*;
import static com.gui.jhand.core.poker.PocketCards.fromHandHistory;
import static com.gui.jhand.hand.Position.*;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class ReplayStateTest extends TestBase {

	private static final BigDecimal BLIND_VALUE = ChipsUtils.of("20");

	private static final Action HERO_SEAT = seat(1, "hero", "1000");

	private static final Action VILLAIN_SEAT = seat(2, "villain", "1000");

	private static final Action HERO_SUMMARY = info(SEAT_HAND_RESULT, "hero", "folded before Flop");

	private static final Action HERO_POSITION = info(SUMMARY_POSITION, "hero", "BB");

	private static final Action VILLAIN_SUMMARY = info(SEAT_HAND_RESULT, "villain", "collected (40)");

	private static final Action VILLAIN_POSITION = info(SUMMARY_POSITION, "villain", "BTN");

	private static final Action SMALL_BLIND = action(POST_SMALL_BLIND, PRE_FLOP, "villain", "10");

	private static final Action BIG_BLIND = action(POST_BIG_BLIND, PRE_FLOP, "hero", "20");

	private HandResult hand;

	@Override
	public void init() {
		hand = valid(HandResult.class);
	}

	@Test
	void should_copy_the_hand_header_and_read_the_table() {
		HandReplay replay = replay(info(TABLE_SIZE, PRE_FLOP, "6"), info(BUTTON_SEAT, PRE_FLOP, "3"));

		assertThat(replay)
			.extracting(HandReplay::handId, HandReplay::sessionId, HandReplay::sessionExternalId,
					HandReplay::sessionType, HandReplay::time, HandReplay::blindValue, HandReplay::maxSeats,
					HandReplay::buttonSeat)
			.containsExactly(hand.getHandId(), hand.getSession().getId(), hand.getSession().getExternalId(),
					hand.getSessionType(), hand.getTime(), BLIND_VALUE, 6, 3);
	}

	@Test
	void should_list_the_seats_in_order_with_the_hero_cards() {
		HandReplay replay = replay(VILLAIN_SEAT, HERO_SEAT,
				Action.of(DEALT_TO_HERO, PRE_FLOP, "hero", "Kc Kd", ZERO, "Dealt to hero [Kc Kd]"), HERO_SUMMARY,
				HERO_POSITION, VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(replay.seats()).containsExactly(
				new Seat(1, "hero", BB, chips("1000"), chips("50.00"), fromHandHistory("Kc Kd"), true, true),
				new Seat(2, "villain", BTN, chips("1000"), chips("50.00"), null, false, true));
	}

	@Test
	void should_keep_a_player_without_summary_line_seated_but_out_of_the_hand() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, seat(3, "sitter", "500"), HERO_SUMMARY, HERO_POSITION,
				VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(replay.seats())
			.contains(new Seat(3, "sitter", null, chips("500"), chips("25.00"), null, false, false));
		assertThat(replay.results()).extracting(Result::playerName).containsExactly("hero", "villain");
	}

	@Test
	void should_infer_the_position_of_a_player_without_blind_or_button_from_the_summary_order() {
		HandReplay replay = replay(seat(1, "utg", "1000"), info(SEAT_HAND_RESULT, "utg", "folded before Flop"),
				info(SEAT_HAND_RESULT, "btn", "folded before Flop"), info(SUMMARY_POSITION, "btn", "BTN"),
				info(SEAT_HAND_RESULT, "sb", "folded before Flop"), info(SUMMARY_POSITION, "sb", "SB"),
				info(SEAT_HAND_RESULT, "bb", "collected (30)"), info(SUMMARY_POSITION, "bb", "BB"));

		assertThat(replay.seats()).extracting(Seat::position).containsExactly(UTG);
	}

	@Test
	void should_add_blinds_and_calls_to_the_pot_and_take_them_from_the_stack() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_CALL, PRE_FLOP, "villain", "10"), HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION);

		assertThat(replay.streets().getFirst().actions()).containsExactly(
				step("villain", BTN, POST_SMALL_BLIND, "10", "0.50", "10", "990"),
				step("hero", BB, POST_BIG_BLIND, "20", "1.00", "30", "980"),
				step("villain", BTN, ACTION_CALL, "10", "0.50", "40", "980"));
	}

	@Test
	void should_charge_a_raise_only_over_the_street_investment_leaving_the_ante_out() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, action(POST_ANTE, PRE_FLOP, "villain", "5"),
				action(POST_ANTE, PRE_FLOP, "hero", "5"), SMALL_BLIND, BIG_BLIND,
				action(ACTION_RAISE, PRE_FLOP, "villain", "60"), HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION);

		assertThat(replay.streets().getFirst().actions()).last()
			.isEqualTo(step("villain", BTN, ACTION_RAISE, "60", "3.00", "90", "935"));
	}

	@Test
	void should_record_folds_and_checks_without_moving_chips() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_CALL, PRE_FLOP, "villain", "10"), action(ACTION_CHECK, PRE_FLOP, "hero", null),
				HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(replay.streets().getFirst().actions()).last()
			.isEqualTo(new Step("hero", BB, ACTION_CHECK, ZERO, chips("0.00"), false, chips("40"), chips("980")));
	}

	@Test
	void should_give_an_uncalled_bet_back_to_the_stack_and_take_it_from_the_pot() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_RAISE, PRE_FLOP, "villain", "60"), action(ACTION_FOLD, PRE_FLOP, "hero", null),
				action(UNCALLED_BET_RETURNED, PRE_FLOP, "villain", "40"), HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION);

		assertThat(replay.streets().getFirst().actions()).last()
			.isEqualTo(step("villain", BTN, UNCALLED_BET_RETURNED, "40", "2.00", "40", "980"));
	}

	@Test
	void should_open_each_street_with_the_cumulative_board_and_a_fresh_street_investment() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_CALL, PRE_FLOP, "villain", "10"), info(FLOP_CARDS, FLOP, "Ks 7d 2c"),
				info(TURN_CARDS, TURN, "5h"), action(ACTION_BET, TURN, "hero", "20"),
				action(ACTION_RAISE, TURN, "villain", "60"), HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION);

		assertThat(replay.streets()).extracting(Street::street).containsExactly(PRE_FLOP, FLOP, TURN);
		assertThat(replay.streets().get(1)).isEqualTo(
				new Street(FLOP, Board.fromString("Ks 7d 2c"), Board.fromString("Ks 7d 2c"), chips("40"), List.of()));
		assertThat(replay.streets().get(2))
			.isEqualTo(new Street(TURN, Board.fromString("5h"), Board.fromString("Ks 7d 2c 5h"), chips("40"),
					List.of(step("hero", BB, ACTION_BET, "20", "1.00", "60", "960"),
							step("villain", BTN, ACTION_RAISE, "60", "3.00", "120", "920"))));
	}

	@Test
	void should_flag_an_all_in_action() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				Action.of(ACTION_RAISE, PRE_FLOP, "villain", "raises 980 to 1000", chips("1000"),
						"villain: raises 980 to 1000 and is all-in"),
				HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(replay.streets().getFirst().actions()).last().extracting(Step::allIn).isEqualTo(true);
	}

	@Test
	void should_compute_each_result_from_the_final_stack_and_the_collected_pots() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_CALL, PRE_FLOP, "villain", "10"), action(COLLECTED_POT, SHOWDOWN, "villain", "40"),
				HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(replay.results()).containsExactly(
				new Result("hero", BB, chips("0"), chips("-20"), chips("-1.00"), null),
				new Result("villain", BTN, chips("40"), chips("20"), chips("1.00"), null));
	}

	@Test
	void should_read_the_mucked_cards_of_a_villain_from_the_summary() {
		HandReplay replay = replay(HERO_SEAT, VILLAIN_SEAT, HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION, info(SUMMARY_CARDS, "villain", "7c Td"));

		assertThat(replay.results()).last().extracting(Result::cards).isEqualTo(fromHandHistory("7c Td"));
	}

	@Test
	void should_ignore_the_actions_that_do_not_change_the_replay() {
		HandReplay actionsReplay = replay(HERO_SEAT, VILLAIN_SEAT, SMALL_BLIND, BIG_BLIND,
				action(ACTION_CALL, PRE_FLOP, "villain", "10"), HERO_SUMMARY, HERO_POSITION, VILLAIN_SUMMARY,
				VILLAIN_POSITION);
		HandReplay ignoredActionsReplay = replay(info(HEADER, PRE_FLOP, "259859224424"), HERO_SEAT, VILLAIN_SEAT,
				SMALL_BLIND, BIG_BLIND, action(ACTION_CALL, PRE_FLOP, "villain", "10"),
				action(CARDS_SHOWN, SHOWDOWN, "villain", null), action(CARDS_MUCKED, SHOWDOWN, "hero", null),
				action(TOTAL_POT, SUMMARY, null, "40"), info(BOARD, SUMMARY, "Ks 7d 2c"), HERO_SUMMARY, HERO_POSITION,
				VILLAIN_SUMMARY, VILLAIN_POSITION);

		assertThat(ignoredActionsReplay).isEqualTo(actionsReplay);
	}

	private HandReplay replay(Action... actions) {
		List<Action> actionsList = List.of(actions);
		ReplayState state = ReplayState.of(actionsList, BLIND_VALUE);
		actionsList.forEach(state::accept);
		return state.toReplay(hand);
	}

	private static Action seat(int seat, String player, String stack) {
		return Action.of(SEAT_INFO, PRE_FLOP, player, String.valueOf(seat), chips(stack),
				"Seat %d: %s (%s in chips)".formatted(seat, player, stack));
	}

	private static Action info(ActionType type, String player, String mainInformation) {
		return Action.of(type, SUMMARY, player, mainInformation, ZERO, "%s %s".formatted(player, mainInformation));
	}

	private static Action info(ActionType type, ActionStreet street, String mainInformation) {
		return Action.of(type, street, null, mainInformation, ZERO, "%s %s".formatted(type, mainInformation));
	}

	private static Action action(ActionType type, ActionStreet street, String player, String value) {
		BigDecimal amount = value == null ? ZERO : chips(value);
		return Action.of(type, street, player, value, amount, "%s: %s %s".formatted(player, type, value));
	}

	private static Step step(String player, Position position, ActionType type, String amount, String amountInBb,
			String potAfter, String stackAfter) {
		return new Step(player, position, type, chips(amount), chips(amountInBb), false, chips(potAfter),
				chips(stackAfter));
	}

	private static BigDecimal chips(String amount) {
		return ChipsUtils.of(amount);
	}

}
