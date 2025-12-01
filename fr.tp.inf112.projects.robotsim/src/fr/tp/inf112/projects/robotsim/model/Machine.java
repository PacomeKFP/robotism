package fr.tp.inf112.projects.robotsim.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class Machine extends Component {

  private static final long serialVersionUID = -1568908860712776436L;

  public Machine() {
    this(null, null, null);
  }

  public Machine(final Area area, final RectangularShape shape, final String name) {
    super(area != null ? area.getFactory() : null, shape, name);

    if (area != null) {
      area.setMachine(this);
    }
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
