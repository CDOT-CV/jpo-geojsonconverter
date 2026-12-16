package us.dot.its.jpo.geojsonconverter.utils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SchemaGeneratorUtilityTest {

    private JsonNode invokeEnsureUtcTimeStampTsProperty(JsonNode schema) throws Exception {
        Method method = SchemaGeneratorUtility.class
                .getDeclaredMethod("ensureUtcTimeStampTsProperty", JsonNode.class);
        method.setAccessible(true);
        return (JsonNode) method.invoke(null, schema);
    }

    @Test
    public void run_withOutputArg_generatesSchemaAndReturnsZero() throws Exception {
        Path outputDir = Files.createTempDirectory("schema-generator-test-");
        int status = SchemaGeneratorUtility.run(new String[] {"--output", outputDir.toString()});

        assertEquals(0, status);

        File spatSchemaFile = outputDir.resolve("processed-spat.schema.json").toFile();
        assertTrue(spatSchemaFile.exists());
        assertTrue(outputDir.resolve("processed-tim.schema.json").toFile().exists());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode schema = mapper.readTree(spatSchemaFile);
        JsonNode properties = schema.path("properties");
        JsonNode utcTimeStampTs = properties.path("utcTimeStampTS");

        assertTrue(utcTimeStampTs.isObject());
        assertEquals("string", utcTimeStampTs.path("type").asString());
        assertEquals("date-time", utcTimeStampTs.path("format").asString());
        assertFalse(properties.has("getUtcTimeStampTS()"));
        assertFalse(properties.has("class()"));
    }

    @ParameterizedTest
    @CsvSource({
            "processed-srm.schema.json, /$defs/ProcessedSignalRequest/properties/estimatedTimeOfArrivalDurationSeconds",
            "processed-srm.schema.json, /$defs/SrmProperties/properties/transitScheduleSeconds",
            "processed-ssm.schema.json, /$defs/ProcessedSignalStatus/properties/estimatedTimeOfArrivalDurationSeconds"})
    public void run_writesDurationPropertiesAsNumbers(String schemaFile, String propertyPointer) throws Exception {
        Path outputDir = Files.createTempDirectory("schema-generator-test-");
        assertEquals(0, SchemaGeneratorUtility.run(new String[] {"--output", outputDir.toString()}));

        JsonNode schema = new ObjectMapper().readTree(outputDir.resolve(schemaFile).toFile());
        JsonNode property = schema.at(propertyPointer);

        // DateJsonMapper writes Durations as decimal seconds, e.g. 34.325
        assertEquals("number", property.path("type").asString(), property.toString());
    }

    @Test
    public void run_withoutOutputValue_returnsOne() {
        int status = SchemaGeneratorUtility.run(new String[] {"--output"});

        assertEquals(1, status);
    }

    @Test
    public void ensureUtcTimeStampTsProperty_addsPropertyWhenMissing() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode schema = mapper.createObjectNode();
        schema.put("type", "object");
        ObjectNode properties = schema.putObject("properties");
        properties.putObject("utcTimeStamp").put("type", "string");

        JsonNode result = invokeEnsureUtcTimeStampTsProperty(schema);

        JsonNode utcTimeStampTs = result.path("properties").path("utcTimeStampTS");
        assertTrue(utcTimeStampTs.isObject());
        assertEquals("string", utcTimeStampTs.path("type").asString());
        assertEquals("date-time", utcTimeStampTs.path("format").asString());
    }

    @Test
    public void ensureUtcTimeStampTsProperty_keepsExistingProperty() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode schema = mapper.createObjectNode();
        ObjectNode properties = schema.putObject("properties");
        ObjectNode existing = properties.putObject("utcTimeStampTS");
        existing.put("type", "string");
        existing.put("format", "custom-format");

        JsonNode result = invokeEnsureUtcTimeStampTsProperty(schema);

        JsonNode utcTimeStampTs = result.path("properties").path("utcTimeStampTS");
        assertEquals("custom-format", utcTimeStampTs.path("format").asString());
    }

    @Test
    public void ensureUtcTimeStampTsProperty_returnsSameNodeWhenPropertiesMissing() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode schema = mapper.createObjectNode();
        schema.put("type", "object");

        JsonNode result = invokeEnsureUtcTimeStampTsProperty(schema);

        assertSame(schema, result);
        assertFalse(result.has("utcTimeStampTS"));
        assertNotNull(result);
    }
}
