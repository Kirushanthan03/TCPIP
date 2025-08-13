

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

import modelDto.Student;
import modelDto.StudentRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Client {
    private static final Logger logger = LogManager.getLogger(Client.class);
    private static final String SERVER_IP = "localhost";
    private static final int PORT = 2050;
    private static volatile boolean running = true;

    public static void main(String[] args) {
        logger.info("=== TCP CLIENT STARTING ===");
        logger.info("Will connect to {}:{}", SERVER_IP, PORT);

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down client...");
            running = false;
        }));

        while (running) {
            try {
                connectAndSend();
            } catch (Exception e) {
                logger.error("Connection failed, retrying in 5 seconds...", e);
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        logger.info(" Client shutting down");
    }

    private static void connectAndSend() throws IOException {
        try (Socket socket = new Socket(SERVER_IP, PORT);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            logger.info("Connected to server: {}", socket.getRemoteSocketAddress());

            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

            // Send 20 requests every second
            scheduler.scheduleAtFixedRate(() -> {
                if (!running) {
                    scheduler.shutdown();
                    return;
                }

                logger.info("Starting to send 20 requests...");


                    if (!running) return;

                    try {
                        StudentRequest studentData = new StudentRequest();
                        Student student = new Student();
                        student.setId(10);
                        student.setName("Kirusanthjjj");
                        student.setDepartment("Enterprise");
                        studentData.setStudent(student);
                        studentData.setStrategy("mongodb");
                        sendMessage(out, studentData);
//                        logger.debug(" Sent: {}", message);


                    } catch (Exception e) {
                        logger.error("Failed to send message {}: {}", e.getMessage());
                        scheduler.shutdown();
                        throw new RuntimeException("Send failed", e);
                    }




            }, 0, 2, TimeUnit.SECONDS);

            // Keep connection alive and monitor
            while (running && !socket.isClosed() && socket.isConnected()) {
                Thread.sleep(1000);
            }

            scheduler.shutdown();

        } catch (InterruptedException e) {
            logger.info("Client interrupted");
            Thread.currentThread().interrupt();
        }
    }

    private static void sendMessage(DataOutputStream out, Object message) throws IOException {
        // Serialize the object to JSON string
        String jsonString = JsonUtils.serialize(message);

        // Convert to bytes
        byte[] bytes = jsonString.getBytes(StandardCharsets.UTF_8);


     // Send message length
        out.write(bytes);
        out.flush();

    }
}