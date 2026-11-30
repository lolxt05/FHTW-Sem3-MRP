package org.mrp.controller;

import com.sun.net.httpserver.HttpExchange;
import org.mrp.services.LeaderboardService;

import java.io.IOException;

public class LeaderboardApi extends BaseApi implements LeaderboardApiDef {
    LeaderboardService leaderboardService = new LeaderboardService();

    public LeaderboardApi() {
        super("leaderboard");
    }

    @Override
    protected void route(HttpExchange exchange, String[] parts) throws IOException {
        String method = exchange.getRequestMethod();
        if (parts.length == 2) {
            switch (method) {
                case "GET" -> getLeaderboard(exchange);
                default -> send(exchange, notAllowed);
            }
        } else {
            send(exchange, notFound);
        }
    }

    @Override
    public void getLeaderboard(HttpExchange exchange) throws IOException {
        authenticate(exchange);
        send(exchange, leaderboardService.get());
    }
}
