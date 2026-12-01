## View redesign: FXML screens for Set up and Running

The old canvas UI is replaced by FXML screens styled with one CSS file.
Look: an old printed page with a dental clinic floor plan in an illustrated frame.

### Where things are

| I want to change… | Go to |
|---|---|
| Colors, fonts, sizes | `resources/css/clinic.css` (all styling, by section) |
| Layout of a screen | `resources/fxml/*.fxml` (open in Scene Builder) |
| Behaviour / values | the Java class with the same name in `view/` |

```
view/
├─ SimulatorGUI.java        app start, switches screens, implements ISimulatorUI
├─ screen/                  whole screens  (FXML: SetupScreenStart, SetupScreenRunning)
│   ├─ SetupScreen            Set up = SidebarStart + frame + ClinicPlanSetup
│   └─ SetupScreenRunning     Running = SidebarRunning + clock/counts/day bar + ClinicPlanRunning
├─ sidebar/                 left panel per screen  (FXML: SideBarStart / Running / Result)
├─ clinic/                  the floor plan
│   ├─ ClinicPlan             shared base: loads the FXML, rooms + corridor
│   ├─ ClinicPlanSetup        rooms with Mean / Variance fields
│   ├─ ClinicPlanRunning      rooms with busy bar, seat, queue
│   ├─ Room                   one room: title + slot + corner (seat or picture)
│   └─ ToothIcon              tooth drawing, color = visit reason
├─ frame/                   illustrated border around the plan (images/frame/*)
└─ theme/Assets             fonts, images, spaced("TEXT") → "T E X T"
```

### How data reaches the screen

```
MyEngine (sim thread) ──► Controller ──Platform.runLater──► SimulatorGUI ──► ClinicPlanRunning
   after each event         updateRoom(...)                   updateRoom(...)     show…/Seat/Queue
   on each arrival          visualiseCustomer()               getVisualisation()  newCustomer()
```

| Hook | Called when | Shows |
|---|---|---|
| `updateRoom(room, inService, waiting, busy, served, avgWait)` | after every event | busy %, served, avg wait, tooth on seat, teeth in queue |
| `IVisualisation.clearDisplay()` | Start pressed | resets the Running screen |
| `IVisualisation.newCustomer()` | patient arrives | "arrived" +1 |

`IVisualisation` is now `SetupScreenRunning`; the old `Visualisation` canvas is not used.

### Model additions

- `ServicePoint.getWaitingReasons()`: reasons of patients in line (not the one in service)
- `ServicePoint.getInServiceReason()`: patient on the seat, or `null`

### Set up form

- Every field has a default (480 min, 500 ms, 15 min, 40 / 25 %, room means/variances from `MyEngine`)
- Cleaning % = 100 − check-up − tooth pain, live
- Start is disabled while any field is invalid

### Connection status

> This branch also touches controller/model files: `Controller.java`, `IControllerMtoV.java`, `MyEngine.java`, `ServicePoint.java`. Check them before merging.

**Connected (works end to end)**

| What | Path |
|---|---|
| Start button starts the simulation | GUI → `controller.startSimulation()` |
| Simulation time and delay from the form | controller → `ui.getTime()`, `ui.getDelay()` |
| Running screen resets on Start | controller → `getVisualisation().clearDisplay()` |
| "arrived" +1 per patient | engine → `visualiseCustomer()` → `newCustomer()` |
| Rooms: busy %, served, avg wait, seat, queue | engine → `updateRoom(...)` → `ClinicPlanRunning` |
| End time | engine → `showEndTime()` → `setEndingTime()` (guarded; `results` label not set yet, so nothing shows) |

**Not connected**

| What | Why it does nothing |
|---|---|
| New patient every (min) | engine always uses its own `Negexp(15)` |
| Check-up % / Tooth pain % | engine always uses its own 0.40 and 0.25 |
| Room Mean / Variance fields | engine always uses its own `Normal(...)` values |
| Slow down / Speed up | buttons have no `setOnAction`; `controller.decreaseSpeed()` / `increaseSpeed()` exist but aren't called |
| Skip to the end | no controller method for it |
| Clock, in the clinic, finished, day bar | no controller method sending time and counts |
| Results | no Results screen yet (only `SideBarResult.fxml`) |



### Try it

`mvn javafx:run` → Start → Running screen.
Scene Builder: import `target/GUI-1.0-SNAPSHOT.jar` (rebuild after changing Java or component FXML).
Step-by-step build notes: `docs/view-guide.md`.
