# Windpark Analyse - Entwicklungsarbeit

Dieses Projekt ist eine Java-Anwendung zur Analyse und Verwaltung von Windkraftanlagen-Daten in Deutschland. Es wurde im Rahmen der Entwicklungsarbeit (EA) im Modul Programmierung erstellt.

## Projektbeschreibung
Die Anwendung liest einen großen Datensatz von Windkraftanlagen ein und führt verschiedene Operationen durch:
- **Datenbereinigung:** Korrektur von vertauschten Koordinaten und Filtern ungültiger Einträge.
- **Analyse:** Statistische Auswertungen (z.B. Gesamtleistung, Anlagen-Anzahl).
- **Graphentheorie:** Aufbau eines Wegenetzes (Graph) basierend auf der Distanz zwischen Anlagen (< 20km).
- **Wartungsplanung:** Berechnung einer effizienten Route für Wartungsteams unter Berücksichtigung von Arbeits- und Reisezeiten.

## Voraussetzungen
- **Java JDK 17** oder höher.
- Die Datei `Windkraftanlagen_DE.csv` muss im Hauptverzeichnis des Projekts liegen.

## Installation & Ausführung

### Option A: Kommandozeile (Terminal)
1. Klonen Sie das Repository oder entpacken Sie das Projekt.
2. Öffnen Sie ein Terminal im Projektverzeichnis.
3. Kompilieren Sie den Code:
   ```bash
   javac -d out -sourcepath src src/*.java
   ```
4. Starten Sie das Programm:
   ```bash
   java -cp out WindParkApp
   ```

### Option B: IntelliJ IDEA
1. Öffnen Sie den Ordner `PROG_EA_Mueed_Shibli` als Projekt in IntelliJ.
2. Markieren Sie den Ordner `src` als **Sources Root** (Rechtsklick -> *Mark Directory as* -> *Sources Root*).
3. Öffnen Sie die Datei `src/WindParkApp.java`.
4. Klicken Sie auf den grünen **Run**-Button (Pfeil) neben der `main`-Methode.
5. *Hinweis:* Falls die CSV-Datei nicht gefunden wird, überprüfen Sie in der *Run Configuration*, ob das **Working Directory** auf das Projekt-Root-Verzeichnis gesetzt ist.

## Projektstruktur
```
PROG_EA_Mueed_Shibli/
|-- src/
|   |-- WindParkApp.java       # Hauptklasse / Einstiegspunkt
|   |-- WindTurbine.java       # Datenmodell
|   |-- WindGraph.java         # Graphen-Logik
|   |-- WindMaintenance.java   # Wartungslogik
|   |-- WindAnalytics.java     # Statistik & Sortierung
|   |-- WindMath.java          # Hilfsfunktionen (Haversine)
|-- Windkraftanlagen_DE.csv    # Datengrundlage
|-- README.md                  # Dokumentation
```
