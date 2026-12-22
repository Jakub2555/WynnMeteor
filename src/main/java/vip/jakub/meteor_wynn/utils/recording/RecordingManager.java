package vip.jakub.meteor_wynn.utils.recording;

import com.google.gson.*;
import vip.jakub.meteor_wynn.utils.recording.node.Node;
import vip.jakub.meteor_wynn.utils.recording.node.NodeDestination;
import vip.jakub.meteor_wynn.utils.recording.node.NodeProfession;
import vip.jakub.meteor_wynn.utils.recording.node.NodeType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static vip.jakub.meteor_wynn.MeteorWynn.FOLDER_RECORDINGS;

public class RecordingManager {
    private final List<String> recordings = new ArrayList<>();
    private final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public List<Node> load(String filename) {
        List<Node> nodes = new ArrayList<>();

        if (!isInRecordings(filename))
            return null;

        try {
            File recording = new File(FOLDER_RECORDINGS, filename.contains(".json") ? filename : filename + ".json");
            JsonArray array = JsonParser.parseString(Files.readString(recording.toPath())).getAsJsonArray();

            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();

                NodeType type = NodeType.valueOf(object.get("node_type").getAsString());
                switch (type) {
                    case PROFESSION -> {
                        int hash = object.get("profession_hash").getAsInt();
                        float yaw = object.get("yaw").getAsFloat();
                        float pitch = object.get("pitch").getAsFloat();

                        nodes.add(new NodeProfession(hash, yaw, pitch));
                    }
                    case DESTINATION -> {
                        double x = object.get("x").getAsDouble();
                        double y = object.get("y").getAsDouble();
                        double z = object.get("z").getAsDouble();

                        nodes.add(new NodeDestination(x, y, z));
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return nodes;
    }

    public void save(List<Node> nodes, String filename) {
        try {
            File recording = new File(FOLDER_RECORDINGS, filename.contains(".json") ? filename : filename + ".json");

            if (recording.exists())
                recording.delete();
            recording.createNewFile();

            JsonArray nodesArray = new JsonArray();

            for (Node node : nodes) {
                switch (node.getNodeType()) {
                    case PROFESSION -> {
                        JsonObject object = new JsonObject();

                        object.addProperty("node_type", node.getNodeType().name());
                        object.addProperty("profession_hash", node.getProfessionHash());
                        object.addProperty("yaw", node.getYaw());
                        object.addProperty("pitch", node.getPitch());

                        nodesArray.add(object);
                    }
                    case DESTINATION -> {
                        JsonObject object = new JsonObject();

                        object.addProperty("node_type", node.getNodeType().name());
                        object.addProperty("x", node.getX());
                        object.addProperty("y", node.getY());
                        object.addProperty("z", node.getZ());

                        nodesArray.add(object);
                    }
                }
            }

            Files.writeString(recording.toPath(), GSON.toJson(nodesArray));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        loadRecordings();
    }

    public boolean delete(String filename) {
        File recording = new File(FOLDER_RECORDINGS, filename.contains(".json") ? filename : filename + ".json");
        return recording.delete();
    }

    public void loadRecordings() {
        this.recordings.clear();

        File[] files = FOLDER_RECORDINGS.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".json"))
                    recordings.add(file.getName());
            }
        }
    }

    public boolean isInRecordings(String filename) {
        return this.recordings.contains(filename);
    }

    public List<String> getRecordings() {
        return this.recordings;
    }
}
