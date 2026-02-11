FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -f pom.xml -pl notifications-core -am -DskipTests clean package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/notifications-core/target/notifications-core.jar app.jar
ENV DEMO_MODE=sync
ENTRYPOINT ["sh", "-c", "java -jar app.jar ${DEMO_MODE}"]
