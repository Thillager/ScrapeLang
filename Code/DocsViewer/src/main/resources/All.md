# ScrapeLang – Gesamtdokumentation v7.0

> Konsolidierte Referenz aus `Transpiler.py v7.0`.


---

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


---

# ScrapeLang – Sprachreferenz

## 1. Grundstruktur eines Projekts

Ein Quelltext besteht aus optionalen Extension-Imports und einem oder mehreren Targets. Ein Target ist ein Sprite oder die Stage.

```scrape
import "pen";

public Stage Welt {
    addBackdrop("blue-sky");
    onFlagClicked {
        broadcast("start");
    }
}

public Sprite Player {
    addCostume("cat-a");
    onBroadcastReceived("start") {
        move(10);
    }
}
```

Allgemeine Form:

```scrape
public Sprite <Name> {
    // Deklarationen und Event-Handler
}

public Stage <Name> {
    // Deklarationen und Event-Handler
}
```

Der Parser akzeptiert `public` als erforderlichen Target-Modifier. Als Target-Typen sind `Sprite` und `Stage` zulässig. Der Target-Name kann als Identifier oder Keyword-Token eingelesen werden.

Ein Stage-Target wird beim Projektaufbau als Scratch-Stage ausgegeben. Fehlt ein Stage-Target, erzeugt der Projektgenerator trotzdem eine Standard-Stage mit weißem Hintergrund.

## 2. Kommentare und Whitespace

Unterstützt werden:

```scrape
// einzeiliger Kommentar

/*
   mehrzeiliger
   Kommentar
*/
```

Leerzeichen, Tabs und Carriage Returns werden ignoriert. Zeilenumbrüche werden zwar für Zeilen-/Spaltenpositionen erfasst, aber nicht als Statement-Grenzen verwendet.

Ein Kommentar kann nach einem Statement stehen:

```scrape
move(10); // Kommentar zum Befehl
```

Kommentare werden vom Parser bei der Token-Suche übersprungen; Inline-Kommentare können als Kommentar-Metadaten an AST-Statements gehängt werden.

## 3. Semikolons und Blöcke

Alle einfachen Statements müssen mit `;` abgeschlossen werden:

```scrape
say("Hallo");
move(10);
punkte += 1;
```

Kontrollstrukturen, Event-Handler und Custom-Block-Definitionen verwenden geschweifte Klammern und benötigen nach dem Block keine zusätzliche Semikolon-Anweisung:

```scrape
if (punkte > 0) {
    say("Punkte vorhanden");
}
```

Ein fehlendes Semikolon wird als Syntaxfehler gemeldet. Ein Zeilenumbruch ersetzt es nicht.

## 4. Event-Handler

Ausführbarer Code muss innerhalb eines `on...`-Event-Handlers stehen. Ein Befehl direkt auf Target-Ebene wird als fachlicher Fehler `E201` erkannt.

### Eingebaute Events

| Handler | Syntax | Bedeutung |
|---|---|---|
| Grüne Flagge | `onFlagClicked { ... }` | Startet beim Klick auf die grüne Flagge |
| Taste | `onKeyPressed("space") { ... }` | Reaktion auf eine Taste |
| Sprite-Klick | `onSpriteClicked { ... }` | Reaktion auf Klick auf das Sprite |
| Hintergrundwechsel | `onBackdropChanged("Name") { ... }` | Reaktion auf einen bestimmten Hintergrund |
| Broadcast | `onBroadcastReceived("Nachricht") { ... }` | Reaktion auf Broadcast-Nachricht |
| Klonstart | `onCloneCreated { ... }` | Start eines Klons |

Die konkreten Key-, Backdrop- und Broadcast-Werte werden als String angegeben.

### Hardware- und Extension-Events

Siehe [Erweiterungen](extensions.md). Dazu gehören unter anderem `onMicrobitButtonPressed`, `onEv3ButtonPressed` und `onGdxForce`.

### Mehrere Handler

Ein Target kann mehrere unabhängige Event-Handler enthalten:

```scrape
public Sprite Player {
    onFlagClicked {
        move(10);
    }

    onKeyPressed("space") {
        say("Sprung!");
    }

    onSpriteClicked {
        changeSize(10);
    }
}
```

## 5. Variablen

### Deklaration

```scrape
var punkte = 0;
var name = "Ada";
var aktiv = true;
var leer;
```

Ein Initialwert ist optional. Ohne Initialwert wird im AST kein expliziter Wert hinterlegt; Scratch-Variablen werden mit dem Projektstandardwert initialisiert.

### Scope und Anzeige

