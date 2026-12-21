package dev.rylex.gmaddons.client.tag;

import dev.rylex.gmaddons.Gmaddons;
import guideme.internal.screen.GuideScreen;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Gmaddons.MOD_ID, value = Dist.CLIENT)
public final class AudioPlayback {
    private static final Map<Integer, Player> PLAYERS = new HashMap<>();
    private static ResourceLocation page;

    private AudioPlayback() {}

    static Player player(ResourceLocation pageId, int key, ResourceLocation sound, float volume, float pitch) {
        if (!Objects.equals(page, pageId)) {
            stopAll();
            page = pageId;
        }
        Player existing = PLAYERS.get(key);
        if (existing != null && existing.matches(sound, volume, pitch)) {
            return existing;
        }
        if (existing != null) {
            existing.stop();
        }
        Player fresh = new Player(sound, volume, pitch);
        PLAYERS.put(key, fresh);
        return fresh;
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        if (page == null) {
            return;
        }
        if (!(Minecraft.getInstance().screen instanceof GuideScreen screen)
                || !page.equals(screen.getCurrentPageId())) {
            stopAll();
            page = null;
        }
    }

    private static void stopAll() {
        PLAYERS.values().forEach(Player::stop);
        PLAYERS.clear();
    }

    static final class Player {
        private final ResourceLocation sound;
        private final float volume;
        private final float pitch;
        private SoundInstance playing;

        private Player(ResourceLocation sound, float volume, float pitch) {
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
        }

        private boolean matches(ResourceLocation sound, float volume, float pitch) {
            return this.sound.equals(sound) && this.volume == volume && this.pitch == pitch;
        }

        boolean isPlaying() {
            return playing != null && Minecraft.getInstance().getSoundManager().isActive(playing);
        }

        void toggle() {
            if (isPlaying()) {
                stop();
                return;
            }
            playing = new SimpleSoundInstance(
                    sound,
                    SoundSource.MASTER,
                    volume,
                    pitch,
                    SoundInstance.createUnseededRandom(),
                    false,
                    0,
                    SoundInstance.Attenuation.NONE,
                    0,
                    0,
                    0,
                    true);
            Minecraft.getInstance().getSoundManager().play(playing);
        }

        void stop() {
            if (playing != null) {
                SoundManager sounds = Minecraft.getInstance().getSoundManager();
                sounds.stop(playing);
                playing = null;
            }
        }
    }
}
