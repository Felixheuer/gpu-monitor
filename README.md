<div align="center">

![GPU Monitor](gpu.png)

# 🚀 GPU Monitor - System Resource Monitor

**Echtzeit-System-Monitoring mit moderner JavaFX-UI**

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.1-blue.svg)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-red.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-Private-lightgrey.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Linux%20%7C%20macOS-lightgrey.svg)]()

</div>

---

## 📋 Inhaltsverzeichnis

- [Überblick](#-überblick)
- [Features](#-features)
- [Screenshots](#-screenshots)
- [Technologie-Stack](#-technologie-stack)
- [Voraussetzungen](#-voraussetzungen)
- [Installation](#-installation)
- [Verwendung](#-verwendung)
- [Projektstruktur](#-projektstruktur)
- [Konfiguration](#-konfiguration)
- [Troubleshooting](#-troubleshooting)
- [Roadmap](#-roadmap)
- [Lizenz](#-lizenz)

---

## 🎯 Überblick

**GPU Monitor** ist eine moderne, plattformübergreifende Desktop-Anwendung zur Echtzeitüberwachung von Systemressourcen. Die Anwendung bietet eine intuitive Benutzeroberfläche mit interaktiven Diagrammen, konfigurierbaren Alert-Schwellwerten und einem modernen Glassmorphism-Design.

### Hauptfunktionen

- ⚡ **Echtzeit-Monitoring** von CPU, RAM und GPU
- 📊 **Interaktive Charts** mit 60-Sekunden-Verlauf
- 🔔 **Intelligentes Alert-System** mit konfigurierbaren Schwellwerten
- 🎨 **Modernes UI-Design** mit Glassmorphism-Effekten
- 🌐 **Plattformübergreifend** (Windows, Linux, macOS)
- 🔄 **Automatische Updates** jede Sekunde

---

## ✨ Features

### 📈 Echtzeit-Monitoring
- **CPU-Auslastung**: Live-Anzeige der Prozessorauslastung mit detaillierten Informationen
- **RAM-Monitoring**: Gesamter und verwendeter Arbeitsspeicher in Echtzeit
- **GPU-Informationen**: GPU-Name, Vendor und VRAM-Größe
- **Netzwerk-Statistiken**: Datenübertragung (Rx/Tx)

### 📊 Interaktive Visualisierung
- **LineCharts**: Drei separate Diagramme für CPU, RAM und GPU
- **60-Sekunden-Verlauf**: Historische Daten der letzten Minute
- **Animierte Übergänge**: Fließende Animationen bei Datenupdates
- **Farbcodierung**: Individuelle Farben für jede Metrik

### 🔔 Alert-System
- **Konfigurierbare Schwellwerte**: Individuelle Limits für CPU, RAM und GPU
- **Automatische Warnungen**: Popup-Alerts bei Überschreitung
- **Einstellungen-Dialog**: Einfache Anpassung über UI
- **Validierung**: Eingabevalidierung für Schwellwerte (0-100%)

### 🎨 Modernes Design
- **Glassmorphism**: Transparente Karten mit Blur-Effekt
- **Gradient-Hintergründe**: Schöne Farbverläufe
- **Hover-Effekte**: Interaktive Elemente mit visuellem Feedback
- **Dark Theme**: Augenschonendes Design
- **Responsive Layout**: Anpassungsfähiges Fenster

---

## 🖼️ Screenshots

<div align="center">

### Hauptansicht
![Hauptansicht](gpu.png)

*Moderne UI mit Glassmorphism-Design und Echtzeit-Charts*

</div>

---

## 🛠️ Technologie-Stack

### Core Technologies
- **Java 21** - Moderne Programmiersprache mit verbesserter Performance
- **JavaFX 21.0.1** - Modernes GUI-Framework für Desktop-Anwendungen
  - `javafx-controls` - UI-Komponenten (Charts, Buttons, Labels)
  - `javafx-fxml` - XML-basierte UI-Definition

### System Monitoring
- **OSHI 6.4.0** - Plattformübergreifende Hardware-Informationen
  - CPU, RAM, GPU, Netzwerk-Monitoring
  - Funktioniert auf Windows, Linux und macOS

### UI & Logging
- **ControlsFX 11.1.2** - Erweiterte GUI-Komponenten
- **SLF4J 2.0.9** - Logging-API (Abstraktion)
- **Logback 1.4.11** - Logging-Implementierung mit Datei-Rotation

### Build Tools
- **Maven** - Dependency- und Build-Management
- **javafx-maven-plugin** - JavaFX-Anwendungen starten und bauen

---

## 📦 Voraussetzungen

Bevor Sie beginnen, stellen Sie sicher, dass Sie folgende Software installiert haben:

- **Java 21** oder höher
  ```bash
  java -version
  ```
- **Maven 3.6** oder höher
  ```bash
  mvn -version
  ```

### Systemanforderungen
- **Betriebssystem**: Windows 10+, Linux (alle Distributionen), macOS 10.15+
- **RAM**: Mindestens 512 MB verfügbar
- **Festplatte**: ~50 MB für die Anwendung + Dependencies

---

## 🚀 Installation

### 1. Repository klonen
```bash
git clone https://github.com/Felixheuer/gpu-monitor.git
cd gpu-monitor
```

### 2. Dependencies installieren
```bash
mvn clean install
```

Dies lädt automatisch alle benötigten Abhängigkeiten herunter.

---

## 💻 Verwendung

### Start der Anwendung

#### Methode 1: Mit javafx-maven-plugin (Empfohlen)
```bash
mvn clean javafx:run
```

#### Methode 2: Mit Start-Script
```bash
chmod +x run.sh
./run.sh
```

#### Methode 3: Als Fat JAR
```bash
mvn clean package
java -jar target/gpu-monitor-1.0.0.jar
```

### Bedienung

1. **Anwendung starten**: Die Anwendung beginnt automatisch mit dem Monitoring
2. **Charts beobachten**: Die drei Diagramme zeigen die Auslastung über die letzten 60 Sekunden
3. **Info-Panel**: Aktuelle Werte und Systeminformationen werden oben angezeigt
4. **Einstellungen**: Klicken Sie auf "⚙️ Einstellungen" um Alert-Schwellwerte anzupassen
5. **Alerts**: Bei Überschreitung der Schwellwerte erscheinen automatisch Warnungen

### Standard-Schwellwerte
- **CPU**: 80%
- **RAM**: 85%
- **GPU**: 90%

---

## 📁 Projektstruktur

```
gpu-monitor/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── gpumonitor/
│   │   │           ├── GpuMonitorApp.java          # Hauptanwendung
│   │   │           ├── controller/
│   │   │           │   ├── MainController.java     # Haupt-Controller
│   │   │           │   ├── ChartController.java    # Chart-Verwaltung
│   │   │           │   └── InfoPanelController.java # Info-Panel
│   │   │           └── service/
│   │   │               ├── SystemMonitorService.java # OSHI-Monitoring
│   │   │               └── AlertService.java        # Alert-System
│   │   └── resources/
│   │       └── logback.xml                         # Logging-Konfiguration
├── logs/                                           # Log-Dateien
├── target/                                         # Build-Ausgabe
├── pom.xml                                         # Maven-Konfiguration
├── run.sh                                          # Start-Script
├── README.md                                       # Diese Datei
└── gpu.png                                         # Projekt-Bild
```

---

## ⚙️ Konfiguration

### Alert-Schwellwerte anpassen

Die Schwellwerte können über die UI angepasst werden:
1. Klicken Sie auf "⚙️ Einstellungen"
2. Geben Sie neue Werte ein (0-100%)
3. Klicken Sie auf "Speichern"

### Update-Intervall ändern

Das Update-Intervall kann in `MainController.java` angepasst werden:

```java
executorService.scheduleAtFixedRate(() -> {
    // ...
}, 0, 1, TimeUnit.SECONDS); // 1 Sekunde
```

### Logging konfigurieren

Die Logging-Konfiguration befindet sich in `src/main/resources/logback.xml`:

- **Log-Level**: DEBUG, INFO, WARN, ERROR
- **Log-Datei**: `logs/gpu-monitor.log`
- **Rotation**: Täglich

---

## 🔧 Troubleshooting

### JavaFX-Runtime-Fehler

**Problem**: "Zum Ausführen dieser Anwendung benötigte JavaFX-Runtime-Komponenten fehlen"

**Lösung**:
1. Stellen Sie sicher, dass Java 21 installiert ist:
   ```bash
   java -version
   ```

2. Laden Sie alle Dependencies herunter:
   ```bash
   mvn clean dependency:resolve
   ```

3. Verwenden Sie das javafx-maven-plugin:
   ```bash
   mvn clean javafx:run
   ```

4. Falls das Problem weiterhin besteht:
   - Löschen Sie den `target/` Ordner: `rm -rf target/`
   - Führen Sie `mvn clean install` aus
   - Prüfen Sie die Maven-Dependencies: `~/.m2/repository/`

### GPU-Auslastung zeigt 0%

**Hinweis**: OSHI kann grundlegende GPU-Informationen (Name, Vendor, VRAM) auslesen, aber keine detaillierten Nutzungsmetriken. Für echte GPU-Auslastung wäre eine Integration mit:
- **NVIDIA**: NVML (NVIDIA Management Library) via JNI
- **AMD**: ADL (AMD Display Library) via JNI
- **Intel**: Intel Graphics Command Center API

Die aktuelle Implementierung zeigt Platzhalter-Werte für die GPU-Auslastung.

### Performance-Probleme

Falls die Anwendung langsam läuft:
- Reduzieren Sie das Update-Intervall (nicht empfohlen)
- Schließen Sie andere ressourcenintensive Anwendungen
- Prüfen Sie die Systemressourcen

---

## 🗺️ Roadmap

### Geplante Features
- [ ] **GPU-Auslastung**: Integration von NVML/ADL für echte GPU-Metriken
- [ ] **Historische Daten**: Persistenz mit SQLite/H2 für Langzeit-Trends
- [ ] **System Tray**: Minimierung in System Tray mit Notifications
- [ ] **Export-Funktion**: Export von Daten als CSV/JSON
- [ ] **Themes**: Mehrere UI-Themes (Light, Dark, Custom)
- [ ] **Mehrere GPUs**: Unterstützung für Multi-GPU-Systeme
- [ ] **Netzwerk-Details**: Detaillierte Netzwerk-Statistiken
- [ ] **Prozess-Monitoring**: Top-Prozesse nach Ressourcenverbrauch

### Bekannte Einschränkungen
- GPU-Auslastung wird derzeit nicht gemessen (nur Basis-Informationen)
- Keine Persistenz von historischen Daten
- Keine System Tray-Integration

---

## 📝 Lizenz

Dieses Projekt ist für den persönlichen Gebrauch bestimmt.

---

## 🤝 Support

Bei Fragen, Problemen oder Vorschlägen:
- Erstellen Sie ein [Issue](../../issues) auf GitHub
- Kontaktieren Sie den Entwickler

---

## 👨‍💻 Entwickelt mit

- [JavaFX](https://openjfx.io/) - Modernes GUI-Framework
- [OSHI](https://github.com/oshi/oshi) - System-Monitoring
- [Maven](https://maven.apache.org/) - Build-Management

---

<div align="center">

**Made with ❤️ using JavaFX**

⭐ Star this repo if you find it helpful!

</div>
# gpu-monitor
