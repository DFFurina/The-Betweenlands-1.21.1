package thebetweenlands.api.entity;

import javax.annotation.Nullable;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import thebetweenlands.api.audio.EntitySoundInstance;

public interface MusicPlayer {

	@Nullable
	SoundEvent getMusicFile(@Nullable Player listener);

	double getMusicRange(@Nullable Player listener);

	boolean isMusicActive(@Nullable Player listener);

	@Nullable
	default EntitySoundInstance getMusicSound(@Nullable Player listener) {
		return null;
	}


	default int getMusicLayer(@Nullable Player listener) {
		return 0;
	}

	default boolean canInterruptOtherEntityMusic(@Nullable Player listener) {
		return true;
	}
}
