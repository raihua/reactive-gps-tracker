import java.util.Optional;

public class WindowUpdate {
  long now;
  Optional<TimedEvent> added;

  WindowUpdate(long now, Optional<TimedEvent> added) {
    this.now = now;
    this.added = added;
  }
}