Modifier:

- `public`: projektweite Variable; wird im Stage-Register geführt.
- `private`: Sprite-lokale Variable.
- `shown`: Variable sichtbar auf der Bühne.
- `hidden`: Variable nicht sichtbar auf der Bühne.

Beispiele:

```scrape
public shown var punkte = 0;
private hidden var intern = 1;
public var level = 1;
private var cooldown = 0;
```

Ohne Modifier sind Variablen standardmäßig `private hidden`. Modifier dürfen vor `var` stehen. Der Parser erkennt doppelte Scope- und Display-Modifier als Validierungs-/Parserfehler.

Eine Deklaration auf Target-Ebene wird intern als Initialisierungsstatement in einem Flag-Event abgelegt. Variablendeklarationen innerhalb eines Event-Handlers oder Kontrollblocks sind ebenfalls syntaktisch vorgesehen.

### Zuweisung und Änderung

```scrape
punkte = 10;
punkte += 5;
punkte -= 2;
punkte *= 3;
punkte /= 2;
punkte++;
punkte--;
```

Unterstützte Operatoren: `=`, `+=`, `-=`, `*=`, `/=`, `++`, `--`.

`++` und `--` ändern den Wert um jeweils eins.

### Variablen-Reporter

Ein Variablenname kann in einem Ausdruck verwendet werden:

```scrape
say(punkte);
if (punkte >= 10) {
    say("Ziel erreicht");
}
```

## 6. Listen

Listen werden über Methoden auf einem Identifier angesprochen. Die Verwendung einer Listenmethode registriert den Namen im Parser als Liste.

| Methode | Syntax | Zweck |
|---|---|---|
| Hinzufügen | `inventar.add(item);` | Element anhängen |
| Löschen | `inventar.delete(index);` | Element löschen |
| Einfügen | `inventar.insert(index, item);` | Element an Position einfügen |
| Ersetzen | `inventar.replace(index, item);` | Element ersetzen |
| Anzeigen | `inventar.show();` oder `inventar.show;` | Listenanzeige zeigen |
| Verbergen | `inventar.hide();` oder `inventar.hide;` | Listenanzeige verbergen |

Elementzugriff:

```scrape
var erster = inventar[1];
```

Listenlänge und Reporter:

```scrape
var anzahl = inventar.length();
var hatSchluessel = inventar.contains("Schlüssel");
```

Die Indexsemantik entspricht den erzeugten Scratch-Listenblöcken; die Dokumentation definiert keine abweichende Indexbasis.

## 7. Kontrollfluss

### Wiederholung

```scrape
repeat(10) {
    move(10);
}

forever {
    turnRight(15);
}

repeatUntil(punkte >= 10) {
    changeX(1);
}
```

### Bedingungen

```scrape
if (punkte > 10) {
    say("Gewonnen");
} else {
    say("Weiter");
}
```

`elseif` und `else if`-Ketten werden unterstützt:

```scrape
if (punkte >= 100) {
    say("Gold");
} else if (punkte >= 50) {
    say("Silber");
} else if (punkte >= 10) {
    say("Bronze");
} else {
    say("Anfänger");
}
```

### Warten

```scrape
wait(1.5);
waitUntil(touching("Edge"));
```

### Stoppen

```scrape
stop("this script");
```

Gültige Werte:

- `"all"`
- `"this script"`
- `"other scripts in sprite"`

`forever` und `stop("all")` bzw. `stop("this script")` werden in der semantischen Prüfung als terminierende Statements für den nachfolgenden Code behandelt. Nachfolgende Statements erhalten eine Unerreichbarkeitswarnung.

## 8. Klone

```scrape
createClone("_myself_");
deleteClone();
```

`createClone` akzeptiert `_myself_` oder den Namen eines vorhandenen Sprites. Ein unbekannter Sprite-Name ist ein semantischer Fehler. `deleteClone` kann mit oder ohne leere Klammern geschrieben werden.

## 9. Eigene Blöcke

Eigene Scratch-My-Blocks können mit `void` oder `define` definiert werden:

```scrape
void begruessen() {
    say("Hallo");
}

void addiere(number wert, number bonus) {
    punkte += wert;
    punkte += bonus;
}
```

Parameter können mit Typbezeichnern versehen werden:

| ScrapeLang-Typ | Scratch-Argumenttyp |
|---|---|
| `number`, `int`, `float` | `%s` |
| `string`, `str` | `%s` |
| `boolean`, `bool` | `%b` |
| nicht typisierter Parameter | `%s` |

Aufruf:

```scrape
begruessen();
addiere(3, 5);
```

