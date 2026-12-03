# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /home

ARG MAVEN_GITHUB_ORG
ENV MAVEN_GITHUB_ORG=$MAVEN_GITHUB_ORG

COPY ./jpo-geojsonconverter/pom.xml ./jpo-geojsonconverter/
COPY ./jpo-geojsonconverter/settings.xml ./jpo-geojsonconverter/

# The GitHub Packages token should be passed as a BuildKit secret (id MAVEN_GITHUB_TOKEN), which is
# exposed only to the RUN steps that need it and never stored in the image or its history:
#   docker build --secret id=MAVEN_GITHUB_TOKEN,env=MAVEN_GITHUB_TOKEN --build-arg MAVEN_GITHUB_ORG=<org> .
#
# DEPRECATED fallback: --build-arg MAVEN_GITHUB_TOKEN=<token> still works, so pipelines that have not
# switched to the secret yet keep building. A build arg is recorded in the image history, so remove
# this ARG once every pipeline passes the secret. When both are given, the secret wins.
ARG MAVEN_GITHUB_TOKEN=""

# Download dependencies alone to cache them first
WORKDIR /home/jpo-geojsonconverter
RUN --mount=type=secret,id=MAVEN_GITHUB_TOKEN,required=false \
    if [ -s /run/secrets/MAVEN_GITHUB_TOKEN ]; then MAVEN_GITHUB_TOKEN="$(cat /run/secrets/MAVEN_GITHUB_TOKEN)"; fi \
    && [ -n "$MAVEN_GITHUB_TOKEN" ] || { echo "MAVEN_GITHUB_TOKEN not provided; pass --secret id=MAVEN_GITHUB_TOKEN,env=MAVEN_GITHUB_TOKEN" >&2; exit 1; } \
    && export MAVEN_GITHUB_TOKEN \
    && mvn -s settings.xml dependency:resolve

# Copy the source code and build the geojson converter
COPY ./jpo-geojsonconverter/src ./src
RUN --mount=type=secret,id=MAVEN_GITHUB_TOKEN,required=false \
    if [ -s /run/secrets/MAVEN_GITHUB_TOKEN ]; then MAVEN_GITHUB_TOKEN="$(cat /run/secrets/MAVEN_GITHUB_TOKEN)"; fi \
    && [ -n "$MAVEN_GITHUB_TOKEN" ] || { echo "MAVEN_GITHUB_TOKEN not provided; pass --secret id=MAVEN_GITHUB_TOKEN,env=MAVEN_GITHUB_TOKEN" >&2; exit 1; } \
    && export MAVEN_GITHUB_TOKEN \
    && mvn -s settings.xml install -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /home

# Upgrade base image packages so cached base layers still get OS security fixes (e.g. brotli-libs, CVE-2026-111497)
# and install gpsdecode tool for RTCM decoding
RUN apk --no-cache upgrade \
    && apk --no-cache add gpsd-clients

COPY --from=builder /home/jpo-geojsonconverter/src/main/resources/application.yaml /home
COPY --from=builder /home/jpo-geojsonconverter/src/main/resources/logback.xml /home
COPY --from=builder /home/jpo-geojsonconverter/target/jpo-geojsonconverter.jar /home

ENTRYPOINT ["java", \
	"-Djava.rmi.server.hostname=$DOCKER_HOST_IP", \
	"-Dcom.sun.management.jmxremote.port=9090", \
	"-Dcom.sun.management.jmxremote.rmi.port=9090", \
	"-Dcom.sun.management.jmxremote", \
	"-Dcom.sun.management.jmxremote.local.only=true", \
	"-Dcom.sun.management.jmxremote.authenticate=false", \
	"-Dcom.sun.management.jmxremote.ssl=false", \
	"-Dlogback.configurationFile=/home/logback.xml", \
	"-jar", \
	"/home/jpo-geojsonconverter.jar"]