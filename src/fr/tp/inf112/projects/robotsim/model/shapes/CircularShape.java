package fr.tp.inf112.projects.robotsim.model.shapes;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import fr.tp.inf112.projects.canvas.model.OvalShape;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class CircularShape extends PositionedShape implements OvalShape {

  private static final long serialVersionUID = -1912941556210518344L;

  private int radius;

  public CircularShape() {
    this(0, 0, 0);
  }

  public CircularShape(final int xCoordinate, final int yCoordinate, final int radius) {
    super(xCoordinate, yCoordinate);

    this.radius = radius;
  }

  @Override
  public int getWidth() {
    return 2 * radius;
  }

  @Override
  public int getHeight() {
    return getWidth();
  }

  @Override
  public String toString() {
    return super.toString() + " [radius=" + radius + "]";
  }
}