Die semantische Prüfung kontrolliert, ob der Custom-Block im selben Target definiert ist und ob die Anzahl der Argumente stimmt. Eine allgemeine Rückgabewert-Syntax ist nicht implementiert.

### Sichtbarkeit und Warp

Custom-Blocks akzeptieren Scope-/Display-Modifier. Standardmäßig ist eine Definition `public`. Der Generator setzt Warp-Verhalten anhand der Modifier: `private` oder `hidden` führt zu Warp.

## 10. Assets im Target

```scrape
addCostume("cat-a");
addCostume("meinKostuem", "assets/cat.png");

addBackdrop("blue-sky");
addBackdrop("eigenerHintergrund", "assets/sky.svg");

addSound("meow");
addSound("eigenerSound", "assets/meow.wav");
```

Der erste Parameter ist der im Projekt sichtbare Name. Der optionale zweite Parameter ist ein relativer oder absolut aufgelöster Dateipfad (relativ zum Quellverzeichnis). Ohne Pfad wird nach einem Bibliotheksnamen gesucht. Details: [Assets](assets.md).

`addCostume` ist für Sprite-Targets, `addBackdrop` für Stage-Targets und `addSound` für Sounds vorgesehen.

## 11. Imports

```scrape
import "pen";
import "music";
```

Imports enden mit Semikolon und aktivieren eine unterstützte Scratch-Extension für das Projekt. Die vollständige Liste der Namen und Aliase steht in [Erweiterungen](extensions.md).

## 12. Identifier

Der Tokenizer bereinigt Identifier mit Zeichen außerhalb von `[A-Za-z0-9_]` zu Unterstrichen. Beginnt ein Identifier mit einer Ziffer, wird `_` vorangestellt. Ein leerer Identifier würde zu `_var`.

Beispiel: `Song#` wird zu `Song_` sanitisiert und eine Meldung ausgegeben. Bindestriche bleiben bewusst Minusoperatoren. Für Variablen- und Blocknamen Unterstriche statt Bindestriche verwenden.


---

# ScrapeLang – Ausdrücke und Operatoren

## 1. Literale

```scrape
42
3.14
"Hallo"
true
false
```

Zahlen werden als numerische Werte verarbeitet. Strings verwenden doppelte Anführungszeichen und JSON-kompatible Escape-Sequenzen.

Unterstützte String-Escapes laut Lexerhinweis: `\"`, `\\`, `\n`, `\r`, `\t`, `\b`, `\f` und `\uXXXX`.

## 2. Operatoren

### Binäre Operatoren und Präzedenz

Von niedriger zu höherer Bindung:

| Präzedenz | Operatoren | Zweck |
|---:|---|---|
| 1 | `||` | logisches ODER |
| 2 | `&&` | logisches UND |
| 3 | `==`, `!=`, `<`, `>`, `<=`, `>=` | Vergleich |
| 4 | `+`, `-` | Addition / Subtraktion |
| 5 | `*`, `/`, `%` | Multiplikation / Division / Rest |

Beispiele:

```scrape
var result = 2 + 3 * 4;
var ok = punkte >= 10 && leben > 0;
if (name == "Ada" || name == "Grace") {
    say("Willkommen");
}
```

Der Parser verwendet einen Pratt-Parser für diese Operatoren. Vergleiche und logische Operatoren werden als Scratch-Operatorblöcke generiert.

### Unäre Operatoren

- `!`: logische Negation
- `-`: numerisches Vorzeichen

```scrape
var negativ = -punkte;
var nichtBereit = !bereit;
```

## 3. Mathematik

Sowohl Funktionsform als auch `Math`-Namespace sind implementiert.

```scrape
random(1, 10)
Math.random(1, 10)

round(x)
Math.round(x)

abs(x)
floor(x)
ceil(x)
sqrt(x)
sin(x)
cos(x)
tan(x)
asin(x)
acos(x)
atan(x)
ln(x)
log(x)
```

Entsprechende `Math`-Formen:

```scrape
Math.abs(x)
Math.floor(x)
Math.ceil(x)
Math.sqrt(x)
Math.sin(x)
Math.cos(x)
Math.tan(x)
Math.asin(x)
Math.acos(x)
Math.atan(x)
Math.ln(x)
Math.log(x)
```

`ceil` wird intern auf den Scratch-Operator `ceiling` abgebildet. `random` benötigt zwei Argumente, alle übrigen mathematischen Funktionen eines.

## 4. Strings

### Funktionsform

```scrape
length(text)
letter(index, text)
contains(text, teil)
join(text, suffix)
```

