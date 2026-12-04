package us.dot.its.jpo.geojsonconverter.pojos.geojson.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static us.dot.its.jpo.geojsonconverter.TestResourceUtil.loadResource;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.LineString;

/**
 * Regression tests for the JSON property names of {@link MapNode}.  The published names are
 * "dwidth" and "delevation", as Jackson 2 derived them from the Lombok getters.
 */
public class MapNodeTest {

    private final JsonMapper mapper = DateJsonMapper.getInstance();

    @Test
    public void serializesLowercasePropertyNames() {
        MapNode node = new MapNode();
        node.setDWidth(5);
        node.setDElevation(7);

        JsonNode json = mapper.valueToTree(node);

        assertEquals(5, json.path("dwidth").asInt());
        assertEquals(7, json.path("delevation").asInt());
        assertFalse(json.has("DWidth"));
        assertFalse(json.has("DElevation"));
        assertFalse(json.has("dWidth"));
        assertFalse(json.has("dElevation"));
    }

    @Test
    public void deserializesLowercasePropertyNames() {
        MapNode node = mapper.readValue("{\"dwidth\":5,\"delevation\":7}", MapNode.class);

        assertEquals(5, node.getDWidth());
        assertEquals(7, node.getDElevation());
    }

    @Test
    public void processedMapFixtureRoundTripKeepsNodeElevations() throws IOException {
        String fixture = loadResource("classpath:json/sample.processed-map.json");
        JavaType type = mapper.getTypeFactory().constructParametricType(ProcessedMap.class, LineString.class);

        ProcessedMap<LineString> map = mapper.readValue(fixture, type);
        JsonNode expected = mapper.readTree(fixture);
        JsonNode actual = mapper.valueToTree(map);

        assertTrue(expected.findValues("delevation").size() > 0);
        assertEquals(expected.findValues("delevation"), actual.findValues("delevation"));
    }
}
