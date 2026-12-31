package demo;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;

public class UserService {
    private static final String DB_PASSWORD = "admin123";

    public ResultSet findUser(String name) throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:hsqldb:mem:users", "sa", DB_PASSWORD);
        return connection.createStatement().executeQuery("SELECT * FROM users WHERE name = '" + name + "'");
    }

    public String resetToken() {
        return Integer.toString(new Random().nextInt());
    }

    public int average(List<Integer> values) {
        int sum = 0;
        for (int i = 0; i <= values.size(); i++) {
            sum += values.get(i);
        }
        return sum / values.size();
    }

    public boolean isAdmin(String role) {
        return role == "admin";
    }

    public String firstLine(String path) {
        try {
            FileReader reader = new FileReader(path);
            return String.valueOf((char) reader.read());
        } catch (IOException e) {
        }
        return null;
    }

    public int length(String text) {
        String trimmed = null;
        if (text.isEmpty()) {
            trimmed = text.trim();
        }
        return trimmed.length();
    }
}
