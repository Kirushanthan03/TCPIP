

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MongoDBManager {
    private static final Logger logger = LogManager.getLogger(MongoDBManager.class);
    private static MongoDBManager instance;
    private MongoClient mongoClient;
    @Getter
    private MongoDatabase database;

    private MongoDBManager() {
        initializeConnection();
    }

    public static synchronized MongoDBManager getInstance() {
        if (instance == null) {
            instance = new MongoDBManager();
        }
        return instance;
    }

    private void initializeConnection() {
        try {
            Properties props = loadProperties();
            String host = props.getProperty("mongodb.host", "localhost");
            String port = props.getProperty("mongodb.port", "27017");
            String dbName = props.getProperty("mongodb.database", "tcpip_db");
            
            String connectionString = String.format("mongodb://%s:%s", host, port);
            mongoClient = MongoClients.create(connectionString);
            database = mongoClient.getDatabase(dbName);
            
            logger.info("MongoDB connection established to {}", connectionString);
        } catch (Exception e) {
            logger.error("Failed to initialize MongoDB connection", e);
        }
    }

    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            props.load(input);
        }
        return props;
    }

    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            logger.info("MongoDB connection closed");
        }
    }
}
