package us.dot.its.jpo.geojsonconverter.validator;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;

class ProcessedSrmSsmSchemaTest extends AbstractJsonValidatorTest {

    @ParameterizedTest
    @CsvSource({
            "schemas/processed-srm.schema.json, json/sample.processed-srm.json",
            "schemas/processed-srm.schema.json, json/sample.processed-srm-multi.json",
            "schemas/processed-ssm.schema.json, json/sample.processed-ssm.json",
            "schemas/processed-ssm.schema.json, json/sample.processed-ssm-multi.json"})
    void sampleWithDurationSecondsValidatesAgainstSchema(String schema, String sample) {
        var validator = new AbstractJsonValidator("classpath:" + schema) {};

        testJson(validator, new ClassPathResource(sample), true);
    }
}
