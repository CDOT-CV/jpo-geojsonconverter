package us.dot.its.jpo.geojsonconverter.utils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import com.github.victools.jsonschema.generator.*;
import com.github.victools.jsonschema.module.jackson.JacksonSchemaModule;
import lombok.extern.slf4j.Slf4j;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.bsm.ProcessedBsm;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.map.ProcessedMap;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.psm.ProcessedPsm;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.rtcm.ProcessedRTCM;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.srm.ProcessedSrm;
import us.dot.its.jpo.geojsonconverter.pojos.spat.ProcessedSpat;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.tim.ProcessedDirectionality;
import us.dot.its.jpo.geojsonconverter.pojos.tim.ProcessedTim;
import us.dot.its.jpo.geojsonconverter.pojos.ssm.ProcessedSsm;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Slf4j
public class SchemaGeneratorUtility {
    private static final String DEFINITIONS_KEY = "$defs";
    private static final String PROPERTIES_KEY = "properties";

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        try {
            // Define the classes for which to generate schemas
            Class<?>[] targetClasses = {ProcessedPsm.class, ProcessedBsm.class, ProcessedMap.class, ProcessedSpat.class,
                    ProcessedRTCM.class, ProcessedSrm.class, ProcessedSsm.class, ProcessedTim.class};

            ObjectMapper objectMapper = DateJsonMapper.getInstance();

            SchemaGeneratorConfigBuilder configBuilder =
                    new SchemaGeneratorConfigBuilder(objectMapper, SchemaVersion.DRAFT_2020_12,
                            OptionPreset.PLAIN_JSON);

            configBuilder.with(new JacksonSchemaModule());

            configBuilder.with(Option.EXTRA_OPEN_API_FORMAT_VALUES)
                    .with(Option.DEFINITIONS_FOR_ALL_OBJECTS)
                    .without(Option.GETTER_METHODS)
                    .without(Option.FLATTENED_ENUMS_FROM_TOSTRING)
                    .without(Option.NONSTATIC_NONVOID_NONGETTER_METHODS)
                    .without(Option.PUBLIC_NONSTATIC_FIELDS)
                    .with(Option.NONPUBLIC_NONSTATIC_FIELDS_WITH_GETTERS)
                    .without(Option.NONPUBLIC_NONSTATIC_FIELDS_WITHOUT_GETTERS);

            // DateJsonMapper writes Durations as decimal seconds, e.g. 34.325
            configBuilder.forTypesInGeneral().withCustomDefinitionProvider((javaType, context) -> {
                if (!Duration.class.equals(javaType.getErasedType())) {
                    return null;
                }
                ObjectNode durationSchema = context.getGeneratorConfig().createObjectNode()
                        .put(context.getKeyword(SchemaKeyword.TAG_TYPE), context.getKeyword(SchemaKeyword.TAG_TYPE_NUMBER));
                return new CustomDefinition(durationSchema, CustomDefinition.INLINE_DEFINITION,
                        CustomDefinition.INCLUDING_ATTRIBUTES);
            });

            SchemaGenerator generator = new SchemaGenerator(configBuilder.build());

            // Find the project root directory
            Path currentPath = Paths.get("").toAbsolutePath();

            File resourcesDir = null;

            if (args.length > 0 && args[0].equals("--output")) {
                resourcesDir = new File(args[1]);
            } else {
                resourcesDir = new File(currentPath.toString(), "src/main/resources/schemas");
            }

            System.out.println("Creating schemas directory at: " + resourcesDir.getAbsolutePath());
            resourcesDir.mkdirs();

            // Generate schemas and save to files
            for (Class<?> targetClass : targetClasses) {
                JsonNode schema = generator.generateSchema(targetClass);

                // Explicitly include virtual SPaT timestamp computed property.
                if (ProcessedSpat.class.equals(targetClass)) {
                    schema = ensureUtcTimeStampTsProperty(schema);
                }
                if (ProcessedTim.class.equals(targetClass)) {
                    schema = ensureProcessedTimDirectionalityValues(schema);
                    schema = allowNullProcessedTimNodeElevations(schema);
                    schema = allowNullProcessedTimNodeLaneWidths(schema);
                }

                // Create the schema file in the resources/schemas directory
                // Add hyphen after "Processed"
                String fileName = targetClass.getSimpleName().replaceAll("(?<=Processed)(?=\\w)", "-").toLowerCase()
                        + ".schema.json";
                File outputFile = new File(resourcesDir, fileName);
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, schema);

                System.out.println(
                        "Generated schema for: " + targetClass.getSimpleName() + " at " + outputFile.getAbsolutePath());
            }

            System.out.println("Schema generation completed successfully.");
            return 0;
        } catch (Exception e) {
            System.err.println("Error generating schemas: " + e.getMessage());
            log.error("Schema generation failed", e);
            return 1;
        }
    }

    private static JsonNode ensureProcessedTimDirectionalityValues(JsonNode schema) {
        if (!(schema instanceof ObjectNode schemaObject)) {
            return schema;
        }

        JsonNode definitionsNode = schemaObject.get(DEFINITIONS_KEY);
        if (!(definitionsNode instanceof ObjectNode definitions)) {
            return schema;
        }

        JsonNode directionalityNode = definitions.get("ProcessedDirectionality");
        if (!(directionalityNode instanceof ObjectNode directionality)) {
            return schema;
        }

        ArrayNode enumValues = directionality.putArray("enum");
        for (ProcessedDirectionality directionalityValue : ProcessedDirectionality.values()) {
            enumValues.add(directionalityValue.getValue());
        }
        return schemaObject;
    }

    private static JsonNode allowNullProcessedTimNodeElevations(JsonNode schema) {
        if (!(schema instanceof ObjectNode schemaObject)) {
            return schema;
        }

        JsonNode itemsNode = schemaObject.path(DEFINITIONS_KEY)
                .path("ProcessedElevationProfile")
                .path(PROPERTIES_KEY)
                .path("nodeElevationMeters")
                .path("items");
        if (!(itemsNode instanceof ObjectNode items)) {
            return schema;
        }

        ArrayNode types = items.putArray("type");
        types.add("number");
        types.add("null");
        return schemaObject;
    }

    private static JsonNode allowNullProcessedTimNodeLaneWidths(JsonNode schema) {
        if (!(schema instanceof ObjectNode schemaObject)) {
            return schema;
        }

        JsonNode itemsNode = schemaObject.path(DEFINITIONS_KEY)
                .path("ProcessedLaneWidthProfile")
                .path(PROPERTIES_KEY)
                .path("nodeLaneWidthMeters")
                .path("items");
        if (!(itemsNode instanceof ObjectNode items)) {
            return schema;
        }

        ArrayNode types = items.putArray("type");
        types.add("number");
        types.add("null");
        return schemaObject;
    }

    private static JsonNode ensureUtcTimeStampTsProperty(JsonNode schema) {
        if (!(schema instanceof ObjectNode schemaObject)) {
            return schema;
        }

        JsonNode propertiesNode = schemaObject.get(PROPERTIES_KEY);
        if (!(propertiesNode instanceof ObjectNode propertiesObject)) {
            return schema;
        }

        if (!propertiesObject.has("utcTimeStampTS")) {
            ObjectNode utcTimeStampTs = propertiesObject.putObject("utcTimeStampTS");
            utcTimeStampTs.put("type", "string");
            utcTimeStampTs.put("format", "date-time");
        }

        return schemaObject;
    }
}
