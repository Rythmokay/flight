# Builds and runs the backend in a container (used by Render and other hosts).
#
#   docker build -t rythm-backend backend
#   docker run -p 8080:8080 -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... -e JWT_SECRET=... rythm-backend
#
# Settings come from environment variables; see backend/.env.example for the full list.

# ---- Stage 1: compile the code and package it as one .jar file ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Download Gradle and the libraries first. Docker caches this step, so later builds are faster.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies --no-daemon > /dev/null

COPY src src
RUN ./gradlew bootJar --no-daemon \
    && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} app.jar \;

# ---- Stage 2: a small image with only Java and the .jar ----
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar app.jar

# Memory settings for small free servers (512 MB):
#   MaxRAMPercentage  - let Java use up to 75% of the container's memory
#   UseSerialGC       - the garbage collector that uses the least memory
#   TieredStopAtLevel - start faster on a slow CPU
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"

EXPOSE 8080
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
