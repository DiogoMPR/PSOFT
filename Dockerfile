FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/psoft-g1-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 2228
ENTRYPOINT ["java", "-jar", "app.jar"]