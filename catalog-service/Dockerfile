# Image Docker "layered" : les dépendances (qui changent rarement) sont dans une couche séparée
# du code applicatif -> rebuild et push beaucoup plus rapides.
# Build :  mvn -pl catalog-service -am package -DskipTests && docker build -t shopflow/catalog-service catalog-service
# Alternative sans Dockerfile : mvn -pl catalog-service spring-boot:build-image  (Cloud Native Buildpacks)

FROM eclipse-temurin:21-jre AS extract
WORKDIR /app
COPY target/catalog-service-*.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system spring
USER spring
COPY --from=extract /app/extracted/dependencies/ ./
COPY --from=extract /app/extracted/spring-boot-loader/ ./
COPY --from=extract /app/extracted/snapshot-dependencies/ ./
COPY --from=extract /app/extracted/application/ ./
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]
