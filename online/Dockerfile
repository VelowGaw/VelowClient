FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /work
COPY online/pom.xml online/pom.xml
COPY online/src online/src
COPY src/shared/java/io/github/velowgaw/velow/online src/shared/java/io/github/velowgaw/velow/online
COPY src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java src/shared/java/io/github/velowgaw/velow/modules/CosmeticCatalog.java
COPY src/shared/java/io/github/velowgaw/velow/modules/CosmeticGeometry.java src/shared/java/io/github/velowgaw/velow/modules/CosmeticGeometry.java
RUN mvn -B -f online/pom.xml verify
FROM eclipse-temurin:21-jre
RUN mkdir /data && chown 10001:10001 /data
USER 10001:10001
WORKDIR /app
COPY --from=build /work/online/target/velow-appearance-service-0.1.0-SNAPSHOT.jar /app/service.jar
ENV VELOW_BIND=0.0.0.0 VELOW_PORT=8080 VELOW_DATA=/data
EXPOSE 8080
ENTRYPOINT ["java","-Xms32m","-Xmx192m","-Djdk.httpserver.maxReqTime=20","-Djdk.httpserver.maxRspTime=20","-Djdk.httpserver.maxConnections=128","-jar","/app/service.jar"]
