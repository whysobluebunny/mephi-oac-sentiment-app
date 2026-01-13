# -------- build jar --------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

# -------- build minimal runtime via jlink --------
FROM eclipse-temurin:21-jdk-alpine AS jre
WORKDIR /tmp
RUN apk add --no-cache binutils

RUN jlink \
  --add-modules java.base,java.logging,java.management,java.naming,java.net.http,java.security.jgss,java.security.sasl,java.xml,jdk.unsupported,jdk.crypto.ec,java.desktop,java.instrument \
  --strip-debug --no-man-pages --no-header-files --compress=2 \
  --output /opt/jre

# -------- runtime --------
FROM alpine:3.20
WORKDIR /app

ENV JAVA_HOME=/opt/jre
ENV PATH="$JAVA_HOME/bin:$PATH"
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC"

COPY --from=jre /opt/jre /opt/jre
COPY --from=build /app/target/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
