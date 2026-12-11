package us.dot.its.jpo.geojsonconverter.converter.rtcm;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import us.dot.its.jpo.asn.j2735.r2024.RTCMcorrections.RTCMcorrectionsMessageFrame;
import us.dot.its.jpo.geojsonconverter.JsonUtil;
import us.dot.its.jpo.geojsonconverter.pojos.ProcessedValidationMessage;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.rtcm.ProcessedRTCM;
import us.dot.its.jpo.geojsonconverter.pojos.geojson.rtcm.RTCMProperties;

import java.util.Set;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Slf4j
public class RTCMConverterTest {

    private static final JsonMapper mapper = JsonUtil.getStrictJsonMapper();

    @ParameterizedTest
    @MethodSource("params")
    public void testProcessRtcm(String rtcmJson, boolean expectCti4501Conformant, String expectValidationMessageIncludes, Long expectUtcTime) {
        RTCMDecoder decoder = new RTCMDecoder(false);
        RTCMConverter converter = new RTCMConverter(decoder);
        RTCMcorrectionsMessageFrame messageFrame = mapper.readValue(rtcmJson, RTCMcorrectionsMessageFrame.class);
        String str = mapper.writeValueAsString(messageFrame);
        log.info(str);
        ProcessedRTCM processedRtcm = converter.processRTCM(messageFrame);
        assertNotNull(processedRtcm);
        RTCMProperties properties = processedRtcm.getProperties();
        assertNotNull(properties);
        assertEquals(82, properties.getMsgCnt());

        log.info(mapper.writeValueAsString(processedRtcm));
        if (expectCti4501Conformant) {
            assertEquals("rtcmRev3", properties.getRev());
            assertThat(properties.getValidationMessages(), hasSize(equalTo(0)));
            assertEquals(true, properties.isCti4501Conformant());
        } else {
            assertThat(properties.getValidationMessages(), hasSize(greaterThanOrEqualTo(1)));
            Set<String> messages = properties.getValidationMessages().stream().map(ProcessedValidationMessage::getMessage).collect(Collectors.toSet());
            assertThat(messages, hasItems(containsString(expectValidationMessageIncludes)));
            assertEquals(false, properties.isCti4501Conformant());
        }
        if (expectUtcTime != null) {
            assertEquals(properties.getUtcTime(), expectUtcTime);
        }
    }

    public static Stream<Arguments> params() {
        return Stream.of(
                Arguments.of( RTCM , false, "DDateTime", null ),
                Arguments.of( RTCM_CTI4501_VALID, true, null,  1753482274168L ),
                Arguments.of( RTCM_REV2_INVALID, false, "DE_RTCM_Revision", null )
        );
    }

    @Test
    public void processRtcmToleratesNonNumericDecodedTypeAndStationId() {
        var converter = new RTCMConverter(decoderReturning("{\"type\":\"unknown\",\"station_id\":\"n/a\"}"));
        var messageFrame = mapper.readValue(RTCM_CTI4501_VALID, RTCMcorrectionsMessageFrame.class);

        ProcessedRTCM processedRtcm = assertDoesNotThrow(() -> converter.processRTCM(messageFrame));

        assertEquals(82, processedRtcm.getProperties().getMsgCnt());
    }

    @Test
    public void processRtcmParsesNumericStringDecodedTypeAndStationId() {
        var converter = new RTCMConverter(decoderReturning("{\"type\":\"1005\",\"station_id\":\"2001\"}"));
        var messageFrame = mapper.readValue(RTCM_CTI4501_VALID, RTCMcorrectionsMessageFrame.class);

        RTCMProperties properties = converter.processRTCM(messageFrame).getProperties();

        assertThat(properties.getMessageTypes(), contains(1005));
        assertEquals(2001, properties.getStationId());
    }

    @Test
    public void processRtcmParsesPaddedAndDecimalStringDecodedTypeAndStationId() {
        var converter = new RTCMConverter(decoderReturning("{\"type\":\" 1005 \",\"station_id\":\"2001.0\"}"));
        var messageFrame = mapper.readValue(RTCM_CTI4501_VALID, RTCMcorrectionsMessageFrame.class);

        RTCMProperties properties = converter.processRTCM(messageFrame).getProperties();

        assertThat(properties.getMessageTypes(), contains(1005));
        assertEquals(2001, properties.getStationId());
    }

    private static RTCMDecoder decoderReturning(String decodedJson) {
        return new RTCMDecoder(false) {
            @Override
            public JsonNode decodeRtcm(String hex) {
                return mapper.readTree(decodedJson);
            }
        };
    }


    public static final String RTCM = """
        {
            "messageId": 28,
            "value": {
                "RTCMcorrections": {
                    "msgCnt": 82,
                    "rev": "rtcmRev3",
                    "anchorPoint": {
                        "long": -1115094349,
                        "lat": 406603360,
                        "elevation": 20630
                    },
                    "msgs": [
                        "D300133ED980037BDD1A80C6358121DD4E499FFC6712E91F0D",
                        "D3003E409980144144564E554C4C414E54454E4E4120204E4F4E4500000D5452494D424C4520414C4C4F59144E617620352E3434202F20426F6F7420352E3434008C65F9"
                    ]
                }
            }
        }
        """;

    public static final String RTCM_CTI4501_VALID = """
        {
            "messageId": 28,
            "value": {
                "RTCMcorrections": {
                    "msgCnt": 82,
                    "rev": "rtcmRev3",
                    "anchorPoint": {
                        "utcTime": {
                            "year": 2025,
                            "month": 7,
                            "day": 25,
                            "hour": 16,
                            "minute": 24,
                            "second": 34168,
                            "offset": -360
                        },
                        "long": -1115094349,
                        "lat": 406603360,
                        "elevation": 20630
                    },
                    "msgs": [
                        "D300133ED980037BDD1A80C6358121DD4E499FFC6712E91F0D",
                        "D3003E409980144144564E554C4C414E54454E4E4120204E4F4E4500000D5452494D424C4520414C4C4F59144E617620352E3434202F20426F6F7420352E3434008C65F9"
                    ]
                }
            }
        }
        """;

    public static final String RTCM_REV2_INVALID = """
            {
              "messageId": 28,
              "value": {
                "RTCMcorrections": {
                  "msgCnt": 82,
                  "rev": "rtcmRev2",
                  "timeStamp": 527040,
                  "msgs": [
                    "66300D0A597E7D7C5A7963686F7D4B4278774F4068414565405145404E6A73775F486841406865534164645A40704779467F7E44405E72517B4F7E727F7F4E6E5342544F47404043517F405145406B4D4D47507E437C7F7F7A59467C7C60466E5B75664B406460657F637D624E7F634E60536670715F4F4740604968734352654040594253595F777E7F70584F475068747C5F767159567E7C5C79634C4A5E546F564B7C675D6E776559627C7C7A465C7D71635577784F404060707F534F7C7F714A665D434360465C55775E6A48476C78767F7F7F646F42757F5F4040505A6C7F7F7B5F564C704043534C6A6F5263534F7E7F530D0A"
                  ]
                }
              }
            }
            """;

}
