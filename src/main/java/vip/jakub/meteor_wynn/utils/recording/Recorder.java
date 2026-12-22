package vip.jakub.meteor_wynn.utils.recording;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.orbit.EventHandler;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;
import vip.jakub.meteor_wynn.utils.profession.Profession;
import vip.jakub.meteor_wynn.utils.recording.node.Node;
import vip.jakub.meteor_wynn.utils.recording.node.NodeProfession;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static vip.jakub.meteor_wynn.MeteorWynn.RECORDING_MANAGER;

public class Recorder {
    private final List<Node> nodes = new ArrayList<>();

    private boolean recording = false;
    private String filename;

    public void start(String recordingName) {
        recording = true;
        MeteorClient.EVENT_BUS.subscribe(this);
        filename = recordingName;
    }

    public void stop() {
        MeteorClient.EVENT_BUS.unsubscribe(this);

        RECORDING_MANAGER.save(nodes, filename);

        nodes.clear();
        filename = null;
        recording = false;
    }

    public boolean isRecording() {
        return this.recording;
    }

    /*@EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.player == null || mc.world == null)
            return;

        boolean walking = mc.options.forwardKey.isPressed()
                || mc.options.backKey.isPressed()
                || mc.options.leftKey.isPressed()
                || mc.options.rightKey.isPressed();

    }*/

    @EventHandler
    private void onMouseButton(MouseClickEvent event) {
        if (mc.player == null)
            return;
        if (event.action != KeyAction.Press)
            return;

        Profession profession = ProfessionCache.getAsList().stream().min(Comparator.comparingDouble(p -> p.getPosition().squaredDistanceTo(mc.player.getEntityPos()))).orElse(null);
        nodes.add(new NodeProfession(profession.getPositionHash(), mc.player.getYaw(), mc.player.getPitch()));
    }
}
