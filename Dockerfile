FROM amazoncorretto:21.0.4-alpine3.20 AS build

WORKDIR /workspace

COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null

COPY src src
RUN ./gradlew --no-daemon bootJar

FROM amazoncorretto:21.0.4-alpine3.20

WORKDIR /app

COPY --from=build /workspace/build/libs/clrew-api-0.0.1-SNAPSHOT.jar app.jar

# 프로파일은 컨테이너 환경변수 SPRING_PROFILES_ACTIVE 로 넘긴다 (local|dev|prod). DB 는 DB_URL/DB_USERNAME/DB_PASSWORD.
ENTRYPOINT ["java", "-jar", "app.jar"]