### Methodenform

```scrape
text.length()
text.letter(2)
text.contains("abc")
text.join("!")
```

Die Methodenform `.length()` wird bei einer als Liste bekannten Variable als Listenlänge interpretiert; andernfalls als Stringlänge. `.contains(...)` wird entsprechend als Listen- oder String-Contains umgesetzt.

`indexOf(...)` wird erkannt, aber ausdrücklich mit Fehler `P021` abgelehnt: Scratch 3.0 stellt in diesem Transpiler keinen numerischen String-Index-Reporter dafür bereit.

## 5. Listen-Reporter

Für eine als Liste bekannte Variable:

```scrape
inventar.length()
inventar.contains("Schlüssel")
inventar[1]
```

`length()` und `contains(...)` werden anhand der Parser-Listeinträge in Listenreporter umgewandelt. Die eckige Klammernotation erzeugt einen Listen-Element-Reporter.

## 6. Scratch-Sensing-Reporter

Ohne Argument:

```scrape
answer
mouseX
mouseY
mouseDown
timer
loudness
username
```

Mit Argument:

```scrape
keyPressed("space")
touching("Edge")
touchingColor("#ff0000")
distanceTo("Player")
```

Positions- und Richtungswerte:

```scrape
xPosition
yPosition
direction
```

Datum und Uhrzeit:

```scrape
currentYear
currentMonth
currentDate
currentDayOfWeek
currentHour
currentMinute
currentSecond
```

Diese Reporter entsprechen den im Generator hinterlegten Scratch-Sensing- und Motion-Blöcken. Die konkreten Rückgabewerte richten sich nach der Scratch-Laufzeit.

## 7. Musik-, Video- und Übersetzungsreporter

```scrape
getTempo
viewerLanguage
translate("Hello", "de")
videoMotion("this sprite")
videoDirection("this sprite")
```

Namespaced Varianten:

```scrape
music.tempo
translate.to("Hello", "de")
video.motion("this sprite")
video.direction("this sprite")
```

Für `video.motion(...)` und `video.direction(...)` wird die Attributangabe durch den Parser ergänzt.

## 8. Ausdrücke kombinieren

```scrape
var distanz = distanceTo("Enemy");
var nahe = distanz < 30;
var text = join("Punkte: ", punkte);

if (nahe && mouseDown) {
    say(text);
}
```

Ausdrücke können als Argumente in Befehlen, Zuweisungen und Bedingungen verwendet werden. Nicht jede Scratch-Blockform akzeptiert jeden Ausdruckstyp; der Generator ordnet Ausdrücke in die jeweilige Scratch-Inputform ein.


---

# ScrapeLang – Befehlsreferenz

Alle hier aufgeführten Befehle sind als Statements zu verwenden und mit `;` abzuschließen, sofern sie nicht Teil einer Kontrollstruktur sind. Argumente in `<...>` sind Platzhalter und werden nicht wörtlich geschrieben.

## 1. Bewegung

| Befehl | Signatur | Beschreibung |
|---|---|---|
| `move` | `move(wert);` | Bewegt um Schritte |
| `turnLeft` | `turnLeft(winkel);` | Dreht nach links |
| `turnRight` | `turnRight(winkel);` | Dreht nach rechts |
| `goTo` | `goTo(x, y);` | Setzt Position |
| `goToSprite` | `goToSprite("Sprite");` | Geht zu Sprite, Maus oder Zufall |
| `glide` | `glide(sekunden, x, y);` | Gleitet zu Koordinaten |
| `glideToSprite` | `glideToSprite(sekunden, "Sprite");` | Gleitet zu Sprite |
| `pointDir` | `pointDir(winkel);` | Setzt Richtung |
| `pointTowards` | `pointTowards("Sprite");` | Richtet sich auf Ziel |
| `setX` / `setY` | `setX(wert);` | Setzt Koordinate |
| `changeX` / `changeY` | `changeX(wert);` | Ändert Koordinate |
| `bounceOnEdge` | `bounceOnEdge();` | Prallt am Rand ab |
| `setRotationStyle` | `setRotationStyle("all around");` | Setzt Rotationsstil |

Für `goToSprite` sind `_mouse_` und `_random_` als Spezialziele vorgesehen. Ein unbekannter Zielname wird als Warnung gemeldet.

Gültige Rotationsstile: `"all around"`, `"left-right"`, `"don't rotate"`.

## 2. Aussehen

