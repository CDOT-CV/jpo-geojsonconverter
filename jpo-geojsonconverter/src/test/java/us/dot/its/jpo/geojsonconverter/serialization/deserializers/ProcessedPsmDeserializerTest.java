package us.dot.its.jpo.geojsonconverter.serialization.deserializers;

import static org.junit.jupiter.api.Assertions.*;
import static us.dot.its.jpo.geojsonconverter.TestResourceUtil.loadResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import us.dot.its.jpo.geojsonconverter.pojos.geojson.Point;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.psm.ProcessedPersonalDeviceUserType;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.psm.ProcessedPsm;

public class ProcessedPsmDeserializerTest {

    @Test
    public void deserializesProcessedPsmFixture() throws IOException {
        byte[] psmBytes = loadResource("classpath:json/sample.processed-psm.json").getBytes(StandardCharsets.UTF_8);

        try (var deserializer = new ProcessedPsmDeserializer<Point>(Point.class)) {
            ProcessedPsm<Point> psm = deserializer.deserialize("topic", psmBytes);
            assertNotNull(psm);

            var props = psm.getProperties();
            assertEquals("PSM", props.getMessageType());
            assertEquals("172.18.0.1", props.getOriginIp());
            assertEquals("24779D7E", props.getId());
            assertEquals(26, props.getMsgCnt());
            assertEquals(3564, props.getSecMark());
            assertEquals(ProcessedPersonalDeviceUserType.APEDESTRIAN, props.getBasicType());
            assertEquals(111.225, props.getHeading(), 1e-9);
            assertEquals(Instant.parse("2025-07-25T10:09:03.564Z"), props.getTimeStamp().toInstant());

            var geometry = psm.getGeometry();
            assertEquals("Point", geometry.getType());
            assertEquals(-74.27614369999999, geometry.getCoordinates()[0]);
            assertEquals(40.2397377, geometry.getCoordinates()[1]);
        }
    }

    @Test
    public void returnsNullForNullData() {
        try (var deserializer = new ProcessedPsmDeserializer<Point>(Point.class)) {
            assertNull(deserializer.deserialize("topic", null));
        }
    }

    @Test
    public void throwsRuntimeExceptionNamingTopicForMalformedJson() {
        byte[] malformed = "{".getBytes(StandardCharsets.UTF_8);

        try (var deserializer = new ProcessedPsmDeserializer<Point>(Point.class)) {
            RuntimeException e = assertThrows(RuntimeException.class,
                    () -> deserializer.deserialize("psm-topic", malformed));
            assertTrue(e.getMessage().contains("Exception deserializing for topic psm-topic"));
        }
    }
}
