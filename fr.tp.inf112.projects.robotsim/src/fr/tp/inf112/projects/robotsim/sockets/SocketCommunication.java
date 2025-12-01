package fr.tp.inf112.projects.robotsim.sockets;

import java.io.*;
import java.util.logging.Logger;

public class SocketCommunication {
  private final ObjectOutputStream objectOutputStream;
  private final ObjectInputStream objectInputStream;
    public static  Logger LOGGER = Logger.getLogger(SocketCommunication.class.getName());

  public SocketCommunication(OutputStream outputStream, InputStream inputStream)
      throws IOException {
    this.objectOutputStream = new ObjectOutputStream(outputStream);
    this.objectInputStream = new ObjectInputStream(inputStream);
    LOGGER.info("SocketCommunication object created");
  }

  public void flush() throws IOException {
    this.objectOutputStream.flush();
  }
  public void close() throws IOException {
    this.objectOutputStream.close();
  }

  public void send(Object obj) throws IOException {
    this.objectOutputStream.writeObject(obj);
    this.objectOutputStream.flush();
  }

  public Object receive() throws IOException, ClassNotFoundException {
    return this.objectInputStream.readObject();
  }
}
