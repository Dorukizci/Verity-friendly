/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.shedaniel.clothconfig2.api.AbstractConfigListEntry
 *  me.shedaniel.clothconfig2.api.ConfigBuilder
 *  me.shedaniel.clothconfig2.api.ConfigCategory
 *  me.shedaniel.clothconfig2.api.ConfigEntryBuilder
 *  me.shedaniel.clothconfig2.gui.entries.BooleanListEntry
 *  me.shedaniel.clothconfig2.gui.entries.EnumListEntry
 *  me.shedaniel.clothconfig2.gui.entries.IntegerListEntry
 *  me.shedaniel.clothconfig2.impl.builders.EnumSelectorBuilder
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.Style
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.ConfigScreenHandler$ConfigScreenFactory
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 */
package varmite.verity;

import java.util.Locale;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import me.shedaniel.clothconfig2.gui.entries.EnumListEntry;
import me.shedaniel.clothconfig2.gui.entries.IntegerListEntry;
import me.shedaniel.clothconfig2.impl.builders.EnumSelectorBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import varmite.verity.AiModel;
import varmite.verity.AiProvider;
import varmite.verity.KokoroVoice;
import varmite.verity.VerityConfig;
import varmite.verity.VerityVoice;
import varmite.verity.event.ModBusClientSetup;

