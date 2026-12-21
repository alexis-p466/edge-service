# Polar Bookshop Edge Service

[![Commit Stage](https://github.com/alexis-p466/edge-service/actions/workflows/commit-stage.yml/badge.svg)](https://github.com/alexis-p466/edge-service/actions/workflows/commit-stage.yml)

This gateway routes `/books` to the [catalog](https://github.com/alexis-p466/catalog-service). It uses Keycloak for sign-in and Redis for sessions and rate limits. Signed-in requests carry the access token to the catalog.

## Build and test

Run this from the repository root with JDK 21 and Docker running.

```bash
./gradlew build
```

A passing run ends with `BUILD SUCCESSFUL`. The main branch publishes `ghcr.io/alexis-p466/edge-service:latest`.

## Try the gateway

Start the [local stack](https://github.com/alexis-p466/polar-deployment#run-with-docker-compose). Once the gateway is ready, try these requests without signing in.

```bash
curl -i http://localhost:9000/books
curl -i http://localhost:9000/user
```

Expect a 200 response with the sample catalog and a 401 for the private user endpoint. An empty list can be a fallback when the catalog is down. Check `http://localhost:9001/actuator/health/readiness` before assuming the catalog is empty.

The [demo](https://github.com/alexis-p466/polar-deployment/blob/main/docs/demo.md) covers browser login, CSRF protection, rate limits, session recovery and the circuit breaker. The browser needs to resolve `polar-keycloak` to the local Keycloak service for login.
