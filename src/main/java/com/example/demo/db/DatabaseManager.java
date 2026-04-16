package com.example.demo.db;

import com.example.demo.model.ImageRecord;

import java.sql.*;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:image_app.db";

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS image_tags (
                        tag TEXT PRIMARY KEY,
                        image_path TEXT NOT NULL,
                        metadata_json TEXT NOT NULL
                    )
                    """);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void saveOrUpdateImageTag(String tag, String imagePath, String metadataJson) throws SQLException {
        String sql = """
                INSERT INTO image_tags(tag, image_path, metadata_json)
                VALUES(?, ?, ?)
                ON CONFLICT(tag) DO UPDATE SET
                    image_path = excluded.image_path,
                    metadata_json = excluded.metadata_json
                """;

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, tag);
            ps.setString(2, imagePath);
            ps.setString(3, metadataJson);
            ps.executeUpdate();
        }
    }

    public static ImageRecord findImageByTag(String tag) throws SQLException {
        String sql = "SELECT tag, image_path, metadata_json FROM image_tags WHERE tag = ?";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, tag);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ImageRecord(
                            rs.getString("tag"),
                            rs.getString("image_path"),
                            rs.getString("metadata_json")
                    );
                }
            }
        }

        return null;
    }
}