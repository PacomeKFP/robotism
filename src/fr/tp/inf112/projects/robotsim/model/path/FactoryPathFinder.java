package fr.tp.inf112.projects.robotsim.model.path;

import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Position;
import java.util.List;

public interface FactoryPathFinder {

  List<Position> findPath(Component sourceComponent, Component targetComponent);
}
