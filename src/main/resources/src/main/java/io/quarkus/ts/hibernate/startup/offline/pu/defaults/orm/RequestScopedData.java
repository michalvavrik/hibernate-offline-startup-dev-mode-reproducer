package io.quarkus.ts.hibernate.startup.offline.pu.defaults.orm;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import io.quarkus.vertx.http.runtime.CurrentVertxRequest;

@RequestScoped
public final class RequestScopedData {

    // TODO: make this member variables instead when https://github.com/quarkusio/quarkus/issues/50154 is fixed
    //      or get the credentials directly from the RoutingContext instead
    private static volatile String user;
    private static volatile String password;

    @Inject
    CurrentVertxRequest currentVertxRequest;

    void loadCredentials() {
        var routingContext = currentVertxRequest.getCurrent();
        if (routingContext != null) {
            user = routingContext.request().getHeader("username");
            password = routingContext.request().getHeader("password");
        }
    }

    String getUser() {
        return user;
    }

    String getPassword() {
        return password;
    }

    boolean foundCredentials() {
        return password != null && !password.isEmpty();
    }
}
