package com.gui.jhand.hand;

import com.gui.jhand.TestBase;
import com.gui.jhand.core.exception.BusinessException;
import com.gui.jhand.core.utils.ChipsUtils;
import com.gui.jhand.pokersession.CashPokerSession;
import com.gui.jhand.pokersession.TournamentPokerSession;
import com.gui.jhand.pokersession.TournamentResult;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock;

import java.time.Instant;

import static com.gui.jhand.hand.HandResultTemplateLoader.handWithNetProfitAt;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.identity;
import static com.gui.jhand.pokersession.SessionType.TOURNAMENT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class HandHistoryAnalyzerTest extends TestBase {

	private static final String FILE_NAME = "HH20260224 T3978149677 No Limit Hold'em $0.90 + $0.10.txt";

	private static final String SESSION_ID = "T3978149677 No Limit Hold'em $0.90 + $0.10";

	private static final Instant TIME = Instant.ofEpochSecond(1771774381);

	@Mock
	private HandResultBuilder builder;

	private HandHistoryAnalyzer analyzer;

	private String rawHands;

	@Override
	public void init() {
		analyzer = new HandHistoryAnalyzer(builder);
		rawHands = HandTemplateLoader.heroAtBtn().concat("\n\n\n").concat(HandTemplateLoader.heroAtSB());
	}

	@Test
	void should_build_every_hand_of_the_file() {
		HandResult firstHand = handWithNetProfitAt("150.25", TIME);
		HandResult secondHand = handWithNetProfitAt("-50.10", TIME.plusSeconds(60));
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(firstHand, secondHand);

		AnalyzedSession analyzed = analyzer.analyze(USER_ID, rawHands, FILE_NAME).orElseThrow();

		assertThat(analyzed.identity()).isEqualTo(identity(SESSION_ID));
		assertThat(analyzed.hands()).containsExactly(firstHand, secondHand);
		InOrder inOrder = inOrder(builder);
		inOrder.verify(builder)
			.build(anyList(), eq(HandTemplateLoader.heroAtBtn().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
		inOrder.verify(builder)
			.build(anyList(), eq(HandTemplateLoader.heroAtSB().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
	}

	@Test
	void should_collect_the_tournament_result() {
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(handWithNetProfitAt("100.00", TIME));

		AnalyzedSession analyzed = analyzer.analyze(USER_ID, HandTemplateLoader.heroWinsTournament(), FILE_NAME)
			.orElseThrow();

		assertThat(analyzed.collector().toSession(analyzed.identity(), 1, TIME, TIME))
			.isEqualTo(TournamentPokerSession.of(identity(SESSION_ID), 1, TIME, TIME,
					new TournamentResult(ChipsUtils.of(0.50), ChipsUtils.of(5.67), 1, true)));
	}

	@Test
	void should_collect_the_sum_of_the_cash_hands_net_profit() {
		String sessionId = "HH20260222 Ljuba IV - $0.01-$0.02 - USD No Limit Hold'em";
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(handWithNetProfitAt("0.05", TIME),
				handWithNetProfitAt("-0.02", TIME));

		AnalyzedSession analyzed = analyzer.analyze(USER_ID, rawHands, sessionId + ".txt").orElseThrow();

		assertThat(analyzed.collector().toSession(analyzed.identity(), 2, TIME, TIME)).isEqualTo(
				CashPokerSession.of(identity(sessionId), 2, TIME, TIME, ChipsUtils.of("0.03"), ChipsUtils.of("0.02")));
	}

	@Test
	void should_keep_the_raw_hand_without_byte_order_mark() {
		when(builder.build(anyList(), anyString(), any(), anyString())).thenReturn(handWithNetProfitAt("0.00", TIME));

		analyzer.analyze(USER_ID, "\uFEFF" + HandTemplateLoader.heroAtBtn(), FILE_NAME);

		verify(builder).build(anyList(), eq(HandTemplateLoader.heroAtBtn().trim()), eq(TOURNAMENT), eq("GuiRodri2013"));
	}

	@Test
	void should_fail_when_the_player_name_is_not_found() {
		String withoutHero = HandTemplateLoader.heroAtBtn().replaceAll("Dealt to .*\\R", "");

		assertThatThrownBy(() -> analyzer.analyze(USER_ID, withoutHero, FILE_NAME))
			.isInstanceOf(BusinessException.class)
			.hasMessage("Could not find the user's player name in the analysed game %s".formatted(FILE_NAME));

		verifyNoInteractions(builder);
	}

	@Test
	void should_analyze_nothing_if_no_hands_in_file() {
		assertThat(analyzer.analyze(USER_ID, "", FILE_NAME)).isEmpty();

		verifyNoInteractions(builder);
	}

	@Test
	void should_fail_before_parsing_when_file_name_has_no_session_type() {
		assertThatThrownBy(() -> analyzer.analyze(USER_ID, rawHands, "My Session.txt"))
			.isInstanceOf(IllegalArgumentException.class);

		verifyNoInteractions(builder);
	}

}
