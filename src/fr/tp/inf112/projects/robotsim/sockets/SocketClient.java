package fr.tp.inf112.projects.robotsim.sockets;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

public class SocketClient implements AutoCloseable { // Implement AutoCloseable
  private final Socket socket;
  private final SocketCommunication communication;

  public SocketClient(String host, int port) throws Exception {
    InetAddress address = InetAddress.getByName(host);
    this.socket = new Socket(address, port);
    this.communication = new SocketCommunication(socket.getOutputStream(), socket.getInputStream());
  }

  public void send(Object obj) throws IOException {
    this.communication.send(obj);
  }

  public Object receive() throws IOException, ClassNotFoundException {
    return this.communication.receive();
  }

  @Override
  public void close() throws Exception {
    if (socket != null && !socket.isClosed()) {
      socket.close();
    }
  }

  public static void main(String[] args) throws Exception {
    try (SocketClient client = new SocketClient("localhost", 8080)) {
      String message = "my message";
      System.out.println("Client: Sending message: " + message);
      client.send(message);

      // Receive response from server
      Object receivedObject = client.receive();
      if (receivedObject instanceof String response) {
        System.out.println("Client: Received response: " + response);
      } else {
        System.out.println(
            "Client: Received unexpected object type: " + receivedObject.getClass().getName());
      }
    }
  }
}
