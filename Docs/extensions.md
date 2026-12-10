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
