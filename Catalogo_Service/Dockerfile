FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src ./src
COPY uploads ./uploads

RUN mvn -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/app.jar
COPY --from=build /workspace/uploads /app/uploads

EXPOSE 10000

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
