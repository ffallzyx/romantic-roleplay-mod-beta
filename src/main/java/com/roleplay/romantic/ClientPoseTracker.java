package com.roleplay.romantic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class ClientPoseTracker {
    private static final Map<Integer, PoseEntry> POSES = new HashMap<>();

    private ClientPoseTracker() {}

    public static void setPose(int entityId, String pose, int durationTicks) {
        if (pose == null || pose.isEmpty() || durationTicks <= 0) {
            POSES.remove(entityId);
        } else {
            POSES.put(entityId, new PoseEntry(pose, durationTicks, 0));
        }
    }

    public static String getPose(int entityId) {
        PoseEntry entry = POSES.get(entityId);
        return entry != null ? entry.pose : "";
    }

    public static float getElapsedTicks(int entityId) {
        PoseEntry entry = POSES.get(entityId);
        return entry != null ? entry.elapsed : 0f;
    }

    public static void tick() {
        Iterator<Map.Entry<Integer, PoseEntry>> it = POSES.entrySet().iterator();
        while (it.hasNext()) {
            PoseEntry entry = it.next().getValue();
            entry.remaining--;
            entry.elapsed++;
            if (entry.remaining <= 0) {
                it.remove();
            }
        }
    }

    private static final class PoseEntry {
        final String pose;
        int remaining;
        int elapsed;

        PoseEntry(String pose, int remaining, int elapsed) {
            this.pose = pose;
            this.remaining = remaining;
            this.elapsed = elapsed;
        }
    }
}
