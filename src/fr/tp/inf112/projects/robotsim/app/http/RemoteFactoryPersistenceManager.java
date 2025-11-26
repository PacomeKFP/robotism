package fr.tp.inf112.projects.robotsim.app.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.Factory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RemoteFactoryPersistenceManager extends AbstractCanvasPersistenceManager {

    private static final Logger LOGGER = Logger.getLogger(RemoteFactoryPersistenceManager.class.getName());
    private final HttpClient httpClient;
    private final String serverBaseUrl;
    private final ObjectMapper objectMapper;

    public RemoteFactoryPersistenceManager(String host, int port, CanvasChooser chooser) {
        super(chooser);
        this.httpClient = HttpClient.newHttpClient();
        this.serverBaseUrl = "http://" + host + ":" + port;
        this.objectMapper = new ObjectMapper();
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    @Override
    public Canvas read(String canvasId) {
        LOGGER.log(Level.FINE, "Reading canvas with ID: {0}", canvasId);
        if (canvasId == null) {
            LOGGER.log(Level.WARNING, "Canvas ID is null, cannot read.");
            return null;
        }
        String url = serverBaseUrl + "/factories/" + canvasId;
        LOGGER.log(Level.FINE, "Requesting factory from URL: {0}", url);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.log(Level.FINE, "Received response with status code: {0}", response.statusCode());

            if (response.statusCode() == 200 && response.body() != null && !response.body().isEmpty()) {
                LOGGER.log(Level.FINER, "Response body: {0}", response.body());
                Factory factory = objectMapper.readValue(response.body(), Factory.class);
                LOGGER.log(Level.FINE, "Successfully deserialized factory: {0}", factory.getId());
                return factory;
            } else {
                LOGGER.log(Level.WARNING, "Failed to read canvas. Status: {0}, Body: {1}", new Object[]{response.statusCode(), response.body()});
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Exception while trying to read canvas.", e);
        }
        return null;
    }

    @Override
    public void persist(Canvas canvasModel) {
        LOGGER.log(Level.FINE, "Persisting canvas with ID: {0}", canvasModel.getId());
        try {
            String requestBody = objectMapper.writeValueAsString(canvasModel);
            LOGGER.log(Level.FINER, "Request body for persist: {0}", requestBody);
            String url = serverBaseUrl + "/simulation/persist";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.log(Level.FINE, "Received response from persist with status: {0}", response.statusCode());
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Exception while trying to persist canvas.", e);
        }
    }

    @Override
    public boolean delete(Canvas canvasModel) {
        // Not implemented as per TP instructions
        LOGGER.log(Level.WARNING, "Delete operation is not implemented.");
        return false;
    }
}
