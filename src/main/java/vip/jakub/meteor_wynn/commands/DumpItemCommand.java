package vip.jakub.meteor_wynn.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.component.Component;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class DumpItemCommand extends Command {
    public DumpItemCommand() {
        super("DumpItem", "", "di");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(a -> {
            ItemStack stack = mc.player.getMainHandStack();

            StringBuilder msg = new StringBuilder();
            msg.append("Item: ").append(Registries.ITEM.getId(stack.getItem()));
            msg.append(" | Count: ").append(stack.getCount()).append("/").append(stack.getMaxCount());
            msg.append(" | Damage: ").append(stack.getDamage()).append("/").append(stack.getMaxDamage());

            for (Component<?> c : stack.getComponents()) {
                Identifier id = Registries.DATA_COMPONENT_TYPE.getId(c.type());
                msg.append(" | ").append(id).append(": ").append(c.value());
            }

            ChatUtils.sendMsg(Text.of(msg.toString()));

            return SINGLE_SUCCESS;
        });
    }
}
