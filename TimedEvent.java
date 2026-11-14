public class TimedEvent {
  GpsEvent event;
  Long time;

  TimedEvent(GpsEvent event, Long time) {
    this.event = event;
    this.time = time;
  }
}
