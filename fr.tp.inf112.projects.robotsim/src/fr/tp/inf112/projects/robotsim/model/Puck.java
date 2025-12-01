package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Puck extends Component {

  private static final long serialVersionUID = -2194778403928041427L;

  public Puck() {
    this(null, null, null);
  }

  public Puck(final Factory factory, final CircularShape shape, final String name) {
    super(factory, shape, name);
  }

  @Override
  public String toString() {
    return super.toString() + "]";
  }
}
