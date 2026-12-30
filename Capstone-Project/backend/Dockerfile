# Multi-stage Dockerfile for any HMS Spring Boot microservice
# Build with: docker build --build-arg SERVICE_NAME=auth-service -t hms/auth-service ./backend

FROM eclipse-temurin:25-jdk-alpine AS build
ARG SERVICE_NAME
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn ./.mvn
COPY eureka-server/pom.xml ./eureka-server/pom.xml
COPY api-gateway/pom.xml ./api-gateway/pom.xml
COPY auth-service/pom.xml ./auth-service/pom.xml
COPY patient-service/pom.xml ./patient-service/pom.xml
COPY doctor-service/pom.xml ./doctor-service/pom.xml
COPY appointment-service/pom.xml ./appointment-service/pom.xml
COPY billing-service/pom.xml ./billing-service/pom.xml
COPY notification-service/pom.xml ./notification-service/pom.xml

COPY ${SERVICE_NAME}/src ./${SERVICE_NAME}/src

RUN chmod +x mvnw && ./mvnw -pl ${SERVICE_NAME} -am -DskipTests package

FROM eclipse-temurin:25-jre-alpine AS runtime
ARG SERVICE_NAME
WORKDIR /app

RUN addgroup -S hms && adduser -S hms -G hms
COPY --from=build /workspace/${SERVICE_NAME}/target/*.jar /app/app.jar
RUN chown hms:hms /app/app.jar

USER hms
ENV JAVA_OPTS="-Xms128m -Xmx384m -XX:+UseG1GC"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
