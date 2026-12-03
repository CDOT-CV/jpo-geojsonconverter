package us.dot.its.jpo.geojsonconverter.converter.ssm;

import java.io.IOException;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.asn.j2735.r2024.SignalStatusMessage.SignalStatusMessageMessageFrame;
import us.dot.its.jpo.geojsonconverter.DateJsonMapper;
import us.dot.its.jpo.geojsonconverter.pojos.ssm.ProcessedSsm;
import us.dot.its.jpo.geojsonconverter.utils.ProcessedSchemaVersions;
import static us.dot.its.jpo.geojsonconverter.TestResourceUtil.loadResource;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;

@Slf4j
public class SsmSerializationTest {

    private final static JsonMapper mapper = DateJsonMapper.getInstance();

    @Test
    public void testProcessSsmSerialization() throws IOException {
        final String ssmJson = loadResource("classpath:json/ssm.message-frame.json");
        final String referenceProcessedSsmJson = loadResource("classpath:json/sample.processed-ssm.json");
        SsmConverter ssmConverter = new SsmConverter();
        SignalStatusMessageMessageFrame messageFrame = mapper.readValue(ssmJson, SignalStatusMessageMessageFrame.class);
        ZonedDateTime ingestTime = ZonedDateTime.parse("2025-09-18T06:29:28Z");
        ProcessedSsm processedSsm = ssmConverter.processSsm(messageFrame, ingestTime);

        processedSsm.setAsn1("001E1865B80579181E00F0BD480C95E46CC2981428200408430AA0");
        processedSsm.setSchemaVersion(ProcessedSchemaVersions.PROCESSED_SSM_SCHEMA_VERSION);
        processedSsm.setOriginIp("172.18.0.1");
        processedSsm.setOdeReceivedAt(ingestTime);

        assertThatJson(referenceProcessedSsmJson).isEqualTo(processedSsm.toString());
    }
}
