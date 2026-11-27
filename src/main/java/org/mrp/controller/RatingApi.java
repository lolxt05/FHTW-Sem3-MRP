package org.mrp.controller;

import com.sun.net.httpserver.HttpExchange;
import org.mrp.model.Session;
import org.mrp.model.requests.RatingRequest;
import org.mrp.services.RatingService;

import java.io.IOException;

public class RatingApi extends BaseApi implements RatingApiDef {
    RatingService ratingService = new RatingService();

    public RatingApi() {
        super("ratings");
    }

    @Override
    protected void route(HttpExchange exchange, String[] parts) throws IOException {
        String method = exchange.getRequestMethod();
        if (parts.length == 3) {
            switch (method) {
                case "GET" -> getRating(exchange, parts[2]);
                case "PUT" -> updateRating(exchange, parts[2]);
                case "DELETE" -> deleteRating(exchange, parts[2]);
                default -> send(exchange, notAllowed);
            }
        } else if (parts.length == 4 && parts[3].equals("like")) {
            switch (method) {
                case "POST" -> likeRating(exchange, parts[2]);
                default -> send(exchange, notAllowed);
            }
        } else if (parts.length == 4 && parts[3].equals("confirm")) {
            switch (method) {
                case "POST" -> confirmRating(exchange, parts[2]);
                default -> send(exchange, notAllowed);
            }
        } else {
            send(exchange, notFound);
        }
    }

    @Override
    public void getRating(HttpExchange exchange, String id) throws IOException {
        Session session = authenticate(exchange);
        send(exchange, ratingService.get(parseId(id), session));
    }

    @Override
    public void updateRating(HttpExchange exchange, String id) throws IOException {
        Session session = authenticate(exchange);
        RatingRequest request = new RatingRequest(readJson(exchange));
        send(exchange, ratingService.update(parseId(id), session, request));
    }

    @Override
    public void deleteRating(HttpExchange exchange, String id) throws IOException {
        Session session = authenticate(exchange);
        send(exchange, ratingService.remove(parseId(id), session));
    }

    @Override
    public void likeRating(HttpExchange exchange, String id) throws IOException {
        Session session = authenticate(exchange);
        send(exchange, ratingService.like(parseId(id), session));
    }

    @Override
    public void confirmRating(HttpExchange exchange, String id) throws IOException {
        Session session = authenticate(exchange);
        send(exchange, ratingService.confirm(parseId(id), session));
    }
}