| Befehl | Signatur |
|---|---|
| Sprechen | `say(ausdruck);` |
| Sprechen mit Dauer | `sayFor(ausdruck, sekunden);` |
| Denken | `think(ausdruck);` |
| Denken mit Dauer | `thinkFor(ausdruck, sekunden);` |
| Kostüm setzen | `switchCostume("Name");` |
| Nächstes Kostüm | `nextCostume();` |
| Hintergrund setzen | `switchBackdrop("Name");` |
| Nächster Hintergrund | `nextBackdrop();` |
| Größe setzen | `setSize(wert);` |
| Größe ändern | `changeSize(wert);` |
| Anzeigen | `show();` |
| Verbergen | `hide();` |
| Ganz nach vorn | `goToFront();` |
| Ganz nach hinten | `goToBack();` |
| Ebenen vor | `goForwardLayers(wert);` |
| Ebenen zurück | `goBackwardLayers(wert);` |
| Effekt setzen | `setEffect("color", wert);` |
| Effekt ändern | `changeEffect("color", wert);` |
| Effekte löschen | `clearEffects();` |

Gültige Effekte: `color`, `fisheye`, `whirl`, `pixelate`, `mosaic`, `brightness`, `ghost`.

`switchCostume`-Referenzen auf unbekannte Kostüme erzeugen eine Warnung, keinen Fehler. Gleiches gilt für nicht vorhandene Sounds und Animate-Kostüme.

## 3. Sound und Lautstärke

| Befehl | Signatur |
|---|---|
| Sound starten | `playSound("Name");` |
| Sound bis Ende | `playSoundUntilDone("Name");` |
| Alle Sounds stoppen | `stopAllSounds();` |
| Lautstärke setzen | `setVolume(wert);` |
| Lautstärke ändern | `changeVolume(wert);` |

`setVolume` wird bei numerischen Literalen außerhalb 0–100 mit einer Warnung versehen.

## 4. Eingabe und Timer

```scrape
askAndWait("Wie heißt du?");
setDragMode("draggable");
resetTimer();
```

Gültige Drag-Modi: `"draggable"` und `"not draggable"`.

Der Antwort-Reporter heißt `answer`, der Timer-Reporter `timer`.

## 5. Broadcasts

```scrape
broadcast("start");
broadcastAndWait("runde-fertig");

onBroadcastReceived("start") {
    say("Los!");
}
```

Broadcast-Nachrichten werden im Projektgenerator projektweit normalisiert und mit IDs verknüpft.

## 6. Klone

```scrape
createClone("_myself_");
deleteClone();
```

`createClone` akzeptiert `_myself_` oder einen definierten Sprite-Namen.

## 7. Pen-Erweiterung – Komfortbefehle

```scrape
penDown();
penUp();
setPenColor(wert);
changePenColor(wert);
setPenSize(wert);
changePenSize(wert);
stampPen();
erasePen();
```

Zusätzlich ist die Namespace-API verfügbar, siehe [Erweiterungen](extensions.md).

## 8. Musik-Erweiterung – Legacy-Befehle

```scrape
playDrum(trommel, beats);
restForBeats(beats);
playNote(note, beats);
setInstrument(instrument);
setTempo(tempo);
changeTempo(wert);
```

## 9. Video Sensing – Legacy-Befehle

```scrape
setVideoTransparency(wert);
videoOn();
videoOff();
videoFlipped();
```

## 10. Text to Speech – Legacy-Befehle

```scrape
speak(ausdruck);
setVoice("voice");
setLanguage("language");
```

## 11. Animation-Helfer

```scrape
animate("Kostüm1", "Kostüm2", 0.1);
```

Die Methode akzeptiert einen oder mehrere Kostümnamen als Strings und danach einen Ausdruck für die Dauer. Der Generator expandiert den Helfer in eine Folge von Kostümwechsel-/Warteblöcken. Fehlende Kostüme erzeugen Warnungen und verhindern nicht grundsätzlich die Kompilierung.


---

# ScrapeLang – Scratch-Erweiterungen

## 1. Imports

Eine Extension wird auf Programmebene oder innerhalb eines Targets importiert:

```scrape
import "pen";
```

Importe benötigen ein Semikolon. Bekannte Namen und Aliase:

| Importname | Scratch Extension-ID |
|---|---|
| `pen` | `pen` |
| `music` | `music` |
| `video`, `video sensing` | `videoSensing` |
| `text2speech`, `text to speech`, `tts` | `text2speech` |
| `translate` | `translate` |
| `makey`, `makey makey`, `makeymakey` | `makeymakey` |
| `microbit`, `micro:bit` | `microbit` |
| `ev3`, `lego ev3`, `lego mindstorms ev3` | `ev3` |
| `boost`, `lego boost` | `boost` |
| `wedo`, `wedo2`, `wedo 2`, `wedo 2.0`, `lego wedo`, `lego wedo 2`, `lego wedo 2.0` | `wedo2` |
| `gdxfor`, `gdx`, `go direct force`, `go direct force and acceleration`, `force and acceleration` | `gdxfor` |

