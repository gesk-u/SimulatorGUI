# How to build the new view

A step-by-step guide for building the Dental Clinic Simulator design in JavaFX yourself.
Each step has a goal, what to learn, what to do, and how to know it works.

**How to use it:** do one step, run `mvn`, check "Done when", commit, then go on.
Try each step before you open its **Hint**.

Design: https://claude.ai/artifact/7XupPc7rSyQM7CPb5YbP8p (private to the owner unless shared)

---

## Contents

1. [The idea](#1-the-idea)
2. [Folder structure](#2-folder-structure)
3. [Before you start](#3-before-you-start)
4. [Steps 1-5: the working simulator](#4-steps-1-5-the-working-simulator)
5. [Steps 6-8: the illustrated frame](#5-steps-6-8-the-illustrated-frame)
6. [Step 9: clean up](#6-step-9-clean-up)
7. [Traps](#7-traps)
8. [Numbers from the design](#8-numbers-from-the-design)
9. [Checklist](#9-checklist)

---

## 1. The idea

Three parts, and each has one job:

| Part | Job | Must not |
|---|---|---|
| Model (`simu`) | Runs the simulation | Know about JavaFX |
| Controller | Passes data both ways | Calculate or draw |
| View (`view`) | Draws what it is given | Ask the engine for anything |

The engine runs in its **own thread**. Only the **JavaFX thread** may change the UI.
So the engine makes a finished, read-only picture of the clinic (a *snapshot*), and the view draws it:

```
engine thread                              JavaFX thread
-------------                              -------------
MyEngine.tryCEvents()
   builds ClinicSnapshot
controller.showState(snapshot)
   Platform.runLater( ... )        ---->   ui.render(snapshot)
                                              RunningScreen draws it
```

If you understand this picture, the rest is layout.

---

## 2. Folder structure

```
src/main/java/
  Main.java
  controller/           (exists) gets a few new methods
  simu/                 (exists) gets small additions
  data/                 NEW  records that travel between model and view
    SetupInput.java
    PatientInfo.java
    RoomSnapshot.java
    ClinicSnapshot.java
    RunResults.java
  view/
    SimulatorGUI.java   (exists) opens the window, swaps screens
    ISimulatorUI.java   (exists) what the controller may call
    screen/
      SetupScreen.java
      RunningScreen.java
      ResultsScreen.java
    sidebar/
      Sidebar.java          shared look: title, divider, double line
      SetupSidebar.java
      RunningSidebar.java
      ResultsSidebar.java
    clinic/
      ClinicPlan.java       the walls and rooms
      RoomPane.java         one room on the Running screen
      RouteLines.java       the three patient lines on Set up
      PatientTooth.java     one numbered tooth
      DayBar.java           the mouth with 16 teeth
    frame/
      IllustratedFrame.java
      Flipbook.java
      FrameSprite.java      enum: file, position, size, poses
    theme/
      Assets.java           loads images and fonts

src/main/resources/
  css/clinic.css
  fonts/
  images/frame/      a_*.png, vine-path.txt, vine-shoots.txt, meta.json
  images/creatures/  body, iris, lids, blink, antennae, wing_up, wing_low
  images/rooms/      bell, xray, mirror, brush
  images/textures/   paper, grain, stip_light, stip_dark
```

`data/` is outside `view/` on purpose. The model creates these records, and the model must not depend on the view.

Keep `Visualisation`, `Visualisation2` and `IVisualisation` until step 9, so the old window works while you build.

---

## 3. Before you start

### Make a branch

```powershell
git switch -c view-redesign
```

### Images and fonts

Already in `src/main/resources`: 47 images, 4 font files with their licences, and the vine shapes.

`mirror.png` is the room drawing. `a_mirror.png` is the small tool in the frame. They are different files.

The font family names for CSS are `Old Standard TT` and `Courier Prime`.

### Check the licence of the imps

The three imps (`a_red`, `a_saw`, `a_drill`) were cut from pictures found online. Check that you may use them before
you submit or publish.

---

## 4. Steps 1-5: the working simulator

Finish these before the frame. Without the frame you have a complete simulator. Without these you only have a picture.

### Step 1: theme

**Goal:** an empty window with the paper texture and the right font.
**Learn:** resources, `Font.loadFont`, JavaFX CSS.

1. Write `Assets` with two static methods: `image(String path)` and `loadFonts()`.
2. Write `clinic.css` with a `.root` rule for the font, text colour and background image.
3. Add the stylesheet to a `Scene`.

Resource paths start with `/` from the `resources` folder:

```java
Assets.class.getResource("/css/clinic.css").toExternalForm()
```

**Done when:** the window shows paper, and a `Label` appears in Old Standard TT.

<details><summary>Hint: the font does not change</summary>

Load the font **before** you create the scene. Print `font.getFamily()` after loading: that exact name goes in
`-fx-font-family`. The family name can differ from the file name.
</details>

<details><summary>Hint: the image does not appear</summary>

If `getResource(...)` returns `null`, the path is wrong. In CSS, `url("../images/textures/paper.png")` is relative to
the CSS file. Use `-fx-background-repeat: repeat;`.
</details>

### Step 2: sidebar and Set up

**Goal:** the Set up screen, with a Start button that checks the fields.
**Learn:** `VBox`, `GridPane`, `BorderPane`, `TextField` listeners, style classes.

1. `Sidebar extends VBox`: dark background, title, divider. The three sidebars extend it.
2. `SetupSidebar`: simulation time, delay, arrival time, and the visit percentages.
   Cleaning is not a field: it is 100 minus the other two.
3. `ClinicPlan`: a `GridPane` with 3 equal columns. Reception takes 2 columns.
4. Validate on every change. Start is disabled while anything is wrong, and a message says what.
5. `SetupScreen.getInput()` returns a `SetupInput`.
6. `RouteLines`: each block's width is `minutes / longestRoute * availableWidth`.

Rules for valid input:

- every field is a number of 0 or more
- simulation time and arrival time are above 0
- the delay is a whole number
- check-up % plus tooth pain % is at most 100

**Done when:** typing `abc` disables Start and shows a message, and changing Dentist from 20 to 30 makes its lines longer.

<details><summary>Hint: reacting to typing</summary>

```java
field.textProperty().addListener((obs, oldText, newText) -> validate());
```
</details>

<details><summary>Hint: the double line on the sidebar</summary>

JavaFX can draw several borders at once. Separate them with commas in `-fx-border-color`, `-fx-border-width` and
`-fx-border-insets`, and give each a width only on the right side.
</details>

### Step 3: data flow

**Goal:** the engine sends snapshots, and you print them. No drawing yet.
**Learn:** records, immutable data, threads, `Platform.runLater`.

The records:

```java
public record PatientInfo(int id, VisitReason reason) {}

public record RoomSnapshot(PatientInfo serving, List<PatientInfo> waiting,
                           int served, double averageWait, double utilization) {}

public record ClinicSnapshot(double time, double closingTime, int arrived, int finished,
                             Map<ServicePointType, RoomSnapshot> rooms) {}
```

`serving` is `null` when the room is free.

What to change:

| File | Change |
|---|---|
| `ServicePoint` | A getter that returns a **copy** of the queue |
| `MyEngine` | Build a snapshot at the **end** of `tryCEvents()` and pass it to the controller |
| `IControllerMtoV` | Add `showState(ClinicSnapshot)` |
| `Controller` | `showState` calls `ui.render(...)` inside `Platform.runLater` |
| `ISimulatorUI` | Add `render(ClinicSnapshot)` |
| `Engine` | Make `delay` `volatile`: two threads use it |

Why the end of `tryCEvents()`? `Engine.run()` does `runBEvents()` and then `tryCEvents()`. After both, everything that
happens at this time has happened.

**Remember:** the first customer in a `ServicePoint` queue stays there while being served. So if `isReserved()` is true,
the first one is `serving` and the rest are `waiting`.

**Done when:** each event prints a line such as `t=226.2 arrived=14 dentist waiting=[12, 14]`.

<details><summary>Hint: why a copy?</summary>

The engine keeps changing its list while JavaFX is drawing it. That gives wrong pictures or a
`ConcurrentModificationException`. `List.copyOf(...)` makes a list nobody can change.
</details>

### Step 4: Running

**Goal:** patients move through the clinic on screen.
**Learn:** one `render` method, updating instead of rebuilding.

1. `PatientTooth`: a tooth shape (`SVGPath`), coloured by reason, with the number on top (`StackPane`).
2. `RoomPane.render(RoomSnapshot)`: busy %, bar, served, average wait, seat and waiting teeth.
3. `DayBar.render(double part)`: 16 teeth, 30 minutes each at 480 minutes. `part` is `time / closingTime`, at most 1.
4. `RunningScreen.render(ClinicSnapshot)` calls all of them.
5. Buttons: Slow down, Speed up, Skip to the end. Start becomes a disabled "Running...".

Skip needs one new controller method: set the engine's delay to 0.

**Done when:** a run at 500 ms can be followed by eye, and "in the clinic" is always arrived minus finished.

<details><summary>Hint: busy shows 800%</summary>

`beginService()` adds the **whole** service time to `totalBusyTime` at the start. Early in the run that is more than
the time that has passed. Show at most 100%, or subtract the part that has not happened yet.
</details>

### Step 5: Results

**Goal:** the results that now print in the terminal, on screen.
**Learn:** `TableView` or `GridPane`, formatting numbers.

1. Build a `RunResults` record in `MyEngine.results()` and send it with `controller.showResults(...)`.
2. `ResultsScreen.render(RunResults)`: headline, average wait, average time, patients by reason, and the table
   (busiest first).
3. "Run again" starts with the same settings. "Change the settings" goes back to Set up.
4. Send the Set up values to the engine: pass `SetupInput` to `MyEngine`'s constructor instead of the fixed numbers
   (15, 0.40, 0.25, `Normal(20, 36)` and so on).

**Done when:** every number matches the terminal printout, and a second run starts again at patient 1.

<details><summary>Hint: patient numbers continue from the last run</summary>

`Customer.i` is `static`, so it lives as long as the program. Reset it when a new engine is made.
</details>

---

## 5. Steps 6-8: the illustrated frame

### Step 6: still frame

**Goal:** the printed page around the clinic.
**Learn:** absolute layout with `Pane`.

1. `IllustratedFrame extends Pane`, size 964 x 812.
2. Add `a_vine0.png` at 0, 0, fitted to 964 x 812.
3. Add pose 0 of every sheet from the table in section 8.
4. Put the clinic plan at 106, 104 (752 wide). Put the frame **on top of** it, because a few drawings creep over the walls.
5. `frame.setMouseTransparent(true)`, so clicks go through.

Use **one** frame for Set up and Running, and swap only the plan inside. Then the same page can wake up.

**Done when:** you can still type in every field under the frame.

### Step 7: flipbook

**Goal:** one devil hammers.
**Learn:** `Timeline`, `KeyFrame`, `setViewport`.

Each sheet is a row of poses, drawn at **double size**. You slide a window over it:

```java
view.setFitWidth(w);
view.setFitHeight(h);
view.setViewport(new Rectangle2D(pose * w * 2, 0, w * 2, h * 2));
```

Write a `Flipbook` class with `play()`, `setRate(double)` and `settle()`. A `Timeline` goes to the next pose every
`seconds / poses` and wraps to 0. Do **not** use smooth transitions: the jumps make it look hand-drawn.

Then put the table from section 8 into an enum:

```java
DEVIL_HAMMER("a_red.png", 1, 2, 135, 237, 8, 1.0)
```

The vine is different: three whole pictures, shown in turn as 0, 1, 0, 2, half a second each.

**Done when:** all creatures move, and a busy run still feels smooth.

### Step 8: wake, react, settle

**Goal:** the frame follows the simulation.

| Moment | What to do |
|---|---|
| Start | Each creature twitches for 0.5 s, then plays. Number `i` in the table starts after `0.3 + 0.085 * i` seconds |
| Start | Ink runs along the vine: an `SVGPath` with `strokeDashOffset` changed by a `Timeline`, about 2.5 s |
| Running | Vine shoots grow and shrink the same way, about 7 s each |
| Patient enters | The grinning face hops: up 3 px, 5 px, 2 px, back. 0.8 s |
| Patient pays | 5 coins (`a_coin.png`, 4 poses) fly up about 80 px in the right margin. 1.1 s |
| Queues change | Change the speed of every flipbook (table below) |
| End | Slow down, finish the current round, stop on pose 0 |

| Patients waiting | 0 | 1 | 2 | 3 | 4 or more |
|---|---|---|---|---|---|
| `setRate` | 0.65 | 0.9 | 1.2 | 1.5 | 1.8 |

The vine shape is in `vine-path.txt`, and the 31 shoots are in `vine-shoots.txt`, one per line. They are SVG text, so
`svgPath.setContent(...)` takes them directly.

How do you know that a patient entered? Compare this snapshot with the last one: `arrived` grew. Paid: `finished` grew.
The engine does not need to tell you.

Add an **Animate frame** setting that can turn all of this off. Your JavaFX version cannot read the Windows
reduced-motion setting by itself.

**Done when:** after a run, the frame looks exactly like before Start.

### The winged tooth

Used above the day bar and on Results. All its layers are 720 x 560 and lie on top of each other, in this order:
`wing_low`, `wing_low` mirrored, `wing_up`, `wing_up` mirrored, `antennae`, `body`, `iris`, `lids`, `blink`.

- Mirror with `setScaleX(-1)`.
- Upper wings turn around the point 40% / 45% of the picture, lower wings around 41% / 54%. Use a `Rotate` with a pivot.
- `blink` is normally invisible. Show it for a moment every 5 seconds.
- Move `iris` a little left and right. Clip it to the eye shape with `setClip(...)`.

---

## 6. Step 9: clean up

1. Delete `Visualisation`, `Visualisation2`, `IVisualisation` and everything that uses them
   (`visualiseCustomer`, `getVisualisation`).
2. Add `target/` to `.gitignore`, and run `git rm -r --cached target`, because some build files are tracked by git.
3. Use one JavaFX version in `pom.xml`. Now `javafx-graphics` is 21.0.2 and the others are 20.0.1.
4. Read through the code once: is there any `simu` logic in `view`? Is there any JavaFX in `simu`?

---

## 7. Traps

| Trap | What to do |
|---|---|
| CSS animations (`@keyframes`) do not work in JavaFX | Use `Timeline` |
| No letter spacing in your JavaFX CSS | Put a hair space `\u200A` between the letters |
| No `text-transform` in CSS | `toUpperCase()` in Java |
| UI changed from the engine thread | `Platform.runLater`, always in the controller |
| The frame blocks the fields | `setMouseTransparent(true)` |
| The design is 1280 x 1080, taller than many screens | `ScrollPane`, or scale the whole page |
| `Slow down` does nothing below 10 ms: `(long)(9 * 1.10)` is 9 | Add at least 1 each time |
| `Start` with text in a field throws `NumberFormatException` | Validate first (step 2) |
| Loading the same image many times | Load it once in `Assets` and reuse it |

---

## 8. Numbers from the design

### Sizes

| Thing | Size |
|---|---|
| Sidebar | 300 wide, padding 24 top, 28 sides, 32 bottom |
| Frame | 964 x 812 |
| Clinic plan | at 106, 104 in the frame, 752 wide, 4 px black walls |
| Rooms, top row | 3 equal columns, 220 high |
| Corridor | about 123 high on Set up, 140 on Running |
| Reception row | 220 high on Set up, 200 on Running, Reception takes 2 columns |
| Fields | 44 high, 2 px black border, square corners |
| Start button | 52 high |

### Colours

| Use | Colour |
|---|---|
| Ink (text, walls) | `#1B1714` |
| Softer text | `#3A3129` |
| Page paper | `#EDE4CB` with `paper.png` |
| Rooms and fields | `#FBF6E6` |
| Corridor floor | `#E0D4B4` |
| Bars | `#C9BB97` with `stip_dark.png` |
| Sidebar | `#1E1B18` with `grain.png` |
| Sidebar text | `#F4ECDC` |
| Focus outline | `#D2553F` |
| Start button, hover | `#B5442F` |
| Check-up | `#FFFDF3` |
| Tooth pain | `#D9614C` |
| Cleaning | `#9CC3CC` |

### Text

| Use | Font |
|---|---|
| Big numbers | Old Standard TT Bold, 60 |
| Page heading | Old Standard TT Bold, 34, capitals |
| Sidebar title | Old Standard TT Bold, 22, capitals |
| Room names | Old Standard TT Bold, 18, capitals |
| Normal text | Old Standard TT, 18 |
| Values in fields | Courier Prime Bold, 17 |

### Frame sheets, in wake order

Position is the top left corner inside the frame. Size is one pose on screen. "Seconds" is one full round.

| Sheet | Position | Size | Poses | Seconds |
|---|---|---|---|---|
| `a_red.png` | 1, 2 | 135 x 237 | 8 | 1 |
| `a_den1.png` | 201, 2 | 162 x 108 | 8 | 0.95 |
| `a_mot1.png` | 154, 27 | 47 x 40 | 3 | 0.45 |
| `a_st1.png` | 386, 11 | 25 x 25 | 3 | 1.27 |
| `a_sp2.png` | 408, 60 | 20 x 20 | 3 | 1.44 |
| `a_worm.png` | 455, 1 | 53 x 101 | 6 | 2.4 |
| `a_st2.png` | 538, 71 | 21 x 22 | 3 | 1.44 |
| `a_knight.png` | 589, 15 | 132 x 90 | 4 | 1.2 |
| `a_sp1.png` | 704, 12 | 24 x 24 | 3 | 1.27 |
| `a_snail.png` | 697, 21 | 100 x 71 | 4 | 2 |
| `a_saw.png` | 844, 8 | 117 x 230 | 4 | 0.8 |
| `a_sp4.png` | 870, 278 | 20 x 20 | 3 | 1.78 |
| `a_forceps.png` | 899, 263 | 30 x 69 | 3 | 1.7 |
| `a_drill.png` | 864, 317 | 95 x 266 | 4 | 0.5 |
| `a_st4.png` | 935, 539 | 22 x 21 | 3 | 1.78 |
| `a_pick.png` | 881, 530 | 30 x 63 | 3 | 1.4 |
| `a_blob.png` | 844, 600 | 115 x 201 | 6 | 1.5 |
| `a_sp5.png` | 808, 702 | 20 x 20 | 3 | 1.95 |
| `a_den2.png` | 683, 694 | 102 x 97 | 8 | 0.85 |
| `a_mot2.png` | 646, 713 | 37 x 41 | 3 | 0.4 |
| `a_st5.png` | 637, 688 | 23 x 23 | 3 | 1.95 |
| `a_guide.png` | 154, 710 | 125 x 69 | 3 | 0.75 |
| `a_st6.png` | 168, 693 | 21 x 22 | 3 | 2.12 |
| `a_moon.png` | 0, 634 | 164 x 167 | 8 | 5.6 |
| `a_lily.png` | 0, 314 | 109 x 320 | 6 | 2.4 |
| `a_sp3.png` | 8, 410 | 20 x 20 | 3 | 1.61 |
| `a_mirror.png` | 0, 288 | 34 x 63 | 3 | 1.5 |
| `a_st3.png` | 86, 243 | 21 x 22 | 3 | 1.61 |

**Draw order, back to front:** vine, ink and shoots, stars (`st`) and sparkles (`sp`), `mot`, `guide`, `red`, `saw`,
`den1`, `worm`, `knight`, `snail`, `lily`, `mirror`, `drill`, `forceps`, `pick`, `den2`, `blob`, `moon`, coins.

**Coins:** `a_coin.png`, 19 x 18, 4 poses. They start at (868, 600), (884, 606), (902, 602), (874, 612), (920, 610).

---

## 9. Checklist

- [x] Images and fonts in resources
- [ ] Branch made
- [ ] 1. Window with paper and font
- [ ] 2. Set up screen checks its fields
- [ ] 3. Snapshots print in the console
- [ ] 4. Patients move on the Running screen
- [ ] 5. Results match the terminal, Run again works
- [ ] 6. Still frame, fields still work
- [ ] 7. Creatures move
- [ ] 8. Frame wakes, reacts and settles
- [ ] 9. Old code removed
