package com.polarbookshop.edgeservice.web;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Mono;

@Configuration
public class WebEndpoints {

  @Bean
  public RouterFunction<ServerResponse> routerFunction() {
    return RouterFunctions.route()
        .GET(
            "/catalog-fallback",
            request -> // reads: empty, but 200
            ServerResponse.ok().body(Mono.just(""), String.class))
        .POST(
            "/catalog-fallback",
            request -> // writes: say it failed
            ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE).build())
        .PUT("/catalog-fallback", r -> ServerResponse.status(503).build())
        .DELETE("/catalog-fallback", r -> ServerResponse.status(503).build())
        .build();
  }
}