Ein unbekannter Importname wird als Diagnose gemeldet.

## 2. Namespaces

Namespaces sind case-insensitiv über die interne Zuordnung. Unterstützte Kurzformen:

| Namespace | Extension-ID |
|---|---|
| `pen` | `pen` |
| `music` | `music` |
| `video`, `videosensing` | `videoSensing` |
| `tts`, `text2speech` | `text2speech` |
| `translate` | `translate` |
| `makey`, `makeymakey` | `makeymakey` |
| `microbit`, `mb` | `microbit` |
| `ev3` | `ev3` |
| `boost` | `boost` |
| `wedo`, `wedo2` | `wedo2` |
| `gdx`, `gdxfor` | `gdxfor` |

Ein Namespace-Aufruf wird als Extension-Block mit passendem Scratch-Opcode und den definierten Input-Slots generiert. Die eingebaute Signaturtabelle ist endlich; nicht aufgeführte Blöcke benötigen die Low-Level-API.

## 3. Pen

```scrape
pen.down();
pen.up();
pen.stamp();
pen.clear();
pen.setColor(farbe);
pen.changeColor(wert);
pen.setSize(wert);
pen.changeSize(wert);
pen.setHue("color", wert);
pen.changeHue("color", wert);
```

Zuordnung:
- `down` → `penDown`
- `up` → `penUp`
- `stamp` → `stamp`
- `clear` → `clear`
- `setColor` → `setPenColorToColor`
- `changeColor` → `changePenColorBy`
- `setSize` → `setPenSizeTo`
- `changeSize` → `changePenSizeBy`
- `setHue` → `setPenColorParamTo`
- `changeHue` → `changePenColorParamBy`

## 4. Music

```scrape
music.playDrum(1, 0.5);
music.playNote(60, 1);
music.rest(1);
music.restForBeats(1);
music.setInstrument(1);
music.setTempo(120);
music.changeTempo(10);
music.tempo
music.getTempo
```

Die Reporterformen `tempo` und `getTempo` liefern den Tempo-Reporter. `playDrum`, `playNote`, `rest`, `restForBeats`, `setInstrument`, `setTempo` und `changeTempo` sind Commands.

## 5. Video Sensing

```scrape
video.toggle("on");
video.setTransparency(50);
video.setVideoTransparency(50);
video.motion("this sprite");
video.direction("this sprite");
```

`motion` und `direction` sind Reporter. Der Parser ergänzt für diese beiden Komfortformen den passenden Attributwert. Die genaue erlaubte Auswahl der Scratch-Menüwerte richtet sich nach der Extension.

Legacy-Formen: `videoOn()`, `videoOff()`, `videoFlipped()`, `setVideoTransparency(wert)`, `videoMotion(subject)`, `videoDirection(subject)`.

## 6. Text to Speech

```scrape
tts.speak("Hallo");
tts.setVoice("alto");
tts.setSpeechVoice("alto");
tts.setLanguage("de");
```

Auch `text2speech` ist ein gültiger Namespace. `speak` wird auf `speakAndWait` abgebildet.

## 7. Translate

```scrape
translate.to("Hello", "de");
translate.getTranslate("Hello", "de");
translate.viewerLanguage
```

Der Legacy-Reporter `translate("Hello", "de")` wird ebenfalls unterstützt. `viewerLanguage` ist ein Reporter.

## 8. micro:bit

```scrape
microbit.displayText("Hallo");
microbit.displaySymbol("0000000000111110000111110");
microbit.displayClear();
microbit.isButtonPressed("A");
microbit.isTilted("front");
microbit.getTiltAngle("front");
```

`displayText` und `displaySymbol` sind Commands. `displayClear` ist ein Command. `isButtonPressed` und `isTilted` sind boolesche Reporter. `getTiltAngle` ist ein numerischer Reporter.

## 9. LEGO MINDSTORMS EV3

```scrape
ev3.motorTurnClockwise("A", 2);
ev3.motorTurnCounterClockwise("A", 2);
ev3.motorSetPower("A", 50);
ev3.getMotorPosition("A");
ev3.buttonPressed("1");
ev3.getDistance;
ev3.distance;
ev3.getBrightness;
ev3.brightness;
ev3.beep(60, 0.5);
```

