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
