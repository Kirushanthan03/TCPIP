import modelDto.Student;
import modelDto.StudentRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private static final ExecutorService clientThreadPool = Executors.newFixedThreadPool(10);
    private static final Logger logger = LogManager.getLogger(Server.class);

    public static void main(String[] args) {
        int port = 2050;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            logger.info("Server started on port {}", port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                clientThreadPool.submit(() -> handleClient(clientSocket));
            }
        } catch (Exception e) {
            logger.error("Server error: ", e);
        }
    }

    public static void handleClient(Socket socket) {
        String clientAddress = socket.getRemoteSocketAddress().toString();
        logger.info("Started handling client: {}", clientAddress);

        try (DataInputStream in = new DataInputStream(socket.getInputStream())) {
            while (true) {
                // Since we send raw UTF-8 bytes, we must know how much to read
                // But your client currently sends raw bytes without a length header
                // So we assume one message per line or fixed-size read (which is fragile)
                // For demo purposes, we'll simulate reading all available bytes
                // This may not work well with multiple messages in one packet

                if (in.available() > 0) {
                    byte[] buffer = new byte[in.available()];
                    in.readFully(buffer);
                    String message = new String(buffer, StandardCharsets.UTF_8);

                    logger.debug("Received raw message: {}", message);

                    try {
                        StudentRequest studentRequest = JsonUtils.deserialize(message, StudentRequest.class);
                        Student student = studentRequest.getStudent();
                        DatabaseContext databaseContext=new  DatabaseContext();
                        if ("mysql".equals(studentRequest.getStrategy())) {
                            databaseContext.setStrategy(new MySqlStrategy());

                        } else if ("mongodb".equals(studentRequest.getStrategy())) {
                            databaseContext.setStrategy(new MongoStrategy());

                        } else {
                            logger.error("Invalid strategy: {}", studentRequest.getStrategy());
                        }
                        databaseContext.saveStudent(student);
                        logger.info("Deserialized StudentRequest: {}", studentRequest);
                    } catch (Exception e) {
                        logger.warn("Failed to parse message: {}", message, e);
                    }
                }

                Thread.sleep(100); // Prevent busy-waiting
            }
        } catch (EOFException e) {
            logger.info("Client disconnected normally: {}", clientAddress);
        } catch (IOException e) {
            logger.error("Error handling client {}: ", clientAddress, e);
        } catch (InterruptedException e) {
            logger.info("Client handler interrupted");
            Thread.currentThread().interrupt();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                logger.warn("Failed to close socket for {}: ", clientAddress, e);
            }
        }
    }
}