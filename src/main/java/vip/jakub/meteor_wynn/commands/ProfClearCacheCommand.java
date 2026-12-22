package vip.jakub.meteor_wynn.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.command.CommandSource;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;

public class ProfClearCacheCommand extends Command {
    public ProfClearCacheCommand() {
        super("ProfClearCache", "Clear the cache of professions", "pcc");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(a -> {
            ProfessionCache.clearCache();
            return SINGLE_SUCCESS;
        });
    }
}
