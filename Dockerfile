# ===== Estágio 1: Build =====
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Cache de dependências: copia apenas o pom primeiro
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copia o código e empacota (testes rodam via `mvn verify`, não no build da imagem)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ===== Estágio 2: Runtime =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuário não-root por segurança
RUN addgroup -S app && adduser -S app -G app
COPY --from=builder /app/target/ideias-de-sucesso.jar app.jar
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
