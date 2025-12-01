package fr.tp.inf112.projects.robotsim.sockets;

import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManager;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PersistenceServer {
  private static final Logger LOGGER = Logger.getLogger(PersistenceServer.class.getName());

  public static void main(String[] args) {

    final FileCanvasChooser canvasChooser = new FileCanvasChooser("factory", "Puck Factory");
    final FactoryPersistenceManager factoryPersistenceManager =
        new FactoryPersistenceManager(canvasChooser);
    try (ServerSocket serverSocket = new ServerSocket(8080);
        Socket socket = serverSocket.accept()) {

      LOGGER.info("Persistence server started and client connected");
      Thread requestProcessor = new Thread(new RequestProcessor(socket, factoryPersistenceManager));

      requestProcessor.start();
      requestProcessor.join();

    } catch (IOException e) {
      System.out.println("Hello");
      LOGGER.log(Level.SEVERE, "An error occurred when launching the persistence server");
      throw new RuntimeException(e);
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }
}
