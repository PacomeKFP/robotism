package fr.tp.inf112.projects.robotsim.model;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;
import java.io.*;

public class FactoryPersistenceManager extends AbstractCanvasPersistenceManager {

  public FactoryPersistenceManager(final CanvasChooser canvasChooser) {
    super(canvasChooser);
  }

  @Override
  public Canvas read(final String canvasId) throws IOException {
    try (final InputStream fileInputStream = new FileInputStream(canvasId);
        final InputStream bufInputStream = new BufferedInputStream(fileInputStream);
        final ObjectInputStream objectInputStream = new ObjectInputStream(bufInputStream)) {
      return (Canvas) objectInputStream.readObject();
    } catch (ClassNotFoundException | IOException ex) {
      throw new IOException(ex);
    }
  }

  @Override
  public void persist(Canvas canvasModel) throws IOException {
    File factory = new File(canvasModel.getId() + ".factory");
    try (final OutputStream fileOutStream = new FileOutputStream(factory);
        final OutputStream bufOutStream = new BufferedOutputStream(fileOutStream);
        final ObjectOutputStream objOutStream = new ObjectOutputStream(bufOutStream)) {
      objOutStream.writeObject(canvasModel);
    }
  }

  @Override
  public boolean delete(final Canvas canvasModel) throws IOException {
    final File canvasFile = new File(canvasModel.getId());

    return canvasFile.delete();
  }
}
