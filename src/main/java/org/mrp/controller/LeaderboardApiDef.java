package org.mrp.controller;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public interface LeaderboardApiDef {
    void getLeaderboard(HttpExchange exchange) throws IOException;
}
