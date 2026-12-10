# ScrapeLang – Implementierungsnotizen und Grenzen

Dieses Dokument trennt gesicherte Implementierungsfakten von Annahmen, die nicht aus dem Transpiler abgeleitet werden dürfen.

## 1. Versionsstand

Die Quelldatei bezeichnet sich als `Transpiler.py v7.0`. In den Versionsnotizen werden insbesondere genannt:
- getrennte Phasen Lexer, Parser, Semantic Analyzer und Bytecode Generator
- Semikolon als einziger Statement-Trenner
- strukturierte Diagnosen mit Quellpositionen
- Mehrfachfehler und Parser-Recovery
- fachliche Erkennung von Aktionen außerhalb von Event-Handlern
- Scratch-3.0-Erweiterungen
- Namespaced Extension-API und generische Low-Level-Aufrufe

## 2. Kein Java

Die Java-ähnliche Syntax bedeutet nicht, dass Java-Sprachfeatures unterstützt werden. Insbesondere dokumentiert die Implementierung:
- keine allgemeine Klassen-/Objektmodellierung
- keine `return`-Semantik für eigene Blöcke
- keine allgemeine Exception-Behandlung
- keine beliebigen Java-Bibliotheken
- keine allgemeine Typprüfung für beliebige Variablen
- keine automatische Einbindung beliebiger externer TurboWarp-Erweiterungen

## 3. Variablen und Typen

Variablen werden als Scratch-Variablen erzeugt. Die Typbezeichner an Custom-Block-Parametern beeinflussen Scratch-Inputformen (`%s` oder `%b`), begründen aber kein allgemeines statisches Typsystem für den gesamten Quelltext.

## 4. Listen

Listen werden durch Verwendung der Listenmethoden bzw. Listenausdrücke erkannt. Die Sprache hat keine separate dokumentierte `list`-Deklarationsanweisung.

## 5. Events und Initialisierung

Ausführbare Statements außerhalb eines Event-Handlers werden abgewiesen. Target-Level-Variablendeklarationen werden intern als Flag-Event-Body modelliert. Diese Besonderheit ist relevant, wenn man AST- oder Scratch-Projektverhalten untersucht.

## 6. Asset-Verfügbarkeit

Die Assetbibliothek kann aus dem Netzwerk oder Cache geladen werden. Ein fehlgeschlagener Bibliothekszugriff führt zu Fallback-Assets und Warnungen. Das Ergebnis kann daher formal kompilierbar sein, obwohl ein angefordertes Bibliotheksasset nicht dem erwarteten Original entspricht.

## 7. Extension-Kompatibilität

Die Namespaced API enthält eine konkrete Signaturtabelle. Nicht aufgeführte offizielle Scratch-Extension-Blöcke können über die Raw-API angesprochen werden, sofern Opcode-Präfix und Inputs passen. Beliebige externe TurboWarp-Erweiterungen sind damit nicht automatisch lauffähig.

## 8. Scratch-Laufzeit

Der Transpiler erzeugt ein Scratch-3.0-Projektformat. Laufzeitverhalten hängt anschließend von Scratch/TurboWarp und der jeweiligen Extension ab. Die statische semantische Analyse kann nicht alle Laufzeitbedingungen garantieren.

## 9. Nicht als implementiert voraussetzen

Folgende Features sollten nicht als ScrapeLang-Sprachfeatures dokumentiert werden, solange sie nicht zusätzlich im Code implementiert werden:
- `class`, `new`, Vererbung oder Interfaces
- `return` und Funktionsrückgabewerte
- `try/catch`
- `for`- oder `while`-Schleifen in Java-Form
- Arrays oder Maps als allgemeine Datentypen
- beliebige Bibliotheksimporte
- beliebige selbst definierte externe Extension-Namespaces
- String-`indexOf` als numerischer Reporter
- Zeilenumbruch als Statementabschluss

## 10. Pflegehinweis

Bei jeder neuen Transpiler-Version sollten mindestens diese Dokumentationsbereiche gegen den Quellcode geprüft werden:
1. `KEYWORDS` und Tokenregeln
2. Parser-Dispatch in `parse_statement`
3. `parse_primary` und Operatorpräzedenz
4. `EXTENSION_METHODS` und `EXTENSION_HATS`
5. Validator-Regeln
6. CLI-Argumente und Settings-Schema
7. Assetmanager und Dateiformate
8. Codegenerator-Opcode-Zuordnungen

Die Dokumentation sollte eine Versionsangabe und ein Änderungsdatum tragen, damit Scraper und KI-Systeme nicht versehentlich Syntax verschiedener Versionen vermischen.
