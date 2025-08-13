import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import modelDto.Student;
import org.bson.Document;

public class MongoStrategy implements DatabaseStrategy {

    private MongoDatabase database;
    private MongoCollection<Document> studentCollection;

    // Constructor to initialize the MongoDB connection
    public MongoStrategy() {
        try {
            this.database = MongoDBManager.getInstance().getDatabase();
            this.studentCollection = database.getCollection("students");

            System.out.println("MongoDB connection established successfully");
            createCollectionIfNotExists();

        } catch (Exception e) {
            System.err.println("Failed to connect to MongoDB: " + e.getMessage());
            throw new RuntimeException("MongoDB connection failed", e);
        }
    }

    private void createCollectionIfNotExists() {
        // MongoDB will auto-create collections on first insert,
        // but you can manually check if needed
        boolean collectionExists = database.listCollectionNames()
                .into(new java.util.ArrayList<>())
                .contains("students");
        if (!collectionExists) {
            database.createCollection("students");
            System.out.println("MongoDB 'students' collection created.");
        } else {
            System.out.println("MongoDB 'students' collection already exists.");
        }
    }

    @Override
    public void save(Student student) {
        try {
            Document doc = new Document("id", student.getId())
                    .append("name", student.getName())
                    .append("department", student.getDepartment());

            studentCollection.insertOne(doc);
            System.out.println("Student saved to MongoDB: " + student.getName());

        } catch (Exception e) {
            System.err.println("Failed to save student to MongoDB: " + e.getMessage());
            throw new RuntimeException("MongoDB save operation failed", e);
        }
    }
}
