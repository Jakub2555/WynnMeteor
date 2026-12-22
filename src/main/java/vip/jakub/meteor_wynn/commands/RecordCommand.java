package vip.jakub.meteor_wynn.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.command.CommandSource;

import static vip.jakub.meteor_wynn.MeteorWynn.RECORDER;
import static vip.jakub.meteor_wynn.MeteorWynn.RECORDING_MANAGER;

public class RecordCommand extends Command {
    public RecordCommand() {
        super("Record", "Record a the 'run' you want to do in auto profession", "rc");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        // .record start <filename>
        builder.then(literal("start")
            .then(argument("filename", StringArgumentType.word())
                .executes(context -> {
                    String filename = StringArgumentType.getString(context, "filename");

                    RECORDER.start(filename);

                    info("Started recording: %s", filename);
                    return SINGLE_SUCCESS;
                })
            )
        );

        // .record stop
        builder.then(literal("stop")
            .executes(context -> {
                if (!RECORDER.isRecording()) {
                    error("You are not recording anything.");
                    return SINGLE_SUCCESS;
                }

                RECORDER.stop();

                info("Recording stopped.");
                return SINGLE_SUCCESS;
            })
        );

        // .record delete <filename>
        builder.then(literal("delete")
            .then(argument("filename", StringArgumentType.word())
                .executes(context -> {
                    String filename = StringArgumentType.getString(context, "filename");

                    if (!RECORDING_MANAGER.isInRecordings(filename)) {
                        error("Recording '%s' does not exist.", filename);
                        return SINGLE_SUCCESS;
                    }

                    RECORDING_MANAGER.delete(filename);

                    info("Deleted recording: %s", filename);
                    return SINGLE_SUCCESS;
                })
            )
        );

        // .record list
        builder.then(literal("list")
            .executes(context -> {
                info("Saved recordings:");

                for (String filename : RECORDING_MANAGER.getRecordings()) {
                    info("- %s", filename);
                }

                return SINGLE_SUCCESS;
            })
        );
    }
}
