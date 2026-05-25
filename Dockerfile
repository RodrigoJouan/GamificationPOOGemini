# ============================
# STAGE 1 - Build
# ============================
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ============================
# STAGE 2 - Runtime (imagem enxuta)
# ============================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/gamification-api-*.jar app.jar
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java","-jar","/app/app.jar"]
