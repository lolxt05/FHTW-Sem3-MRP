# MRP Protocol

Git: https://github.com/lolxt05/FHTW-Sem3-MRP

## Structure

The project is split into a few packages. `config` starts the server and opens the database connection. `controller` has one API class per resource, and the shared stuff like error handling, the token check and reading JSON or query parameters is in `BaseApi`. `services` has the logic, so things like who owns what and which status code gets returned. `repository` is the data access. Every `Manager` is a singleton and uses a `DB` class and a `Cache` class that share an interface. `model` has `User`, `Media`, `Rating`, `Session` and `LeaderboardEntry` and the request classes that validate the JSON or the query parameters.

A request goes Server -> Api -> Service -> Manager -> Cache and DB.

```mermaid
classDiagram
    direction LR

    class HttpHandler {
        <<interface>>
    }
    class BaseApi {
        <<abstract>>
        #route(exchange, parts)
        #authenticate(exchange) Session
        #readJson(exchange) JSONObject
        #getQueryParams(exchange) Map
        #send(exchange, response)
    }
    HttpHandler <|.. BaseApi
    BaseApi <|-- UserApi
    BaseApi <|-- SessionApi
    BaseApi <|-- MediaApi
    BaseApi <|-- RatingApi
    BaseApi <|-- LeaderboardApi
    UserApiDef <|.. UserApi
    SessionApiDef <|.. SessionApi
    MediaApiDef <|.. MediaApi
    RatingApiDef <|.. RatingApi
    LeaderboardApiDef <|.. LeaderboardApi

    UserApi --> UserService
    UserApi --> RatingService
    UserApi --> FavoriteService
    UserApi --> RecommendationService
    SessionApi --> UserService
    MediaApi --> MediaService
    MediaApi --> RatingService
    MediaApi --> FavoriteService
    RatingApi --> RatingService
    LeaderboardApi --> LeaderboardService

    RatingService ..> RatingCalculator
    RecommendationService ..> RecommendationEngine

    class Repository~K,V~ {
        <<interface>>
        add(K, V) boolean
        get(K) V
        update(K, V) boolean
        remove(K) boolean
    }
    Repository <|-- UserRepository
    Repository <|-- MediaRepository
    Repository <|-- RatingRepository
    UserRepository <|.. UserRepositoryDB
    UserRepository <|.. UserRepositoryCache
    UserRepository <|.. UserManager
    MediaRepository <|.. MediaRepositoryDB
    MediaRepository <|.. MediaRepositoryCache
    MediaRepository <|.. MediaManager
    RatingRepository <|.. RatingRepositoryDB
    RatingRepository <|.. RatingRepositoryCache
    RatingRepository <|.. RatingManager
    FavoriteRepository <|.. FavoriteRepositoryDB
    FavoriteRepository <|.. FavoriteManager

    UserManager --> UserRepositoryDB
    UserManager --> UserRepositoryCache
    MediaManager --> MediaRepositoryDB
    MediaManager --> MediaRepositoryCache
    RatingManager --> RatingRepositoryDB
    RatingManager --> RatingRepositoryCache
    FavoriteManager --> FavoriteRepositoryDB

    UserService --> UserManager
    UserService --> SessionManager
    MediaService --> MediaManager
    RatingService --> RatingManager
    FavoriteService --> FavoriteManager
    LeaderboardService --> RatingManager
```

## Endpoints

Users can register with `POST /users` and log in with `POST /sessions`, which gives back a token. `DELETE /sessions` logs out. Everything else needs the header `Authorization: Bearer <token>`.

`/users` has `GET /users?prefix=ab` for username completion and GET, PUT and DELETE on `/users/{id}`. You can only change or delete your own user. `GET /users/{id}/profile` shows the statistics (number of ratings, average stars, number of favorites, likes received and the favorite genre), `GET /users/{id}/ratings` is the rating history and `GET /users/{id}/favorites` is the favorites list. `GET /users/{id}/recommendations?type=genre|content` gives recommendations, but only for your own user.

