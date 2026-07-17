# ---------- Estágio 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# baixa dependências primeiro para aproveitar cache
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# copia o código e empacota
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Estágio 2: runtime ----------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# usuário sem privilégios
RUN groupadd -r app && useradd -r -g app app
COPY --from=build /workspace/target/*.jar /app/app.jar
RUN chown -R app:app /app
USER app

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
