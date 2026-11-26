package org.mrp.controller;

import com.sun.net.httpserver.HttpExchange;
import org.mrp.model.Session;
import org.mrp.model.requests.LoginRequest;
import org.mrp.services.UserService;

import java.io.IOException;

public class SessionApi extends BaseApi implements SessionApiDef {
    UserService userService = new UserService();

    public SessionApi() {
        super("sessions");
    }

    @Override
    protected void route(HttpExchange exchange, String[] parts) throws IOException {
        String method = exchange.getRequestMethod();
        if (parts.length == 2) {
            switch (method) {
                case "POST" -> login(exchange);
                case "DELETE" -> logout(exchange);
                default -> send(exchange, notAllowed);
            }
        } else {
            send(exchange, notFound);
        }
    }

    @Override
    public void login(HttpExchange exchange) throws IOException {
        LoginRequest request = new LoginRequest(readJson(exchange));
        send(exchange, userService.login(request));
    }

    @Override
    public void logout(HttpExchange exchange) throws IOException {
        Session session = authenticate(exchange);
        send(exchange, userService.logout(session));
    }
}
