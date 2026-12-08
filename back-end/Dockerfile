# A primeira etapa usa Maven e Java 21 para testar e empacotar a aplicação.
FROM maven:3.9.13-eclipse-temurin-21-noble AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B package

# A imagem final precisa apenas de Java para executar o JAR gerado.
FROM eclipse-temurin:21-jre-noble
LABEL org.opencontainers.image.authors="Diego Dmitry Silva Santos"
WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/target/netq-audit-log-service-0.1.0-SNAPSHOT.jar /app/app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
