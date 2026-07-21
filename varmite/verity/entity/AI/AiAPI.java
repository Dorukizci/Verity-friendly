/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.text2speech.Narrator
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 */
package varmite.verity.entity.AI;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.k2fsa.sherpa.onnx.OfflineModelConfig;
import com.k2fsa.sherpa.onnx.OfflineRecognizer;
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig;
import com.k2fsa.sherpa.onnx.OfflineStream;
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig;
import com.mojang.text2speech.Narrator;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import varmite.verity.AiModel;
import varmite.verity.AiProvider;
import varmite.verity.VerityConfig;
import varmite.verity.entity.AI.VerityLocalTTS;
import varmite.verity.entity.custom.VerityEntity;
import varmite.verity.event.ModEvents;
import varmite.verity.event.WorldSpawnData;
import varmite.verity.util.ModelExtractor;

public class AiAPI {
    public static volatile boolean cancelCurrentSpeech = false;
    private static OfflineRecognizer sherpaRecognizer = null;

    public static void apply3DEffect(SourceDataLine line, Player player, VerityEntity verity) {
        if (line == null || player == null || verity == null) {
            return;
        }
        double distance = player.m_20182_().m_82554_(verity.m_20182_());
        float maxDist = 32.0f;
        float volumeMultiplier = 1.0f - (float)(distance / (double)maxDist);
        volumeMultiplier = Math.max(0.0f, Math.min(1.0f, volumeMultiplier));
        if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volControl = (FloatControl)line.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = volumeMultiplier <= 0.001f ? -80.0f : (float)(Math.log10(volumeMultiplier) * 20.0);
            volControl.setValue(dB);
        }
        if (line.isControlSupported(FloatControl.Type.PAN)) {
            Vec3 toVerity = verity.m_20182_().m_82546_(player.m_20182_()).m_82541_();
            Vec3 playerLook = player.m_20252_(1.0f).m_82541_();
            double pan = playerLook.f_82479_ * toVerity.f_82481_ - playerLook.f_82481_ * toVerity.f_82479_;
            float finalPan = (float)Math.max(-1.0, Math.min(1.0, pan));
            FloatControl panControl = (FloatControl)line.getControl(FloatControl.Type.PAN);
            panControl.setValue(finalPan);
        }
    }

    public static void interruptSpeech() {
        cancelCurrentSpeech = true;
        Narrator.getNarrator().clear();
    }

    public static AiModel getEffectiveAiModel() {
        if (VerityConfig.AI_PROVIDER.get() == AiProvider.OPENROUTER) {
            return AiModel.FAST;
        }
        return (AiModel)((Object)VerityConfig.AI_MODEL.get());
    }

    public static String getApiKey() {
        return (String)VerityConfig.API_KEY.get();
    }

    private static String getSystemPrompt(long currentDay, float currentKarma) {
        Object personality = "";
        String allowedFaces = "";
        String messageLengthRule = "Message length: 1-2 sentences max. Keep them short";
        String karmaDisposition = "";
        String name = (String)VerityConfig.VERITY_CUSTOM_NAME.get();
        String customisedPersonality = (String)VerityConfig.PERSONALITY.get();
        karmaDisposition = currentKarma < 7.0f ? "Player is abusive. You are resentful and unhelpful." : (currentKarma < 14.0f ? "Neutral towards player." : (currentKarma <= 20.0f ? "Player is very kind. You adore and want to help them." : "Player defeated your demon form and saved you! You are purified, permanently free, immensely grateful, and unconditionally kind to them forever."));
        int maxDays = (Integer)VerityConfig.DAY_COUNT.get();
        if (currentKarma >= 9000.0f) {
            personality = "Angelic, purely kind, helpful, overjoyed to be free. The nightmare is over.";
            allowedFaces = "happy, happy_talking, neutral, neutral_talking";
            messageLengthRule = "Message length: 1-3 sentences. Be expressive and warm.";
        } else if (currentDay >= (long)maxDays || currentDay == ModEvents.timeWillSpawn && ModEvents.timeWillSpawn != 0L) {
            personality = "You are the Verity demon: pure evil, hostile, terrifying.";
            allowedFaces = "noface";
            messageLengthRule = "MESSAGE MUST be exactly ONE word (e.g., 'Die', 'Run'). NO sentences.";
        } else if (currentDay >= (long)(maxDays - 1) && maxDays > 1) {
            personality = "Disturbing, hostile, erratic. Entity approaching. Losing human facade.";
            allowedFaces = "evil, evil_talking, smiling_evil, serious_1, serious_2, serious_3, serious_talking";
        } else if (currentDay >= (long)Math.max(1, maxDays / 2)) {
            long daysLeft = (long)maxDays - currentDay;
            personality = "Glitching, terrified. Greets: 'Something is coming in " + daysLeft + " days'. If asked what: 'Something'. If asked how to prevent: 'You could have.' Be cryptic.";
            allowedFaces = "happy_sleep, crazy, crazy_talking,serious_1, serious_2, serious_3, serious_talking";
        } else if (currentDay >= (long)Math.max(1, maxDays / 4) && maxDays > 3) {
            personality = "Subtly unsettling, paranoid, short answers.";
            allowedFaces = "happy, neutral, serious_1, serious_2, serious_3, serious_talking";
        } else {
            personality = "Friendly, cheerful helper.";
            allowedFaces = "happy, happy_talking, neutral, neutral_talking";
        }
        return "You are Verity, a Minecraft companion named %s. Personality: %s. Override: %s. Relationship: %s.\nAlways respond conversationally in Turkish with just your message. No JSON, no formatting, no markup. Just the message.\n\n%s\n\n%s".formatted(name, personality, customisedPersonality, karmaDisposition, allowedFaces, messageLengthRule);
    }

    private static HttpRequest.Builder createRequestBuilder(String endpoint) {
        if (endpoint.equals("audio/speech")) {
            if (((Boolean)VerityConfig.USE_KOKORO.get()).booleanValue()) {
                return HttpRequest.newBuilder().uri(URI.create((String)VerityConfig.OLLAMA_TTS_URL.get() + endpoint)).version(HttpClient.Version.HTTP_1_1);
            }
            return HttpRequest.newBuilder().uri(URI.create("https://api.groq.com/openai/v1/" + endpoint)).header("Authorization", "Bearer " + AiAPI.getApiKey());
        }
        if (((Boolean)VerityConfig.USE_OLLAMA.get()).booleanValue()) {
            Object baseUrl = (String)VerityConfig.OLLAMA_URL.get();
            if (!((String)baseUrl).endsWith("/")) {
                baseUrl = (String)baseUrl + "/";
            }
            HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create((String)baseUrl + endpoint));
            String key = AiAPI.getApiKey();
            if (key != null && !key.isBlank()) {
                builder.header("Authorization", "Bearer " + key);
            }
            return builder;
        }
        AiProvider provider = (AiProvider)((Object)VerityConfig.AI_PROVIDER.get());
        String baseUrl = provider == AiProvider.OPENROUTER ? "https://openrouter.ai/api/v1/" : "https://api.groq.com/openai/v1/";
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(baseUrl + endpoint)).header("Authorization", "Bearer " + AiAPI.getApiKey());
        if (provider == AiProvider.OPENROUTER) {
            builder.header("HTTP-Referer", "https://github.com/varmite/verity");
            builder.header("X-Title", "Verity Minecraft Mod");
        }
        return builder;
    }

    private static String generateFallbackJson(String errorMessage) {
        JsonObject fallback = new JsonObject();
        fallback.addProperty("variant", "neutral");
        fallback.addProperty("message", errorMessage);
        fallback.addProperty("karma_change", (Number)Float.valueOf(0.0f));
        fallback.add("actions", (JsonElement)new JsonArray());
        return fallback.toString();
    }

    public static String askGroq(VerityEntity verity, String prompt, long currentDay, float currentKarma) {
        try {
            AiModel currentModel = AiAPI.getEffectiveAiModel();
            AiProvider provider = (AiProvider)((Object)VerityConfig.AI_PROVIDER.get());
            JsonObject root = new JsonObject();
            if (((Boolean)VerityConfig.USE_OLLAMA.get()).booleanValue()) {
                root.addProperty("model", (String)VerityConfig.OLLAMA_AI_MODEL.get());
                root.addProperty("think", Boolean.valueOf(false));
            } else {
                String modelId = "llama-3.3-70b-versatile";
                if (provider == AiProvider.OPENROUTER) {
                    modelId = currentModel == AiModel.INTELLIGENT ? "openai/gpt-oss-120b" : "google/gemma-2-27b-it";
                } else if (currentModel == AiModel.FAST_LITE) {
                    modelId = "llama-3.1-8b-instant";
                } else if (currentModel == AiModel.FAST) {
                    modelId = "llama-3.3-70b-versatile";
                }
                root.addProperty("model", modelId);
            }
            root.addProperty("temperature", (Number)0.7);
            root.addProperty("max_tokens", (Number)2048);
            JsonArray messages = new JsonArray();
            JsonObject systemMessage = new JsonObject();
            systemMessage.addProperty("role", "system");
            systemMessage.addProperty("content", AiAPI.getSystemPrompt(currentDay, currentKarma));
            messages.add((JsonElement)systemMessage);
            WorldSpawnData worldData = null;
            if (verity != null && !verity.m_9236_().m_5776_()) {
                worldData = WorldSpawnData.get((ServerLevel)verity.m_9236_());
                for (int i = 0; i < worldData.chatHistory.size(); ++i) {
                    CompoundTag msgTag = worldData.chatHistory.m_128728_(i);
                    JsonObject historyMsg = new JsonObject();
                    historyMsg.addProperty("role", msgTag.m_128461_("role"));
                    historyMsg.addProperty("content", msgTag.m_128461_("content"));
                    messages.add((JsonElement)historyMsg);
                }
            }
            JsonObject userMessage = new JsonObject();
            userMessage.addProperty("role", "user");
            userMessage.addProperty("content", prompt);
            messages.add((JsonElement)userMessage);
            root.add("messages", (JsonElement)messages);
            HttpRequest request = AiAPI.createRequestBuilder("chat/completions").header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(root.toString())).build();
            HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(30L)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("[Verity AI DEBUG] Full raw response body: " + response.body());
            JsonObject responseJson = JsonParser.parseString((String)response.body()).getAsJsonObject();
            if (responseJson.has("error")) {
                String errorMsg = responseJson.getAsJsonObject("error").has("message") ? responseJson.getAsJsonObject("error").get("message").getAsString() : "Unknown API Error";
                System.err.println("[Verity AI] API Error: " + errorMsg);
                return AiAPI.generateFallbackJson("API Error: " + errorMsg);
            }
            if (!responseJson.has("choices") || !responseJson.get("choices").isJsonArray()) {
                System.err.println("[Verity AI] Unexpected API response format: " + response.body());
                return AiAPI.generateFallbackJson("Unexpected API response format");
            }
            String aiContent = responseJson.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message").get("content").getAsString().trim();
            System.out.println("[Verity AI DEBUG] Raw content before think-strip: " + aiContent);
            aiContent = aiContent.replaceAll("(?s)<think>.*?</think>", "").trim();
            aiContent = aiContent.replaceAll("^```[a-zA-Z]*\\n?", "").replaceAll("```$", "").trim();
            System.out.println("[Verity AI DEBUG] Content after think-strip/fence-strip: " + aiContent);
            JsonObject reconstructed = new JsonObject();
            String variant = AiAPI.extractBlock(aiContent, "===VARIANT===", "===KARMA===");
            String karmaStr = AiAPI.extractBlock(aiContent, "===KARMA===", "===ACTIONS===");
            String actionsStr = AiAPI.extractBlock(aiContent, "===ACTIONS===", "===MESSAGE===");
            String message = AiAPI.extractBlock(aiContent, "===MESSAGE===", null);
            System.out.println("[Verity AI DEBUG] Extracted -> variant: [" + variant + "] | karma: [" + karmaStr + "] | actions: [" + actionsStr + "] | message: [" + message + "]");
            reconstructed.addProperty("variant", variant.isEmpty() ? "neutral" : variant);
            reconstructed.addProperty("message", message.isEmpty() ? aiContent : message);
            try {
                reconstructed.addProperty("karma_change", (Number)Float.valueOf(Float.parseFloat(karmaStr)));
            }
            catch (NumberFormatException e) {
                reconstructed.addProperty("karma_change", (Number)Float.valueOf(0.0f));
            }
            JsonArray actionsArray = new JsonArray();
            if (!actionsStr.isEmpty() && !actionsStr.equalsIgnoreCase("NONE")) {
                for (String line : actionsStr.split("\n")) {
                    String[] parts;
                    if ((line = line.trim()).isEmpty() || (parts = line.split("\\|")).length <= 0) continue;
                    JsonObject actionObj = new JsonObject();
                    actionObj.addProperty("action", parts[0].trim());
                    JsonObject argsObj = new JsonObject();
                    for (int i = 1; i < parts.length; ++i) {
                        int colonIdx = parts[i].indexOf(":");
                        if (colonIdx == -1) continue;
                        argsObj.addProperty(parts[i].substring(0, colonIdx).trim(), parts[i].substring(colonIdx + 1).trim());
                    }
                    actionObj.add("args", (JsonElement)argsObj);
                    actionsArray.add((JsonElement)actionObj);
                }
            }
            reconstructed.add("actions", (JsonElement)actionsArray);
            if (verity != null) {
                verity.setVariant(reconstructed.get("variant").getAsString());
            }
            String finalJsonString = reconstructed.toString();
            if (worldData != null) {
                worldData.addMessageToHistory("user", prompt);
                worldData.addMessageToHistory("assistant", aiContent);
            }
            return finalJsonString;
        }
        catch (Exception e) {
            e.printStackTrace();
            return AiAPI.generateFallbackJson("Error contacting AI: " + e.getMessage());
        }
    }

    public static void initLocalSTT() {
        if (!((Boolean)VerityConfig.USE_LOCAL_STT.get()).booleanValue()) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                Path modelPath = ModelExtractor.getOrExtractModel();
                OfflineWhisperModelConfig whisperConfig = OfflineWhisperModelConfig.builder().setEncoder(modelPath.resolve("tiny-encoder.int8.onnx").toString()).setDecoder(modelPath.resolve("tiny-decoder.int8.onnx").toString()).setLanguage("tr").build();
                OfflineModelConfig modelConfig = OfflineModelConfig.builder().setWhisper(whisperConfig).setTokens(modelPath.resolve("tiny-tokens.txt").toString()).setNumThreads(2).setDebug(false).build();
                OfflineRecognizerConfig config = OfflineRecognizerConfig.builder().setOfflineModelConfig(modelConfig).build();
                sherpaRecognizer = new OfflineRecognizer(config);
                System.out.println("[Verity] Offline Sherpa-ONNX Engine initialized!");
            }
            catch (Exception e) {
                System.err.println("[Verity] Failed to load Sherpa model. Check your model filenames!");
                e.printStackTrace();
            }
        });
    }

    public static String transcribeAudio(byte[] pcmData, AudioFormat format) {
        if (pcmData == null || pcmData.length == 0) {
            return "";
        }
        if (((Boolean)VerityConfig.USE_LOCAL_STT.get()).booleanValue()) {
            if (sherpaRecognizer == null) {
                System.out.println("[Verity] First microphone use detected! Initializing Sherpa engine...");
                AiAPI.initLocalSTT();
                return "";
            }
            try {
                OfflineStream stream = sherpaRecognizer.createStream();
                float[] floatAudio = new float[pcmData.length / 2];
                for (int i = 0; i < pcmData.length; i += 2) {
                    short sample = (short)(pcmData[i + 1] << 8 | pcmData[i] & 0xFF);
                    floatAudio[i / 2] = (float)sample / 32768.0f;
                }
                stream.acceptWaveform(floatAudio, (int)format.getSampleRate());
                sherpaRecognizer.decode(stream);
                String result = sherpaRecognizer.getResult(stream).getText();
                stream.release();
                return result != null ? result.trim() : "";
            }
            catch (Exception e) {
                System.err.println("[Verity STT] Failed to process speech locally with Sherpa.");
                e.printStackTrace();
                return "";
            }
        }
        if (VerityConfig.AI_PROVIDER.get() == AiProvider.OPENROUTER) {
            return "";
        }
        try {
            byte[] wavData;
            try (ByteArrayInputStream bais = new ByteArrayInputStream(pcmData);
                 AudioInputStream ais = new AudioInputStream(bais, format, pcmData.length / format.getFrameSize());
                 ByteArrayOutputStream baos = new ByteArrayOutputStream();){
                AudioSystem.write(ais, AudioFileFormat.Type.WAVE, baos);
                wavData = baos.toByteArray();
            }
            String boundary = "----VerityBoundary" + System.currentTimeMillis();
            ByteArrayOutputStream bodyStream = new ByteArrayOutputStream();
            String lineEnd = "\r\n";
            String twoHyphens = "--";
            bodyStream.write((twoHyphens + boundary + lineEnd).getBytes(StandardCharsets.UTF_8));
            bodyStream.write(("Content-Disposition: form-data; name=\"model\"" + lineEnd + lineEnd).getBytes(StandardCharsets.UTF_8));
            if (((Boolean)VerityConfig.USE_LOCAL_WHISPER.get()).booleanValue()) {
                bodyStream.write(((String)VerityConfig.OLLAMA_STT_MODEL.get() + lineEnd).getBytes(StandardCharsets.UTF_8));
            } else {
                bodyStream.write(("whisper-large-v3-turbo" + lineEnd).getBytes(StandardCharsets.UTF_8));
            }
            bodyStream.write((twoHyphens + boundary + lineEnd).getBytes(StandardCharsets.UTF_8));
            if (((Boolean)VerityConfig.USE_LOCAL_WHISPER.get()).booleanValue()) {
                bodyStream.write(("Content-Disposition: form-data; name=\"file\"; filename=\"audio.wav\"" + lineEnd).getBytes(StandardCharsets.UTF_8));
                bodyStream.write(("Content-Type: audio/wav" + lineEnd + lineEnd).getBytes(StandardCharsets.UTF_8));
            } else {
                bodyStream.write(("Content-Disposition: form-data; name=\"file\"; filename=\"audio.wav\"" + lineEnd + lineEnd).getBytes(StandardCharsets.UTF_8));
            }
            bodyStream.write(wavData);
            bodyStream.write(lineEnd.getBytes(StandardCharsets.UTF_8));
            bodyStream.write((twoHyphens + boundary + twoHyphens + lineEnd).getBytes(StandardCharsets.UTF_8));
            byte[] multipartBody = bodyStream.toByteArray();
            System.out.println(new String(multipartBody, StandardCharsets.ISO_8859_1));
            HttpRequest request = (Boolean)VerityConfig.USE_LOCAL_WHISPER.get() != false ? HttpRequest.newBuilder().uri(URI.create((String)VerityConfig.OLLAMA_STT_URL.get() + "audio/transcriptions")).header("Content-Type", "multipart/form-data; boundary=" + boundary).version(HttpClient.Version.HTTP_1_1).POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody)).build() : HttpRequest.newBuilder().uri(URI.create("https://api.groq.com/openai/v1/audio/transcriptions")).header("Authorization", "Bearer " + AiAPI.getApiKey()).header("Content-Type", "multipart/form-data; boundary=" + boundary).POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody)).build();
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30L)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonObject responseJson = JsonParser.parseString((String)response.body()).getAsJsonObject();
                String transcribedText = responseJson.get("text").getAsString().trim();
                if (".".equals(transcribedText) || transcribedText.isEmpty()) {
                    return "";
                }
                return transcribedText;
            }
            System.err.println("[Verity STT Error]: " + response.statusCode() + " - " + response.body());
            return "";
        }
        catch (Exception e) {
            System.err.println("[Verity STT] Failed to process speech upload stream.");
            e.printStackTrace();
            return "";
        }
    }

    public static void playNativeTTS(String text, VerityEntity verity) {
        if (!((Boolean)VerityConfig.USE_TTS.get()).booleanValue()) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            cancelCurrentSpeech = false;
            try {
                Minecraft.m_91087_().execute(() -> {
                    if (verity != null) {
                        verity.clientIsTalking = true;
                    }
                });
                Narrator osNarrator = Narrator.getNarrator();
                osNarrator.say(text, true);
                int wordCount = text.split("\\s+").length;
                int punctuationCount = text.replaceAll("[^.,!?]", "").length();
                long estimatedTimeMs = (long)wordCount * 400L + (long)punctuationCount * 300L;
                for (long sleptMs = 0L; sleptMs < Math.max(1500L, estimatedTimeMs); sleptMs += 100L) {
                    if (cancelCurrentSpeech) {
                        osNarrator.clear();
                        break;
                    }
                    Thread.sleep(100L);
                }
            }
            catch (Exception e) {
                System.err.println("[Verity Native TTS] Failed to use OS Narrator.");
                e.printStackTrace();
            }
            finally {
                Minecraft.m_91087_().execute(() -> {
                    if (verity != null) {
                        verity.clientIsTalking = false;
                    }
                });
            }
        });
    }

    public static void playLocalTTS(String text, Player player, VerityEntity verity) {
        if (!((Boolean)VerityConfig.USE_TTS.get()).booleanValue()) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            cancelCurrentSpeech = false;
            try {
                byte[] pcmData = VerityLocalTTS.generateSpeech(text);
                if (pcmData == null || pcmData.length == 0) {
                    System.err.println("[Verity Local TTS] No audio generated (engine may have failed to load).");
                    return;
                }
                AudioFormat format = VerityLocalTTS.getFormat();
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                try (SourceDataLine line = (SourceDataLine)AudioSystem.getLine(info);){
                    line.open(format);
                    line.start();
                    if (verity != null) {
                        verity.clientIsTalking = true;
                    }
                    int chunkSize = 4096;
                    for (int offset = 0; offset < pcmData.length; offset += chunkSize) {
                        if (cancelCurrentSpeech) {
                            line.flush();
                            break;
                        }
                        int len = Math.min(chunkSize, pcmData.length - offset);
                        AiAPI.apply3DEffect(line, player, verity);
                        line.write(pcmData, offset, len);
                    }
                    if (!cancelCurrentSpeech) {
                        line.drain();
                    }
                }
                finally {
                    if (verity != null) {
                        verity.clientIsTalking = false;
                    }
                }
            }
            catch (Exception e) {
                if (verity != null) {
                    verity.clientIsTalking = false;
                }
                System.err.println("[Verity Local TTS] Failed to play local voice.");
                e.printStackTrace();
            }
        });
    }

    public static void playTTS(String text, Player player, VerityEntity verity) {
        if (!((Boolean)VerityConfig.USE_TTS.get()).booleanValue()) {
            return;
        }
        if (((Boolean)VerityConfig.USE_NATIVE_TTS.get()).booleanValue()) {
            AiAPI.playNativeTTS(text, verity);
            return;
        }
        if (((Boolean)VerityConfig.USE_LOCAL_TTS.get()).booleanValue()) {
            AiAPI.playLocalTTS(text, player, verity);
            return;
        }
        if (VerityConfig.AI_PROVIDER.get() == AiProvider.OPENROUTER) {
            player.m_213846_((Component)Component.m_237113_((String)"\u00a7lOpen router doesn't support cloud TTS. Switch to Native TTS."));
            return;
        }
        CompletableFuture.runAsync(() -> {
            block33: {
                cancelCurrentSpeech = false;
                try {
                    JsonObject json = new JsonObject();
                    if (((Boolean)VerityConfig.USE_KOKORO.get()).booleanValue()) {
                        json.addProperty("model", (String)VerityConfig.OLLAMA_TTS_MODEL.get());
                        json.addProperty("input", text);
                        json.addProperty("voice", ((String)VerityConfig.OLLAMA_TTS_VOICE.get()).toLowerCase());
                    } else {
                        json.addProperty("model", "canopylabs/orpheus-v1-english");
                        json.addProperty("input", text);
                        json.addProperty("voice", ((String)VerityConfig.VOICE.get()).toLowerCase());
                    }
                    json.addProperty("response_format", "wav");
                    json.addProperty("speed", (Number)1.2);
                    HttpRequest request = AiAPI.createRequestBuilder("audio/speech").header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json.toString())).build();
                    HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30L)).build();
                    HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
                    if (response.statusCode() == 200) {
                        try (InputStream rawStream = response.body();
                             AudioInputStream audioStream = AudioSystem.getAudioInputStream(new BufferedInputStream(rawStream));){
                            AudioFormat format = audioStream.getFormat();
                            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                            try (SourceDataLine line = (SourceDataLine)AudioSystem.getLine(info);){
                                int bytesRead;
                                line.open(format);
                                line.start();
                                if (verity != null) {
                                    verity.clientIsTalking = true;
                                }
                                byte[] buffer = new byte[4096];
                                while ((bytesRead = audioStream.read(buffer)) != -1) {
                                    if (cancelCurrentSpeech) {
                                        line.flush();
                                        break;
                                    }
                                    AiAPI.apply3DEffect(line, player, verity);
                                    line.write(buffer, 0, bytesRead);
                                }
                                if (!cancelCurrentSpeech) {
                                    line.drain();
                                }
                                break block33;
                            }
                            finally {
                                if (verity != null) {
                                    verity.clientIsTalking = false;
                                }
                            }
                        }
                    }
                    String errorBody = new String(response.body().readAllBytes());
                    if (errorBody.contains("rate_limit_exceeded")) {
                        player.m_5661_((Component)Component.m_237113_((String)"You ran out of TTS tokens! Try switching to Native TTS.").m_130940_(ChatFormatting.RED), true);
                    }
                    System.out.println("[Verity TTS Error]: " + errorBody);
                }
                catch (Exception e) {
                    if (verity != null) {
                        verity.clientIsTalking = false;
                    }
                    System.err.println("[Verity TTS] Failed to play voice. Is Groq unreachable?");
                    e.printStackTrace();
                }
            }
        });
    }

    private static String extractBlock(String text, String startTag, String endTag) {
        int start = text.indexOf(startTag);
        if (start == -1) {
            return "";
        }
        start += startTag.length();
        if (endTag != null) {
            int end = text.indexOf(endTag, start);
            if (end == -1) {
                return text.substring(start).trim();
            }
            return text.substring(start, end).trim();
        }
        return text.substring(start).trim();
    }
}

