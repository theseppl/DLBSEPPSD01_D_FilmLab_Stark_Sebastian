# Dockerfile für FilmLab. Er baut Oberfläche und Backend und packt beides in ein Image.
# Die Datenbank gehört nicht ins Image. Sie liegt außerhalb (lokal PostgreSQL, später Neon).

# Stufe 1 baut die React-Oberfläche. Das Ergebnis liegt danach im Ordner dist.
FROM node:26-bookworm-slim AS frontend-build
WORKDIR /app/frontend
# Zuerst nur die Paketlisten kopieren. Solange sie sich nicht ändern, nutzt Docker die zwischengespeicherte Installation.
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# Stufe 2 baut das Backend mit Maven und legt die fertige Oberfläche hinein.
FROM eclipse-temurin:21-jdk AS backend-build
WORKDIR /app/backend
# Zuerst Maven Wrapper und pom.xml kopieren und die Bibliotheken laden. Dieser Schritt wird dann zwischengespeichert.
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN ./mvnw dependency:go-offline
COPY backend/src src
# Die gebaute Oberfläche kommt in den Ordner static. Diesen Ordner liefert Spring Boot automatisch aus.
COPY --from=frontend-build /app/frontend/dist src/main/resources/static
# Die Tests laufen in der Pipeline, weil sie eine Datenbank brauchen. Beim Bau des Images gibt es keine.
RUN ./mvnw package -DskipTests

# Stufe 3 ist das fertige Image. Es enthält nur die Java-Laufzeit und die JAR-Datei.
FROM eclipse-temurin:21-jre
WORKDIR /app
# Aus Sicherheitsgründen läuft die Anwendung nicht als Administrator.
RUN useradd --system --no-create-home filmlab
USER filmlab
# Der Name der JAR-Datei enthält die Version, deshalb wird sie mit einem Platzhalter kopiert.
COPY --from=backend-build /app/backend/target/*.jar app.jar
# EXPOSE dokumentiert den Port der Anwendung. Veröffentlicht wird er erst beim Start mit der Option -p.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
