package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import fr.tp.inf112.projects.canvas.controller.Observable;
import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.Figure;
import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.motion.Motion;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Factory extends Component implements Canvas, Observable {

  @Serial
  private static final long serialVersionUID = 5156526483612458192L;

  private static final ComponentStyle DEFAULT = new ComponentStyle(5.0f);

  @JsonManagedReference
  private List<Component> components;

  @JsonIgnore
  private transient List<Observer> observers;

  @JsonIgnore
  private transient boolean simulationStarted;

  public Factory() {
    this(0, 0, null);
  }

  public Factory(final int width, final int height, final String name) {
    super(null, new RectangularShape(0, 0, width, height), name);

    components = new ArrayList<>();
    observers = null;
    simulationStarted = false;
    setId(name);
  }

  protected List<Observer> getObservers() {
    if (observers == null) {
      observers = new ArrayList<>();
    }

    return observers;
  }

  @Override
  public boolean addObserver(Observer observer) {
    return getObservers().add(observer);
  }

  @Override
  public boolean removeObserver(Observer observer) {
    return getObservers().remove(observer);
  }

  protected void notifyObservers() {
    for (final Observer observer : getObservers()) {
      observer.modelChanged();
    }
  }

  public boolean addComponent(final Component component) {
    components.add(component);
    notifyObservers();
    return true;
  }

  public boolean removeComponent(final Component component) {
    if (components.remove(component)) {
      notifyObservers();

      return true;
    }

    return false;
  }

  protected List<Component> getComponents() {
    return components;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Override
  public Collection<Figure> getFigures() {
    return (Collection) components;
  }

  @Override
  public String toString() {
    return super.toString() + " components=" + components + "]";
  }

  public boolean isSimulationStarted() {
    return simulationStarted;
  }

  public void startSimulation() {
    if (!isSimulationStarted()) {
      this.simulationStarted = true;
      notifyObservers();
      behave();
    }
  }

  public synchronized int moveComponent(final Motion motion, final Component componentToMove) {
    if (motion == null || componentToMove == null || !isSimulationStarted()) {
      return 0;
    }

    Position targetPosition = motion.getTargetPosition();
    Component componentAtTargetPosition =  this.getMobileComponentAt(targetPosition, componentToMove);
    if(componentAtTargetPosition != null)
      return 0;

    final int displacement = motion.moveToTarget();

    if (displacement != 0) {
      notifyObservers();
    }

    return displacement;
  }

  public void stopSimulation() {
    if (isSimulationStarted()) {
      this.simulationStarted = false;

      notifyObservers();
    }
  }

  @Override
  public boolean behave() {
    boolean behaved = true;

    for (final Component component : getComponents()) {
      Thread componentThread = new Thread(component);
      componentThread.start();
    }

    return behaved;
  }

  @Override
  public Style getStyle() {
    return DEFAULT;
  }

  public boolean hasObstacleAt(final PositionedShape shape) {
    for (final Component component : getComponents()) {
      if (component.overlays(shape) && !component.canBeOverlayed(shape)) {
        return true;
      }
    }

    return false;
  }

  public boolean hasMobileComponentAt(
      final PositionedShape shape, final Component movingComponent) {
    for (final Component component : getComponents()) {
      if (component != movingComponent && component.isMobile() && component.overlays(shape)) {
        return true;
      }
    }

    return false;
  }

  public Component getMobileComponentAt(final Position position, final Component ignoredComponent) {
    if (position == null) {
      return null;
    }

    return getMobileComponentAt(
        new RectangularShape(position.getxCoordinate(), position.getyCoordinate(), 2, 2),
        ignoredComponent);
  }

  public Component getMobileComponentAt(
      final PositionedShape shape, final Component ignoredComponent) {
    if (shape == null) {
      return null;
    }

    for (final Component component : getComponents()) {
      if (component != ignoredComponent && component.isMobile() && component.overlays(shape)) {
        return component;
      }
    }

    return null;
  }
}
