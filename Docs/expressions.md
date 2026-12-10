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
