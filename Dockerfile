FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN sed -i 's/\r$//' mvnw \
    && sh mvnw -B -DskipTests package \
    && cp target/bookmyshow-*.jar /tmp/app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /tmp/app.jar app.jar
COPY start.sh /app/start.sh
RUN sed -i 's/\r$//' /app/start.sh
CMD ["sh", "/app/start.sh"]