@Mod.EventBusSubscriber(modid="verity_friendly", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public class VerityClient {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addListener(ModBusClientSetup::registerRenderers);
        forgeBus.addListener(ModBusClientSetup::onModifyBakingResult);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, previousScreen) -> VerityClient.createClothConfigScreen(previousScreen)));
    }

    public static Screen createClothConfigScreen(Screen previousScreen) {
        ConfigBuilder builder = ConfigBuilder.create().setParentScreen(previousScreen).setTitle((Component)Component.m_237113_((String)"Verity Configuration"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory((Component)Component.m_237113_((String)"Always Friendly Edition"));
        BooleanListEntry booleanListEntry = entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Can Crash (DISABLED)"), ((Boolean)VerityConfig.CAN_CRASH.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Allow Verity to kick you from the server.\n\n\u00a7c[DISABLED]\nThis setting is locked in the Always Friendly edition.\n\u00a7eIf you want the original horror experience,\ndownload the original mod from CurseForge.\u00a7r")}).setSaveConsumer(bl -> {}).build();
        booleanListEntry.setEditable(false);
        general.addEntry((AbstractConfigListEntry)booleanListEntry);
        general.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Play Video"), ((Boolean)VerityConfig.PLAY_VIDEO.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Play the Verity Edit on the\nstartup of the client.")}).setSaveConsumer(newValue -> VerityConfig.PLAY_VIDEO.set(newValue)).build());
        general.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Require Verity"), ((Boolean)VerityConfig.REQUIRE_VERITY.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"Require 'Verity' in every\nsentence to speak to him.")}).setSaveConsumer(newValue -> VerityConfig.REQUIRE_VERITY.set(newValue)).build());
        BooleanListEntry booleanListEntry2 = entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"True Darkness (DISABLED)"), ((Boolean)VerityConfig.TRUE_DARKNESS.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Toggle the extreme darkness.\n\n\u00a7c[DISABLED]\nThis setting is locked in the Always Friendly edition.\n\u00a7eIf you want the original horror experience,\ndownload the original mod from CurseForge.\u00a7r")}).setSaveConsumer(bl -> {}).build();
        booleanListEntry2.setEditable(false);
        general.addEntry((AbstractConfigListEntry)booleanListEntry2);
        BooleanListEntry booleanListEntry3 = entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Kill Villagers (DISABLED)"), ((Boolean)VerityConfig.KILL_VILLAGERS.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Toggles if Verity should kill villagers.\n\n\u00a7c[DISABLED]\nThis setting is locked in the Always Friendly edition.\n\u00a7eIf you want the original horror experience,\ndownload the original mod from CurseForge.\u00a7r")}).setSaveConsumer(bl -> {}).build();
        booleanListEntry3.setEditable(false);
        general.addEntry((AbstractConfigListEntry)booleanListEntry3);
        BooleanListEntry booleanListEntry4 = entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Show Karma (DISABLED)"), ((Boolean)VerityConfig.SHOW_VERITYS_KARMA.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Toggles the Karma bar above your hotbar.\n\n\u00a7c[DISABLED]\nThis setting is locked in the Always Friendly edition.\n\u00a7eIf you want the original horror experience,\ndownload the original mod from CurseForge.\u00a7r")}).setSaveConsumer(bl -> {}).build();
        booleanListEntry4.setEditable(false);
        general.addEntry((AbstractConfigListEntry)booleanListEntry4);
        IntegerListEntry integerListEntry = entryBuilder.startIntField((Component)Component.m_237113_((String)"Hostile Day Threshold (DISABLED)"), ((Integer)VerityConfig.DAY_COUNT.get()).intValue()).setDefaultValue(5).setMin(1).setMax(100).setTooltip(new Component[]{Component.m_237113_((String)"The amount of in-game days before\nVerity turns into a demon.\n\n\u00a7c[DISABLED]\nThis setting is locked in the Always Friendly edition.\n\u00a7eIf you want the original horror experience,\ndownload the original mod from CurseForge.\u00a7r")}).setSaveConsumer(n -> {}).build();
        integerListEntry.setEditable(false);
        general.addEntry((AbstractConfigListEntry)integerListEntry);
        general.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use text to speech"), ((Boolean)VerityConfig.USE_TTS.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Use the text to speech at all")}).setSaveConsumer(newValue -> VerityConfig.USE_TTS.set(newValue)).build());
        ConfigCategory aiSettings = builder.getOrCreateCategory((Component)Component.m_237113_((String)"AI Settings"));
        aiSettings.setBackground(new ResourceLocation("textures/block/gray_wool.png"));
        aiSettings.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"API Key"), (String)VerityConfig.API_KEY.get()).setDefaultValue("").setTooltip(new Component[]{Component.m_237113_((String)"Put your API Key here to give Verity a brain.\n\n\u00a7eIf you don't have an API key:\n1. Go to https://console.groq.com to create an account\n2. Go to API Keys section\n3. Click 'Create API Key'\n4. Copy and paste it here.\u00a7r")}).setSaveConsumer(newValue -> VerityConfig.API_KEY.set(newValue)).build());
        EnumListEntry aiProviderEntry = entryBuilder.startEnumSelector((Component)Component.m_237113_((String)"AI Provider"), AiProvider.class, (Enum)((AiProvider)((Object)VerityConfig.AI_PROVIDER.get()))).setDefaultValue((Enum)AiProvider.GROQ).setTooltip(new Component[]{Component.m_237113_((String)"Choose between Groq and OpenRouter.")}).setSaveConsumer(arg_0 -> VerityConfig.AI_PROVIDER.set(arg_0)).build();
        aiSettings.addEntry((AbstractConfigListEntry)aiProviderEntry);
        aiSettings.addEntry((AbstractConfigListEntry)((EnumSelectorBuilder)entryBuilder.startEnumSelector((Component)Component.m_237113_((String)"AI Intelligence Level"), AiModel.class, (Enum)((AiModel)((Object)VerityConfig.AI_MODEL.get()))).setDefaultValue((Enum)AiModel.FAST).setTooltip(new Component[]{Component.m_237113_((String)"Choose the AI intelligence level.")}).setSaveConsumer(newValue -> {
            if (aiProviderEntry.getValue() == AiProvider.OPENROUTER) {
                VerityConfig.AI_MODEL.set((Object)AiModel.FAST);
            } else {
                VerityConfig.AI_MODEL.set((Object)newValue);
            }
        }).setRequirement(() -> aiProviderEntry.getValue() != AiProvider.OPENROUTER)).build());
        aiSettings.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Native TTS"), ((Boolean)VerityConfig.USE_NATIVE_TTS.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"Use the OS's built-in narrator\ninstead of cloud TTS.")}).setSaveConsumer(newValue -> VerityConfig.USE_NATIVE_TTS.set(newValue)).build());
        aiSettings.addEntry((AbstractConfigListEntry)entryBuilder.startEnumSelector((Component)Component.m_237113_((String)"TTS Voice"), VerityVoice.class, (Enum)VerityVoice.valueOf(((String)VerityConfig.VOICE.get()).toUpperCase(Locale.ROOT))).setDefaultValue((Enum)VerityVoice.DANIEL).setTooltip(new Component[]{Component.m_237113_((String)"Click to cycle through available voices.")}).setSaveConsumer(newValue -> VerityConfig.VOICE.set((Object)newValue.name())).build());
        aiSettings.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Offline AI Voice"), ((Boolean)VerityConfig.USE_LOCAL_TTS.get()).booleanValue()).setDefaultValue(true).setTooltip(new Component[]{Component.m_237113_((String)"Use the Built-In TTS model. (Runs on CPU)")}).setSaveConsumer(newValue -> VerityConfig.USE_LOCAL_TTS.set(newValue)).build());
        aiSettings.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Offline STT"), ((Boolean)VerityConfig.USE_LOCAL_STT.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"Use the Built-In STT model. (ENGLISH)")}).setSaveConsumer(newValue -> VerityConfig.USE_LOCAL_STT.set(newValue)).build());
        ConfigCategory ollama = builder.getOrCreateCategory((Component)Component.m_237113_((String)"Local LLM"));
        ollama.setDescription(new FormattedText[]{FormattedText.m_130775_((String)"Requires beefy PC")});
        ollama.setBackground(new ResourceLocation("textures/block/iron_block.png"));
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Ollama"), ((Boolean)VerityConfig.USE_OLLAMA.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"If true the mod will always use\nOllama instead of an AI Provider.")}).setSaveConsumer(newValue -> VerityConfig.USE_OLLAMA.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"LiteLLM URL"), (String)VerityConfig.OLLAMA_URL.get()).setDefaultValue("http://127.0.0.1:4000/v1/").setTooltip(new Component[]{Component.m_237113_((String)"The URL of the LiteLLM Server.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_URL.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"Ollama AI Model"), (String)VerityConfig.OLLAMA_AI_MODEL.get()).setDefaultValue("ollama/qwen2.5:1.5b").setTooltip(new Component[]{Component.m_237113_((String)"The AI model the mod uses.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_AI_MODEL.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Thinking Mode (Qwen3 Models only)"), ((Boolean)VerityConfig.THINKING_MODE.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"Toggles thinking mode for smarter or\nfaster responsens. (Qwen3 Models only)")}).setSaveConsumer(newValue -> VerityConfig.THINKING_MODE.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Kokoro"), ((Boolean)VerityConfig.USE_KOKORO.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"If true the mod will always use Kokoro TTS instead\nof an AI Provider or build in TTS.")}).setSaveConsumer(newValue -> VerityConfig.USE_KOKORO.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"Kokoro Fast API URL"), (String)VerityConfig.OLLAMA_TTS_URL.get()).setDefaultValue("http://127.0.0.1:8880/v1/").setTooltip(new Component[]{Component.m_237113_((String)"The URL of the FastKokoro Server.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_TTS_URL.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"TTS AI Model"), (String)VerityConfig.OLLAMA_TTS_MODEL.get()).setDefaultValue("kokoro").setTooltip(new Component[]{Component.m_237113_((String)"The TTS model the mod uses.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_TTS_MODEL.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startEnumSelector((Component)Component.m_237113_((String)"Kokoro Voice"), KokoroVoice.class, (Enum)KokoroVoice.valueOf(((String)VerityConfig.OLLAMA_TTS_VOICE.get()).toLowerCase(Locale.ROOT))).setDefaultValue((Enum)KokoroVoice.am_fenrir).setTooltip(new Component[]{Component.m_237113_((String)"The voice Kokoro uses.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_TTS_VOICE.set((Object)newValue.name())).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startBooleanToggle((Component)Component.m_237113_((String)"Use Local Whisper"), ((Boolean)VerityConfig.USE_LOCAL_WHISPER.get()).booleanValue()).setDefaultValue(false).setTooltip(new Component[]{Component.m_237113_((String)"If true the mod will always use local STT instead of an AI Provider.")}).setSaveConsumer(newValue -> VerityConfig.USE_LOCAL_WHISPER.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"Local Whisper URL"), (String)VerityConfig.OLLAMA_STT_URL.get()).setDefaultValue("http://127.0.0.1:9000/v1/").setTooltip(new Component[]{Component.m_237113_((String)"The URL of the Whisper Server.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_STT_URL.set(newValue)).build());
        ollama.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"TTS AI Model"), (String)VerityConfig.OLLAMA_STT_MODEL.get()).setDefaultValue("models/ggml-large-v3-turbo.bin").setTooltip(new Component[]{Component.m_237113_((String)"The STT model the mod uses.")}).setSaveConsumer(newValue -> VerityConfig.OLLAMA_STT_MODEL.set(newValue)).build());
        ConfigCategory custom = builder.getOrCreateCategory((Component)Component.m_237113_((String)"Custom"));
        custom.setBackground(new ResourceLocation("textures/block/stone.png"));
        custom.addEntry((AbstractConfigListEntry)entryBuilder.startIntSlider((Component)Component.m_237113_((String)"Color Hue"), ((Integer)VerityConfig.COLOR.get()).intValue(), 0, 360).setDefaultValue(0).setTooltip(new Component[]{Component.m_237113_((String)"0 = Original Colors. 1-360 = Hue Tint.")}).setSaveConsumer(newValue -> VerityConfig.COLOR.set(newValue)).setTextGetter(value -> {
            if (value == 0) {
                return Component.m_237113_((String)"0 (Disabled)");
            }
            int rgb = Mth.m_14169_((float)((float)value.intValue() / 360.0f), (float)1.0f, (float)1.0f);
            return Component.m_237113_((String)("\u2588\u2588 " + value)).m_130948_(Style.f_131099_.m_178520_(rgb));
        }).build());
        custom.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"Custom Name"), (String)VerityConfig.VERITY_CUSTOM_NAME.get()).setDefaultValue("Verity").setTooltip(new Component[]{Component.m_237113_((String)"Rename Verity to anything you want!")}).setSaveConsumer(newValue -> VerityConfig.VERITY_CUSTOM_NAME.set(newValue)).build());
        custom.addEntry((AbstractConfigListEntry)entryBuilder.startStrField((Component)Component.m_237113_((String)"Personality"), (String)VerityConfig.PERSONALITY.get()).setDefaultValue("normal").setTooltip(new Component[]{Component.m_237113_((String)"Can conflict when changed multiple\ntimes in one world")}).setSaveConsumer(newValue -> VerityConfig.PERSONALITY.set(newValue)).build());
        return builder.build();
    }
}

