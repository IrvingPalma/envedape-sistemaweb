FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
# Carlito reemplaza a Calibri en los reportes PDF
RUN apt-get update \
 && apt-get install -y --no-install-recommends fontconfig fonts-crosextra-carlito \
 && rm -rf /var/lib/apt/lists/*
ENV TZ=America/Lima
WORKDIR /app
COPY --from=build /app/target/sistemaweb-0.0.1-SNAPSHOT.jar app.jar
RUN useradd --system app
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
