FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 pinmarket
COPY --from=build /workspace/target/pinmarket-api-1.0.0.jar /app/pinmarket-api.jar
USER 10001
EXPOSE 4000
ENTRYPOINT ["java","-jar","/app/pinmarket-api.jar"]
