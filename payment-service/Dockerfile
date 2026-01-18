FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY pom.xml /workspace/pom.xml
COPY security-common /workspace/security-common
COPY payment-service/pom.xml /workspace/payment-service/pom.xml
COPY payment-service/src /workspace/payment-service/src

RUN apk add --no-cache maven
RUN mvn -N install:install-file -Dfile=/workspace/pom.xml -DgroupId=com.ecommerce -DartifactId=ecommerce-microservices -Dversion=1.0.0 -Dpackaging=pom
WORKDIR /workspace/security-common
RUN mvn clean install -DskipTests
WORKDIR /workspace/payment-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
COPY --from=build /workspace/payment-service/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
