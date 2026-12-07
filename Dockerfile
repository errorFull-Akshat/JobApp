FROM amazoncorretto:21-alpine-jdk
COPY target/job-app.jar /app/job-app.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/job-app.jar"]