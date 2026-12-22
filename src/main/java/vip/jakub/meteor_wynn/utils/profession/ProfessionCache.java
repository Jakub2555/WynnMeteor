package vip.jakub.meteor_wynn.utils.profession;

import com.google.gson.*;
import net.minecraft.util.math.Vec3d;
import vip.jakub.meteor_wynn.MeteorWynn;
import vip.jakub.meteor_wynn.utils.profession.resources.ResourceType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfessionCache {
    private static final Map<Integer, Profession> professionsCache = new HashMap<>();
    private static final File CACHE_FILE = new File(MeteorWynn.FOLDER, "profession_cache.json");

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void addToCache(Profession profession) {
        if (isInCache(profession.getPositionHash()))
            return;

        professionsCache.put(profession.getPositionHash(), profession);
        saveCache(); // TODO: Maybe will be slow when cache is big?
    }

    public static boolean isInCache(int hash) {
        return professionsCache.containsKey(hash);
    }

    public static Profession getFromCache(int hash) {
        if (!isInCache(hash))
            return null;

        return professionsCache.get(hash);
    }

    public static List<Profession> getAsList()
    {
        return new ArrayList<>(professionsCache.values());
    }

// -- File related ------------------------------

    public static void createCache() {
        if (!CACHE_FILE.exists()) {
            try {
                CACHE_FILE.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void loadCache() {
        try {
            JsonArray array = JsonParser.parseString(Files.readString(CACHE_FILE.toPath())).getAsJsonArray();

            professionsCache.clear();

            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();

                ProfessionType professionType = ProfessionType.valueOf(object.get("profession_type").getAsString());
                Enum<?> resourceType = Enum.valueOf((Class) professionType.getResourceClass(), object.get("resource_type").getAsString());

                int hash = object.get("hash").getAsInt();

                JsonObject position = object.getAsJsonObject("position");
                double x = position.get("x").getAsDouble();
                double y = position.get("y").getAsDouble();
                double z = position.get("z").getAsDouble();

                Profession profession = new Profession(professionType, (ResourceType) resourceType, new Vec3d(x, y, z), hash);
                professionsCache.put(hash, profession);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveCache() {
        try {
            JsonArray array = new JsonArray();

            for (Profession profession : professionsCache.values()) {
                JsonObject object = new JsonObject();

                object.addProperty("profession_type", profession.getType().name());
                object.addProperty("resource_type", profession.getResource().getName());
                object.addProperty("hash", profession.getPositionHash());

                JsonObject position = new JsonObject();
                position.addProperty("x", profession.getPosition().getX());
                position.addProperty("y", profession.getPosition().getY());
                position.addProperty("z", profession.getPosition().getZ());

                object.add("position", position);

                array.add(object);
            }

            Files.writeString(CACHE_FILE.toPath(), GSON.toJson(array));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void clearCache() {
        professionsCache.clear();
        saveCache();
    }
}
