import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;
import nz.sodium.Stream;
import nz.sodium.StreamSink;
import org.junit.Test;

public class TrackerTable_Test {
  private final GpsEvent event = new GpsEvent("Tracker1", 40.0136416, 116.34576, 154.2);

  /** Creates a list of {@code count} empty tracker streams. */
  private static List<Stream<GpsEvent>> trackerStreams(int count) {
    List<Stream<GpsEvent>> streams = new ArrayList<>();

    for (int i = 0; i < count; i++) {
      streams.add(new StreamSink<>());
    }

    return streams;
  }

  @Test
  public void noTrackersGivesEmptyPanel() {
    TrackerTable trackersView = new TrackerTable(trackerStreams(0));

    assertEquals(0, trackersView.getPanel().getComponentCount());
  }

  @Test
  public void oneTrackerCreatesOnePanel() {
    TrackerTable trackersView = new TrackerTable(trackerStreams(1));

    assertEquals(1, trackersView.getPanel().getComponentCount());
  }

  @Test
  public void tenTrackersCreateTenPanels() {
    TrackerTable trackersView = new TrackerTable(trackerStreams(10));

    assertEquals(10, trackersView.getPanel().getComponentCount());
  }

  @Test
  public void sendingEventDoesNotThrow() {
    StreamSink<GpsEvent> sink = new StreamSink<>();
    List<Stream<GpsEvent>> streams = new ArrayList<>();
    streams.add(sink);
    new TrackerTable(streams);

    sink.send(event);
  }
}
