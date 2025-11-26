package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;
import java.util.ArrayList;
import java.util.List;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Room extends Component {

  private static final long serialVersionUID = 1449569724908316962L;
  private static final int WALL_THICKNESS = 5;

  @JsonIgnore
  private PositionedShape leftWall;
  @JsonIgnore
  private PositionedShape rightWall;
  @JsonIgnore
  private PositionedShape topWall;
  @JsonIgnore
  private PositionedShape bottomWall;

  private List<Area> areas;
  private List<Door> doors;

  public Room() {
    this(null, null, null);
  }

  public Room(final Factory factory, final RectangularShape shape, final String name) {
    super(factory, shape, name);

    if (shape != null) {
      leftWall =
          new RectangularShape(
              getxCoordinate(), getyCoordinate(), WALL_THICKNESS, getHeight() + WALL_THICKNESS);
      rightWall =
          new RectangularShape(
              getxCoordinate() + getWidth(),
              getyCoordinate(),
              WALL_THICKNESS,
              getHeight() + WALL_THICKNESS);
      topWall = new RectangularShape(getxCoordinate(), getyCoordinate(), getWidth(), WALL_THICKNESS);
      bottomWall =
          new RectangularShape(
              getxCoordinate(), getyCoordinate() + getHeight(), getWidth(), WALL_THICKNESS);
    } else {
      leftWall = null;
      rightWall = null;
      topWall = null;
      bottomWall = null;
    }

    areas = new ArrayList<>();
    doors = new ArrayList<>();
  }

  protected boolean addArea(final Area area) {
    return areas.add(area);
  }

  protected boolean addDoor(final Door door) {
    return doors.add(door);
  }

  public List<Area> getAreas() {
    return areas;
  }

  public List<Door> getDoors() {
    return doors;
  }

  @Override
  public boolean overlays(final PositionedShape shape) {
    if (leftWall == null) return false;
    return leftWall.overlays(shape)
        || rightWall.overlays(shape)
        || topWall.overlays(shape)
        || bottomWall.overlays(shape);
  }

  @Override
  public boolean canBeOverlayed(final PositionedShape shape) {
    final Door overlayedDoor = getOverlayedDoor(shape);

    if (overlayedDoor != null) {
      return overlayedDoor.canBeOverlayed(shape);
    }
    if (leftWall == null) return true;
      return !leftWall.overlays(shape)
              && !rightWall.overlays(shape)
              && !topWall.overlays(shape)
              && !bottomWall.overlays(shape);
  }

  private Door getOverlayedDoor(final PositionedShape shape) {
    for (final Door door : getDoors()) {
      if (door.overlays(shape)) {
        return door;
      }
    }

    return null;
  }

  @Override
  public String toString() {
    return super.toString() + " areas=" + areas + "]";
  }

  public enum WALL {
    LEFT,
    TOP,
    RIGHT,
    BOTTOM
  }
}
