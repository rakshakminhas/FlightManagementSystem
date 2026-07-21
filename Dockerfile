# --- Stage 1: build the jar with Maven ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# --- Stage 2: lightweight runtime image ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN apk add --no-cache tzdata
ENV TZ=Asia/Kolkata
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Duser.timezone=Asia/Kolkata -jar app.jar --server.port=${PORT}"]
