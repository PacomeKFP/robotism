package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import fr.tp.inf112.projects.canvas.model.Figure;
import fr.tp.inf112.projects.canvas.model.Shape;
import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import java.io.Serializable;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type")
@JsonSubTypes({
  @JsonSubTypes.Type(value = Factory.class, name = "factory"),
  @JsonSubTypes.Type(value = Room.class, name = "room"),
  @JsonSubTypes.Type(value = Robot.class, name = "robot"),
  @JsonSubTypes.Type(value = Door.class, name = "door"),
  @JsonSubTypes.Type(value = ChargingStation.class, name = "chargingStation"),
  @JsonSubTypes.Type(value = Conveyor.class, name = "conveyor"),
  @JsonSubTypes.Type(value = Machine.class, name = "machine"),
  @JsonSubTypes.Type(value = Puck.class, name = "puck"),
  @JsonSubTypes.Type(value = Area.class, name = "area")
})
public abstract class Component implements Runnable, Figure, Serializable {

  private static final long serialVersionUID = -5960950869184030220L;

  @JsonBackReference
  private Factory factory;

  private PositionedShape positionedShape;
  private String name;
  private String id;

  protected Component() {
    this(null, null, null);
  }

  protected Component(final Factory factory, final PositionedShape shape, final String name) {
    this.factory = factory;
    this.positionedShape = shape;
    this.name = name;

    if (factory != null) {
      factory.addComponent(this);
    }
  }

  @Override
  public void run() {
    while (isSimulationStarted()) {
      behave();
      try {
        Thread.sleep(50);
      } catch (final InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public PositionedShape getPositionedShape() {
    return positionedShape;
  }

  public Position getPosition() {
    return getPositionedShape().getPosition();
  }

  protected Factory getFactory() {
    return factory;
  }

  @Override
  public int getxCoordinate() {
    if (getPositionedShape() == null) {
      return -1;
    }
    return getPositionedShape().getxCoordinate();
  }

  protected boolean setxCoordinate(int xCoordinate) {
    if (getPositionedShape().setxCoordinate(xCoordinate)) {
      notifyObservers();

      return true;
    }

    return false;
  }

  @Override
  public int getyCoordinate() {
    if (getPositionedShape() == null) {
      return -1;
    }
    return getPositionedShape().getyCoordinate();
  }

  protected boolean setyCoordinate(final int yCoordinate) {
    if (getPositionedShape().setyCoordinate(yCoordinate)) {
      notifyObservers();

      return true;
    }

    return false;
  }

  protected void notifyObservers() {
    getFactory().notifyObservers();
  }

  public String getName() {
    return name;
  }

  @Override
  public String toString() {
    return getClass().getSimpleName()
        + " [name="
        + name
        + " xCoordinate="
        + getxCoordinate()
        + ", yCoordinate="
        + getyCoordinate()
        + ", shape="
        + getPositionedShape();
  }

  public int getWidth() {
    return getPositionedShape().getWidth();
  }

  public int getHeight() {
    return getPositionedShape().getHeight();
  }

  public boolean behave() {
    return false;
  }

  public boolean isMobile() {
    return false;
  }

  public boolean overlays(final Component component) {
    return overlays(component.getPositionedShape());
  }

  public boolean overlays(final PositionedShape shape) {
    return getPositionedShape().overlays(shape);
  }

  public boolean canBeOverlayed(final PositionedShape shape) {
    return false;
  }

  @Override
  public Style getStyle() {
    return ComponentStyle.DEFAULT;
  }

  @Override
  public Shape getShape() {
    return getPositionedShape();
  }

  public boolean isSimulationStarted() {
    return getFactory().isSimulationStarted();
  }
}
