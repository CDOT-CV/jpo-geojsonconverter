package us.dot.its.jpo.geojsonconverter.pojos.geojson;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class BaseFeatureTest {

    @Test
    public void toStringReturnsEmptyStringWhenSerializationFails() {
        var feature = new BaseFeature<Integer, Point, UnserializableProperties>(
                1, new Point(-105.0, 40.0), new UnserializableProperties()) {};

        assertEquals("", feature.toString());
    }

    static class UnserializableProperties {
        public String getValue() {
            throw new IllegalStateException("cannot serialize");
        }
    }
}
