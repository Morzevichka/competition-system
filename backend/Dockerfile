# BUILDER
FROM maven:3.9.16-amazoncorretto-25-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN rm -rf /root/.m2 && mvn clean package -DskipTests


# JRE
FROM amazoncorretto:25-alpine3.24 AS corretto-jdk
RUN apk add --no-cache binutils
WORKDIR /app
COPY --from=builder /app/target/*.jar /app/app.jar

RUN java \
    -Djarmode=tools \
    -jar app.jar \
    extract --layers --launcher

RUN find app/dependencies -name '*.jar' | paste -sd: > /tmp/classpath

RUN jdeps \
    --ignore-missing-deps \
    --recursive \
    --multi-release 25 \
    --class-path "$(cat /tmp/classpath)" \
    --print-module-deps \
    /app/app/application/BOOT-INF/classes \
    >deps.txt

RUN cat deps.txt | paste -sd, > /tmp/dependencies

RUN jlink \
    --verbose \
    --add-modules "$(cat /tmp/dependencies)" \
    --strip-debug \
    --no-man-pages \
    --no-header-files \
    --compress=zip-6 \
    --output /customjre


# STAGE
FROM alpine:3.24
ENV JAVA_HOME=/jre
ENV PATH="${JAVA_HOME}/bin:${PATH}"

COPY --from=corretto-jdk /customjre $JAVA_HOME

ARG APPLICATION_USER=appuser
RUN adduser -HD -u 1000 $APPLICATION_USER

WORKDIR /app
COPY --from=builder /app/target/*.jar /app/app.jar

RUN chown -R $APPLICATION_USER /app \
    && chmod 755 -R /app

USER 1000

EXPOSE 8081

ENTRYPOINT ["/jre/bin/java", "-XX:UseAVX=2" ,"-jar", "app.jar"]