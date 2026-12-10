# ScrapeLang – Dokumentation

**Referenzstand:** `Transpiler.py v7.0`  
**Sprache:** ScrapeLang (`.scrape`)  
**Zielplattform:** Scratch 3.0 / `.sb3`

Willkommen in der technischen Dokumentation von ScrapeLang. Diese Dokumentation beschreibt die Sprache so, wie sie im bereitgestellten Transpiler implementiert ist. Sie ist als Referenz für Menschen und als Wissensbasis für Dokumentations-Scraper, Code-Assistenten und andere KI-Systeme strukturiert.

## Dokumentationsumfang

| Dokument | Inhalt |
|---|---|
| [Sprachreferenz](language-reference.md) | Dateiaufbau, Targets, Events, Statements, Variablen, Listen, Kontrollfluss |
| [Ausdrücke und Operatoren](expressions.md) | Literale, Operatoren, Mathematik, Sensorik, String- und Listen-Reporter |
| [Befehlsreferenz](commands.md) | Eingebaute Scratch-Befehle mit Signaturen |
| [Erweiterungen](extensions.md) | Namespaces, Extension-Events, Low-Level-API |
| [Assets](assets.md) | Kostüme, Hintergründe, Sounds, Bibliothek, Fallbacks |
| [Compiler und Diagnosen](compiler.md) | Compilerphasen, Parser-Recovery, semantische Prüfung, Diagnosemodell |
| [CLI und Projektkonfiguration](cli.md) | Kommandozeile, Settings, Watch-Modus, Desktop-Launcher |
| [Beispiele](examples.md) | Vollständige und fokussierte ScrapeLang-Beispiele |
| [Implementierungsgrenzen](implementation-notes.md) | Präzise Hinweise zu Verhalten, Einschränkungen und nicht belegten Annahmen |

## Was ist ScrapeLang?

ScrapeLang ist eine Java-ähnliche textuelle Sprache zur Beschreibung von Scratch-Projekten. Der Transpiler übersetzt `.scrape`-Quelltext in ein Scratch-3.0-Projekt (`.sb3`). Die erzeugte SB3-Datei enthält Projektmetadaten, Targets, Scratch-VM-Blöcke und referenzierte Assets.

ScrapeLang ist **kein allgemeines Java**. Die Syntax ist an Java angelehnt, aber die verfügbaren Konstrukte, Operatoren, Typen und Laufzeitfunktionen richten sich nach Scratch 3.0 und den im Transpiler implementierten Erweiterungen.

## Schnellstart

```scrape
public Sprite Katze {
    addCostume("cat-a");
    addSound("meow");

    private var punkte = 0;

    onFlagClicked {
        say("Hallo Scratch!");
        move(10);
        punkte += 1;
    }

    onKeyPressed("space") {
        sayFor("Miau!", 2);
        playSound("meow");
    }
}
```

Kompilieren:

```bash
python transpiler.py spiel.scrape
```

Ausgabedatei explizit festlegen:

```bash
python transpiler.py spiel.scrape --out spiel.sb3
```

## Verbindliche Sprachregeln

1. Jedes einfache Statement endet mit `;`.
2. Zeilenumbrüche sind keine Statement-Trenner. Mehrere Statements dürfen in einer Zeile stehen, sofern sie korrekt mit Semikolons getrennt sind.
3. Ausführbare Anweisungen gehören in einen Event-Handler oder in einen aufgerufenen Custom-Block.
4. Ein Projekt besteht aus `public Sprite Name { ... }` und/oder `public Stage Name { ... }`.
5. Blöcke werden mit `{` und `}` abgegrenzt.
6. Strings stehen in doppelten Anführungszeichen.
7. Bezeichner werden auf `[A-Za-z0-9_]` normalisiert; ungültige Zeichen können zu `_` werden. Bindestriche sind Operatoren und gehören nicht in Namen.
8. Die Sprache erzeugt Scratch-Blöcke. Sie bietet keine allgemeine Java-Klassen-, Objekt-, Import- oder Laufzeitsemantik.

## Quellen- und Genauigkeitshinweis

Diese Dokumentation wurde aus dem bereitgestellten `Transpiler.py v7.0` abgeleitet. Wo die Implementierung eine Regel explizit prüft, wird sie als implementierte Regel beschrieben. Wo Scratch-Laufzeitverhalten relevant ist, wird keine zusätzliche Garantie behauptet, die der Transpiler selbst nicht prüft.
