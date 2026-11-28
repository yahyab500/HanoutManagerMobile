
// reçoit server+port+database+user+password depuis AppConfig (MySQL)

package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    private static DatabaseConfig instance;
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConfig() {
        AppConfig config = AppConfig.getInstance();

        String server   = config.get("db.server");
        String port     = config.get("db.port");
        String database = config.get("db.database");
        this.user       = config.get("db.user");
        this.password   = config.get("db.password");

        this.url = "jdbc:mysql://" + server + ":" + port + "/" + database
                + "?useUnicode=true&characterEncoding=UTF-8"
                + "&useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC";

        System.out.println("✓ URL BD : " + this.url);
    }

    public static DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER);
        return DriverManager.getConnection(url, user, password);
    }

    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("✓ Connexion MySQL réussie !");
                return true;
            }
        } catch (Exception e) {
            System.err.println("✗ Connexion échouée : " + e.getMessage());
        }
        return false;
    }
}
