# ScrapeLang – Assets

## 1. Asset-Deklarationen

Assets werden innerhalb eines `Sprite`- oder `Stage`-Targets deklariert.

```scrape
public Sprite Katze {
    addCostume("cat-a");
    addCostume("Laufpose", "assets/cat-run.png");
    addSound("meow");
    addSound("eigenerSound", "assets/meow.wav");
}

public Stage Welt {
    addBackdrop("blue-sky");
    addBackdrop("Nacht", "assets/night.svg");
}
```

Signaturen:

- `addCostume("Name");`
- `addCostume("Name", "Pfad");`
- `addBackdrop("Name");`
- `addBackdrop("Name", "Pfad");`
- `addSound("Name");`
- `addSound("Name", "Pfad");`

Der erste Parameter ist der Scrape-/Projektname, der zweite optional ein Dateipfad.

## 2. Relative Pfade

Ein relativer Pfad wird gegen das Verzeichnis der Quelldatei aufgelöst. Die CLI übergibt das Quellverzeichnis als `base_dir`.

Beispielstruktur:

```text
projekt/
├── spiel.scrape
└── assets/
    ├── cat.png
    └── musik.wav
```

```scrape
public Sprite Katze {
    addCostume("Katze", "assets/cat.png");
    addSound("Musik", "assets/musik.wav");
}
```

## 3. Bibliotheks-Lookup

Wenn kein Pfad angegeben ist, wird der Name in der offiziellen Scratch-GUI-Bibliothek gesucht:
- Kostüme
- Hintergründe
- Sounds

Die Bibliotheksdaten werden aus den Scratch-GUI-Library-JSON-Dateien geladen. Ein lokaler Cache liegt unter `~/.scrape_transpiler_library.json` und wird verwendet, wenn er jünger als sieben Tage ist.

Asset-Binärdateien werden vom Scratch-Asset-Server geladen. Die heruntergeladenen Bytes werden anhand des erwarteten MD5-Werts geprüft, bevor sie in das Projekt aufgenommen werden.

## 4. Fallback-Verhalten

Der Transpiler versucht, auch bei fehlenden Assets ein kompilierbares Projekt zu erzeugen.

| Problem | Verhalten |
|---|---|
| Kostümname nicht in Bibliothek und kein Pfad | SVG-Platzhalter mit Fragezeichen |
| Kostümbilddatei fehlt | Platzhalterkostüm |
| SVG ungültig | Platzhalterkostüm |
| Bildformat nicht verarbeitbar | Platzhalterkostüm |
| Hintergrund nicht in Bibliothek | weißer SVG-Hintergrund |
| Sound fehlt | stille WAV-Datei |
| Bibliothek nicht verfügbar | Fallback; Warnung wird ausgegeben |

Ein unbekanntes Kostüm oder ein unbekannter Sound bei `switchCostume`, `playSound` oder `animate` ist ebenfalls eine Warnung, kein harter semantischer Fehler.

## 5. Bildformate

- SVG wird als SVG eingebettet und auf ein `<svg>`-Wurzelelement geprüft.
- PNG wird anhand der PNG-Signatur geprüft.
- Wenn Pillow installiert ist, können weitere Bildformate geöffnet, nach RGBA konvertiert und als PNG gespeichert werden.
- Ohne Pillow wird PNG unterstützt; andere Rasterformate fallen auf Platzhalter zurück.
- `bitmapResolution` und Rotationszentrum werden beim Asset-Metadatensatz hinterlegt.

## 6. Soundformate

Direkt akzeptiert werden WAV und MP3. OGG und FLAC werden mit `ffmpeg` nach WAV konvertiert. Ist `ffmpeg` nicht verfügbar oder schlägt die Konvertierung fehl, wird Stille eingebettet.

Die Asset-Metadaten werden im Scratch-Projekt mit `assetId`, `dataFormat`, `md5ext`, `rate` und `sampleCount` geführt.

## 7. ZIP-Ausgabe

Die SB3-Datei ist ein ZIP-Projekt. Der Generator schreibt `project.json` und alle registrierten Asset-Dateien in das Archiv. Zusätzlich schreibt der Compile-Schritt eine lesbare JSON-Projektdatei neben die SB3-Ausgabe (gleicher Basisname, `.json`).
