# Stage 1: build JAR
FROM docker.io/library/eclipse-temurin:25-jdk AS build
WORKDIR /app

COPY gradle ./gradle
COPY gradlew build.gradle settings.gradle ./
# Hapus CRLF (kalau file dibuat di Windows) dan beri izin eksekusi
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

COPY src ./src
RUN ./gradlew --no-daemon bootJar -x test && cp build/libs/*.jar app.jar

# Stage 2: jalankan JAR
FROM docker.io/library/eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build --chown=10001:10001 /app/app.jar ./app.jar

# Jangan jalankan sebagai root
USER 10001:10001

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]