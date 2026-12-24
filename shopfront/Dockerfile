FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:8-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /src/target/shopfront-0.0.1-SNAPSHOT.jar app.jar
USER app
EXPOSE 8010
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
