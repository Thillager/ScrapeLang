# ScrapeLang – CLI und Projektkonfiguration

## 1. Aufruf

```bash
python transpiler.py <eingabe.scrape> [Optionen]
```

Standardausgabe: `output.sb3`.

## 2. Optionen

| Option | Wirkung |
|---|---|
| `--out <datei.sb3>` | Ausgabedatei festlegen |
| `--watch` | Bei Dateiänderung neu kompilieren |
| `--no-watch` | Watch-Modus deaktivieren |
| `--turbowarp-new` | Nach erfolgreicher Kompilierung TurboWarp neu starten/öffnen |
| `--turbowarp-replace` | Laufende TurboWarp-Instanz ersetzen |
| `--turbowarp-desktop-deb` | TurboWarp unter Linux als `.deb`-Installation starten, nicht Flatpak |
| `--turbowarp-desktop-deb-replace` | Laufende `.deb`-TurboWarp-Instanz ersetzen |
| `--scratch-new` | Scratch Desktop starten |
| `--scratch-replace` | Laufende Scratch-Instanz ersetzen |
| `--help`, `-h` | Hilfe anzeigen |
| `--setting <datei>` / `--settings <datei>` | Projektsettings-Datei laden |

Die CLI-Argumente überschreiben entsprechende Werte aus der Settings-Datei.

## 3. Beispiele

```bash
python transpiler.py spiel.scrape
python transpiler.py spiel.scrape --out build/spiel.sb3
python transpiler.py spiel.scrape --watch
python transpiler.py spiel.scrape --watch --turbowarp-replace
python transpiler.py --setting settings.json
```

## 4. Settings-JSON

Zulässige Schlüssel:

| Schlüssel | Typ | Bedeutung |
|---|---|---|
| `Transpiler` | String | `"Transpiler"` oder `"Detranspiler"` |
| `input` | String | Eingabedatei |
| `output` | String | Ausgabedatei |
| `watch` | Boolean | Watch-Modus |
| `app` | String | Desktop-App-Modus |

Beispiel:

```json
{
  "Transpiler": "Transpiler",
  "input": "spiel.scrape",
  "output": "build/spiel.sb3",
  "watch": true,
  "app": "turbowarp-replace"
}
```

Gültige `app`-Werte:
- `turbowarp-new`
- `turbowarp-replace`
- `scratch-new`
- `scratch-replace`

Unbekannte Settings-Schlüssel werden abgelehnt. `input`, `output` und `app` müssen Strings sein; `watch` muss ein Boolean sein. Die Settings-Datei muss ein JSON-Objekt enthalten.

## 5. Pfadauflösung

Relative Pfade aus CLI-Argumenten werden gegen das aktuelle Arbeitsverzeichnis aufgelöst. Relative Pfade aus einer Settings-Datei werden gegen das Verzeichnis der Settings-Datei aufgelöst.

Relative Assetpfade im Quelltext werden gegen das Verzeichnis der `.scrape`-Datei aufgelöst.

## 6. Watch-Modus

Der Watch-Modus prüft die Änderungszeit der Eingabedatei in einem Intervall von 0,5 Sekunden. Bei Änderung wird neu kompiliert. `Ctrl+C` beendet den Watch-Modus.

Wird eine Desktop-App konfiguriert, wird sie nach erfolgreicher Kompilierung gestartet bzw. ersetzt. Ein fehlgeschlagener Compile-Lauf löst keinen App-Start aus.

## 7. Desktop-Integration

Der Transpiler enthält Launcher-Logik für Scratch Desktop und TurboWarp Desktop. Die konkrete Verfügbarkeit hängt vom Betriebssystem und installierten Desktop-Paketen ab. Unter Linux existieren zusätzliche Pfade für Flatpak- und `.deb`-Installationen. Fenstergeometrie und Fensterzustände können beim Ersetzen einer laufenden Instanz wiederhergestellt werden.

Die Launcher-Optionen sind Komfortfunktionen; sie verändern nicht die ScrapeLang-Grammatik oder den Inhalt der generierten Scratch-Blöcke.
