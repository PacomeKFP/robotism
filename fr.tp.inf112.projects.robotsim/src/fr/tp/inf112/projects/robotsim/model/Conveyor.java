package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Conveyor extends Component {

  private static final long serialVersionUID = 3686048824190456547L;

  public Conveyor() {
    this(null, null, null);
  }

  public Conveyor(final Factory factory, final PositionedShape shape, final String name) {
    super(factory, shape, name);
  }

  @Override
  public String toString() {
    return super.toString() + "]";
  }

  @Override
  public boolean canBeOverlayed(final PositionedShape shape) {
    return true;
  }
}
