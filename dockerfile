FROM eclipse-temurin:25-jdk AS build

WORKDIR /app

COPY gradlew .

COPY gradle gradle/

COPY build.gradle .

COPY settings.gradle .

RUN chmod +x gradlew

RUN ./gradlew dependencies --no-daemon

COPY src src/

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:25-jre

WORKDIR /app

RUN groupadd --system departour_user \
    && useradd --system --gid departour_user --no-create-home --shell /usr/sbin/nologin departour_user

COPY --from=build --chown=departour_user:departour_user /app/build/libs/DeparTour-1.0.0-SNAPSHOT.jar app.jar

USER departour_user

EXPOSE 8080

CMD ["java", "-Xmx512m", "-jar", "app.jar"]