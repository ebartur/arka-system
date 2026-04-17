FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app
VOLUME /tmp

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY applications/app-service/build/libs/*.jar /app/MsInventory.jar

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djava.security.egd=file:/dev/./urandom"

USER appuser

ENTRYPOINT ["/bin/sh", "-c", "java $JAVA_OPTS -jar /app/MsInventory.jar"]
