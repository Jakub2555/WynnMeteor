package vip.jakub.meteor_wynn.commands;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.decoration.InteractionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class DumpEntitiesCommand extends Command {
    public DumpEntitiesCommand() {
        super("DumpEntities", "Dump entities in range.", "de");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("range", DoubleArgumentType.doubleArg()).executes(context -> {
            double range = context.getArgument("range", Double.class);

            for (Entity e : mc.world.getEntities())
            {
                if (e.distanceTo(mc.player) > range)
                    continue;

                String extra = "";

                if (e instanceof InteractionEntity entity)
                {

                }
                else if (e instanceof DisplayEntity.TextDisplayEntity entity)
                {
                    if (entity.getData() != null)
                        if (entity.getData().text() != null)
                            extra = " | Text: " + entity.getData().text().getString();
                }
                else if (e instanceof ArmorStandEntity entity)
                {
                    ItemStack helmet = entity.getEquippedStack(EquipmentSlot.HEAD);

                    if (!helmet.isEmpty())
                    {
                        extra = " | Helmet: " + helmet.getItem().toString();

                        CustomModelDataComponent cmd = helmet.get(DataComponentTypes.CUSTOM_MODEL_DATA);
                        if (cmd != null)
                            extra += " | CustomModelData: " + cmd.floats();

                        ProfileComponent profile = helmet.get(DataComponentTypes.PROFILE);
                        if (profile != null && profile.getGameProfile().properties().containsKey("textures"))
                        {
                            String base64 = profile.getGameProfile().properties().get("textures")
                                .iterator().next().value();
                            extra += " | SkinTexture: " + base64;
                        }
                    }
                }

                ChatUtils.sendMsg(Text.of("Name: " + e.getStringifiedName() + " | Class: " + e.getClass().getName() + " | UUID: " + e.getUuid().toString() + " | Distance: " + e.distanceTo(mc.player) + extra));
            }

            return  SINGLE_SUCCESS;
        }));
    }
}
 //   [19:59:49] [Render thread/INFO] (Minecraft) [System] [CHAT] [Meteor] Name: Text Display | Class: net.minecraft.entity.decoration.DisplayEntity$TextDisplayEntity | UUID: 3de44327-decc-48fd-a208-c142a61cd941 | Distance: 2.8161418 | Text: Wheat\n§a✔§f Ⓙ§7 Farming Lv. Min: §f1\n\n Left-Click for String\n Right-Click for Grains
 //   [20:00:22] [Render thread/INFO] (Minecraft) [System] [CHAT] [Meteor] Name: Text Display | Class: net.minecraft.entity.decoration.DisplayEntity$TextDisplayEntity | UUID: 0cb5e912-70c7-4f56-9550-48d4757deea8 | Distance: 2.8161418 | Text: §751s


 //   [20:01:20] [Render thread/INFO] (Minecraft) [System] [CHAT] [Meteor] Name: Text Display | Class: net.minecraft.entity.decoration.DisplayEntity$TextDisplayEntity | UUID: 31b857f7-0cfb-49b1-85e0-e2593418b592 | Distance: 2.7517166 | Text: Wheat\n§a✔§f Ⓙ§7 Farming Lv. Min: §f1\n\n Left-Click for String\n Right-Click for Grains
 //   [20:01:40] [Render thread/INFO] (Minecraft) [System] [CHAT] [Meteor] Name: Text Display | Class: net.minecraft.entity.decoration.DisplayEntity$TextDisplayEntity | UUID: 49fe26c6-5f69-4d7e-a54d-b6f1a76a383a | Distance: 2.7517166 | Text: §752s
