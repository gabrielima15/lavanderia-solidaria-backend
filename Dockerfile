# ---------- Build ----------
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline -DskipTests

COPY src ./src
RUN mvn -B -DskipTests package

# ---------- Runtime ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd -r lavanderia && useradd -r -g lavanderia lavanderia

COPY --from=build /app/target/*.jar app.jar

USER lavanderia
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
