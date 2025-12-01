package fr.tp.inf112.projects.robotsim.model.path;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import fr.tp.inf112.projects.graph.impl.GridVertex;
import fr.tp.inf112.projects.robotsim.model.Position;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class SquareVertex extends GridVertex {

  private RectangularShape shape;

  public SquareVertex() {
    this(null, 0, 0, 0);
  }

  public SquareVertex(
      final String label, final int xCoordinate, final int yCoordinate, final int size) {
    super(label, xCoordinate, yCoordinate);

    this.shape = new RectangularShape(xCoordinate, yCoordinate, size, size);
  }

  public RectangularShape getShape() {
    return shape;
  }

  public Position getPosition() {
    return getShape() == null ? null : getShape().getPosition();
  }
}
