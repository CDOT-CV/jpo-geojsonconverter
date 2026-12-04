package us.dot.its.jpo.geojsonconverter.pojos.geojson;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.map.MapFeature;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.map.MapFeatureCollection;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.map.MapProperties;

public class BaseFeatureCollectionTest {

    @Test
    @SuppressWarnings("unchecked")
    public void toStringWritesGeoJsonFeatureCollection() {
        var properties = new MapProperties();
        properties.setLaneId(5);
        var geometry = new LineString(new double[][] {{-105.0, 40.0}, {-105.1, 40.1}});
        var collection = new MapFeatureCollection<LineString>(
                new MapFeature[] {new MapFeature<>(1, geometry, properties)});

        JsonNode json = DateJsonMapper.getInstance().readTree(collection.toString());

        assertEquals("FeatureCollection", json.path("type").asString());
        assertEquals(1, json.path("features").size());
        JsonNode feature = json.path("features").path(0);
        assertEquals("Feature", feature.path("type").asString());
        assertEquals(1, feature.path("id").asInt());
        assertEquals("LineString", feature.path("geometry").path("type").asString());
        assertEquals(5, feature.path("properties").path("laneId").asInt());
    }

    @Test
    public void toStringReturnsEmptyStringWhenSerializationFails() {
        var collection = new BaseFeatureCollection<UnserializableFeature>(
                new UnserializableFeature[] {new UnserializableFeature()}) {};

        assertEquals("", collection.toString());
    }

    static class UnserializableFeature {
        public String getValue() {
            throw new IllegalStateException("cannot serialize");
        }
    }
}
