package fr.tp.inf112.projects.robotsim.model;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.sockets.SocketClient;

import java.io.*;

public class RemoteFactoryPersistenceManager extends AbstractCanvasPersistenceManager {
  private final SocketClient client;

  public RemoteFactoryPersistenceManager(final CanvasChooser canvasChooser, String host, int port)
      throws Exception {
    super(canvasChooser);
    this.client = new SocketClient(host, port);
  }

  @Override
  public Canvas read(String canvasId) throws IOException {

    try {
      client.send(canvasId);
      Object receivedObject = client.receive();
      if (receivedObject instanceof Factory) {
        return (Factory) receivedObject;
      } else {
        throw new IOException(
            "Received unexpected object type from server during read: "
                + receivedObject.getClass().getName());
      }
    } catch (ClassNotFoundException e) {
      throw new IOException("Failed to deserialize object from server: " + e.getMessage(), e);
    }
  }

  @Override
  public void persist(Canvas canvasModel) throws IOException {
    if (canvasModel instanceof Factory) {
      client.send(canvasModel);
    } else {
      throw new IllegalArgumentException(
          "RemoteFactoryPersistenceManager can only persist Factory objects.");
    }
  }

  @Override
  public boolean delete(Canvas canvasModel) { // Changed return type to boolean
    // Not implemented as per PDF instructions (delete() is never called by the simulator UI)
    // The PDF states delete() is never called by the UI, so returning false is acceptable.
    return false;
  }

}
