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
