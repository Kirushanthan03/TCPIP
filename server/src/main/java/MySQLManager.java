import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class MySQLManager {
    private static final Logger logger = LogManager.getLogger(MySQLManager.class);
    private static MySQLManager instance;
    private HikariDataSource dataSource;

    private MySQLManager() {
        initializeConnection();
    }

    public static synchronized MySQLManager getInstance() {
        if (instance == null) {
            instance = new MySQLManager();
        }
        return instance;
    }

    private void initializeConnection() {
        try {
            Properties props = loadProperties();
            HikariConfig config = new HikariConfig();
            
            String host = props.getProperty("mysql.host", "localhost");
            String port = props.getProperty("mysql.port", "3306");
            String database = props.getProperty("mysql.database", "tcpip_db");
            String username = props.getProperty("mysql.username", "root");
            String password = props.getProperty("mysql.password", "");
            
            config.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s", host, port, database));
            config.setUsername(username);
            config.setPassword(password);
            config.setDriverClassName(props.getProperty("mysql.driver"));
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("mysql.pool.size", "10")));
            
            dataSource = new HikariDataSource(config);
            logger.info("MySQL connection pool established");
        } catch (Exception e) {
            logger.error("Failed to initialize MySQL connection", e);
        }
    }

    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            props.load(input);
        }
        return props;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null) {
            dataSource.close();
            logger.info("MySQL connection pool closed");
        }
    }
}
