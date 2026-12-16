package us.dot.its.jpo.geojsonconverter.serialization.deserializers;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;

import org.apache.kafka.common.serialization.Deserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonDeserializer<T> implements Deserializer<T> {
    private static Logger logger = LoggerFactory.getLogger(JsonDeserializer.class);

    protected final JsonMapper mapper = DateJsonMapper.getInstance();

    private Class<T> destinationClass;

    public JsonDeserializer(Class<T> destinationClass) {
        this.destinationClass = destinationClass;
    }

    @Override
    public T deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            T returnData = mapper.readValue(data, destinationClass);
            return returnData;
        } catch (JacksonException e) {
            String errMsg = String.format("Exception deserializing for topic %s: %s", topic, e.getMessage());
            logger.error(errMsg, e);
            throw new RuntimeException(errMsg, e);
        }
    }
}
