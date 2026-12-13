# syntax=docker/dockerfile:1

# ---- Build stage: compile and package the Quarkus fast-jar with Maven + Temurin 21 ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copy the build definition first so the dependency download is cached
# and only repeated when pom.xml changes.
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src src
# Tests already run in CI (.github/workflows/ci.yml); skipping them keeps image builds fast.
# The jar is built with the prod profile, so it uses PostgreSQL (see application.properties).
RUN mvn -B -q package -DskipTests

# ---- Runtime stage: a small JRE 21 image with the fast-jar layout ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Run as an unprivileged user instead of root.
RUN addgroup -S app && adduser -S -G app app
COPY --from=build --chown=app:app /workspace/target/quarkus-app/lib/ lib/
COPY --from=build --chown=app:app /workspace/target/quarkus-app/*.jar ./
COPY --from=build --chown=app:app /workspace/target/quarkus-app/app/ app/
COPY --from=build --chown=app:app /workspace/target/quarkus-app/quarkus/ quarkus/
USER app

# JVM flags sized for small containers (e.g. Render free, 512 MB): heap from the
# container limit, serial GC, smaller thread stacks, C1 only for a faster start.
# The platform can override them by setting JAVA_TOOL_OPTIONS.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
# Default port; Render and most platforms override it through the PORT variable.
ENV PORT=8085
EXPOSE 8085

ENTRYPOINT ["java", "-Djava.util.logging.manager=org.jboss.logmanager.LogManager", "-jar", "/app/quarkus-run.jar"]
