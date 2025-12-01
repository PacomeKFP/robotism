package fr.tp.inf112.projects.robotsim.app.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;
import javax.swing.JOptionPane;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RemoteCanvasChooser extends FileCanvasChooser {

    private static final Logger LOGGER = Logger.getLogger(RemoteCanvasChooser.class.getName());
    private final HttpClient httpClient;
    private final String serverBaseUrl;
    private final ObjectMapper objectMapper;

    public RemoteCanvasChooser(String fileExtension, String fileDescription, String host, int port) {
        super(fileExtension, fileDescription);
        this.httpClient = HttpClient.newHttpClient();
        this.serverBaseUrl = "http://" + host + ":" + port;
        this.objectMapper = new ObjectMapper();
    }

    // New method to fetch available factories from the remote server
    public List<String> getAvailableFactoriesFromRemote() {
        String url = serverBaseUrl + "/factories";
        LOGGER.log(Level.FINE, "Requesting factories list from URL: {0}", url);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.log(Level.FINE, "Received response with status code: {0}", response.statusCode());

            if (response.statusCode() == 200 && response.body() != null && !response.body().isEmpty()) {
                List<String> factoryIds = objectMapper.readValue(response.body(), new TypeReference<>() {});
                LOGGER.log(Level.FINE, "Received factory IDs: {0}", factoryIds);
                return factoryIds;
            } else {
                LOGGER.log(Level.WARNING, "Failed to get factory list. Status: {0}, Body: {1}", new Object[]{response.statusCode(), response.body()});
                return Collections.emptyList();
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Exception while trying to get available factories.", e);
            return Collections.emptyList();
        }
    }

    @Override
    public String browseCanvases(boolean open) {
        LOGGER.log(Level.FINE, "browseCanvases called with open = {0}", open);
        if (open) {
            List<String> factoryIds = getAvailableFactoriesFromRemote(); // Use the new method
            Object[] options = factoryIds.toArray();
            if (options.length == 0) {
                JOptionPane.showMessageDialog(null, "No remote factories found.", "Open Canvas", JOptionPane.INFORMATION_MESSAGE);
                LOGGER.log(Level.INFO, "No remote factories found.");
                return null;
            }
            String chosenId = (String) JOptionPane.showInputDialog(
                    null,
                    "Choose a factory to open:",
                    "Open Remote Canvas",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]);
            LOGGER.log(Level.INFO, "User chose factory ID: {0}", chosenId);
            return chosenId;
        }
        String inputId = JOptionPane.showInputDialog(null, "Enter a name for the new factory:", "Save Remote Canvas", JOptionPane.PLAIN_MESSAGE);
        LOGGER.log(Level.INFO, "User entered factory ID for saving: {0}", inputId);
        return inputId;
    }
}
