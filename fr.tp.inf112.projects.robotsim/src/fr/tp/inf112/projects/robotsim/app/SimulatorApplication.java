package fr.tp.inf112.projects.robotsim.app;

import fr.tp.inf112.projects.canvas.model.impl.BasicVertex;
import fr.tp.inf112.projects.canvas.view.CanvasViewer;
import fr.tp.inf112.projects.robotsim.app.http.RemoteCanvasChooser;
import fr.tp.inf112.projects.robotsim.app.http.RemoteFactoryPersistenceManager;
import fr.tp.inf112.projects.robotsim.app.http.RemoteSimulatorController;
import fr.tp.inf112.projects.robotsim.model.*;
import fr.tp.inf112.projects.robotsim.model.path.CustomDijkstraFactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.path.JGraphTDijkstraFactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.shapes.BasicPolygonShape;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

import java.awt.Component;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public class SimulatorApplication {
  private static final Logger LOGGER = Logger.getLogger(SimulatorApplication.class.getName());
  public static final String DEFAULT_FACTORY_ID = "Simple.factory";

  public static void main(String[] args) {
    LOGGER.info("Starting the robot simulator...");
    LOGGER.config("With parameters " + Arrays.toString(args) + ".");

    final String host = "localhost";
    final int port = 8999;

      final Factory factory = new Factory(200, 200, "Simple");
      final Room room1 = new Room(factory, new RectangularShape(20, 20, 75, 75), "Production Room 1");
      new Door(room1, Room.WALL.BOTTOM, 10, 20, true, "Entrance");
      final Area area1 = new Area(room1, new RectangularShape(35, 35, 50, 50), "Production Area 1");
      final Machine machine1 = new Machine(area1, new RectangularShape(50, 50, 15, 15), "Machine 1");

      final Room room2 =
              new Room(factory, new RectangularShape(120, 22, 75, 75), "Production Room 2");
      new Door(room2, Room.WALL.LEFT, 10, 20, true, "Entrance");
      final Area area2 = new Area(room2, new RectangularShape(135, 35, 50, 50), "Production Area 1");
      final Machine machine2 = new Machine(area2, new RectangularShape(150, 50, 15, 15), "Machine 1");

      final int baselineSize = 3;
      final int xCoordinate = 10;
      final int yCoordinate = 165;
      final int width = 10;
      final int height = 30;
      final BasicPolygonShape conveyorShape = new BasicPolygonShape();
      conveyorShape.addVertex(new BasicVertex(xCoordinate, yCoordinate));
      conveyorShape.addVertex(new BasicVertex(xCoordinate + width, yCoordinate));
      conveyorShape.addVertex(
              new BasicVertex(xCoordinate + width, yCoordinate + height - baselineSize));
      conveyorShape.addVertex(
              new BasicVertex(xCoordinate + width + baselineSize, yCoordinate + height - baselineSize));
      conveyorShape.addVertex(
              new BasicVertex(xCoordinate + width + baselineSize, yCoordinate + height));
      conveyorShape.addVertex(new BasicVertex(xCoordinate - baselineSize, yCoordinate + height));
      conveyorShape.addVertex(
              new BasicVertex(xCoordinate - baselineSize, yCoordinate + height - baselineSize));
      conveyorShape.addVertex(new BasicVertex(xCoordinate, yCoordinate + height - baselineSize));

      final Room chargingRoom =
              new Room(factory, new RectangularShape(125, 125, 50, 50), "Charging Room");
      new Door(chargingRoom, Room.WALL.RIGHT, 10, 20, false, "Entrance");
      final ChargingStation chargingStation =
              new ChargingStation(factory, new RectangularShape(150, 145, 15, 15), "Charging Station");

      final FactoryPathFinder jgraphPahtFinder = new JGraphTDijkstraFactoryPathFinder(factory, 5);
      final Robot robot1 =
              new Robot(
                      factory, jgraphPahtFinder, new CircularShape(5, 5, 2), new Battery(10), "Robot 1");
      robot1.addTargetComponent(machine2);
      robot1.addTargetComponent(machine1);
      //		robot1.addTargetComponent(new Conveyor(factory, conveyorShape, "Conveyor 1"));
      //		robot1.addTargetComponent(chargingStation);

      final FactoryPathFinder customPathFinder = new CustomDijkstraFactoryPathFinder(factory, 5);
      final Robot robot2 =
              new Robot(
                      factory, customPathFinder, new CircularShape(45, 5, 2), new Battery(10), "Robot 2");
      //		robot2.addTargetComponent(chargingStation);
      robot2.addTargetComponent(machine1);
      robot2.addTargetComponent(machine2);
      //		robot2.addTargetComponent(new Conveyor(factory, conveyorShape, "Conveyor 1"));


      SwingUtilities.invokeLater(
        new Runnable() {
          @Override
          public void run() {
            // 2. Set up remote communication classes
            final RemoteCanvasChooser canvasChooser =
                new RemoteCanvasChooser("factory", "Puck Factory", host, port);
            final RemoteFactoryPersistenceManager persistenceManager =
                new RemoteFactoryPersistenceManager(host, port, canvasChooser);

            // 3. Persist the locally created factory to the server
            LOGGER.log(Level.INFO, "Attempting to persist local factory with ID: {0}", factory.getId());
            persistenceManager.persist(factory);
            LOGGER.log(Level.INFO, "Persist operation completed for factory with ID: {0}", factory.getId());

            // Verify if the factory is available on the server
            List<String> availableFactories = canvasChooser.getAvailableFactoriesFromRemote(); // New method in RemoteCanvasChooser
            LOGGER.log(Level.INFO, "Available factories on remote server: {0}", availableFactories);

            // 4. Create the controller, now with the local factory instance
            final RemoteSimulatorController controller =
                new RemoteSimulatorController(factory, host, port, persistenceManager);
            
            // 5. Create the viewer
            final Component factoryViewer;
            try {
                factoryViewer = new CanvasViewer(controller);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // Explicitly notify observers to draw the initial canvas
            controller.notifyObservers();
          }
        });
  }
}
