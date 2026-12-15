# ---- Build stage ----
FROM eclipse-temurin:25-jdk AS build
WORKDIR /build

# Copy build files first so dependency downloads are cached between builds
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B -DskipTests package

# ---- Runtime stage ----
FROM eclipse-temurin:25-jre
WORKDIR /app

# Jar name comes from the pom (artifactId-version), so use a glob
COPY --from=build /build/target/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
