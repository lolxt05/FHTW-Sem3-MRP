package org.mrp.repository.rating;

import org.mrp.config.DatabaseManager;
import org.mrp.model.LeaderboardEntry;
import org.mrp.model.Rating;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RatingRepositoryDB implements RatingRepository {

    private static final Logger LOGGER = Logger.getLogger(RatingRepositoryDB.class.getName());

    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    private static final int MAX_COMMENT_LENGTH = 256;

    private final Connection conn = Objects.requireNonNull(
            DatabaseManager.getConnection(), "No database connection available");

    private static final String INSERT_SQL = """
            INSERT INTO ratings (rating_id, creator_id, media_id, star_rating, timestamp,
                                 likes, confirmed, comment)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_SQL = """
            SELECT r.*, (SELECT COUNT(*) FROM rating_likes l WHERE l.rating_id = r.rating_id) AS like_count
              FROM ratings r
            """;

    private static final String SELECT_BY_ID_SQL =
            SELECT_SQL + " WHERE r.rating_id = ?";

    private static final String SELECT_BY_CREATOR_AND_MEDIA_SQL =
            SELECT_SQL + " WHERE r.creator_id = ? AND r.media_id = ?";

    private static final String SELECT_BY_MEDIA_SQL =
            SELECT_SQL + " WHERE r.media_id = ? ORDER BY r.timestamp DESC";

    private static final String SELECT_BY_CREATOR_SQL =
            SELECT_SQL + " WHERE r.creator_id = ? ORDER BY r.timestamp DESC";

    private static final String UPDATE_SQL = """
            UPDATE ratings
               SET star_rating = ?, timestamp = ?, likes = ?, confirmed = ?, comment = ?
             WHERE rating_id = ?
            """;

    private static final String DELETE_SQL =
            "DELETE FROM ratings WHERE rating_id = ?";

    private static final String INSERT_LIKE_SQL =
            "INSERT INTO rating_likes (user_id, rating_id) VALUES (?, ?)";

    private static final String UPDATE_LIKES_SQL = """
            UPDATE ratings
               SET likes = (SELECT COUNT(*) FROM rating_likes WHERE rating_id = ?)
             WHERE rating_id = ?
            """;

    private static final String SELECT_LIKE_SQL =
            "SELECT 1 FROM rating_likes WHERE user_id = ? AND rating_id = ?";

    private static final String COUNT_LIKES_SQL =
            "SELECT COUNT(*) FROM rating_likes WHERE rating_id = ?";

    private static final String LEADERBOARD_SQL = """
            SELECT u.user_id, u.user_name, COUNT(r.rating_id) AS rating_count
              FROM users u
              JOIN ratings r ON r.creator_id = u.user_id
             GROUP BY u.user_id, u.user_name
             ORDER BY rating_count DESC, u.user_name
             LIMIT ?
            """;

    @Override
    public boolean add(UUID key, Rating value) {
        validate(key, value);
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setObject(1, key);
            ps.setObject(2, value.getCreatorId());
            ps.setObject(3, value.getMediaId());
            ps.setInt(4, value.getStarRating());
            ps.setTimestamp(5, Timestamp.from(value.getTimestamp()));
            ps.setInt(6, value.getLikes());
            ps.setBoolean(7, value.isConfirmed());
            ps.setString(8, value.getComment());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting rating", e);
            return false;
        }
    }

    @Override
    public Rating get(UUID key) {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setObject(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading rating by id", e);
            return null;
        }
    }

    @Override
    public Rating get(UUID creatorId, UUID mediaId) {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_CREATOR_AND_MEDIA_SQL)) {
            ps.setObject(1, creatorId);
            ps.setObject(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading rating by creator and media", e);
            return null;
        }
    }

    @Override
    public List<Rating> getByMedia(UUID mediaId) {
        return getList(SELECT_BY_MEDIA_SQL, mediaId);
    }

    @Override
    public List<Rating> getByCreator(UUID creatorId) {
        return getList(SELECT_BY_CREATOR_SQL, creatorId);
    }

    @Override
    public boolean update(UUID key, Rating value) {
        validate(key, value);
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            ps.setInt(1, value.getStarRating());
            ps.setTimestamp(2, Timestamp.from(value.getTimestamp()));
            ps.setInt(3, value.getLikes());
            ps.setBoolean(4, value.isConfirmed());
            ps.setString(5, value.getComment());
            ps.setObject(6, key);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating rating", e);
            return false;
        }
    }

    @Override
    public boolean remove(UUID key) {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setObject(1, key);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing rating", e);
            return false;
        }
    }

    public boolean addLike(UUID userId, UUID ratingId) {
        try (PreparedStatement insert = conn.prepareStatement(INSERT_LIKE_SQL);
             PreparedStatement count = conn.prepareStatement(UPDATE_LIKES_SQL)) {
            insert.setObject(1, userId);
            insert.setObject(2, ratingId);
            if (insert.executeUpdate() != 1) {
                return false;
            }
            count.setObject(1, ratingId);
            count.setObject(2, ratingId);
            return count.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding like", e);
            return false;
        }
    }

    public boolean hasLiked(UUID userId, UUID ratingId) {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_LIKE_SQL)) {
            ps.setObject(1, userId);
            ps.setObject(2, ratingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading like", e);
            return false;
        }
    }

    public int countLikes(UUID ratingId) {
        try (PreparedStatement ps = conn.prepareStatement(COUNT_LIKES_SQL)) {
            ps.setObject(1, ratingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting likes", e);
            return 0;
        }
    }

    public List<LeaderboardEntry> getLeaderboard(int limit) {
        List<LeaderboardEntry> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(LEADERBOARD_SQL)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new LeaderboardEntry(
                            rs.getObject("user_id", UUID.class),
                            rs.getString("user_name"),
                            rs.getInt("rating_count")));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading leaderboard", e);
        }
        return result;
    }

    private List<Rating> getList(String sql, UUID id) {
        List<Rating> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading ratings", e);
        }
        return result;
    }

    private static void validate(UUID key, Rating rating) {
        if (key == null) {
            throw new IllegalArgumentException("Rating id must not be null");
        }
        if (rating == null) {
            throw new IllegalArgumentException("Rating must not be null");
        }
        if (rating.getCreatorId() == null) {
            throw new IllegalArgumentException("Creator id must not be null");
        }
        if (rating.getMediaId() == null) {
            throw new IllegalArgumentException("Media id must not be null");
        }
        if (rating.getTimestamp() == null) {
            throw new IllegalArgumentException("Timestamp must not be null");
        }
        if (rating.getStarRating() < MIN_STARS || rating.getStarRating() > MAX_STARS) {
            throw new IllegalArgumentException(
                    "Stars must be " + MIN_STARS + "-" + MAX_STARS);
        }

        String comment = rating.getComment();
        if (comment != null && comment.codePointCount(0, comment.length()) > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException(
                    "Comment too long (max " + MAX_COMMENT_LENGTH + " characters)");
        }
    }

    private Rating mapRow(ResultSet rs) throws SQLException {
        return new Rating(
                rs.getObject("rating_id", UUID.class),
                rs.getObject("creator_id", UUID.class),
                rs.getObject("media_id", UUID.class),
                rs.getInt("star_rating"),
                rs.getTimestamp("timestamp").toInstant(),
                rs.getInt("like_count"),
                rs.getBoolean("confirmed"),
                rs.getString("comment")
        );
    }
}
