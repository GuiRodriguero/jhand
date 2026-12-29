package com.gui.jhand.action;

import org.instancio.Instancio;

import static com.gui.jhand.action.ActionType.*;
import static org.instancio.Select.field;

public class ActionTemplateLoader {

	public static Action validGui() {
		return Instancio.of(Action.class).set(field(Action::getPlayerName), "GuiRodri2013").create();
	}

	public static Action validBoard() {
		return Instancio.of(Action.class).set(field(Action::getMainInformation), "Th Jh Qh Kh Ah").create();
	}

	public static Action validGuiCall() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), ACTION_CALL)
			.create();
	}

	public static Action validGuiPostSmallBlind() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), POST_SMALL_BLIND)
			.create();
	}

	public static Action validGuiPostBigBlind() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), POST_BIG_BLIND)
			.create();
	}

	public static Action validGuiRaise() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), ACTION_RAISE)
			.create();
	}

	public static Action validGuiSeatResult() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), SEAT_HAND_RESULT)
			.create();
	}

	public static Action validGuiSummaryPosition(String position) {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), SUMMARY_POSITION)
			.set(field(Action::getMainInformation), position)
			.create();
	}

	public static Action validGuiSummaryCards() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), SUMMARY_CARDS)
			.set(field(Action::getMainInformation), "Ah Qc")
			.create();
	}

	public static Action validGuiDealtToHero() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), DEALT_TO_HERO)
			.set(field(Action::getRawLine), "Dealt to GuiRodri2013 [Ah Qc]")
			.set(field(Action::getMainInformation), "Ah Qc")
			.create();
	}

	public static Action validGuiSeatInfo() {
		return Instancio.of(Action.class)
			.set(field(Action::getPlayerName), "GuiRodri2013")
			.set(field(Action::getType), SEAT_INFO)
			.create();
	}

	public static Action validNow() {
		return Instancio.of(Action.class).set(field(Action::getMainInformation), "2026-02-24T23:11:16Z").create();
	}

}
