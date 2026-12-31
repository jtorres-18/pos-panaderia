# --- Compilación ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# --- Ejecución ---
FROM eclipse-temurin:21-jre
RUN useradd --system --create-home --shell /usr/sbin/nologin pos
WORKDIR /app
COPY --from=build /app/target/pos.jar app.jar
RUN mkdir -p /app/impresiones && chown -R pos:pos /app
USER pos
EXPOSE 8080
ENV TZ=America/Bogota
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
