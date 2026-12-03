package us.dot.its.jpo.geojsonconverter;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

import java.math.BigDecimal;

public class DateJsonMapper {
    final static JsonMapper jsonMapper;

    static {
        // Initialize the ObjectMapper for general use
        JsonMapper.Builder mapperBuilder =
                JsonMapper.builderWithJackson2Defaults()
                            .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
                        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                        .changeDefaultVisibility(vc -> vc.withVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY))
                        .withCoercionConfig(LogicalType.Enum,
                                cfg -> cfg.setCoercion(CoercionInputShape.EmptyString, CoercionAction.AsNull))
                        .withConfigOverride(BigDecimal.class,
                                o -> o.setFormat(JsonFormat.Value.forShape(JsonFormat.Shape.NUMBER)));
        jsonMapper = mapperBuilder.build();
    }


    public static JsonMapper getInstance() {
        return jsonMapper;
    }

}
