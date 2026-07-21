/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package varmite.verity.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import varmite.verity.client.KeybindRegistry;
import varmite.verity.client.audio.MicrophoneManager;
import varmite.verity.client.audio.MicrophoneRecorder;
import varmite.verity.entity.AI.AiAPI;

@Mod.EventBusSubscriber(modid="verity_friendly", value={Dist.CLIENT})
public class KeybindHandler {
    private static boolean isRecording = false;
    private static final MicrophoneRecorder RECORDER = new MicrophoneRecorder();
    private static int _silenceTicks = 0;

    public static boolean isRecording() {
        return isRecording;
    }

    public static MicrophoneRecorder getRecorder() {
        return RECORDER;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (KeybindRegistry.PUSH_TO_TALK != null && KeybindRegistry.CYCLE_MIC != null) {
            byte[] byArray;
            if (KeybindRegistry.CYCLE_MIC.m_90859_()) {
                MicrophoneManager.cycleMicrophone();
            }
            if (KeybindRegistry.PUSH_TO_TALK.m_90857_()) {
                if (!RECORDER.isRecording()) {
                    AiAPI.interruptSpeech();
                    RECORDER.startRecording();
                }
                return;
            }
            if (RECORDER.isRecording() && (byArray = RECORDER.stopRecording()) != null && byArray.length > 0) {
                KeybindHandler.accept(AiAPI.transcribeAudio(byArray, RECORDER.getAudioFormat()));
            }
            return;
        }
    }

    public static void accept(String transcribedText) {
        if (transcribedText != null && !transcribedText.trim().isEmpty()) {
            String lowerCaseText = transcribedText.trim().toLowerCase();
            if (lowerCaseText.equals("thank you.")) {
                return;
            }
            Minecraft.m_91087_().execute(() -> {
                String safeText;
                String string = safeText = transcribedText.length() > 256 ? transcribedText.substring(0, 256) : transcribedText;
                if (Minecraft.m_91087_().m_91403_() != null) {
                    Minecraft.m_91087_().m_91403_().m_246175_(safeText);
                }
            });
        }
    }

    private static /* synthetic */ String lambda$onClientTick$0(byte[] recordedAudio) {
        return AiAPI.transcribeAudio(recordedAudio, RECORDER.getAudioFormat());
    }
}

