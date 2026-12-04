
package connection;

import config.TestConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConfig {

    private static DBConfig instance;
    private Connection connection;

    private DBConfig() {
    }

    public static DBConfig getInstance() {
        if (instance == null) {
            instance = new DBConfig();
        }
        return instance;
    }

    public Connection connection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(
                    TestConfig.dbUrl(),
                    TestConfig.dbUsername(),
                    TestConfig.dbPassword()
            );
        }
        return connection;
    }
}
