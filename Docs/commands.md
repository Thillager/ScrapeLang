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
