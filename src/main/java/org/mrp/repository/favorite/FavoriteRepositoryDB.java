package org.mrp.repository.favorite;

import org.mrp.config.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FavoriteRepositoryDB implements FavoriteRepository {

    private static final Logger LOGGER = Logger.getLogger(FavoriteRepositoryDB.class.getName());

    private final Connection conn = Objects.requireNonNull(
            DatabaseManager.getConnection(), "No database connection available");

    private static final String INSERT_SQL =
            "INSERT INTO user_favorites (user_id, media_id) VALUES (?, ?)";

    private static final String DELETE_SQL =
            "DELETE FROM user_favorites WHERE user_id = ? AND media_id = ?";

    private static final String EXISTS_SQL =
            "SELECT 1 FROM user_favorites WHERE user_id = ? AND media_id = ?";

    private static final String SELECT_BY_USER_SQL =
            "SELECT media_id FROM user_favorites WHERE user_id = ?";

    private static final String COUNT_BY_MEDIA_SQL =
            "SELECT COUNT(*) FROM user_favorites WHERE media_id = ?";

    @Override
    public boolean add(UUID userId, UUID mediaId) {
        validate(userId, mediaId);
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setObject(1, userId);
            ps.setObject(2, mediaId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting favorite", e);
            return false;
        }
    }

    @Override
    public boolean remove(UUID userId, UUID mediaId) {
        try (PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setObject(1, userId);
            ps.setObject(2, mediaId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing favorite", e);
            return false;
        }
    }

    @Override
    public boolean exists(UUID userId, UUID mediaId) {
        try (PreparedStatement ps = conn.prepareStatement(EXISTS_SQL)) {
            ps.setObject(1, userId);
            ps.setObject(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading favorite", e);
            return false;
        }
    }

    @Override
    public List<UUID> getByUser(UUID userId) {
        List<UUID> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_USER_SQL)) {
            ps.setObject(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getObject("media_id", UUID.class));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading favorites", e);
        }
        return result;
    }

    @Override
    public int countByMedia(UUID mediaId) {
        try (PreparedStatement ps = conn.prepareStatement(COUNT_BY_MEDIA_SQL)) {
            ps.setObject(1, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting favorites", e);
            return 0;
        }
    }

    private static void validate(UUID userId, UUID mediaId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id must not be null");
        }
        if (mediaId == null) {
            throw new IllegalArgumentException("Media id must not be null");
        }
    }
}
