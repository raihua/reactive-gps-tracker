import java.util.Optional;

/**
 * WindowUpdate is an update that is applied to a tracker's sliding window: the current time and,
 * optionally a new entry.
 */
public class WindowUpdate {
  long now;
  Optional<TimedEvent> added;

  /**
   * @param now the current time in milliseconds used to remove older window entries.
   * @param added the new entry to add, or empty for a tick.
   */
  WindowUpdate(long now, Optional<TimedEvent> added) {
    this.now = now;
    this.added = added; //
  }
}
