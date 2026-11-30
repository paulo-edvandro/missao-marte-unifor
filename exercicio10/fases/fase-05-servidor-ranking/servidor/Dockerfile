FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /src
COPY . .
RUN chmod +x gradlew && ./gradlew clean build --no-daemon --console=plain

FROM eclipse-temurin:17-jre-jammy
RUN groupadd --gid 10001 marte && useradd --uid 10001 --gid marte --no-create-home marte \
    && mkdir /dados && chown marte:marte /dados
WORKDIR /app
COPY --from=build --chown=marte:marte /src/build/libs/missao-marte-servidor.jar /app/servidor.jar
ENV MISSAOMARTE_DADOS=/dados MISSAOMARTE_ENDERECO=0.0.0.0 PORT=8080
VOLUME ["/dados"]
EXPOSE 8080
USER marte
ENTRYPOINT ["java", "-jar", "/app/servidor.jar"]
