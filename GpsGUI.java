import java.util.Optional;
import nz.sodium.Cell;
import nz.sodium.Stream;

public class GpsGUI {
  public static void main(String[] args) {
    // Initialise the GPS Service
    GpsService serv = new GpsService();
    // Retrieve Event Streams
    Stream<GpsEvent>[] streams = serv.getEventStreams();

    // Attach a handler method to each stream
    for (Stream<GpsEvent> s : streams) {
      s.listen((GpsEvent ev) -> System.out.println(ev));
    }
  }
}

class TrackerDisplay {
  final Cell<Optional<GpsEvent>> latest;
  final Cell<Optional<Integer>> trackerNumber;
  final Cell<Optional<Double>> latitude;
  final Cell<Optional<Double>> longitude;

  TrackerDisplay(Stream<GpsEvent> events) {
    latest = events.map(Optional::of).hold(Optional.empty());
    trackerNumber = latest.map(o -> o.map(ev -> parseTrackerNumber(ev.name)));
    latitude = latest.map(o -> o.map(ev -> ev.latitude));
    longitude = latest.map(o -> o.map(ev -> ev.longitude));
  }

  public Integer parseTrackerNumber(String trackerName) {
    return Integer.parseInt(trackerName.replace("Tracker", "").trim());
  }
}
