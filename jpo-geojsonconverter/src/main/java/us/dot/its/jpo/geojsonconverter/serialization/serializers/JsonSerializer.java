package us.dot.its.jpo.geojsonconverter.serialization.serializers;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;

import org.apache.kafka.common.serialization.Serializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * General purpose JSON serializer for Kafka. Converts a POJO with appropriate Jackson annotations to a JSON string
 * encoded as a UTF-8 byte array.
 * 
 * @param <T> - The type of object to serialize
 */
public class JsonSerializer<T> implements Serializer<T> {

    private static Logger logger = LoggerFactory.getLogger(JsonSerializer.class);

    private final JsonMapper mapper = DateJsonMapper.getInstance();

    @Override
    public byte[] serialize(String topic, T data) {
        try {
            return mapper.writeValueAsBytes(data);
        } catch (JacksonException e) {
            String errMsg = String.format("Exception serializing %s to bytes: %s", data, e.getMessage());
            logger.error(errMsg);
            return null;
        }
    }
}
