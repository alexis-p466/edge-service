package com.polarbookshop.edgeservice.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
public class UserController {

  @GetMapping("user")
  public Mono<User> getUser(@AuthenticationPrincipal OidcUser oidcUser) {
    var user =
        new User(
            oidcUser.getPreferredUsername(), // claims of the ID token
            oidcUser.getGivenName(),
            oidcUser.getFamilyName(),
            oidcUser.getClaimAsStringList("roles")); // our custom claim
    return Mono.just(user);
  }
}
