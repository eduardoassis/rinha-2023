# Multi-stage build para otimizar tamanho da imagem final

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Build application
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy apenas o JAR compilado
COPY --from=build /app/target/rinha-api.jar app.jar

# Expõe porta 8080
EXPOSE 8080

# Configurações da JVM otimizadas para performance
# -Xmx420m -Xms420m: heap fixo para evitar resize
# -XX:+UseG1GC: G1 GC para melhor throughput
# -XX:MaxGCPauseMillis=50: pausas menores
# -XX:+UseStringDeduplication: reduz uso de memória
ENTRYPOINT ["java", \
    "-Xmx420m", \
    "-Xms420m", \
    "-XX:+UseG1GC", \
    "-XX:MaxGCPauseMillis=50", \
    "-XX:+UseStringDeduplication", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "app.jar"]