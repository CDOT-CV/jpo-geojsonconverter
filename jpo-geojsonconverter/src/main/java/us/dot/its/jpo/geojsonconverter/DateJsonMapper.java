package us.dot.its.jpo.geojsonconverter;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

public class DateJsonMapper {
    static final JsonMapper jsonMapper;

    static {
        // Initialize the JsonMapper for general use
        jsonMapper =
                JsonMapper.builderWithJackson2Defaults()
                    .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                    .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                    .changeDefaultPropertyInclusion(includeValues ->
                            includeValues
                                    .withValueInclusion(NON_NULL) // Applies to normal properties
                                    .withContentInclusion(NON_NULL) // Applies to contained values (e.g. Maps, Optionals)
                    )
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
    }

    public static JsonMapper getInstance() {
        return jsonMapper;
    }

}
