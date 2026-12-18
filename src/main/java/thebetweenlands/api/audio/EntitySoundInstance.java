package thebetweenlands.api.audio;

import net.minecraft.world.entity.Entity;

public interface EntitySoundInstance {
	Entity getEntity();

	void stopEntityMusic();
}
