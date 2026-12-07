# Etapa de compilación
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa de ejecución
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /build/target/identity-server.jar app.jar
RUN chown -R appuser:appgroup /app
USER appuser
EXPOSE 9000
ENTRYPOINT ["java", "-jar", "app.jar"]