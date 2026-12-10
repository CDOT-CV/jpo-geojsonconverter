package us.dot.its.jpo.geojsonconverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.geojsonconverter.pojos.spat.ProcessedIntersectionStatusObject;
import us.dot.its.jpo.geojsonconverter.pojos.spat.ProcessedSpat;

/**
 * Regression tests for the global inclusion settings of {@link DateJsonMapper}.
 *
 * <p>The Jackson 2 mapper used {@code setSerializationInclusion(NON_NULL)}, which sets BOTH value
 * inclusion and content inclusion to NON_NULL. Content inclusion governs null values inside
 * containers such as Maps, so null entries in a {@code ProcessedBitstring} (a
 * {@code LinkedHashMap<String, Boolean>}) were omitted from the output.</p>
 */
class DateJsonMapperTest {

    private final JsonMapper mapper = DateJsonMapper.getInstance();

    @Test
    void nullPropertyValuesAreOmitted() {
        ProcessedSpat spat = new ProcessedSpat();
        spat.setIntersectionId(12109);

        JsonNode json = mapper.valueToTree(spat);

        assertEquals(12109, json.get("intersectionId").asInt());
        assertFalse(json.has("revision"), "null POJO property should be omitted: " + json);
        assertFalse(json.has("status"), "null POJO property should be omitted: " + json);
    }

    @Test
    void nullBitstringEntriesAreOmitted() {
        ProcessedIntersectionStatusObject status = new ProcessedIntersectionStatusObject();
        status.put("manualControlIsEnabled", null);

        JsonNode json = mapper.valueToTree(status);

        assertFalse(json.has("manualControlIsEnabled"), "null Map entry should be omitted: " + json);
        assertTrue(json.has("stopTimeIsActivated"), "non-null Map entries should be kept: " + json);
    }

    @Test
    void nullSpatStatusFlagsAreOmitted() {
        ProcessedIntersectionStatusObject status = new ProcessedIntersectionStatusObject();
        status.put("manualControlIsEnabled", null);
        ProcessedSpat spat = new ProcessedSpat();
        spat.setStatus(status);

        JsonNode statusJson = mapper.valueToTree(spat).get("status");

        assertFalse(statusJson.has("manualControlIsEnabled"),
                "null SPaT status flag should be omitted: " + statusJson);
        assertTrue(statusJson.has("stopTimeIsActivated"), "non-null flags should be kept: " + statusJson);
    }
}