## 10. LEGO BOOST

```scrape
boost.motorOnFor("A", 2);
boost.motorOnForRotation("A", 2);
boost.motorOn("A");
boost.motorOff("A");
boost.setMotorPower("A", 50);
boost.setMotorDirection("A", "clockwise");
boost.getMotorPosition("A");
boost.seeingColor("red");
boost.getTiltAngle("any");
boost.setLightHue(50);
```

## 11. LEGO WeDo 2.0

```scrape
wedo.motorOnFor("motor", 2);
wedo.motorOn("motor");
wedo.motorOff("motor");
wedo.startMotorPower("motor", 50);
wedo.setMotorDirection("motor", "this way");
wedo.setLightHue(50);
wedo.playNote(60, 1);
wedo.getDistance;
wedo.distance;
wedo.isTilted("any");
wedo.getTiltAngle("front");
```

## 12. Go Direct Force & Acceleration (GDX-FOR)

```scrape
gdx.getForce;
gdx.force;
gdx.isTilted("any");
gdx.getTilt("front");
gdx.getSpinSpeed("z");
gdx.spinSpeed("z");
gdx.getAcceleration("x");
gdx.acceleration("x");
gdx.isFreeFalling;
gdx.freeFalling;
```

## 13. Extension-Events

```scrape
onMakeyKeyPressed("space") { ... }
onMakeyCodePressed("up up down down") { ... }

onMicrobitButtonPressed("A") { ... }
onMicrobitGesture("shake") { ... }
onMicrobitTilted("front") { ... }
onMicrobitPinConnected("0") { ... }

onEv3ButtonPressed("1") { ... }
onEv3DistanceLessThan(20) { ... }
onEv3BrightnessLessThan(50) { ... }

onBoostColor("red") { ... }
onBoostTilted("front") { ... }

onWedoDistance("<", 20) { ... }
onWedoTilted("front") { ... }

onGdxGesture("shake") { ... }
onGdxForce("pushed") { ... }
onGdxTilted("any") { ... }
```

`onMicrobitPinConnected` akzeptiert `"0"`, `"1"`, `"2"` sowie `"P0"`, `"P1"`, `"P2"`; die P-Schreibweise wird intern normalisiert. Die Event-Signaturen werden auf feste Scratch-Hat-Inputs abgebildet.

## 14. Low-Level-API

Für offizielle Extension-Opcodes ohne Komfortmethode existieren generische Aufrufe.

### Command

```scrape
extensionBlock("microbit_displayText", "TEXT", "Hallo");
extensionBlock("ev3_beep", "NOTE", 60, "TIME", 0.5);
```

Der erste Parameter ist der vollständige Opcode als String. Danach folgen Paare aus Inputnamen und Wert. Die Inputnamen müssen Strings sein. Die Anzahl der restlichen Parameter muss gerade sein.

### Reporter

```scrape
extensionReporter("gdxfor_getForce")
```

### Boolean

```scrape
extensionBoolean(
    "microbit_isButtonPressed",
    "BTN",
    extensionMenu("microbit_menu_buttons", "BTN", "A")
)
```

### Menu-Shadow

```scrape
extensionMenu("microbit_menu_buttons", "BTN", "A")
```

`extensionMenu` benötigt genau drei String-Argumente: Menü-Opcode, Feldname und Wert.

### Event-Hat

```scrape
onExtensionHat("makeymakey_whenMakeyKeyPressed", "KEY", "space") {
    say("Taste erkannt");
}
```

Die Low-Level-API akzeptiert nur Opcode-Präfixe bekannter offizieller Erweiterungen: `makeymakey_`, `videoSensing_`, `text2speech_`, `translate_`, `microbit_`, `wedo2_`, `gdxfor_`, `pen_`, `music_`, `ev3_` und `boost_`.

Beliebige externe TurboWarp-Erweiterungen werden dadurch nicht automatisch in eine normale Scratch-SB3-Datei integriert. Sie benötigen zusätzlich eine passende Laufzeitregistrierung.


---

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


---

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


---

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


---

# ScrapeLang – Beispiele

Die Beispiele verwenden ausschließlich Sprachkonstrukte, die im bereitgestellten Transpiler implementiert sind. Für Assets können Scratch-Bibliotheksnamen oder lokale Pfade eingesetzt werden.

## 1. Minimales Sprite

```scrape
public Sprite Katze {
    onFlagClicked {
        say("Hallo!");
        move(10);
    }
}
```

## 2. Variablen und Bedingungen

