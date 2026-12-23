# Reactive GPS Tracker

A Java desktop dashboard that shows live data from ten GPS trackers, built with functional reactive programming (FRP).

Every value on screen comes from a stream of GPS events. The app has no hand-written event listeners and no mutable UI state: [Sodium](https://github.com/SodiumFRP/sodium) streams and cells carry each event from the tracker to its label.

![Dashboard showing ten trackers, the latest event, the range filter and distances travelled](docs/screenshot.png)

[Watch the demo video](DemoVid.mp4)

## Features

- **Live positions:** shows the latest latitude and longitude of all ten trackers.
- **Latest event:** shows the newest event from any tracker as CSV, and clears after 3 seconds without a new one.
- **Range filter:** limits the lower panel to a latitude and longitude range, and reports whether the range was accepted or rejected.
- **Distance travelled:** totals how far each tracker moved, in range, over the last 5 minutes. The total keeps falling as old events expire, even if a tracker goes quiet.

## How it works

Each tracker's distance comes from one pipeline:

```mermaid
flowchart LR
    A[GPS events] -->|map| B[Altitude in metres]
    B -->|snapshot + filterOptional| C[In-range events]
    C -->|snapshot time| D[Timed events]
    T[1-second ticks] -->|orElse| E
    D -->|orElse| E[Window updates]
    E -->|accum| F[5-minute window]
    F -->|map| G[Distance label]
```

Some design choices:

- **Ticks and events share one update type.** An event adds an entry and removes old ones; a tick only removes old ones. This lets the window empty when no events arrive.
- **Invalid ranges can't exist.** `Range` has a private constructor, and `Range.makeRange` returns an `Optional`, so a rejected range never replaces the current one.
- **Calculations are pure functions.** Parsing, validation and distance are plain static methods, so they can be tested without opening a window.
- **Distance is a flat-earth approximation.** It uses 111,320 m per degree, scales longitude by the cosine of the latitude, and includes altitude. This suits the short gaps between GPS readings.

## Project structure

| File | Purpose |
| --- | --- |
| `GpsGUI` | Entry point; builds the window and connects the streams |
| `TrackerTable`, `TrackerDisplay` | Grid of all ten trackers |
| `LatestTrackerDisplay` | Latest event, with the 3-second timeout |
| `FilterRangeTrackerDisplay` | Range filter, sliding window and distance calculation |
| `TrackerDistanceDisplay` | One tracker's filtered position and distance |
| `Range` | Validated latitude and longitude bounds |
| `SimpleGpsEvent`, `TimedEvent`, `WindowUpdate` | Data passed between streams |
| `PanelHelper` | Shared Swing layout helpers |
| `*_Test` | JUnit tests |

## Running it

> **Note:** `GpsEvent.java`, `GpsService.java` and `gps.dat` were supplied by the university and are not included, so the app won't compile from this repository alone. The demo video shows it running.

You need Java 11 or later. Put the three supplied files in the project root, and these JARs in `lib/`:

- Sodium
- Sodium Swidgets
- JUnit 4
- Hamcrest

Then, on macOS or Linux:

```bash
# Compile
javac -cp "lib/*" -d out *.java

# Run the app
java -cp "out:lib/*" GpsGUI

# Run the tests
java -cp "out:lib/*" org.junit.runner.JUnitCore $(ls *_Test.java | sed 's/\.java$//')
```

On Windows, use `;` instead of `:` in the classpath.

## Testing

39 JUnit tests cover parsing, range validation, distance calculation, the 3-second timeout and the tracker displays. Stream behaviour is tested by sending events through a Sodium `StreamSink`. The layout and the full filter pipeline were checked by hand; [Testing.pdf](Testing.pdf) has the results.

## Known limitations

- A tracker that leaves the selected range keeps showing its last in-range position, although its distance falls to 0.
- Text that isn't a number in a range field is treated as blank, meaning no limit, rather than rejected.
- The timeout tests wait in real time, so the suite takes several seconds.

## About

I built this in November 2026 as a university project at Adelaide University. The tracker data is played back from Microsoft Research's Geolife GPS dataset by the supplied `GpsService`.

I used AI to learn Sodium and to review my code, and logged how in [AI Usage.rtf](AI%20Usage.rtf).
