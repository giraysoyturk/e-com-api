FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY pom.xml /workspace/pom.xml
COPY security-common /workspace/security-common
COPY notification-service/pom.xml /workspace/notification-service/pom.xml
COPY notification-service/src /workspace/notification-service/src

RUN apk add --no-cache maven
RUN mvn -N install:install-file -Dfile=/workspace/pom.xml -DgroupId=com.ecommerce -DartifactId=ecommerce-microservices -Dversion=1.0.0 -Dpackaging=pom
WORKDIR /workspace/security-common
RUN mvn clean install -DskipTests
WORKDIR /workspace/notification-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
COPY --from=build /workspace/notification-service/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
