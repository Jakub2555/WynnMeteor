package vip.jakub.meteor_wynn.profession;

import net.minecraft.component.Component;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import vip.jakub.meteor_wynn.profession.types.GatheringToolTier;
import vip.jakub.meteor_wynn.profession.types.GatheringToolType;
import vip.jakub.meteor_wynn.profession.types.ProfType;
import vip.jakub.meteor_wynn.profession.types.ResourceType;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class ProfessionUtils {
    private static final Map<Integer, Profession> professionsCache = new HashMap<>();

    public static List<Profession> getProfessionsInRange(float range)
    {
        if (mc.world == null || mc.player == null)
            return null;

        List<Profession> professions = new ArrayList<>();

        for (Entity entity : mc.world.getEntities())
        {
            if (!(entity instanceof DisplayEntity.TextDisplayEntity e))
                continue;

            if (mc.player.distanceTo(e) > range)
                continue;
            if (e.getData() == null)
                continue;
            if (e.getData().text() == null)
                continue;

            Profession profCached = professionsCache.get(e.getEntityPos().hashCode());
            if (profCached != null)
            {
                professions.add(profCached);
                continue;
            }

            ProfType profType = null;
            for (ProfType t : ProfType.values())
            {
                if (e.getData().text().getString().toLowerCase().contains(t.name().toLowerCase()))
                {
                    profType = t;
                    break;
                }
            }

            if (profType == null)
                continue;

            ResourceType resourceType = null;
            for (Enum<?> v : profType.getResourceClass().getEnumConstants())
            {
                if (e.getData().text().getString().toLowerCase().contains(v.name().toLowerCase()) && e.getData().text().getString().toLowerCase().contains(profType.name().toLowerCase() + " lv"))
                {
                    resourceType = (ResourceType) v;
                    break;
                }
            }

            if (resourceType == null)
                continue;

            Profession p = new Profession(profType, resourceType, e.getEntityPos(), e.getEntityPos().hashCode());
            professions.add(p);

            professionsCache.put(e.getEntityPos().hashCode(), p);
        }

        updateProfessionTimers(professions);

        return professions;
    }

    private static final double TIMER_MATCH_DISTANCE = 2.0;
    public static void updateProfessionTimers(List<Profession> professions) {
        if (mc.world == null || mc.player == null)
            return;

        Set<Profession> matched = new HashSet<>();

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof DisplayEntity.TextDisplayEntity e))
                continue;

            if (e.getData() == null || e.getData().text() == null)
                continue;

            String text = e.getData().text().getString();
            int seconds = parseTimer(text);

            if (seconds < 0)
                continue;

            Profession closest = null;
            double closestDistance = TIMER_MATCH_DISTANCE;

            for (Profession profession : professions) {

                double distance = profession.getPosition().distanceTo(e.getEntityPos());

                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = profession;
                }
            }

            if (closest != null) {
                closest.updateTimer(seconds);
                matched.add(closest);
            }
        }

        for (Profession profession : professions) {
            if (!matched.contains(profession))
                profession.setAvailable();
        }
    }

    public static Optional<GatheringToolInfo> getGatheringToolType(ItemStack stack)
    {
        Text customName = stack.get(DataComponentTypes.CUSTOM_NAME);
        if (customName == null)
            return Optional.empty();

        final String customNameLower = customName.getString().toLowerCase();

        Optional<GatheringToolType> type = Arrays.stream(GatheringToolType.values()).filter(v -> customNameLower.contains(v.name().toLowerCase())).findFirst();
        Optional<GatheringToolTier> tier = Arrays.stream(GatheringToolTier.values()).filter(v -> customNameLower.contains(v.name().toLowerCase())).findFirst();

        if (type.isEmpty() || tier.isEmpty())
            return Optional.empty();

        return Optional.of(new GatheringToolInfo(type.get(), tier.get()));
    }

    private static final Pattern TIMER_PATTERN = Pattern.compile("^(\\d+)s$");
    public static int parseTimer(String text) {
        if (text == null)
            return -1;

        String cleaned = text.replaceAll("§[0-9a-fk-or]", "").trim();
        Matcher matcher = TIMER_PATTERN.matcher(cleaned);

        if (!matcher.matches())
            return -1;

        return Integer.parseInt(matcher.group(1));
    }

    public static void clearCache()
    {
        professionsCache.clear();
    }

    public record GatheringToolInfo(GatheringToolType type, GatheringToolTier tier) {}
}
