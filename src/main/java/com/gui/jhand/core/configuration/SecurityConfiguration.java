package com.gui.jhand.core.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.HttpStatusAccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpStatus.*;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
class SecurityConfiguration {

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	SecurityFilterChain security(HttpSecurity http) {
		AuthenticationEntryPoint unauthorized = new HttpStatusEntryPoint(UNAUTHORIZED);

		return http
			.authorizeHttpRequests(
					auth -> auth.requestMatchers(POST, "/v1/auth/register").permitAll().anyRequest().authenticated())
			.formLogin(login -> login.loginProcessingUrl("/v1/auth/login")
				.usernameParameter("email")
				.successHandler((request, response, authentication) -> response.setStatus(NO_CONTENT.value()))
				.failureHandler(new AuthenticationEntryPointFailureHandler(unauthorized)))
			.logout(logout -> logout.logoutUrl("/v1/auth/logout")
				.deleteCookies("JSESSIONID")
				.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(NO_CONTENT)))
			.exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(unauthorized)
				.accessDeniedHandler(new HttpStatusAccessDeniedHandler(FORBIDDEN)))
			.requestCache(RequestCacheConfigurer::disable)
			.cors(withDefaults())
			.csrf(AbstractHttpConfigurer::disable)
			.build();
	}

}
