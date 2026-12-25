# 1) compila
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# 2) roda, só com o Java
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/miniloja-backend-0.0.1-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
