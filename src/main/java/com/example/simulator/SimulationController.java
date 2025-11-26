package com.example.simulator;

import fr.tp.inf112.projects.robotsim.model.Factory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@RestController
public class SimulationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SimulationController.class);
    private static final String FACTORY_DATA_PATH = "factory_data/";

    private final Map<String, Factory> simulatedFactories = new ConcurrentHashMap<>();

    @GetMapping("/")
    public String home() {
        return "Hello World, simulation server is running!";
    }

    @GetMapping("/factories")
    public List<String> getAvailableFactories() {
        File dataDir = new File(FACTORY_DATA_PATH);
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            return Collections.emptyList();
        }
        File[] files = dataDir.listFiles();
        if (files == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(files).map(File::getName).collect(Collectors.toList());
    }

    @GetMapping("/factories/{id}")
    public Factory getFactory(@PathVariable String id) {
        try {
            return loadFactoryFromFile(id);
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.error("Could not load factory with id: {}", id, e);
            return null;
        }
    }

    @PostMapping("/simulation/persist")
    public boolean persistSimulation(@RequestBody Factory factory) {
        if (factory == null || factory.getId() == null) {
            LOGGER.error("Attempted to persist a factory with null object or null id.");
            return false;
        }
        try {
            saveFactoryToFile(factory);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to persist factory with id: {}", factory.getId(), e);
            return false;
        }
    }

    @GetMapping("/simulation/start/{id}")
    public boolean startSimulation(@PathVariable String id) {
        LOGGER.info("Received request to start simulation for factory ID: {}", id);
        Factory runningFactory = simulatedFactories.get(id);
        if (runningFactory != null && runningFactory.isSimulationStarted()) {
            LOGGER.warn("Simulation for factory {} is already running.", id);
            return true;
        }
        try {
            Factory factory = loadFactoryFromFile(id);
            if (factory == null) {
                LOGGER.error("No factory found for id: {}", id);
                return false;
            }
            simulatedFactories.put(id, factory);
            factory.startSimulation();
            LOGGER.info("Successfully started simulation for factory ID: {}", id);
            return true;
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.error("Failed to load factory and start simulation for id: {}", id, e);
            return false;
        }
    }

    @GetMapping("/simulation/get/{id}")
    public Factory getSimulation(@PathVariable String id) {
        LOGGER.debug("Received request to get simulation state for factory ID: {}", id);
        return simulatedFactories.get(id);
    }

    @GetMapping("/simulation/stop/{id}")
    public boolean stopSimulation(@PathVariable String id) {
        LOGGER.info("Received request to stop simulation for factory ID: {}", id);
        Factory factory = simulatedFactories.get(id);
        if (factory != null) {
            factory.stopSimulation();
            simulatedFactories.remove(id); // Stop and remove from active simulations
            LOGGER.info("Successfully stopped simulation for factory ID: {}", id);
            return true;
        }
        LOGGER.warn("Attempted to stop a simulation that was not running for ID: {}", id);
        return false;
    }

    private void saveFactoryToFile(Factory factory) throws IOException {
        File dataDir = new File(FACTORY_DATA_PATH);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FACTORY_DATA_PATH + factory.getId()))) {
            oos.writeObject(factory);
            LOGGER.info("Successfully saved factory {} to file.", factory.getId());
        }
    }

    private Factory loadFactoryFromFile(String id) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FACTORY_DATA_PATH + id))) {
            Factory factory = (Factory) ois.readObject();
            LOGGER.info("Successfully loaded factory {} from file.", id);
            return factory;
        }
    }
}
