package fr.tp.inf112.projects.robotsim.sockets;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManager;
import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestProcessor implements Runnable {
  private static final Logger LOGGER = Logger.getLogger(RequestProcessor.class.getName());

  private final Socket socket;
  private final FactoryPersistenceManager factoryPersistenceManager;

  public RequestProcessor(Socket socket, FactoryPersistenceManager factoryPersistenceManager) {
    this.socket = socket;
    this.factoryPersistenceManager = factoryPersistenceManager;
  }

  @Override
  public void run() {

    try {
      handleIncomingData();
      System.out.println("Hello from RequestProcessor");
    } catch (ClassNotFoundException e) {
      LOGGER.log(Level.SEVERE, "Received object of unknown class", e);
    } catch (SocketException e) {
      LOGGER.info("Client disconnected");
    } catch (IOException e) {
      LOGGER.log(Level.SEVERE, "An error occurred while processing requests", e);
    }
  }

  private void handleIncomingData() throws IOException, ClassNotFoundException {
    ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
    ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
    Object data = inputStream.readObject();

    label:
    while (true) {
      switch (data) {
        case null -> {
          continue;
        }
        case Factory factory -> {
        LOGGER.info("HERE");
          this.factoryPersistenceManager.persist(factory);
          LOGGER.info(String.format("Persisted Factory: %s", factory.getId()));
        }
        case String canvasId -> {
          try {
            Canvas canvas = (Canvas) this.factoryPersistenceManager.read(canvasId);
            outputStream.writeObject(canvas);
            LOGGER.info(String.format("Loaded Factory: %s", canvasId));
          } catch (IOException e) {
            LOGGER.severe("An error occurred while loading the factory with id " + canvasId);
          }
        }
        case Integer value -> {
          if (value == -1) break label;
        }
        default -> {
          LOGGER.log(Level.WARNING, "Received unknown data type: " + data.getClass().getName());
        }
      }
      data = inputStream.readObject();
    }
  }
}
