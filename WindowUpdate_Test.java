import java.util.Optional;
import org.junit.Test;

public class WindowUpdate_Test {
  @Test
  public void init_doesntThrow() {
    WindowUpdate update = new WindowUpdate(1000, Optional.empty());
  }
}
