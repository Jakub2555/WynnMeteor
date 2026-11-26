package vip.jakub.meteor_wynn.profession;

import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.item.ItemStack;
import vip.jakub.meteor_wynn.profession.types.ProfType;
import vip.jakub.meteor_wynn.profession.types.ResourceType;

import java.util.*;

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

            Profession p = new Profession(profType, resourceType, e.getEntityPos(), e.getUuid());
            professions.add(p);

            professionsCache.put(e.getEntityPos().hashCode(), p);
        }

        return professions;
    }

    public static void getGatheringToolType(ItemStack stack)
    {

    }

    public static void clearCache()
    {
        professionsCache.clear();
    }
}
