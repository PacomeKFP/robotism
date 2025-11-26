package fr.tp.inf112.projects.robotsim.app.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.tp.inf112.projects.canvas.controller.Observable;
import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.app.SimulatorController;
import fr.tp.inf112.projects.robotsim.model.Factory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RemoteSimulatorController extends SimulatorController implements Observable {

    private static final Logger LOGGER = Logger.getLogger(RemoteSimulatorController.class.getName());
    private final HttpClient httpClient;
    private final String serverBaseUrl;
    private final ObjectMapper objectMapper;
    private Thread pollingThread;
    private List<Observer> observers = new ArrayList<>();

    public RemoteSimulatorController(Factory factory, String host, int port, CanvasPersistenceManager persistenceManager) {
        super(factory, persistenceManager);
        this.httpClient = HttpClient.newHttpClient();
        this.serverBaseUrl = "http://" + host + ":" + port;
        this.objectMapper = ((RemoteFactoryPersistenceManager)persistenceManager).getObjectMapper();
    }

    @Override
    public boolean addObserver(Observer observer) {
        LOGGER.log(Level.FINE, "addObserver called: {0}", observer.getClass().getName());
        return observers.add(observer);
    }

    @Override
    public boolean removeObserver(Observer observer) {
        LOGGER.log(Level.FINE, "removeObserver called: {0}", observer.getClass().getName());
        return observers.remove(observer);
    }

    public void notifyObservers() {
        LOGGER.log(Level.FINE, "notifyObservers called. Number of observers: {0}", observers.size());
        for (Observer observer : observers) {
            observer.modelChanged();
        }
    }

    @Override
    public void setCanvas(Canvas canvasModel) {
        super.setCanvas(canvasModel);
        LOGGER.log(Level.FINE, "Canvas updated in controller. New canvas ID: {0}", canvasModel.getId());
        notifyObservers(); // Notify observers immediately after the canvas is set
    }

    @Override
    public void startAnimation() {
        if (getCanvas() == null) {
            LOGGER.log(Level.WARNING, "Cannot start animation: canvas is null.");
            return;
        }
        final String factoryId = getCanvas().getId();
        LOGGER.log(Level.INFO, "Starting animation for factory ID: {0}", factoryId);
        String url = serverBaseUrl + "/simulation/start/" + factoryId;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.log(Level.FINE, "Start animation response status: {0}, body: {1}", new Object[]{response.statusCode(), response.body()});
            if (response.statusCode() == 200 && Boolean.parseBoolean(response.body())) {
                LOGGER.log(Level.INFO, "Simulation started on server. Starting polling for updates.");
                startPolling(factoryId);
            } else {
                LOGGER.log(Level.SEVERE, "Failed to start simulation on server. Status: {0}", response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Exception while trying to start animation: " + e.getMessage(), e);
        }
    }

    @Override
    public void stopAnimation() {
        if (getCanvas() == null) {
            LOGGER.log(Level.WARNING, "Cannot stop animation: canvas is null.");
            return;
        }
        final String factoryId = getCanvas().getId();
        LOGGER.log(Level.INFO, "Stopping animation for factory ID: {0}", factoryId);
        stopPolling(); // Stop polling first
        String url = serverBaseUrl + "/simulation/stop/" + factoryId;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.log(Level.FINE, "Stop animation response status: {0}, body: {1}", new Object[]{response.statusCode(), response.body()});
        }
        catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Exception while trying to stop animation: " + e.getMessage(), e);
        }
    }

    private void startPolling(String factoryId) {
        if (pollingThread != null && pollingThread.isAlive()) {
            LOGGER.log(Level.WARNING, "Polling already active for factory ID: {0}", factoryId);
            return;
        }
        LOGGER.log(Level.INFO, "Starting polling thread for factory ID: {0}", factoryId);
        pollingThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    String url = serverBaseUrl + "/simulation/get/" + factoryId;
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .GET()
                            .build();
                    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                    if (response.statusCode() == 200 && response.body() != null && !response.body().isEmpty()) {
                        Factory updatedFactory = objectMapper.readValue(response.body(), Factory.class);
                        if (updatedFactory != null) {
                            setCanvas(updatedFactory); // This will log the canvas update
                            notifyObservers();
                        } else {
                            LOGGER.log(Level.INFO, "Received null factory from server, stopping polling.");
                            stopPolling();
                        }
                    } else {
                        LOGGER.log(Level.WARNING, "Server returned non-200 status or empty body while polling. Status: {0}", response.statusCode());
                        stopPolling();
                    }
                    Thread.sleep(100); // Poll every 100ms
                } catch (InterruptedException e) {
                    LOGGER.log(Level.INFO, "Polling thread interrupted for factory ID: {0}", factoryId);
                    Thread.currentThread().interrupt(); // Restore interrupted status
                    break;
                } catch (IOException e) {
                    LOGGER.log(Level.SEVERE, "IOException in polling thread for factory ID: " + factoryId + ": " + e.getMessage(), e);
                    break;
                }
            }
            LOGGER.log(Level.INFO, "Polling thread terminated for factory ID: {0}", factoryId);
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    private void stopPolling() {
        if (pollingThread != null && pollingThread.isAlive()) {
            LOGGER.log(Level.INFO, "Stopping polling thread.");
            pollingThread.interrupt();
        }
    }
}


