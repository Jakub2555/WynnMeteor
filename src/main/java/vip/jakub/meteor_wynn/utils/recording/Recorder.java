package vip.jakub.meteor_wynn.utils.recording;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.orbit.EventHandler;
import vip.jakub.meteor_wynn.utils.profession.ProfessionCache;
import vip.jakub.meteor_wynn.utils.profession.Profession;
import vip.jakub.meteor_wynn.utils.recording.node.Node;
import vip.jakub.meteor_wynn.utils.recording.node.NodeDestination;
import vip.jakub.meteor_wynn.utils.recording.node.NodeProfession;
import vip.jakub.meteor_wynn.utils.recording.node.NodeType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;
import static vip.jakub.meteor_wynn.MeteorWynn.RECORDING_MANAGER;

public class Recorder {
    private final List<Node> nodes = new ArrayList<>();

    private boolean recording = false;
    private int tickCounter = 0;
    private String filename = null;

    public void start(String recordingName) {
        recording = true;
        filename = recordingName;

        MeteorClient.EVENT_BUS.subscribe(this);
    }

    public void stop() {
        MeteorClient.EVENT_BUS.unsubscribe(this);

        RECORDING_MANAGER.save(nodes, filename);

        nodes.clear();
        tickCounter = 0;
        filename = null;
        recording = false;
    }

    public boolean isRecording() {
        return this.recording;
    }

    @EventHandler
    private void onTick(TickEvent.Post e) {
        if (mc.player == null || mc.world == null)
            return;

        if (tickCounter++ >= 20) {
            if (!nodes.isEmpty() && nodes.getLast().getNodeType() == NodeType.DESTINATION) {
                if (nodes.getLast().getX() == mc.player.getX() &&
                    nodes.getLast().getY() == mc.player.getY() &&
                    nodes.getLast().getZ() == mc.player.getZ())
                    return;
            }

            nodes.add(new NodeDestination(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            tickCounter = 0;
        }
    }

    @EventHandler
    private void onMouseButton(MouseClickEvent event) {
        if (mc.player == null || mc.world == null)
            return;
        if (event.action != KeyAction.Press)
            return;

        Profession profession = ProfessionCache.getAsList().stream().min(Comparator.comparingDouble(p -> p.getPosition().squaredDistanceTo(mc.player.getEntityPos()))).orElse(null);
        if (profession.getPosition().squaredDistanceTo(mc.player.getEntityPos()) > (4*4))
            return;

        if (!nodes.isEmpty() && nodes.getLast().getNodeType() == NodeType.DESTINATION) {
            if (nodes.getLast().getX() != mc.player.getX() &&
                nodes.getLast().getY() != mc.player.getY() &&
                nodes.getLast().getZ() != mc.player.getZ())
                nodes.add(new NodeDestination(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }

        nodes.add(new NodeProfession(profession.getPositionHash(), mc.player.getYaw(), mc.player.getPitch()));
    }
}
