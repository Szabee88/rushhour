package hu.nye.rushhour;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class Scores {
    private final Connection db;

    Scores(Connection db) throws SQLException {
        this.db = db;
        try (var statement = db.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS scores (player VARCHAR(50) PRIMARY KEY, wins INT NOT NULL)");
        }
    }

    void register(String player) throws SQLException {
        try (var query = db.prepareStatement(
                "INSERT INTO scores SELECT ?, 0 WHERE NOT EXISTS (SELECT 1 FROM scores WHERE player = ?)")) {
            query.setString(1, player);
            query.setString(2, player);
            query.executeUpdate();
        }
    }

    void win(String player) throws SQLException {
        try (var query = db.prepareStatement("UPDATE scores SET wins = wins + 1 WHERE player = ?")) {
            query.setString(1, player);
            query.executeUpdate();
        }
    }

    List<String> ranking() throws SQLException {
        List<String> lines = new ArrayList<>();
        try (var query = db.createStatement();
             var result = query.executeQuery("SELECT player, wins FROM scores ORDER BY wins DESC, player")) {
            while (result.next()) {
                lines.add(result.getInt("wins") + "  " + result.getString("player"));
            }
        }
        return lines;
    }
}
