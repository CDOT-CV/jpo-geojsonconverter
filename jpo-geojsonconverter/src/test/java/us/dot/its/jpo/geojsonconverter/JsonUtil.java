package us.dot.its.jpo.geojsonconverter;

import lombok.Getter;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

public class JsonUtil {

    static {
        strictJsonMapper = DateJsonMapper.getInstance().rebuild()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }

    /**
     * -- GETTER --
     * Get strict json mapper for round-trip/regression testing.
     * Fails on unknown properties
     */
    @Getter
    final static JsonMapper strictJsonMapper;


}
