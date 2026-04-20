import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Properties;
import java.sql.*;

public class DBConnection {
    private static final String DEFAULT_DB_HOST = "localhost";
    private static final String DEFAULT_DB_PORT = "3306";
    private static final String DEFAULT_DB_NAME = "smartquiz";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASSWORD = "";
    private static boolean driverLoaded;
    private static Properties appProperties;

    public static Connection getConnection() {
        try {
            ensureDriverLoaded();
            Connection con = DriverManager.getConnection(getDbUrl(), getDbUser(), getDbPassword());
            initializeSchema(con);

            System.out.println("Connected Successfully");
            return con;

        } catch (Exception e) {
            throw new RuntimeException(
                "Database connection failed. Verify MySQL is running, the 'smartquiz' database exists, and the JDBC driver is available.",
                e
            );
        }
    }

    private static String getDbUrl() {
        String host = getProperty("db.host", DEFAULT_DB_HOST);
        String port = getProperty("db.port", DEFAULT_DB_PORT);
        String dbName = getProperty("db.name", DEFAULT_DB_NAME);
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&serverTimezone=UTC";
    }

    private static String getDbUser() {
        return getProperty("db.user", DEFAULT_DB_USER);
    }

    private static String getDbPassword() {
        return getProperty("db.password", DEFAULT_DB_PASSWORD);
    }

    private static synchronized String getProperty(String key, String defaultValue) {
        if (appProperties == null) {
            appProperties = loadProperties();
        }

        String value = appProperties.getProperty(key);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        File[] candidates = {
            new File("app.properties"),
            new File("../app.properties"),
            new File("../../app.properties")
        };

        for (File file : candidates) {
            if (!file.exists()) {
                continue;
            }

            try (FileInputStream fis = new FileInputStream(file)) {
                properties.load(fis);
                return properties;
            } catch (Exception ignored) {
                // Fall back to defaults if the config cannot be read.
            }
        }

        return properties;
    }

    private static void initializeSchema(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT,"
                    + "email VARCHAR(255) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "password_hash VARCHAR(255) NULL,"
                    + "role VARCHAR(20) NOT NULL"
                    + ")"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS questions ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT,"
                    + "question_text VARCHAR(500) NOT NULL,"
                    + "option_a VARCHAR(255) NOT NULL,"
                    + "option_b VARCHAR(255) NOT NULL,"
                    + "option_c VARCHAR(255) NOT NULL,"
                    + "option_d VARCHAR(255) NOT NULL,"
                    + "correct_option VARCHAR(1) NOT NULL"
                    + ")"
            );

            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS quiz_results ("
                    + "id INT PRIMARY KEY AUTO_INCREMENT,"
                    + "student_email VARCHAR(255) NOT NULL,"
                    + "score INT NOT NULL,"
                    + "total_questions INT NOT NULL,"
                    + "submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                    + ")"
            );
        }

        migrateQuestionsTable(con);
        migrateUsersTable(con);
    }

    private static void migrateQuestionsTable(Connection con) throws SQLException {
        if (!columnExists(con, "questions", "question") || columnExists(con, "questions", "question_text")) {
            return;
        }

        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate("ALTER TABLE questions CHANGE question question_text VARCHAR(500) NOT NULL");
            stmt.executeUpdate("ALTER TABLE questions CHANGE option1 option_a VARCHAR(255) NOT NULL");
            stmt.executeUpdate("ALTER TABLE questions CHANGE option2 option_b VARCHAR(255) NOT NULL");
            stmt.executeUpdate("ALTER TABLE questions CHANGE option3 option_c VARCHAR(255) NOT NULL");
            stmt.executeUpdate("ALTER TABLE questions CHANGE option4 option_d VARCHAR(255) NOT NULL");
            stmt.executeUpdate("ALTER TABLE questions CHANGE answer correct_option VARCHAR(255) NOT NULL");

            stmt.executeUpdate(
                "UPDATE questions SET correct_option = CASE "
                    + "WHEN UPPER(correct_option) IN ('A', 'B', 'C', 'D') THEN UPPER(correct_option) "
                    + "WHEN correct_option = option_a THEN 'A' "
                    + "WHEN correct_option = option_b THEN 'B' "
                    + "WHEN correct_option = option_c THEN 'C' "
                    + "WHEN correct_option = option_d THEN 'D' "
                    + "ELSE correct_option END"
            );
        }
    }

    private static boolean columnExists(Connection con, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metaData = con.getMetaData();
        try (ResultSet rs = metaData.getColumns(con.getCatalog(), null, tableName, columnName)) {
            return rs.next();
        }
    }

    private static void migrateUsersTable(Connection con) throws SQLException {
        try (Statement stmt = con.createStatement()) {
            if (!columnExists(con, "users", "password_hash")) {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN password_hash VARCHAR(255) NULL AFTER password");
            }
        }

        try (PreparedStatement selectPs = con.prepareStatement(
                "SELECT id, password, password_hash FROM users");
             ResultSet rs = selectPs.executeQuery()) {
            while (rs.next()) {
                String passwordHash = rs.getString("password_hash");
                String password = rs.getString("password");

                if ((passwordHash == null || passwordHash.isEmpty()) && password != null && !password.isEmpty()) {
                    try (PreparedStatement updatePs = con.prepareStatement(
                            "UPDATE users SET password_hash = ? WHERE id = ?")) {
                        updatePs.setString(1, PasswordUtils.hashPassword(password));
                        updatePs.setInt(2, rs.getInt("id"));
                        updatePs.executeUpdate();
                    }
                }
            }
        }
    }

    private static synchronized void ensureDriverLoaded() throws Exception {
        if (driverLoaded) {
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverLoaded = true;
            return;
        } catch (ClassNotFoundException ignored) {
            // Fall back to loading the driver directly from the project's lib folder.
        }

        File[] candidateFiles = {
            new File("lib/mysql-connector-j-9.6.0.jar"),
            new File("../lib/mysql-connector-j-9.6.0.jar"),
            new File("../../lib/mysql-connector-j-9.6.0.jar")
        };

        for (File jarFile : candidateFiles) {
            if (!jarFile.exists()) {
                continue;
            }

            URL jarUrl = jarFile.getCanonicalFile().toURI().toURL();
            URLClassLoader loader = new URLClassLoader(new URL[] { jarUrl }, DBConnection.class.getClassLoader());
            Driver mysqlDriver = (Driver) Class.forName("com.mysql.cj.jdbc.Driver", true, loader)
                .getDeclaredConstructor()
                .newInstance();

            DriverManager.registerDriver(new DriverShim(mysqlDriver));
            driverLoaded = true;
            return;
        }

        throw new ClassNotFoundException("MySQL JDBC driver not found in project lib folder.");
    }

    private static class DriverShim implements Driver {
        private final Driver driver;

        DriverShim(Driver driver) {
            this.driver = driver;
        }

        public Connection connect(String url, java.util.Properties info) throws SQLException {
            return driver.connect(url, info);
        }

        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }

        public DriverPropertyInfo[] getPropertyInfo(String url, java.util.Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }

        public int getMajorVersion() {
            return driver.getMajorVersion();
        }

        public int getMinorVersion() {
            return driver.getMinorVersion();
        }

        public boolean jdbcCompliant() {
            return driver.jdbcCompliant();
        }

        public java.util.logging.Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }
}
