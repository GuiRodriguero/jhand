package com.gui.jhand.action.handler;

import com.gui.jhand.TestBase;
import com.gui.jhand.action.Action;
import com.gui.jhand.action.ActionType;
import com.gui.jhand.hand.HandState;
import org.junit.jupiter.api.Test;

import static com.gui.jhand.action.ActionStreet.FLOP;
import static com.gui.jhand.action.ActionStreet.PRE_FLOP;
import static com.gui.jhand.action.ActionType.*;
import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;

class PreFlopActionHandlerTest extends TestBase {

	private static final String HERO = "GuiRodri2013";

	private PreFlopActionHandler handler;

	private HandState state;

	@Override
	public void init() {
		handler = new PreFlopActionHandler();
		state = new HandState(HERO, "My Session");
	}

	@Test
	void should_get_supported_types() {
		assertThat(handler.getSupportedTypes()).containsExactly(ACTION_CALL, ACTION_RAISE, ACTION_FOLD);
	}

	@Test
	void should_ignore_actions_after_pre_flop() {
		state.updateCurrentStreet(FLOP);

		play("villain1", ACTION_RAISE);

		assertThat(state.getPreFlopRaiseCount()).isZero();
	}

	@Test
	void should_record_open_raise_in_unopened_pot() {
		play("villain1", ACTION_FOLD);
		play(HERO, ACTION_RAISE);

		assertThat(state.isHeroFirstInPot()).isTrue();
		assertThat(state.isHeroOpenRaised()).isTrue();
		assertThat(state.getPreFlopOpener()).isEqualTo(HERO);
		assertThat(state.isThreeBetOpportunity()).isFalse();
	}

	@Test
	void should_not_be_first_in_pot_after_a_limp() {
		play("villain1", ACTION_CALL);
		play(HERO, ACTION_RAISE);

		assertThat(state.isHeroFirstInPot()).isFalse();
		assertThat(state.isHeroOpenRaised()).isFalse();
	}

	@Test
	void should_record_three_bet_against_a_lone_open_raise() {
		play("villain1", ACTION_RAISE);
		play(HERO, ACTION_RAISE);

		assertThat(state.isThreeBetOpportunity()).isTrue();
		assertThat(state.isThreeBet()).isTrue();
		assertThat(state.isHeroFacedLoneOpenRaise()).isTrue();
		assertThat(state.isHeroFoldedToLoneOpenRaise()).isFalse();
		assertThat(state.getPreFlopRaiseCount()).isEqualTo(2);
	}

	@Test
	void should_record_fold_to_a_lone_open_raise() {
		play("villain1", ACTION_RAISE);
		play(HERO, ACTION_FOLD);

		assertThat(state.isThreeBetOpportunity()).isTrue();
		assertThat(state.isThreeBet()).isFalse();
		assertThat(state.isHeroFacedLoneOpenRaise()).isTrue();
		assertThat(state.isHeroFoldedToLoneOpenRaise()).isTrue();
	}

	@Test
	void should_not_face_a_lone_open_raise_when_someone_called_it() {
		play("villain1", ACTION_RAISE);
		play("villain2", ACTION_CALL);
		play(HERO, ACTION_FOLD);

		assertThat(state.isThreeBetOpportunity()).isTrue();
		assertThat(state.isHeroFacedLoneOpenRaise()).isFalse();
	}

	@Test
	void should_not_face_a_lone_open_raise_when_the_pot_was_limped() {
		play("villain1", ACTION_CALL);
		play("villain2", ACTION_RAISE);
		play(HERO, ACTION_FOLD);

		assertThat(state.isThreeBetOpportunity()).isTrue();
		assertThat(state.isHeroFacedLoneOpenRaise()).isFalse();
	}

	@Test
	void should_record_fold_to_three_bet_after_opening() {
		play(HERO, ACTION_RAISE);
		play("villain1", ACTION_RAISE);
		play(HERO, ACTION_FOLD);

		assertThat(state.isFacedThreeBet()).isTrue();
		assertThat(state.isFoldedToThreeBet()).isTrue();
	}

	@Test
	void should_record_call_of_three_bet_after_opening() {
		play(HERO, ACTION_RAISE);
		play("villain1", ACTION_RAISE);
		play(HERO, ACTION_CALL);

		assertThat(state.isFacedThreeBet()).isTrue();
		assertThat(state.isFoldedToThreeBet()).isFalse();
	}

	@Test
	void should_not_face_three_bet_when_hero_did_not_open() {
		play("villain1", ACTION_RAISE);
		play(HERO, ACTION_CALL);
		play("villain2", ACTION_RAISE);
		play(HERO, ACTION_FOLD);

		assertThat(state.isFacedThreeBet()).isFalse();
	}

	private void play(String playerName, ActionType type) {
		handler.handle(Action.of(type, PRE_FLOP, playerName, null, ZERO, null), state);
	}

}
