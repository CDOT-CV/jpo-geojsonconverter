package us.dot.its.jpo.geojsonconverter;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

public class DateJsonMapper {
    final static JsonMapper jsonMapper;

    static {
        // Initialize the ObjectMapper for general use
        jsonMapper =
                JsonMapper.builderWithJackson2Defaults()
                    .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                    .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                    .changeDefaultPropertyInclusion(includeValues -> includeValues.withValueInclusion(NON_NULL))
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
    }

    public static JsonMapper getInstance() {
        return jsonMapper;
    }

}
