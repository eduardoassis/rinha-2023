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

# Configurações da JVM otimizadas para baixa memória
# -Xmx450m: heap máximo (deixa ~62MB para metaspace e overhead)
# -XX:+UseZGC: Garbage collector de baixa latência
# -XX:MaxGCPauseMillis=100: máximo de pausa do GC
# -XX:+TieredCompilation: compilação em camadas
# -XX:TieredStopAtLevel=1: para startup mais rápido
ENTRYPOINT ["java", \
    "-Xmx450m", \
    "-XX:+UseZGC", \
    "-XX:MaxGCPauseMillis=100", \
    "-XX:+TieredCompilation", \
    "-XX:TieredStopAtLevel=1", \
    "-jar", \
    "app.jar"]