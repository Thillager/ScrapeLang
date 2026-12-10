# ScrapeLang – Compiler, AST und Diagnosen

## 1. Compilerpipeline

Der Transpiler v7.0 trennt vier Phasen:

1. **Lexer / Tokenisierung** – Quelltext wird in Tokens zerlegt; Quellpositionen werden gespeichert.
2. **Parser** – Tokens werden in einen AST überführt.
3. **Semantic Analyzer** – AST wird auf Kontext, Namen und Scratch-Regeln geprüft.
4. **Bytecode Generator** – AST wird in Scratch-VM-Blöcke und Projektstruktur übersetzt.

Ein Fehler in einer Phase verhindert die nachfolgenden Phasen des betreffenden Compile-Laufs.

## 2. Lexer

Der Lexer erkennt unter anderem:
- Zahlen
- Strings
- Identifier und Keywords
- Operatoren
- Klammern und Kommas
- Semikolons
- ein- und mehrzeilige Kommentare

Zeilenumbrüche werden nicht als Tokens weitergereicht. Kommentare werden als Kommentar-Tokens gespeichert und vom Parser bei normaler Tokenabfrage übersprungen.

Tokens enthalten:
- `kind`
- `value`
- `line`
- `column`
- `end_column`
- `offset`

Das Token-Objekt bleibt hinsichtlich der ersten drei Werte tuple-kompatibel.

## 3. Parser

Der Parser erstellt ein Programm mit Targets und Extension-Liste. Er verarbeitet Imports, Sprite-/Stage-Deklarationen, Asset-Listen, Variablen, Custom-Blocks, Events, Statements und Expressions.

### Fehler-Recovery

Der Parser sammelt unabhängige Fehler und versucht, zum nächsten Statement zurückzuspringen. Dabei berücksichtigt er Klammer-Tiefen und versucht, schließende Klammern des übergeordneten Blocks nicht zu verschlucken.

Syntaxfehler werden mit Code, Zeile, Spalte, Quellzeile und Caret-Markierung ausgegeben. Ein bekannter Fix-Hinweis wird ergänzt, wenn vorhanden.

## 4. Semantische Analyse

Die semantische Analyse prüft insbesondere:

- Assetnamen, soweit Bibliotheksdaten vorliegen
- Effekt-Namen
- Rotationsstil
- Stop-Optionen
- Drag-Modus
- numerische Lautstärke-Literale
- Sprite-Referenzen bei Klonen
- Custom-Block-Existenz und Argumentanzahl
- unerreichbare Statements nach terminierenden Anweisungen

### Harte Fehler

| Fall | Ergebnis |
|---|---|
| Ungültiger Effekt | Fehler |
| Ungültiger Rotationsstil | Fehler |
| Ungültige `stop`-Option | Fehler |
| Ungültiger Drag-Modus | Fehler |
| `createClone` mit unbekanntem Sprite (außer `_myself_`) | Fehler |
| Custom-Block nicht definiert | Fehler |
| Falsche Anzahl Custom-Block-Argumente | Fehler |

### Warnungen

| Fall | Ergebnis |
|---|---|
| Kostümreferenz in `switchCostume` fehlt | Warnung |
| Soundreferenz in `playSound` fehlt | Warnung |
| Kostümreferenz in `animate` fehlt | Warnung |
| `goToSprite`-Ziel nicht gefunden | Warnung |
| Numerischer Literalwert für `setVolume` außerhalb 0–100 | Warnung |
| Statement nach `forever` oder bestimmten `stop`-Optionen | Warnung |
| Assetname nicht in verfügbarer Bibliothek | Warnung |

Der Validator prüft bei `setVolume` nur dann einen Bereich, wenn der Ausdruck ein numerisches Literal ist. Für dynamische Ausdrücke wird daraus keine statische Garantie abgeleitet.

## 5. Diagnoseformat

Lexikalische und syntaktische Diagnosen enthalten:
- Fehlercode
- Zeile
- Spalte
- Meldung
- Quellzeile
- Caret-Markierung
- optionalen Fix-Hinweis

Beispielhafte Form:

```text
Zeile 3, Spalte 9 [P016]: Statement nicht mit ';' abgeschlossen.
   3 │     move(10)
     │         ^
Fix: Jede einfache Anweisung mit ';' beenden.
```

Der genaue Code und Text hängen vom konkreten Fehler ab.

## 6. Diagnosecode-Gruppen

Die Implementierung nutzt Präfixe für Diagnosebereiche:
- `L...`: Lexer
- `P...`: Parser
- `V...`: Modifier-/Validierungsregeln während des Parsings
- `E...`: Event-/Kontextregeln
- `X...`: Extension-API und Extension-Signaturen

Nicht jeder mögliche Fehler besitzt eine eigene stabile öffentliche Fehlercode-Tabelle. Die konkreten Codes sind im Quellcode den jeweiligen Prüfstellen zugeordnet.

## 7. Ausgabe

Bei erfolgreicher Kompilierung entstehen:
- die angegebene `.sb3`-Datei
- eine gleichnamige `.json`-Datei mit lesbarer Scratch-Projektstruktur

Die Konsole berichtet die Phasen, Targets, Extensions, Anzahl generierter Blöcke und Assetwarnungen, sofern der ausführliche Modus aktiv ist.