`/media` has POST to add and GET to list everything, and `/media/{id}` has GET, PUT and DELETE. Same here, you can only change or delete your own entries. `GET /media` can be filtered with `title`, `genre`, `mediaType`, `releaseYear`, `ageRestriction` (media with a minimum age up to this value), `rating` (minimum average score) and sorted with `sortBy=title|year|score`.

`POST /media/{id}/rate` rates a media with 1 to 5 stars and an optional comment, `GET /media/{id}/ratings` lists the ratings of a media. `POST` and `DELETE` on `/media/{id}/favorite` mark and unmark a favorite.

`/ratings/{id}` has GET, PUT and DELETE, again only for your own rating. `POST /ratings/{id}/confirm` makes the comment public and `POST /ratings/{id}/like` likes the rating of someone else.

`GET /leaderboard` shows the 10 users with the most ratings.

## Decisions

Login is `POST /sessions` because it creates a session and the password shouldn't be in a GET. Logout is `DELETE /sessions` for the same reason.

Passwords are hashed with bcrypt. That means the hash can't be compared in SQL, so it gets checked with `verifyPassword`.

Tokens are random and only stay in memory. They run out after 30 minutes without use.

All SQL uses `PreparedStatement` because of SQL injection. The search builds its `WHERE` part depending on which filters are set, but the values always go in as `?` parameters. `sortBy` can't be a parameter in SQL, so it is checked against a fixed list in `MediaFilter` and mapped to a column in `MediaRepositoryDB`.

The Manager writes to the DB first and then to the cache, so if the write fails the cache is still correct. Lists like all ratings of a media always come from the DB, because the cache can be incomplete. Favorites have no cache, because it is only a pair of ids and the lookups are cheap.

One rating per user and media is checked twice. The service returns `409` if you already rated the media, and the table has `UNIQUE (creator_id, media_id)` in case two requests come at the same time.

A comment is only visible for others after the creator confirms it with `/confirm`. If the comment gets changed it has to be confirmed again. The stars are always visible.

The average score of a media and the average stars of a user are calculated again after every new, changed or deleted rating in `RatingCalculator` and saved in the table, so reading a media doesn't need to count all ratings. The likes of a rating are counted in the `SELECT`, so they are also correct when a user gets deleted and the database removes the likes with `ON DELETE CASCADE`. When a user or a media gets deleted, the averages and favorite counts of everything affected get calculated again.

The recommendations are in `RecommendationEngine`, which only gets lists and doesn't know the database. It looks at the media you rated with 4 or 5 stars. `genre` gives one point for every liked media with the same genre. `content` also gives a point for the same media type and the same minimum age. Media you already rated are left out, and the result is sorted by points, then by average score.

PostgreSQL runs in Docker with `compose.yaml` and the tables are in `init.sql`. The database address comes from `POSTGRES_HOST`, `POSTGRES_PORT` and `POSTGRES_DB`, so the app runs both in Docker and from the IDE. `.env.example` shows which variables are needed.

## Unit testing strategy

The unit tests are in `src/test/java` and run with `mvn test` (JUnit). There are 54 test methods, 62 test runs because some are parameterized.

The tests cover the parts with logic that don't need a database:

- `PasswordValidator`: every password rule, the bcrypt limit of 72 characters and that hashing and verifying fits together.
- The request classes `UserAddRequest`, `LoginRequest`, `MediaRequest`, `RatingRequest` and `MediaFilter`: unknown fields, missing fields, wrong types and the border values (1 and 5 stars, 64 and 65 characters for the title). `MediaFilter` also checks that `sortBy` can't contain SQL.
- `Session` and `SessionManager`: expiry, refresh, logout and that deleting a user removes only their sessions.
- `RatingCalculator`: empty list, one rating, several ratings and rounding to two decimals.
- `RecommendationEngine`: only liked genres, rated media are left out, empty history, sorting by points and average and the limit.
- The cache classes: adding twice, the lookup by name after a rename and removing by creator or media.
