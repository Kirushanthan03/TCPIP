import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;

public class JsonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    static {
        // Configure ObjectMapper to produce nicely formatted JSON (optional, for readability)
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }
    /**
     * Serializes a Java object to JSON string for TCP transmission.
     *
     * @param object The object to serialize
     * @return JSON string representation
     * @throws RuntimeException if serialization fails
     */
    public static String serialize(Object object) {
       try{
          return objectMapper.writeValueAsString(object);
       }catch(JsonProcessingException e){
           throw new RuntimeException("Failed to serialize the object to Json");
       }

    }

    /**
     * Deserializes JSON string to Java object for TCP reception.
     *
     * @param json  The JSON string received
     * @param clazz The target class type
     * @param <T>   The type of the object
     * @return The deserialized object
     * @throws RuntimeException if deserialization fails
     */
    public static <T> T deserialize(String json, Class<T> clazz) {
      try{
          return objectMapper.readValue(json,clazz);
      }catch(JsonProcessingException e){
          throw new RuntimeException("Failed to deserialize the object from Json");
      }
    }

}