```scrape
public Sprite Spieler {
    public shown var punkte = 0;
    private hidden var leben = 3;

    onFlagClicked {
        punkte = 0;
        leben = 3;

        if (leben > 0) {
            say("Bereit");
        } else {
            say("Game Over");
        }
    }

    onKeyPressed("space") {
        punkte += 1;
        say(join("Punkte: ", punkte));
    }
}
```

## 3. Mehrere Bedingungen

```scrape
public Sprite Bewertung {
    public shown var score = 0;

    onFlagClicked {
        if (score >= 90) {
            say("Sehr gut");
        } else if (score >= 70) {
            say("Gut");
        } else if (score >= 50) {
            say("Bestanden");
        } else {
            say("Noch üben");
        }
    }
}
```

## 4. Schleifen

```scrape
public Sprite Dreher {
    onFlagClicked {
        repeat(12) {
            turnRight(30);
            wait(0.1);
        }

        forever {
            move(2);
            if (touching("Edge")) {
                bounceOnEdge();
            }
        }
    }
}
```

## 5. Broadcast zwischen Targets

```scrape
public Stage Welt {
    onFlagClicked {
        broadcast("spiel-start");
    }
}

public Sprite Spieler {
    onBroadcastReceived("spiel-start") {
        say("Los geht's!");
        move(20);
    }
}
```

## 6. Klone

```scrape
public Sprite Partikel {
    onFlagClicked {
        repeat(5) {
            createClone("_myself_");
            wait(0.2);
        }
    }

    onCloneCreated {
        move(20);
        wait(1);
        deleteClone();
    }
}
```

## 7. Listen

```scrape
public Sprite Inventar {
    onFlagClicked {
        inventar.add("Schlüssel");
        inventar.add("Münze");
        say(inventar[1]);
        say(inventar.length());
        inventar.show();
    }

    onSpriteClicked {
        inventar.delete(1);
    }
}
```

## 8. Custom-Blocks

```scrape
public Sprite Helfer {
    public shown var punkte = 0;

    void belohnen(number anzahl) {
        punkte += anzahl;
        say(join("Punkte: ", punkte));
    }

    onFlagClicked {
        belohnen(10);
    }
}
```

## 9. Assets und Animation

```scrape
public Sprite Figur {
    addCostume("Kostüm1", "assets/figur-1.png");
    addCostume("Kostüm2", "assets/figur-2.png");
    addSound("Sprung", "assets/sprung.wav");

    onFlagClicked {
        animate("Kostüm1", "Kostüm2", 0.2);
        playSound("Sprung");
    }
}
```

## 10. Pen

```scrape
import "pen";

public Sprite Stift {
    onFlagClicked {
        pen.clear();
        pen.setSize(3);
        pen.down();

        repeat(4) {
            move(100);
            turnRight(90);
        }

        pen.up();
    }
}
```

## 11. Musik und Sprache

```scrape
import "music";
import "tts";

public Sprite Musik {
    onFlagClicked {
        music.setTempo(120);
        music.setInstrument(1);
        music.playNote(60, 1);
        tts.speak("Die Melodie ist fertig.");
    }
}
```

## 12. Sensorik

```scrape
public Sprite Sensor {
    onFlagClicked {
        forever {
            if (touching("Enemy")) {
                say("Treffer!");
            }

            if (mouseDown) {
                goTo(mouseX, mouseY);
            }

            wait(0.05);
        }
    }
}
```

## 13. Hardware-Event

```scrape
import "microbit";

public Sprite Hardware {
    onMicrobitButtonPressed("A") {
        say("Taste A");
        microbit.displayText("Hallo");
    }

    onMicrobitPinConnected("P0") {
        say("Pin 0 verbunden");
    }
}
```

## 14. Low-Level-Extension-Aufruf

```scrape
import "microbit";

public Sprite RawExtension {
    onFlagClicked {
        extensionBlock("microbit_displayText", "TEXT", "Hallo");
    }
}
```

## 15. Häufige Fehler

Falsch – Semikolon fehlt:

```scrape
move(10)
```

Richtig:

```scrape
move(10);
```

Falsch – Aktion außerhalb eines Events:

```scrape
public Sprite Katze {
    move(10);
}
```

Richtig:

```scrape
public Sprite Katze {
    onFlagClicked {
        move(10);
    }
}
```

Falsch – Bindestrich im Variablennamen:

```scrape
var spiel-stand = 0;
```

Richtig:

```scrape
var spiel_stand = 0;
```

Falsch – ungültige `say`-Signatur:

```scrape
say("Hallo", 2);
```

Richtig:

```scrape
sayFor("Hallo", 2);
```


---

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
