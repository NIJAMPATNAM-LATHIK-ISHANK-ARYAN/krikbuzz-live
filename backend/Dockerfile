FROM maven:3.9-eclipse-temurin-24 AS build
WORKDIR /app
COPY . .
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:24-jre
COPY --from=build /app/target/*.jar /app.jar
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "/app.jar"]
