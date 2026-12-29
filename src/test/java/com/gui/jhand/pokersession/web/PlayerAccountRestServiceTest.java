package com.gui.jhand.pokersession.web;

import com.gui.jhand.pokersession.PlayerAccount;
import com.gui.jhand.pokersession.PokerSessionQuery;
import com.gui.jhand.user.CurrentUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.gui.jhand.core.poker.PokerSite.POKERSTARS;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.HERO_NAME;
import static com.gui.jhand.pokersession.SessionIdentityTemplateLoader.USER_ID;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerAccountRestService.class)
@AutoConfigureMockMvc(addFilters = false)
class PlayerAccountRestServiceTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PokerSessionQuery query;

	@MockitoBean
	private CurrentUser currentUser;

	@Test
	void should_get_the_player_accounts_of_the_current_user() throws Exception {
		when(currentUser.getId()).thenReturn(USER_ID);
		when(query.findAllAccounts(USER_ID)).thenReturn(List.of(new PlayerAccount(POKERSTARS, HERO_NAME, 3L, 120L)));

		mockMvc.perform(get("/v1/player-accounts"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].site").value("POKERSTARS"))
			.andExpect(jsonPath("$[0].heroName").value(HERO_NAME))
			.andExpect(jsonPath("$[0].sessions").value(3))
			.andExpect(jsonPath("$[0].hands").value(120));
	}

}
