package com.polarbookshop.edgeservice.config;

import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.server.*;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

  @Bean
  SecurityWebFilterChain springSecurityFilterChain(
      ServerHttpSecurity http, ReactiveClientRegistrationRepository clientRegistrations) {
    return http.authorizeExchange(
            exchange ->
                exchange
                    .pathMatchers("/actuator/health/**")
                    .permitAll() // probes
                    .pathMatchers(HttpMethod.GET, "/books/**")
                    .permitAll() // browsing is public
                    .anyExchange()
                    .authenticated())
        .exceptionHandling(
            exceptions ->
                exceptions // 401, not a redirect
                    .authenticationEntryPoint(
                    new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)))
        .csrf(csrf -> csrf.csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse()))
        .oauth2Login(Customizer.withDefaults()) // OIDC login
        .logout(
            logout -> logout.logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrations)))
        .build();
  }

  // After logging out here, also end the session in Keycloak (RP-initiated logout)
  private ServerLogoutSuccessHandler oidcLogoutSuccessHandler(
      ReactiveClientRegistrationRepository clientRegistrations) {
    var handler = new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrations);
    handler.setPostLogoutRedirectUri("{baseUrl}"); // resolved per request
    return handler;
  }

  @Bean
  ServerOAuth2AuthorizedClientRepository authorizedClientRepository() {
    return new WebSessionServerOAuth2AuthorizedClientRepository();
  }
}
