FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /src
# The libraries change less often than the code, so they get their own cached layer.
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/app.jar app.jar
# A numeric user, because Kubernetes "runAsNonRoot" cannot check a name.
USER 10001
EXPOSE 8030
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
