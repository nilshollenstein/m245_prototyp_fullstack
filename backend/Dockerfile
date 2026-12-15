FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY src/ src/
# Tests brauchen Docker (Testcontainers) und laufen deshalb vorher mit ./mvnw verify
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 parkshare
COPY --from=build /app/target/backend-*.jar app.jar
USER parkshare
ENV TZ=Europe/Zurich
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
