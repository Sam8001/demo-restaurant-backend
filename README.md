# Demo Restaurant Backend

Spring-Boot-Backend für eine Pizzeria mit Speisekarte, Kategorien und Bestellungen. PostgreSQL speichert die Daten. Flyway verwaltet das Datenbankschema.

## Lokal starten

1. Installiere Java 21 und PostgreSQL. Lege lokal die Datenbank `pizzeria` an.
2. Kopiere `.env.example` nach `.env` und ersetze die Platzhalter durch dein lokales PostgreSQL-Passwort und einen privaten Admin-Schlüssel.
3. Die Standardverbindung nutzt `localhost:5432` und den Benutzer `postgres`. Bei Bedarf kannst du `spring.datasource.url` und `spring.datasource.username` in deiner lokalen `.env` ergänzen.
4. Starte die App mit `./gradlew bootRun` bzw. unter Windows mit `.\gradlew.bat bootRun`. Flyway führt offene Migrationen beim Start aus.

Die API läuft standardmäßig auf Port 8080. Mit `GET /api/categories` kannst du den Start prüfen. Geschützte Admin-Aufrufe erwarten den Header `X-Admin-Key` mit deinem lokalen Schlüssel.

Nur `.env.example` gehört ins Repository. Echte Zugangsdaten bleiben in der lokalen `.env` oder werden in der Zielumgebung als Secrets gesetzt.
