package com.polarbookshop.edgeservice.user;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.*;

import com.polarbookshop.edgeservice.config.SecurityConfig;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.registration.*;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTests {
  @Autowired WebTestClient web;
  @MockitoBean ReactiveClientRegistrationRepository registrations;

  @Test
  void requiresLogin() {
    web.get().uri("/user").exchange().expectStatus().isUnauthorized();
  }

  @Test
  void userClaims() {
    var user = new User("isabelle", "Isabelle", "Dahl", List.of("employee", "customer"));
    web.mutateWith(
            mockOidcLogin()
                .idToken(
                    t ->
                        t.claim("preferred_username", user.username())
                            .claim("given_name", user.firstName())
                            .claim("family_name", user.lastName())
                            .claim("roles", user.roles())))
        .get()
        .uri("/user")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(User.class)
        .isEqualTo(user);
  }

  @Test
  void logoutRequiresCsrf() {
    web.mutateWith(mockOidcLogin()).post().uri("/logout").exchange().expectStatus().isForbidden();
  }

  @Test
  void logoutRedirectsToProvider() {
    var reg =
        ClientRegistration.withRegistrationId("test")
            .clientId("edge")
            .clientSecret("secret")
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/test")
            .authorizationUri("http://issuer/auth")
            .tokenUri("http://issuer/token")
            .jwkSetUri("http://issuer/keys")
            .providerConfigurationMetadata(Map.of("end_session_endpoint", "http://issuer/logout"))
            .build();
    given(registrations.findByRegistrationId("test")).willReturn(Mono.just(reg));
    web.mutateWith(mockOidcLogin().clientRegistration(reg))
        .mutateWith(csrf())
        .post()
        .uri("/logout")
        .exchange()
        .expectStatus()
        .isFound()
        .expectHeader()
        .valueMatches("Location", "http://issuer/logout.*");
  }
}
