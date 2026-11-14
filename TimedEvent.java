/**
 * A GPS event recorded in a tracker's sliding window, together with the time it arrived.
 *
 * <p>The time is used to remove entries once they are older than the window, so only recent
 * positions are counted towards the distance travelled.
 */
public class TimedEvent {
  final GpsEvent event;
  final long time;

  /**
   * Creates a timed event.
   *
   * @param event the recorded position
   * @param time the time the event arrived, in milliseconds
   */
  TimedEvent(GpsEvent event, long time) {
    this.event = event;
    this.time = time;
  }
}
