# ---------- build stage ----------
# Spring Boot 4.0.6 is built with Maven via the project's own wrapper.
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace

# Maven wrapper + pom first so the dependency layer is cached
COPY .mvn/ .mvn/
COPY mvnw mvnw.cmd pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline

# Sources, then build the executable jar without running tests
COPY src/ src/
RUN ./mvnw -B -ntp clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Non-root runtime user (Debian-based image, so use groupadd/useradd)
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring:spring

COPY --from=build /workspace/target/*.jar app.jar

# The config server address is resolved by Docker DNS (config-server).
# Override any of these with `docker run -e ...` or docker-compose.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom" \
    SPRING_CONFIG_IMPORT="optional:configserver:http://config-server:8888" \
    SPRING_CLOUD_CONFIG_IMPORT_CHECK_ENABLED=false \
    EUREKA_CLIENT_SERVICEURL_DEFAULTZONE="http://eureka:8761/eureka/" \
    EUREKA_INSTANCE_PREFER_IP_ADDRESS=true

EXPOSE 8888

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
