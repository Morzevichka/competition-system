ARG JAVA_VERSION=25
ARG ALPINE_VERSION=3.24
ARG MAVEN_VERSION=3.9.16

# BUILDER
FROM maven:${MAVEN_VERSION}-amazoncorretto-${JAVA_VERSION}-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN rm -rf /root/.m2 && mvn clean package -DskipTests


# JRE
FROM amazoncorretto:${JAVA_VERSION}-alpine${ALPINE_VERSION} AS corretto-jdk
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
FROM alpine:${ALPINE_VERSION}

ENV JAVA_HOME=/jre
ENV PATH="${JAVA_HOME}/bin:${PATH}"

RUN apk upgrade --no-cache

COPY --from=corretto-jdk /customjre $JAVA_HOME

RUN addgroup -g 1000 java \
    && adduser -HD -G java -u 1000 -s /sh/bin java

WORKDIR /app
COPY --from=builder /app/target/*.jar ./app.jar

RUN chown -R 1000:1000 /app \
    && chmod 755 -R /app

USER java

EXPOSE 8081

ENTRYPOINT ["/jre/bin/java", "-XX:UseAVX=2" ,"-jar", "app.jar"]
