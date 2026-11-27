package org.mrp.controller;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public interface RatingApiDef {
    void getRating(HttpExchange exchange, String id) throws IOException;
    void updateRating(HttpExchange exchange, String id) throws IOException;
    void deleteRating(HttpExchange exchange, String id) throws IOException;
    void likeRating(HttpExchange exchange, String id) throws IOException;
    void confirmRating(HttpExchange exchange, String id) throws IOException;
}
