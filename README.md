[![GitHub Release](https://img.shields.io/github/v/release/usdot-jpo-ode/jpo-geojsonconverter)](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/releases) [![Docker Hub Build](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/actions/workflows/dockerhub.yml/badge.svg?branch=develop)](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/actions/workflows/dockerhub.yml?query=branch:develop) [![Tests](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/actions/workflows/ci.yml?query=branch:develop) [![Docker Pulls](https://img.shields.io/docker/pulls/usdotjpoode/geojsonconverter?label=Docker%20Pulls%20%28geojsonconverter%20releases%29)](https://hub.docker.com/r/usdotjpoode/geojsonconverter) [![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=usdot-jpo-ode_jpo-geojsonconverter\&metric=alert_status)](https://sonarcloud.io/project/overview?id=usdot-jpo-ode_jpo-geojsonconverter) [![License](https://img.shields.io/github/license/usdot-jpo-ode/jpo-ode)](https://github.com/usdot-jpo-ode/jpo-ode)

# jpo-geojsonconverter

**US Department of Transportation (USDOT) Intelligent Transportation Systems (ITS) Joint Program Office (JPO) Intersection GeoJSON Converter**

The JPO Intersection GeoJSON Converter is a real-time validator and data converter of JPO-ODE MAP and SPaT JSON based on the SAE J2735 message standard. Messages are consumed from Kafka and validated based on both the SAE J2735 standard and the more robust Connected Transportation Interoperability (CTI) Intersection Implementation Guide Message Requirements (Section 3.3.3). Message validation occurs simultaneously as the GeoJSON converter converts the JPO-ODE MAP and SPaT messages into mappable geoJSON. The JPO Intersection GeoJSON Converter outputs the resulting geoJSON onto Kafka topics. These messages contain validation information that identifies all issues encountered with validation, if any.

```mermaid
flowchart LR

%% Column 0: The Source
subgraph COL0 ["Source"]
    direction TB %% <-- Keep columns vertical
    ODE["ODE (Operational Data Environment)"]
end

%% Column 1: Input Topics
subgraph COL1 ["Kafka - Input Topics"]
    direction TB
    A_Map["topic.OdeMapJson"]
    A_Spat["topic.OdeSpatJson"]
    A_Bsm["topic.OdeBsmJson"]
    A_Psm["topic.OdePsmJson"]
    A_Rtcm["topic.OdeRtcmJson"]
    A_Srm["topic.OdeSrmJson"]
    A_Ssm["topic.OdeSsmJson"]
    A_Tim["topic.OdeTimJson"]
end

%% Column 2: Processing
subgraph COL2 ["Processing Service<br/>(jpo-geojsonconverter)"]
    direction TB
    V_Map["Validate MAP"] --> C_Map["Convert MAP"]
    V_Spat["Validate SPaT"] --> C_Spat["Convert SPaT"]
    V_Bsm["Validate BSM"] --> C_Bsm["Convert BSM"]
    V_Psm["Validate PSM"] --> C_Psm["Convert PSM"]
    V_Rtcm["Validate RTCM"] --> C_Rtcm["Convert RTCM"]
    V_Srm["Validate SRM"] --> C_Srm["Convert SRM"]
    V_Ssm["Validate SSM"] --> C_Ssm["Convert SSM"]
    V_Tim["Validate TIM"] --> C_Tim["Convert TIM"]
end

%% Column 3: Output Topics
subgraph COL3 ["Kafka - Output Topics"]
    direction TB
    O_Map["topic.ProcessedMap"]
    O_MapWKT["topic.ProcessedMapWKT"]
    O_Spat["topic.ProcessedSpat"]
    O_Bsm["topic.ProcessedBsm"]
    O_Psm["topic.ProcessedPsm"]
    O_Rtcm["topic.ProcessedRtcm"]
    O_Srm["topic.ProcessedSrm"]
    O_Ssm["topic.ProcessedSsm"]
    O_Tim["topic.ProcessedTim"]
end

%% ------------------------
%% Wiring: ODE → Input
%% ------------------------
ODE --> A_Map
ODE --> A_Spat
ODE --> A_Bsm
ODE --> A_Psm
ODE --> A_Rtcm
ODE --> A_Srm
ODE --> A_Ssm
ODE --> A_Tim

%% ------------------------
%% Wiring: Input → Validator
%% ------------------------
A_Map --> V_Map
A_Spat --> V_Spat
A_Bsm --> V_Bsm
A_Psm --> V_Psm
A_Rtcm --> V_Rtcm
A_Srm --> V_Srm
A_Ssm --> V_Ssm
A_Tim --> V_Tim

%% ------------------------
%% Wiring: Converter → Output
%% ------------------------
C_Map --> O_Map
C_Map --> O_MapWKT
C_Spat --> O_Spat
C_Bsm --> O_Bsm
C_Psm --> O_Psm
C_Rtcm --> O_Rtcm
C_Srm --> O_Srm
C_Ssm --> O_Ssm
C_Tim --> O_Tim

%% ------------------------
%% Node Coloring
%% ------------------------
classDef odeStyle fill:#ff9800,stroke:#e65100,color:#000,stroke-width:2px;
classDef kafka fill:#9c27b0,stroke:#6a1b9a,color:#fff,stroke-width:2px;
classDef val fill:#000,stroke:#ff9800,color:#fff,stroke-width:2px;
classDef conv fill:#2196f3,stroke:#1565c0,color:#fff,stroke-width:2px;

class ODE odeStyle
class A_Map,A_Spat,A_Bsm,A_Psm,A_Rtcm,A_Srm,A_Ssm,A_Tim,O_Map,O_MapWKT,O_Spat,O_Bsm,O_Psm,O_Rtcm,O_Srm,O_Ssm,O_Tim kafka
class V_Map,V_Spat,V_Bsm,V_Psm,V_Rtcm,V_Srm,V_Ssm,V_Tim val
class C_Map,C_Spat,C_Bsm,C_Psm,C_Rtcm,C_Srm,C_Ssm,C_Tim conv
```

The message validation has been included in the jpo-geojsonconverter in order to prevent too many small microservices from being created. The extent of the current validation that occurs is surface level and is supported by simple verification against a schema that is based on J2735 and the CTI Intersection Implementation Guide. There may be reason to eventually break this feature out into a new, separate repository if more complex validation must be performed.

All stakeholders are invited to provide input to these documents. To provide feedback, we recommend that you create an "issue" in this repository (<https://github.com/usdot-jpo-ode/jpo-geojsonconverter/issues>). You will need a GitHub account to create an issue. If you don’t have an account, a dialog will be presented to you to create one at no cost.

## Release Notes

The current version and release history of the JPO GeoJSON Converter: [Release Notes](<docs/Release_notes.md>)

---

<a name="toc"/>

## Table of Contents

1. [Usage Example](#usage-example)
2. [Configuration](#configuration)
3. [Installation](#installation)
4. [File Manifest](#file-manifest)
5. [Development Setup](#development-setup)
6. [Contact Information](#contact-information)
7. [Contributing](#contributing)
8. [Maven Central](#maven-central)
<!--
#########################################
############# Usage Example #############
#########################################
 -->

<a name="usage-example"/>

## 1. Usage Example

The jpo-geojsonconverter is used to convert the ODE JSON output of MAP, SPaT and BSM messages into GeoJSON ProcessedMap, enhanced ProcessedSpat, GeoJSON ProcessedBsm, and GeoJSON ProcessedPsm messages. In order to verify your jpo-geojsonconverter is functioning, you must run the jpo-ode, then the jpo-geojsonconverter, and then send the jpo-ode raw ASN1 encoded MAP, SPaT and BSM data.

Follow the configuration section to properly configure and launch your jpo-ode and jpo-geojsonconverter.

Run one of the UDP sender Python scripts from the [jpo-ode repository](https://github.com/usdot-jpo-ode/jpo-ode/tree/dev/scripts/tests) to generate some example MAP/SPaT/BSM messages. Make sure to set your DOCKER_HOST_IP environment variable so the script will properly send the ASN1 encoded messages to your locally running JPO-ODE.

Once the message has been sent to the jpo-ode, it will be eventually be decoded and serialized into a JSON string. This string will be placed into the Kafka topics topic.OdeMapJson, topic.OdeSpatJson, and topic.OdeBsmJson. The jpo-geojsonconverter will then transform them into geoJSON. If a user needs WKT formatted GeoJSON, it is possible to turn this on by specifying the geometry.output.mode environment variable to "WKT". Currently WKT does not support the BSM messages.

### <b>Output Message Types</b>

### ProcessedMap

When an OdeMapJson message is processed through the jpo-geojsonconverter, a ProcessedMap message is created. This message is a single JSON object that contains two geoJSON FeatureCollection objects and one regular JSON object.

- *mapFeatureCollection* - Feature Collection for storing all of the unique metadata and geographic data for each lane in an intersection. Mapping this object would display all defined lanes in an OdeMapJson object.
- *connectingLanesFeatureCollection* - Feature Collection for storing all geographic data for connecting lanes within an intersection. When mapped, the feature collection displays a bunch of two point lines connecting each egress lane to all possible and legal traversals to ingress lanes. Useful for visualizing ProcessedSpat data.
- *properties* - General metadata and property values that are important to keep with the processed MAP message but aren't related to any single lane in the intersection. RSU IP, intersection ID, and validation messages are stored here.

[ProcessedMap schema can be found here.](<jpo-geojsonconverter/src/main/resources/schemas/processed-map.schema.json>)

### ProcessedSpat

When an OdeSpatJson message is processed through the jpo-geojsonconverter, a ProcessedSpat message is created. This message is a single JSON object that contains all of the important information within a SPaT message for matching it to a corresponding ProcessedMap message and for identifying its state. There is no geoJSON component to a ProcessedSpat message on its own.

[ProcessedSpat schema can be found here.](<jpo-geojsonconverter/src/main/resources/schemas/processed-spat.schema.json>)

Example ProcessedSpat message:

```json
{
	"schemaVersion": 2,
	"messageType": "SPAT",
	"odeReceivedAt": "2025-07-16T22:55:40.636Z",
	"originIp": "172.18.0.1",
	"asn1": "0381004003807C00134700081132000000E437070010434257925790010232119A11CE800C10D095E495E400808684AF24AF20050434257925790030232119A11CE801C10D095E495E401008684AF24AF200",
	"validationMessages": [
		{
			"message": "CTI-4501 conformance issue: the SPAT 'timeStamp' DE_MinuteOfTheYear is missing"
		},
		{
			"message": "CTI-4501 conformance issue: the intersections 'id.region' DE_RoadRegulatorID is missing"
		},
		{
			"message": "CTI-4501 conformance issue: the state-time-speed 'timing.startTime' DE_TimeMark is missing"
		},
		{
			"message": "CTI-4501 conformance issue: the state-time-speed 'timing.nextTime' DE_TimeMark is missing"
		}
	],
	"intersectionId": 8804,
	"cti4501Conformant": false,
	"revision": 0,
	"status": {
		"manualControlIsEnabled": false,
		"stopTimeIsActivated": false,
		"failureFlash": false,
		"preemptIsActive": false,
		"signalPriorityIsActive": false,
		"fixedTimeOperation": false,
		"trafficDependentOperation": false,
		"standbyOperation": false,
		"failureMode": false,
		"off": false,
		"recentMAPmessageUpdate": false,
		"recentChangeInMAPassignedLanesIDsUsed": false,
		"noValidMAPisAvailableAtThisTime": false,
		"noValidSPATisAvailableAtThisTime": false
	},
	"utcTimeStamp": "2025-07-16T22:55:58.423Z",
	"states": [
		{
			"signalGroup": 1,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		},
		{
			"signalGroup": 2,
			"stateTimeSpeed": [
				{
					"eventState": "protected-Movement-Allowed",
					"timing": {
						"minEndTime": "2025-07-16T22:30:02.4Z",
						"maxEndTime": "2025-07-16T22:30:23.4Z"
					}
				}
			]
		},
		{
			"signalGroup": 3,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		},
		{
			"signalGroup": 4,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		},
		{
			"signalGroup": 5,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		},
		{
			"signalGroup": 6,
			"stateTimeSpeed": [
				{
					"eventState": "protected-Movement-Allowed",
					"timing": {
						"minEndTime": "2025-07-16T22:30:02.4Z",
						"maxEndTime": "2025-07-16T22:30:23.4Z"
					}
				}
			]
		},
		{
			"signalGroup": 7,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		},
		{
			"signalGroup": 8,
			"stateTimeSpeed": [
				{
					"eventState": "stop-And-Remain",
					"timing": {
						"minEndTime": "2025-07-16T22:31:58.6Z",
						"maxEndTime": "2025-07-16T22:31:58.6Z"
					}
				}
			]
		}
	]
}
```

### ProcessedBsm

When an OdeBsmJson message is processed through the jpo-geojsonconverter, a ProcessedBsm message is created. This message is a GeoJSON feature collection that contains extra metadata fields that represents a single BSM.

- *type* - The type of object the JSON is. This will always be a 'Feature'.
- *geometry* - The geometry of the BSM.
- *properties* - The properties of the BSM.
  - *schemaVersion* - The schema version that the JSON object was generated for.
  - *messageType* - The message type the FeatureCollection represents.
  - *odeReceivedAt* - A date-time string representing when the BSM was received by the ODE.
  - *timestamp* - A date-time string representing when the BSM processed and transformed into a ProcessedBsm.
  - *originIp* - An IP string representing the RSU the BSM was generated by if there is a IP present.
  - *validationMessages* - A list of validation messages that specify issues found within the original OdeBsmJson object based on the JSON schema.

[ProcessedBsm schema can be found here.](<jpo-geojsonconverter/src/main/resources/schemas/processed-bsm.schema.json>)

```json
{
	"type": "Feature",
	"geometry": {
		"type": "Point",
		"coordinates": [
			-105.0317754,
			40.5659938
		]
	},
	"properties": {
		"schemaVersion": 2,
		"messageType": "BSM",
		"odeReceivedAt": "2025-07-15T12:25:38.620Z",
		"timeStamp": "2025-07-15T12:25:25.399Z",
		"originIp": "172.18.0.1",
		"asn1": "001480B8494C4C950CD8CDE6E9651116579F22A424DD78FFFFF00761E4FD7EB7D07F7FFF80005F11D1020214C1C0FFC7C016AFF4017A0FF65403B0FD204C20FFCCC04F8FE40C420FFE6404CEFE60E9A10133408FCFDE1438103AB4138F00E1EEC1048EC160103E237410445C171104E26BC103DC4154305C2C84103B1C1C8F0A82F42103F34262D1123198103DAC25FB12034CE10381C259F12038CA103574251B10E3B2210324C23AD0F23D8EFFFE0000209340D10000004264BF00",
		"validationMessages": [],
		"accelSet": {
			"accelLat": 0.0,
			"accelLong": 0.27,
			"accelVert": 0.0,
			"accelYaw": 0.0
		},
		"accuracy": {
			"semiMajor": 9.3,
			"semiMinor": 12.05
		},
		"brakes": {
			"wheelBrakes": {
				"unavailable": true,
				"leftFront": false,
				"leftRear": false,
				"rightFront": false,
				"rightRear": false
			},
			"traction": "unavailable",
			"abs": "unavailable",
			"scs": "unavailable",
			"brakeBoost": "unavailable",
			"auxBrakes": "unavailable"
		},
		"heading": 313.25,
		"id": "31325433",
		"msgCnt": 37,
		"secMark": 25399,
		"size": {
			"width": 190,
			"length": 570
		},
		"speed": 0.28,
		"transmission": "unavailable"
	}
}
```

### ProcessedPsm

When an OdePsmJson message is processed through the jpo-geojsonconverter, a ProcessedPsm message is created. This message is a GeoJSON feature that contains extra metadata fields that represents a single PSM.

- *type* - The type of object the JSON is. This will always be a 'Feature'.
- *geometry* - The geometry of the PSM.
- *properties* - The properties of the PSM.
  - *schemaVersion* - The schema version of the base PSM message.
  - *messageType* - The message type the Feature represents.
  - *odeReceivedAt* - A date-time string representing when the PSM was received by the ODE.
  - *timeStamp* - A date-time string representing the PSM generation time. It uses the time that the ODE was generated as the base timestamp but pulls the milliseconds in the seconds (from the "secMark" field) to represent the PSM generation time.
  - *originIp* - An IP string representing the RSU the PSM was generated by if there is a IP present.
  - *validationMessages* - A list of validation messages that specify issues found within the original OdePsmJson object based on the JSON schema.
  - *basicType* - The basic type of the PSM.
  - *id* - The ID of the PSM.
  - *msgCnt* - The message count of the PSM.
  - *secMark* - J2735 secMark field of the PSM that represents the milliseconds in the seconds of the PSM generation time.
  - *speed* - The speed of the PSM.
  - *heading* - The heading of the PSM.

[ProcessedPsm schema can be found here.](<jpo-geojsonconverter/src/main/resources/schemas/processed-psm.schema.json>)

Example ProcessedPsm message:

```json
{
	"type": "Feature",
	"geometry": {
		"type": "Point",
		"coordinates": [
			-74.27614369999999,
			40.2397377
		]
	},
	"properties": {
		"schemaVersion": 2,
		"messageType": "PSM",
		"odeReceivedAt": "2025-07-25T10:09:36.120Z",
		"timeStamp": "2025-07-25T10:09:03.564Z",
		"originIp": "172.18.0.1",
		"asn1": "00201A0000021BD86891DE75F84DA101C13F042E2214141FFF00022C2000270000000163B2CC79860100",
		"validationMessages": [],
		"basicType": "APEDESTRIAN",
		"id": "24779D7E",
		"msgCnt": 26,
		"secMark": 3564,
		"speed": 0.0,
		"heading": 111.22500000000001
	}
}
```

### ProcessedRtcm

The GeoJSON Converter produces `ProcessedRtcm` objects from `RTCMcorrections` message frames recieved from the ODE.

Validation with reference to the [CTI-4501 specification](https://www.ite.org/ITEORG/assets/File/Standards/CTI%204501v0101.pdf) is performed as required by the Conflict Monitor (CIMMS).

The RTCM decoding functionality can be configured with the `rtcm.full.decode` setting in `application.yaml`.

* If `rtcm.full.decode=true`, the app uses the native `gpsd-client` library to fully decode the RTCM payloads.
* If `rtcm.full.decode=false`, it uses pure Java methods to partially decode the payload.  In partial mode it is only capable of extracting the message types and station IDs for RTCM rev 3 messages.

`ProcessedRtcm` fields:

* *type* - Always 'Feature'
* *geometry* - Point geometry, location of the station from the `FullPositionVector` frame.
* *properties* - Selected properties from the message frame, and decoded from the binary RTCM messages, including:
  * *msgCnt* - Message count
  * *rev* - Must equal "rtcmRev3" to be CTI-4501 compliant, although it is possible to decode rev 2 messages in full decode mode.
  * *messageTypes* - A list of message types from the decoded messages.
  * *stationId* - The station ID from the decoded messages.
  * *messages* - A list of fully or partially decoded messages.  
    * *hex* - The hex-encoded raw RTCM message.
    * *decodedMessage* - The decoded message in JSON format. There are numerous message types, and the structure of this node varies depending on type.

Example `ProcessedRtcm` message:

```json
{
  "type": "Feature",
  "geometry": {
    "type": "Point",
    "coordinates": [
      -111.50943489999999,
      40.660336
    ]
  },
  "properties": {
    "schemaVersion": 1,
    "messageType": "RTCM",
    "odeReceivedAt": "2025-07-28T20:34:11.033Z",
    "originIp": "172.18.0.1",
    "asn1": "001C6D25244028D2D4B29BC25EC0C12C418D300133ED980037BDD1A80C6358121DD4E499FFC6712E91F0D10F4C00F90266005105115939553131053951153939048081393D391400003551492535093114810531313D64513985D880D4B8D0D080BC8109BDBDD080D4B8D0D0023197E4",
    "msgCnt": 82,
    "rev": "rtcmRev3",
    "longitude": -111.50943489999999,
    "latitude": 40.660336,
    "elevation": 2063.0,
    "messageTypes": [
      1005,
      1033
    ],
    "stationId": 2432,
    "messages": [
      {
        "hex": "D300133ED980037BDD1A80C6358121DD4E499FFC6712E91F0D",
        "decodedMessage": {
          "class": "RTCM3",
          "device": "stdin",
          "type": 1005,
          "length": 19,
          "station_id": 2432,
          "system": [
            "GPS",
            "GLONASS"
          ],
          "refstation": true,
          "sro": false,
          "x": -1776533.4842,
          "y": -4507816.005,
          "z": 4133882.4466
        }
      },
      {
        "hex": "D3003E409980144144564E554C4C414E54454E4E4120204E4F4E4500000D5452494D424C4520414C4C4F59144E617620352E3434202F20426F6F7420352E3434008C65F9",
        "decodedMessage": {
          "class": "RTCM3",
          "device": "stdin",
          "type": 1033,
          "length": 62,
          "station_id": 2432,
          "desc": "ADVNULLANTENNA  NONE",
          "setup_id": 0,
          "serial": "",
          "receiver": "TRIMBLE ALLOY",
          "firmware": "Nav 5.44 / Bo"
        }
      }
    ],
    "validationMessages": [
      {
        "message": "CTI-4501 conformance issue: anchorPoint (DF_FullPositionVector) 'utcTime' field: DDateTime is missing."
      }
    ],
    "cti4501Conformant": false
  }
}
```

### ProcessedSrm

The GeoJSON Converter produces `ProcessedSrm` messages from `SignalRequestMessage` (SRM) message frames received from the ODE.

The SRMs are validated with the J2735 JSON schema.  CTI-4501 doesn't have any guidelines for SRMs, so no additional validation is performed beyond J2735 conformance.

SRMs are similar to BSMs in that they are sent from a vehicle and can include the vehicle's location. Unlike BSMs, the location is optional in SRMs, but if it is present it is used as the point geometry of a GeoJSON feature.

It is possible for one SRM to contain requests for multiple lanes at one intersection, or to target more than one intersection, so ProcessedSrm data structures contain a list of requests. We have observed actual data with multiple requests for different lanes in CDOT's installation. The processed structure retains all the requests in the SRM, even if there happened to be requests for more than one intersection.

The Kafka messages for ProcessedSrm use a key containing the RSU ID and VehicleID. The intersection ID and region are not included in the key because of the possibility of a message targeting more than one intersection.

Example `ProcessedSrm` message:

```json
{
  "type": "Feature",
  "geometry": {
    "type": "Point",
    "coordinates": [
      -105.0851191,
      39.5532496
    ]
  },
  "properties": {
    "schemaVersion": 1,
    "messageType": "SRM",
    "odeReceivedAt": "2025-09-26T00:46:10.771Z",
    "originIp": "172.18.0.1",
    "asn1": "001D2F72DC028000050890BD481080201F1A62242F5205200408430AB02F236614C002D4D3841D02CA71A8851970D51C3060",
    "timeStamp": "2025-09-18T06:29:00Z",
    "sequenceNumber": 5,
    "vehicleID": "2031825062",
    "role": "PUBLICTRANSPORT",
    "latitude": 39.5532496,
    "longitude": -105.0851191,
    "elevation": 1679.1000000000001,
    "heading": 21.3,
    "transmission": "UNAVAILABLE",
    "speedMetersPerSecond": 7.74,
    "requests": [
      {
        "intersectionId": 12114,
        "requestID": 4,
        "priorityRequestType": "PRIORITYREQUEST",
        "inboundLaneID": 2,
        "outboundLaneID": 15,
        "estimatedTimeOfArrivalDurationSeconds": 36.145000000
      },
      {
        "intersectionId": 12114,
        "requestID": 5,
        "priorityRequestType": "PRIORITYREQUEST",
        "inboundLaneID": 1,
        "outboundLaneID": 16,
        "estimatedTimeOfArrivalDurationSeconds": 34.325000000
      }
    ],
    "validationMessages": []
  }
}
```


### ProcessedSsm

The GeoJSON Converter produces `ProcessedSsm` messages from `SignalStatusMessage` (SSM) message frames received from the ODE.

The SSMs are validated against the J2735 JSON schema.  CTI-4501 doesn't have any guidelines for SSMs, so no additional validation is performed beyond J2735 conformance.

SSMs are similar to SPATs in that they don't have a geometry of their own but must be matched with a corresponding MAP message to obtain location data. Therefore, ProcessedSsm objects are simple POJOs, not GeoJSON.

Also, like SPATs, SSMs can contain groups of messages for more than one intersection, but it is anticipated that it is unlikely that they actually would, because they are broadcast from RSUs located at one intersection. Therefore, this code takes only the first intersection from any SSM it receives, and logs a warning if an SSM contains more than one intersection. This is the same as how SPATs are treated.

It also would be possible for SSMs to contain responses for more than one vehicle, or for requests for more than one lane for a vehicle. We have not seen examples of SSMs with multiple statuses in a cursory check of one day of data from CDOT, but this scenario seems more likely that it could happen according to the language in the J2735 where SSMs are defined, which describes them as collections of statuses targeted for multiple vehicles and lanes. For this reason, the ProcessedSsm data structure contains a list of statuses.

The Kafka messages for ProcessedSsm use RSU ID and Intersection in the key because they are associated with only one intersection.

Example `ProcessedSsm` message:

```json
{
  "schemaVersion": 1,
  "messageType": "SSM",
  "asn1": "001E2565B8056D601800E8BD482C95E46CC2981028200807C30A9325791B30A6050A08010210C2A4",
  "odeReceivedAt": "2025-09-26T00:55:06.425Z",
  "originIp": "172.18.0.1",
  "timeStamp": "2025-09-18T06:29:28Z",
  "sequenceNumber": 12,
  "statusSequenceNumber": 29,
  "intersectionId": 12114,
  "statusList": [
    {
      "vehicleID": "2031825062",
      "requestID": 4,
      "requesterSequenceNumber": 5,
      "requesterRole": "PUBLICTRANSPORT",
      "inboundOnLaneID": 2,
      "outboundOnLaneID": 15,
      "estimatedTimeOfArrivalDurationSeconds": 34.325000000,
      "status": "PROCESSING"
    },
    {
      "vehicleID": "2031825062",
      "requestID": 5,
      "requesterSequenceNumber": 5,
      "requesterRole": "PUBLICTRANSPORT",
      "inboundOnLaneID": 1,
      "outboundOnLaneID": 16,
      "estimatedTimeOfArrivalDurationSeconds": 34.325000000,
      "status": "PROCESSING"
    }
  ],
  "validationMessages": []
}
```


[Back to top](#toc)

<!--
#########################################
############# Configuration #############
#########################################
 -->

<a name="configuration"/>

### ProcessedTim

The GeoJSON Converter produces `ProcessedTim` messages from `TravelerInformationMessage` (TIM) message frames received from the ODE.

ODE TIMs are structurally validated against the TIM JSON schema. Content-level validation against Interoperability Technical Working Group (ITWG) or Connecting The West (CTW) best practices is planned for a follow-up work item.

#### Transformation Process

When an `OdeTimJson` message is processed through the jpo-geojsonconverter, a `ProcessedTim` message is created through the following transformation steps:

1. **Message Structure**: The `ProcessedTim` is a single JSON object containing:
   - Root-level metadata (message type, timestamps, origin IP, ASN.1 data, etc.)
   - A `dataFrameFeatureCollection` containing GeoJSON Feature objects, one for each dataframe within the incoming TIM.
   - A `location` field containing a representative region point (circle centers and region anchors) for coarse MongoDB 2dsphere indexing
   - Optional IEEE 1609.2 signed-message metadata, including certificate validity timestamps when supplied by the ODE
   - `validationMessages` for J2735/ODE JSON schema issues and TIM conversion failures

2. **Data Frame to Feature Conversion**: Each `TravelerDataFrame` in the TIM message becomes a GeoJSON Feature in the `dataFrameFeatureCollection`:
   - Each data frame within a TIM is assigned a sequential feature ID (0, 1, 2, ...)
   - The geometry is derived from the regions defined in the data frame
   - Properties are extracted from the data frame metadata and content
   - Feature positions and IDs match source data-frame indexes. If a frame fails conversion, its feature is retained with `geometry: null` and any fully converted properties; an indexed diagnostic is added to `validationMessages`. A collection-level failure produces an empty feature collection with a collection-level diagnostic.

3. **Region Geometry Processing**: Regions within each data frame are converted to GeoJSON geometries based on their type:
   - **PATH**: Converted to `LineString` geometry from LL/XY offsets or explicit LL latitude/longitude nodes
   - **CIRCLE**: Converted to a WGS84 geodesic `Polygon`, preserving the encoded radius across UTM-zone boundaries. The circle is approximated with an adaptive number of vertices based on diameter (12-64 vertices)
   - **POLYGON**: Converted to `Polygon` geometry from closed paths
   - If a data frame contains multiple regions, they are combined in source-region order into `MultiLineString`, `MultiPolygon`, or `GeometryCollection` geometries
   - Regions crossing the antimeridian are cut into bounded pieces: closed paths and circles become `MultiPolygon`, and open paths become `MultiLineString`. A split region is kept as one component inside a `GeometryCollection`, even for a single-region frame, so its `geometryIndex` addresses every piece of that source region.

4. **Path Processing**: For PATH regions, coordinates are calculated using:
   - An anchor point (absolute lat/lon) as the starting coordinate when one is present
   - LL or XY offset nodes accumulated from an anchor; LL offsets may also follow an explicit absolute LL node
   - Explicit latitude/longitude nodes in LL or XY node lists, which can establish a path without an anchor
   - Unavailable absolute coordinates clear the current reference; relative nodes are skipped until a valid anchor or absolute node establishes a new one
   - Elevation and lane-width profiles retain source-node order, including attributes on nodes with unavailable coordinates. Synthetic vertices inserted when cutting geometry have no additional source-node profile entries.
   - Zoom scaling factors (2^scale) applied to offset calculations
   - Computed lanes and legacy `oldRegion` definitions are not currently supported

5. **Content Processing**: The content field is processed to extract:
   - **ITIS Codes**: Converted to both numeric codes and human-readable phrases using the generated J2735 `ITIScodes` POJO from `jpo-asn-pojos`
   - **Unknown ITIS Codes**: Preserved numerically and assigned the phrase `unknown`; new standard codes are added by updating the J2735 ASN.1 bundle in `jpo-asn-pojos`
   - **Text Content**: Plain text items are preserved as-is
   - **Content Type**: Identifies the selected J2735 content choice: `advisory` → `ADVISORY`, `workZone` → `WORK_ZONE`, `speedLimit` → `SPEED_LIMIT`, `genericSign` → `GENERIC_SIGN`, or `exitService` → `EXIT_SERVICE`.
   - **Combined Sentence**: All content items are concatenated in order to form a readable sentence

6. **Validity Period Calculation**: The validity period is calculated from:
   - Start time: Derived at minute precision from `startYear` and `startTime` (MinuteOfTheYear). A missing or zero year is inferred from ODE receive time; when the encoded start time cannot be resolved, the frame is retained without a derived finite end time.
   - End time: Calculated by adding `durationTime` (in minutes) to the start time
   - Infinite duration: If `durationTime` equals 32000, the validity period is marked as infinite with an end time of "9999-12-31T23:59:59.999Z"
   - This period describes TIM applicability, not signature lifetime or certificate validity. When the ODE supplies `metadata.certMetadata` (jpo-ode 7.0.0 and later), the PSID, signature generation time, signature expiry time, and certificate validity start and end are reported separately in root-level `signedDataMetadata`; `isCertPresent` records whether the incoming message included the certificate.

7. **Region Information Extraction**: For each region, the following information is extracted:
   - **Region Type**: Determined by checking for circle geometry, closed path flag, or path existence
   - **Elevation Profile**: Default elevation from anchor point, plus node-level elevation offsets
   - **Lane Width Profile**: Default width from region, plus node-level width offsets (for PATH regions only)
   - **Direction Information**: Either directionality (forward/backward/both) or heading sectors (bitstring converted to heading ranges)
   - **Geometry Index**: Zero-based position of the region in the feature geometry. For `Multi*` geometries it indexes the corresponding coordinate component; for `GeometryCollection` it indexes `geometries`. It is omitted when a region cannot be converted.
   - Invalid one-position lines and degenerate or self-intersecting polygon rings are omitted from geometry; their region metadata remains present with no geometry index.

8. **Representative Location Calculation**: The `location` field is the average of at most one position per region across the data frames: the circle center for circle regions or the region anchor. Longitudes use a circular mean, which is independent of region order and keeps dateline-spanning TIMs near ±180. It supports coarse containment or proximity filtering only; it may fall outside the rendered TIM geometry, so consumers must use `dataFrameFeatureCollection` for geometry intersection or roadway-traversal queries. The field is omitted when no region has a valid circle center or anchor.

9. **Validation Messages**: ODE TIMs are structurally validated against the TIM JSON schema. Schema failures are recorded in a root-level `validationMessages` list, matching ProcessedBsm/ProcessedPsm/ProcessedSrm/ProcessedSsm. Content-level Interoperability Technical Working Group (ITWG) or Connecting The West (CTW) best-practice checking is planned for a follow-up that pulls in the TIM validator library.

10. **Kafka Key Generation**: ProcessedTim messages have an `RsuTimKey` containing:
    - RSU IP address (originIp)
    - Packet ID (from the TIM message)
    - Message count (msgCnt)
    and are partitioned using the `RsuTimPartitioner` as follows:
    - If the RSU ID/origin IP is present, messages are grouped by that value
    - If the RSU ID is missing, the complete serialized key is distributed with Kafka's Murmur2 hash; Packet ID is not used alone because it is unique per TIM and provides no useful grouping

[ProcessedTim schema can be found here.](<jpo-geojsonconverter/src/main/resources/schemas/processed-tim.schema.json>)

Example `ProcessedTim` message:

```JSON
{
 "schemaVersion": 2,
 "messageType": "TIM",
 "odeReceivedAt": "2025-10-15T20:19:28.543Z",
 "originIp": "172.27.0.1",
 "asn1": "001F606015120C16D30800002B8ACCEF28080000FD2A2419F4010007A5270F4454E3EBF36000002EE2000022D02890237A6C0011020086C910100001FA525E83B102000F4A4E1E88A9C7D7E6C000005DC4000045A0512046F4D80064010C188C888400",
 "msgCnt": 1,
 "timeStamp": "2025-08-19T18:20:28.543Z",
 "packetId": "16D30800002B8ACCEF",
 "location": {
  "type": "Point",
  "coordinates": [
   -84.4027175,
   33.7569813
  ]
 },
 "validationMessages": [],
 "dataFrameFeatureCollection": {
  "features": [
   {
    "type": "Feature",
    "id": 0,
    "geometry": {
     "type": "LineString",
     "coordinates": [
      [
       -84.4027126287049,
       33.75693611995482
      ],
      [
       -84.40270505113875,
       33.75760914062784
      ]
     ]
    },
    "properties": {
     "deploymentAgencyType": "STATE_OR_LOCAL",
     "validityPeriod": {
      "startTime": "2025-08-19T18:20:28.543Z",
      "endTime": "9999-12-31T23:59:59.999Z",
      "infinite": true
     },
     "priority": 2,
     "regionInfoList": [
      {
       "regionType": "PATH",
       "elevationProfile": {},
       "directionInfo": {
        "directionType": "DIRECTIONALITY",
        "directionality": "forward"
       },
       "laneWidthProfile": {
        "defaultWidthMeters": 15.0
       }
      }
     ],
     "content": {
      "type": "WORK_ZONE",
      "contentItems": [
       {
        "type": "ITIS_CODE",
        "itisCode": 1025,
        "itisPhrase": "road-construction"
       },
       {
        "type": "ITIS_CODE",
        "itisCode": 6948,
        "itisPhrase": "fines-doubled"
       }
      ],
      "sentence": "road-construction fines-doubled"
     }
    }
   },
   {
    "type": "Feature",
    "id": 1,
    "geometry": {
     "type": "LineString",
     "coordinates": [
      [
       -84.4027126287049,
       33.75693611995482
      ],
      [
       -84.40270505113875,
       33.75760914062784
      ]
     ]
    },
    "properties": {
     "deploymentAgencyType": "STATE_OR_LOCAL",
     "validityPeriod": {
      "startTime": "2025-07-29T00:00:28.543Z",
      "endTime": "2025-08-19T00:00:28.543Z",
      "infinite": false
     },
     "priority": 2,
     "regionInfoList": [
      {
       "regionType": "PATH",
       "elevationProfile": {},
       "directionInfo": {
        "directionType": "DIRECTIONALITY",
        "directionality": "forward"
       },
       "laneWidthProfile": {
        "defaultWidthMeters": 15.0
       }
      }
     ],
     "content": {
      "type": "SPEED_LIMIT",
      "contentItems": [
       {
        "type": "ITIS_CODE",
        "itisCode": 268,
        "itisPhrase": "speed-limit"
       },
       {
        "type": "ITIS_CODE",
        "itisCode": 12569,
        "itisPhrase": "n25"
       },
       {
        "type": "ITIS_CODE",
        "itisCode": 8720,
        "itisPhrase": "mPH"
       }
      ],
      "sentence": "speed-limit n25 mPH"
     }
    }
   }
  ],
  "type": "FeatureCollection"
 }
}
```

<a name="configuration"/>

## 2. Configuration

### System Requirements

Recommended machine specs running Docker to run the GeoJsonConverter:

- Minimum RAM: 16 GB
- Minimum storage space: 100 GB
- Supported operating systems:
  - Ubuntu 20.04 Linux (Recommended)
  - Windows 10/11 Professional (Professional version required for Docker virtualization)
  - OSX 10 Mojave

The GeoJsonConverter software can run on most standard Window, Mac, or Linux based computers with
Pentium core processors. Performance of the software will be based on the computing power and available RAM in
the system.  Larger data flows can require much larger space requirements depending on the
amount of data being processed by the software. The GeoJsonConverter software application was developed using the open source programming language Java. If running the GeoJsonConverter outside of Docker, the application requires the Java 21 runtime environment.

### Software Prerequisites

The GeoJsonConverter is a micro service that runs as an independent application but serves the sole purpose of converting JSON objects created by the JPO-ODE via Apache Kafka. To support these JSON objects, the GeoJsonConverter application utilizes some classes from the JPO-ODE. These classes are referenced in the GeoJsonConverter by pulling the built `.jar` artifact from Maven Central. The JPO-ODE is still required to launch Kafka, Zookeeper, the ASN1 decoder and create the required Kafka topics. All other required dependencies will automatically be downloaded and installed as part of the Docker build process.

- Docker: <https://docs.docker.com/engine/installation/>
- Docker-Compose: <https://docs.docker.com/compose/install/>

### Tips and Advice

Read the following guides to familiarize yourself with GeoJsonConverter's Docker and the ODE managed Kafka modules.

- [Docker README](docker.md)
- [ODE Kafka README](https://github.com/usdot-jpo-ode/jpo-ode/blob/dev/kafka.md)

**Installation and Deployment:**

- Docker builds may fail if you are on a corporate network due to DNS resolution errors.
- Windows users may find more information on installing and using Docker [here](https://github.com/usdot-jpo-ode/jpo-ode/wiki/Docker-management).
- Users interested in Kafka may find more guidance and configuration options [here](docker/kafka/README.md).

**Configuration:**

The GeoJsonConverter configuration is customized through the environment variables provided to Docker when Docker-Compose runs the Docker built GeoJsonConverter image. You may customize the Kafka broker endpoint.

**Important!**
You must rename `sample.env` to `.env` in both the [root directory](sample.env) and in [jpo-utils](jpo-utils/sample.env) for Docker to automatically read the file. Do not push this file to source control.

[Back to top](#toc)

<!--
########################################
############# Installation #############
########################################
 -->

<a name="installation"/>

## 3. Installation

The following instructions describe the minimal procedure to fetch, build, and run the main GeoJsonConverter application.

#### Step 0 - For Windows Users Only

If running on Windows, please make sure that your global git config is set up to not convert end-of-line characters during checkout.

Disable `git core.autocrlf` (One Time Only)

```bash
git config --global core.autocrlf false
```

#### Step 1 - Download the Source Code

Note: to avoid cloning redundant local copies of submodules, if you intend to run the entire ConflictVisualizer system, you should instead start with [step 1 of the ConflictVisualizer Installation Guide](https://github.com/usdot-jpo-ode/jpo-conflictvisualizer?tab=readme-ov-file#1-initialize-and-update-submodules) before returning to step 2 below.

The jpo-geojsonconverter software system consists of the following modules hosted in separate Github repositories:

|Name|Visibility|Description|
|----|----------|-----------|
|[jpo-geojsonconverter](https://github.com/usdot-jpo-ode/jpo-geojsonconverter)|public|Contains the public components of the application code.|
|[jpo-ode](https://github.com/usdot-jpo-ode/jpo-ode)|public|Contains the public classes and libraries of the jpo-ode used in the GeoJsonConverter.|

You may download the stable, default branch for ALL of these dependencies by using the following recursive git clone command:

```bash
git clone --recurse-submodules https://github.com/usdot-jpo-ode/jpo-geojsonconverter.git
```

Once you have these repositories obtained, you are ready to build and deploy the application.

#### Step 2 - Build and run jpo-ode application

Navigate to the root directory of the jpo-ode project and run the following command:

```bash
docker-compose up --build -d
docker-compose ps
```

Verify the jpo-ode, kafka, zookeeper, asn1-decoder and asn1-encoder are running before performing step 3.

#### Step 3 - Build and run jpo-geojsonconverter application

The jpo-ode jars are downloaded from Maven Central, so no GitHub token or Maven `settings.xml` is needed to build.

**Notes:**

- Docker builds may fail if you are on a corporate network due to DNS resolution errors.
- In order for Docker to automatically read the environment variable file, you must rename it from `sample.env` to `.env`. **This file will contain private keys, do not put add it to version control.**. A copy of the `sample.env` file must be created in [jpo-utils](jpo-utils/sample.env) in order for the base applications (kafka, mongo, etc.) to start up correctly
- Unless you intend to run geojsonconverter without jpo-ode, replace the contents of docker-compose.yml with those of docker-compose-standalone.yml.

Navigate to the root directory of the jpo-geojsonconverter project and run the following command:

```bash
docker-compose up --build -d
docker-compose ps
```

To bring down the services and remove the running containers run the following command:

```bash
docker-compose down
```

For a fresh restart, run:

```bash
docker-compose down
docker-compose up --build -d
docker-compose ps
```

To completely rebuild from scratch, run:

```bash
docker-compose down
docker-compose rm -fvs
docker-compose up --build -d
docker-compose ps
```

## Environment variables

### Purpose & Usage

#### Runtime Environmental Variables

These variables are required for the image during runtime:

- The `DOCKER_HOST_IP` environment variable is used to communicate with the bootstrap server that the instance of Kafka is running on.
- The `GEOMETRY_OUTPUT_MODE` environmental variable is used to enable the Processed Map topology to create Well Known Text formatted messages on the `topic.ProcessedMapWKT` topic. Options are `GEOJSON_ONLY` or `WKT`, if the variable is not set it will default to `GEOJSON_ONLY`.
-

### Values

In order to utilize Confluent Cloud:

- DOCKER_HOST_IP must be set to the bootstrap server address (excluding the port)

- `KAFKA_TYPE` must be set to "CONFLUENT"
- `CONFLUENT_KEY` must be set to the API key being utilized for CC
- `CONFLUENT_SECRET` must be set to the API secret being utilized for CC

[Back to top](#toc)

<!--
#########################################
############# File Manifest #############
#########################################
 -->

<a name="file-manifest"/>

## 4. File Manifest

This section outlines the software technology stacks of the GeoJsonConverter.

### Containerization and Management

- [Docker](https://www.docker.com/)
- [Docker-Compose](https://docs.docker.com/compose/)

### Messaging

- [Kafka](https://kafka.apache.org/)

### ODE Code

- [Java](https://openjdk.java.net/)
- [Maven](https://maven.apache.org/)
- [Spring Boot](http://spring.io/projects/spring-boot)
- [Logback](https://logback.qos.ch/)
- [SNMP4J](https://www.snmp4j.org/)
- [JUnit](https://junit.org)
- [JMockit](http://jmockit.github.io/)

[Back to top](#toc)

<!--
#############################################
############# Development Setup #############
#############################################
 -->

<a name="development-setup"/>

## 5. Development Setup

### Integrated Development Environment (IDE)

Install the IDE of your choice:

- Eclipse: [https://eclipse.org/](https://eclipse.org/)
- STS: [https://spring.io/tools/sts/all](https://spring.io/tools/sts/all)
- IntelliJ: [https://www.jetbrains.com/idea/](https://www.jetbrains.com/idea/)

### Regenerating JSON Schemas

The project includes JSON schemas for validating processed messages (ProcessedMap, ProcessedSpat, ProcessedBsm, ProcessedPsm). These schemas are automatically generated from the Java POJOs using the SchemaGeneratorUtility.

To regenerate the schemas:

1. Using VS Code:
   - Open the project in VS Code
   - Go to the Run and Debug view
   - Select "SchemaGeneratorUtility" from the dropdown
   - Click the play button or press F5

2. Using command line:

   ```bash
   cd jpo-geojsonconverter
   mvn exec:java -Dexec.mainClass="us.dot.its.jpo.geojsonconverter.utils.SchemaGeneratorUtility" -Dexec.args="--output src/main/resources/schemas"
   ```

The schemas will be generated in `jpo-geojsonconverter/src/main/resources/schemas/`.

### Continuous Integration

GitHub Actions workflows in [.github/workflows](.github/workflows):

- `ci.yml`: runs the Sonar analysis with unit tests, and the `maven-verify` job, which runs the Maven Central release build without signing or uploading.
- `docker.yml`: builds the Docker image on pull requests.
- `dockerhub.yml`: builds and pushes the `usdotjpoode/geojsonconverter` image, only in the usdot-jpo-ode repository.
- `maven-publish-release.yml` and `maven-publish-snapshot.yml`: publish the jar to Maven Central.  See [Maven Central](#maven-central).

[Back to top](#toc)

<!--
###############################################
############# Contact Information #############
###############################################
 -->

<a name="contact-information"/>

## 6. Contact Information

Contact the developers of the GeoJsonConverter application by submitting a [Github issue](https://github.com/usdot-jpo-ode/jpo-geojsonconverter/issues).

### License information

Licensed under the Apache License, Version 2.0 (the "License"); you may not use this
file except in compliance with the License.
You may obtain a copy of the License at <http://www.apache.org/licenses/LICENSE-2.0>
Unless required by applicable law or agreed to in writing, software distributed under
the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either expressed or implied. See the License for the specific language governing
permissions and limitations under the [License](http://www.apache.org/licenses/LICENSE-2.0).

[Back to top](#toc)

<!--
########################################
############# Contributing #############
########################################
 -->

<a name="contributing"/>

## 7. Contributing

Please read our [contributing guide](docs/contributing_guide.md) to learn about our development process, how to propose pull requests and improvements, and how to build and test your changes to this project.

### Source Repositories - GitHub

- Main repository on GitHub (public)
  - <https://github.com/usdot-jpo-ode/jpo-geojsonconverter>
- USDOT ITS JPO ODE on Github (public)
  - <https://github.com/usdot-jpo-ode/jpo-ode>

[Back to top](#toc)

<!--
#########################################
############# Maven Central #############
#########################################
 -->

<a name="maven-central"></a>

## 8. Maven Central

### Use as a Maven Dependency

The `jpo-geojsonconverter` library is deployed to Maven Central.  Each organization that maintains
this repository publishes under its own groupId.  The badges show the latest version each publisher
has released and the latest snapshot; a badge shows "not found" until that publisher has published
one.

| Publisher | groupId | Release | Snapshot |
|-----------|---------|---------|----------|
| [USDOT JPO ODE](https://github.com/usdot-jpo-ode/jpo-geojsonconverter) | `io.github.usdot-jpo-ode` | [![Maven Central](https://img.shields.io/maven-central/v/io.github.usdot-jpo-ode/jpo-geojsonconverter?label=release)](https://central.sonatype.com/artifact/io.github.usdot-jpo-ode/jpo-geojsonconverter) | ![Snapshot](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fcentral.sonatype.com%2Frepository%2Fmaven-snapshots%2Fio%2Fgithub%2Fusdot-jpo-ode%2Fjpo-geojsonconverter%2Fmaven-metadata.xml&label=snapshot) |
| [CDOT](https://github.com/CDOT-CV/jpo-geojsonconverter) | `io.github.cdot-cv` | [![Maven Central](https://img.shields.io/maven-central/v/io.github.cdot-cv/jpo-geojsonconverter?label=release)](https://central.sonatype.com/artifact/io.github.cdot-cv/jpo-geojsonconverter) | ![Snapshot](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fcentral.sonatype.com%2Frepository%2Fmaven-snapshots%2Fio%2Fgithub%2Fcdot-cv%2Fjpo-geojsonconverter%2Fmaven-metadata.xml&label=snapshot) |
| [Neaera Consulting](https://github.com/neaeraconsulting/jpo-geojsonconverter) | `com.neaeraconsulting` | [![Maven Central](https://img.shields.io/maven-central/v/com.neaeraconsulting/jpo-geojsonconverter?label=release)](https://central.sonatype.com/artifact/com.neaeraconsulting/jpo-geojsonconverter) | ![Snapshot](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fcentral.sonatype.com%2Frepository%2Fmaven-snapshots%2Fcom%2Fneaeraconsulting%2Fjpo-geojsonconverter%2Fmaven-metadata.xml&label=snapshot) |

The example below uses `io.github.usdot-jpo-ode`; substitute the groupId of the publisher you want,
and replace `VERSION` with a version from its badge.  Add the library to the `dependencies` element
in the consumer's `pom.xml`:

```xml
<dependencies>
  <dependency>
    <groupId>io.github.usdot-jpo-ode</groupId>
    <artifactId>jpo-geojsonconverter</artifactId>
    <version>VERSION</version>
  </dependency>
</dependencies>
```

Versions published before the move to Maven Central used the groupId `usdot.jpo.ode` and were
published to GitHub Packages.  Projects that used them need to update the groupId, and they no
longer need GitHub Packages credentials.

The library depends on GeoTools (`org.geotools:gt-referencing`), which is published to the OSGeo
repository rather than Maven Central.  The published pom declares the OSGeo repository, but builds
that ignore repositories from dependency poms, such as those behind a mirror, need it in the
consumer's `pom.xml` or the mirror:

```xml
<repositories>
  <repository>
    <id>osgeo</id>
    <name>OSGeo Release Repository</name>
    <url>https://repo.osgeo.org/repository/release/</url>
    <snapshots>
      <enabled>false</enabled>
    </snapshots>
  </repository>
</repositories>
```

To consume snapshots, also add the Central Portal snapshot repository, and use the `-SNAPSHOT`
version shown in the Snapshot badge:

```xml
<repositories>
  <repository>
    <name>Central Portal Snapshots</name>
    <id>central-portal-snapshots</id>
    <url>https://central.sonatype.com/repository/maven-snapshots/</url>
    <releases>
      <enabled>false</enabled>
    </releases>
    <snapshots>
      <enabled>true</enabled>
    </snapshots>
  </repository>
</repositories>
```

Refer to the [Sonatype documentation for Central Portal snapshots](https://central.sonatype.org/publish/publish-portal-snapshots/#consuming-snapshot-releases-for-your-project).

When built from source, the library uses the groupId `io.github.usdot-jpo-ode` regardless of which
fork the source comes from.  The published pom is flattened: it lists its dependencies with
resolved versions and doesn't refer to the Spring Boot parent pom.

#### Dependency versions in Spring Boot applications

The library is built with newer Jackson versions and a different Kafka version than the ones Spring
Boot 4.0 manages.  The jpo-ode libraries need Jackson 3.1, and Jackson 3.1 needs
`jackson-annotations` 2.21.  A Spring Boot application's dependency management takes precedence
over the versions in the published pom, so the application has to set Spring Boot's versions to
match.  Use the `jackson-bom.version`, `jackson-2-bom.version` and `kafka.version` values from
[jpo-geojsonconverter/pom.xml](jpo-geojsonconverter/pom.xml) for the release you consume.

If the application's parent is `spring-boot-starter-parent`, override the properties:

```xml
<properties>
  <jackson-bom.version>3.1.8</jackson-bom.version>
  <jackson-2-bom.version>2.21.5</jackson-2-bom.version>
  <kafka.version>3.9.1</kafka.version>
</properties>
```

If the application imports `spring-boot-dependencies` instead, import the Jackson BOM before it:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>tools.jackson</groupId>
      <artifactId>jackson-bom</artifactId>
      <version>3.1.8</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <!-- spring-boot-dependencies import follows -->
  </dependencies>
</dependencyManagement>
```

### Publishing to Maven Central

The `Publish JAR to the Maven Central Repository` workflows publish the library when a GitHub
release is published (releases) or pre-released (snapshots).  The checked-in build files are the
same in every fork; each fork configures publishing through its GitHub settings.

| Workflow | Trigger | Environment | Version | Publishes to |
|----------|---------|-------------|---------|--------------|
| `maven-publish-release.yml` | A release is published | `maven-central-release` | Must not end `-SNAPSHOT` | Maven Central (permanent) |
| `maven-publish-snapshot.yml` | A pre-release is published | `maven-central-snapshot` | Must end `-SNAPSHOT` | Central Portal snapshots |

Both workflows call the reusable `maven-publish.yml` workflow, which has the shared checks and
publish steps.

The release event runs the workflow from the tagged commit, so tag a commit that contains the
current workflow files.  Set the version in
[jpo-geojsonconverter/pom.xml](jpo-geojsonconverter/pom.xml) before tagging: remove `-SNAPSHOT` for
a release and keep it for a snapshot.  A release can't depend on snapshots, so for a release,
`jpoode.version` must also be a released version of the jpo-ode; the release workflow fails
otherwise.

Before publishing, both workflows check that the tag matches the version.  The tag must be the
version, optionally after a prefix that doesn't end in a digit or `.`, such as
`jpo-geojsonconverter-` or `v`.  For version `4.1.0`, the tags `4.1.0`, `v4.1.0` and
`jpo-geojsonconverter-4.1.0` all match; `jpo-geojsonconverter-14.1.0` does not.

In a fork, include a name for the fork in the prefix, such as `cdot-` in `cdot-4.1.0`.  Forks trade
changes with each other, and fetching from another fork brings its tags along.  On Maven Central the
groupId keeps each fork's versions apart, but a tag has only its name, so two forks that both tag
`jpo-geojsonconverter-4.1.0` would clash.

A pre-release tag must end with `-SNAPSHOT` or a numbered `-SNAPSHOT<n>`.  Without the suffix, the
pre-release would use up the tag the release needs, such as `jpo-geojsonconverter-4.1.0`, since a
tag can't be reused.  Because a snapshot version can be republished but a tag can't, number
successive snapshot tags: `jpo-geojsonconverter-4.1.0-SNAPSHOT1`,
`jpo-geojsonconverter-4.1.0-SNAPSHOT2`, and so on.  Each one publishes version `4.1.0-SNAPSHOT`,
replacing the previous snapshot.

Git tags and Maven versions are separate.  The tag's prefix and snapshot number exist only in Git
and GitHub, and never appear in the published Maven version:

| Git tag | Published Maven version | Version consumers depend on |
|---------|-------------------------|-----------------------------|
| `jpo-geojsonconverter-4.1.0-SNAPSHOT1` | `4.1.0-SNAPSHOT` | `4.1.0-SNAPSHOT` |
| `jpo-geojsonconverter-4.1.0-SNAPSHOT2` | `4.1.0-SNAPSHOT` (replaces the one above) | `4.1.0-SNAPSHOT` |
| `jpo-geojsonconverter-4.1.0` | `4.1.0` | `4.1.0` |

Consumers can't ask for `SNAPSHOT1` or `SNAPSHOT2`: a dependency on `4.1.0-SNAPSHOT` gets whichever
snapshot was published most recently.  To find which commit that is, look at the latest pre-release
on GitHub.  The tag prefix doesn't set the groupId either; the groupId comes from the publishing
repository (see [Variables and Secrets](#variables-and-secrets)).

Don't promote a pre-release to a release.  Its tag points at a commit whose version still ends in
`-SNAPSHOT`, which the release workflow rejects.  To release, update the version number to remove
`-SNAPSHOT`, tag that commit, and publish a new release from the new tag.

GitHub releases and their tags also trigger the other release workflows, such as the DockerHub
image build, which only runs in the usdot-jpo-ode repository.

#### Version Numbers

A version such as `4.1.0-alpha1-SNAPSHOT` has three parts:

* `4.1.0` is the version of the next quarterly release.
* `-alpha1` marks an alpha or beta release: one published before the quarterly release, for
  others to try.  An alpha is early: its features are still changing, and it is tested by the team
  that wrote it.  A beta is nearly done: its features are complete, and it is tested by outside
  users.  The number counts the alpha or beta releases: `-alpha1`, `-alpha2`, and so on.
* `-SNAPSHOT` marks a snapshot, which can be published again and again, each time replacing the
  last.  A version without `-SNAPSHOT` is permanent and can be published only once.

An alpha or beta version can be a snapshot or permanent.  A snapshot suits active development: the
latest code can be published without changing the version.  A permanent alpha or beta release suits
sharing: everyone who uses it gets the same code.

The version moves through these steps:

1. During development, use a snapshot of the next alpha release, such as `4.1.0-alpha1-SNAPSHOT`.
   Publish it as often as needed.
2. When the code is ready to share, remove `-SNAPSHOT` and publish `4.1.0-alpha1`.
3. Then raise the number for the next alpha release, to `4.1.0-alpha2-SNAPSHOT`, since
   `4.1.0-alpha1` can't be published again.
4. For the quarterly release, remove the qualifier and publish `4.1.0`.  To test before the
   quarterly release, you can first publish `4.1.0-SNAPSHOT`.
5. After the quarterly release, start the next version at `4.2.0-alpha1-SNAPSHOT`.

GitHub's "Set as a pre-release" option is used only for snapshots: publishing a GitHub pre-release
always publishes a snapshot.  Alpha, beta, and quarterly releases are published as GitHub releases:

| Version | Kind | Publish on GitHub as | Git tag |
|---------|------|----------------------|---------|
| `4.1.0-alpha1-SNAPSHOT` | Snapshot of an alpha release | Pre-release | `jpo-geojsonconverter-4.1.0-alpha1-SNAPSHOT1` |
| `4.1.0-alpha1` | Alpha release | Release | `jpo-geojsonconverter-4.1.0-alpha1` |
| `4.1.0-SNAPSHOT` | Snapshot of the quarterly release | Pre-release | `jpo-geojsonconverter-4.1.0-SNAPSHOT1` |
| `4.1.0` | Quarterly release | Release | `jpo-geojsonconverter-4.1.0` |

<a name="variables-and-secrets"></a>

#### Variables and Secrets

Variables and secrets are set under **Settings > Secrets and variables > Actions**, except the
publishing credentials, which go in the deployment environments (see below):

| Name | Kind | Where | Purpose |
|------|------|-------|---------|
| `MAVEN_CENTRAL_PUBLISH` | Variable | Repository | Set to `true` to enable publishing.  The workflows are skipped in forks that don't set it. |
| `MAVEN_GROUP_ID` | Variable | Repository | Optional.  Overrides the groupId, which otherwise defaults to `io.github.<owner>` (lowercase). |
| `CENTRAL_TOKEN_USERNAME` | Secret | Both environments | Central Portal user token username. |
| `CENTRAL_TOKEN_PASSWORD` | Secret | Both environments | Central Portal user token password. |
| `GPG_SIGNING_KEY` | Secret | Both environments | ASCII-armored private key used to sign the artifacts. |
| `GPG_SIGNING_KEY_PASSWORD` | Secret | Both environments | Passphrase for the signing key. |

`MAVEN_CENTRAL_PUBLISH` must be a repository (or organization) variable: it is checked in the
job's `if:` condition, which GitHub evaluates before the environment is loaded.  `MAVEN_GROUP_ID`
is the same for both environments, so it is kept at the repository level as well.

The four secrets must be environment secrets.  The publish job doesn't receive repository or
organization secrets, so it can only read the secrets after any required reviewers approve it.

The groupId's namespace must be verified for the publishing account in the
[Central Portal](https://central.sonatype.com/), and snapshots must be enabled for the namespace
there before the snapshot workflow can publish.  The public key of the signing key must be on a
public keyserver, such as `keyserver.ubuntu.com`, so that Maven Central can verify the signatures.
An organization that already publishes the jpo-ode can reuse its namespace, Central Portal token
and signing key.

#### Release Approvals

Each workflow runs in a GitHub deployment environment, configured per repository under
**Settings > Environments**.

* **`maven-central-release`**: add **Required reviewers**.  The release job waits at "Waiting for
  review" until a reviewer approves it, and has no access to the publishing secrets until then.
  Rejecting it publishes nothing.  Turn on **Prevent self-review** to require someone other than
  the person who published the GitHub release to approve it.
* **`maven-central-snapshot`**: reviewers can be added if a fork wants them, or the reviewer list
  can be left empty to not require reviewers.

Approval is the only manual step: the `release` profile sets `autoPublish` in the
`central-publishing-maven-plugin`, so once approved, the artifacts are published to Maven Central
without a separate **Publish** step in the Central Portal.

**Releases on Maven Central are permanent and can't be changed or deleted; snapshots are
overwritten by later snapshots and cleaned up by Sonatype after 90 days.**

The plugin also sets `waitUntil` to `published` and `waitMaxTime` to one hour, so the workflow
fails if publishing fails or takes longer than that.

The `maven-verify` job in the `ci` workflow runs the same build as the publish workflows, without
signing or uploading, so that problems such as javadoc errors show up on pull requests.

[Back to top](#toc)
