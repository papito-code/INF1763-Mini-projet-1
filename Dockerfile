FROM eclipse-temurin:25.0.5.1_2-jre-noble

WORKDIR /app
COPY target/taskflow-*.jar taskflow.jar
ENTRYPOINT ["java", "-jar", "taskflow.jar"]
