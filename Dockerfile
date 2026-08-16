# Factor 5 (Design, Build, Release, Run): this Dockerfile IS the build
# stage - it produces one immutable artifact (the image, tagged with a git
# SHA by CI) that is combined with per-environment config at run time and
# never rebuilt for a different environment.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline
COPY src src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN addgroup --system app && adduser --system --ingroup app app
WORKDIR /app
COPY --from=build /workspace/target/order-service-*.jar app.jar
USER app

# Factor 7 (Port Binding)
EXPOSE 8080

# Factor 9 (Disposability): the orchestrator (docker-compose / Kubernetes)
# uses this to know the process is actually ready to take traffic, and to
# detect a hung process instead of routing to it forever.
HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health/liveness || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
