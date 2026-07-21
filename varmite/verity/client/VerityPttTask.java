/*
 * Decompiled with CFR 0.152.
 */
package varmite.verity.client;

import varmite.verity.client.KeybindHandler;
import varmite.verity.entity.AI.AiAPI;

public class VerityPttTask
implements Runnable {
    private final byte[] audioData;

    public VerityPttTask(byte[] byArray) {
        this.audioData = byArray;
    }

    @Override
    public void run() {
        try {
            String string = AiAPI.transcribeAudio(this.audioData, KeybindHandler.getRecorder().getAudioFormat());
            if (string != null && !string.trim().isEmpty()) {
                KeybindHandler.accept(string);
            }
        }
        catch (Exception exception) {}
    }
}

