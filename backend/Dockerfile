# ============================================================================
# Etapa 1: build — compila o projeto com Maven dentro de um container,
# sem exigir Maven instalado na maquina do desenvolvedor nem no host.
# ============================================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copia primeiro so o pom.xml para aproveitar cache de camadas do Docker:
# as dependencias so sao rebaixadas de novo se o pom.xml mudar.
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ============================================================================
# Etapa 2: runtime — imagem final enxuta, so com o JRE e o .jar gerado.
# ============================================================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

# O host (Render/Railway/etc.) injeta a variavel PORT em runtime;
# application.yml ja le server.port a partir dela (${PORT:8080}).
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
