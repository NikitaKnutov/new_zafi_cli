FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
# Tests need Testcontainers (Docker), unavailable inside docker build; CI runs them.
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:25-jre
RUN ln -sf /usr/share/zoneinfo/Asia/Bishkek /etc/localtime
COPY --from=build /app/target/brokers-client-0.0.1-SNAPSHOT.jar app.jar
ENV DB_HOST=host.docker.internal
ENTRYPOINT ["java", "-jar", "/app.jar"]