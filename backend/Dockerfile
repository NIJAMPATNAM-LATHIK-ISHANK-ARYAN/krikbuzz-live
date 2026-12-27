FROM maven:3.9-eclipse-temurin-24 AS build
WORKDIR /app
COPY . .
RUN printf '<settings><mirrors><mirror><id>google</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > settings.xml
RUN mvn -B -s settings.xml clean package -DskipTests

FROM eclipse-temurin:24-jre
COPY --from=build /app/target/*.jar /app.jar
ENTRYPOINT ["java", "-Duser.timezone=UTC", "-jar", "/app.jar"]
