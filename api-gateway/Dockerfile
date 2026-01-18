FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY pom.xml /workspace/pom.xml
COPY api-gateway/pom.xml /workspace/app/pom.xml
COPY api-gateway/src /workspace/app/src

RUN apk add --no-cache maven
WORKDIR /workspace/app
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
COPY --from=build /workspace/app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
