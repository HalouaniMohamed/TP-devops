FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package

FROM eclipse-temurin:8-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /src/target/productcatalogue-0.0.1-SNAPSHOT.jar app.jar
COPY product-catalogue.yml app-config.yml
USER app
EXPOSE 8020
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar", "server", "app-config.yml"]
