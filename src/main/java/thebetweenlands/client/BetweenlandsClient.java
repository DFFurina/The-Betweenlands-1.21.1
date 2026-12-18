package thebetweenlands.client;

import thebetweenlands.common.world.event.RiftVariant;
import thebetweenlands.client.audio.AnimatorSoundInstance;
import thebetweenlands.client.audio.BlockEntitySoundInstance;
import thebetweenlands.client.audio.DecayPitChainSoundInstance;
import thebetweenlands.client.audio.DecayPitGearsSoundInstance;
import thebetweenlands.client.audio.GreeblingFallSoundInstance;
import thebetweenlands.client.audio.MovingWallSoundInstance;
import thebetweenlands.client.audio.TeleporterSoundInstance;
import thebetweenlands.api.particle.ParticleArgs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import thebetweenlands.client.event.ClientRegistrationEvents;
import thebetweenlands.client.gui.screen.GalleryFrameScreen;
import thebetweenlands.client.handler.WeedwoodRowboatHandler;
import thebetweenlands.client.particle.ParticleFactory;
import thebetweenlands.client.particle.VanillaParticleFactory;
import thebetweenlands.common.entity.GalleryFrame;
import thebetweenlands.common.entity.rowboat.WeedwoodRowboat;

import javax.annotation.Nullable;

@SuppressWarnings("resource")
public class BetweenlandsClient {

	public static boolean isOnClientGameThread() {
		return Minecraft.getInstance().isSameThread();
	}

	@Nullable
	public static ClientLevel getClientLevel() {
		return Minecraft.getInstance().level;
	}

	@Nullable
	public static Player getClientPlayer() {
		return Minecraft.getInstance().player;
	}

	public static boolean isGamePaused() {
		return Minecraft.getInstance().isPaused();
	}

	@Nullable
	public static Player getCameraPlayer() {
		// PLEASE stop removing this method, there are actual cases where we need to use it
		return Minecraft.getInstance().getCameraEntity() instanceof Player player ? player : null;
	}


	/**
	 * 服务端代码通过反射按 key 请求播放本地音效
	 */

	/**
	 * 裂隙环境音；由 RiftSoundPacket 反射调用
	 */
	public static void playRiftSound(thebetweenlands.common.network.clientbound.RiftSoundPacket packet) {
		net.minecraft.world.entity.player.Player player = Minecraft.getInstance().player;

		if (player == null) {
			return;
		}

		net.minecraft.world.level.Level level = player.level();
		final net.minecraft.world.entity.player.Player listener = player;

		Minecraft.getInstance().getSoundManager().play(new net.minecraft.client.resources.sounds.SimpleSoundInstance(packet.soundType().getSoundEvent().getLocation(), net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 1.0F, level.getRandom(), false, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE, 0.0F, 0.0F, 0.0F, false) {
			@Override
			public float getPitch() {
				if (listener.getY() < thebetweenlands.common.TheBetweenlands.CAVE_START) {
					return (0.5F + (float) listener.getY() / thebetweenlands.common.TheBetweenlands.CAVE_START * 0.5F) * packet.soundType().getPitch(level);
				}

				return 1.0F;
			}

			@Override
			public float getVolume() {
				if (listener.getY() < thebetweenlands.common.TheBetweenlands.CAVE_START) {
					return (0.15F + (float) listener.getY() / thebetweenlands.common.TheBetweenlands.CAVE_START * 0.85F);
				}

				return 1.0F;
			}
		});
	}

	public static void playLocalSoundFor(String key, Object context, Object extra) {
		switch (key) {
			case "greebling_fall" -> {
				if (context instanceof thebetweenlands.common.entity.creature.GreeblingVolarpadFloater floater) {
					playLocalSound(new GreeblingFallSoundInstance(floater));
				}
			}
			case "teleporter" -> {
				if (context instanceof thebetweenlands.common.entity.boss.malevolence.PrimordialMalevolenceTeleporter teleporter) {
					playLocalSound(new TeleporterSoundInstance(teleporter, teleporter.getTarget()));
				}
			}
			case "moving_wall" -> {
				if (context instanceof thebetweenlands.common.entity.MovingWall wall) {
					playLocalSound(new MovingWallSoundInstance(wall));
				}
			}
			case "animator" -> {
				if (context instanceof thebetweenlands.common.block.entity.AnimatorBlockEntity animator) {
					playLocalSound(new AnimatorSoundInstance(thebetweenlands.common.registries.SoundRegistry.ANIMATOR.get(), net.minecraft.sounds.SoundSource.BLOCKS, animator));
				}
			}
			case "decay_pit_gears" -> {
				if (context instanceof thebetweenlands.common.block.entity.DecayPitControlBlockEntity control) {
					playLocalSound(new DecayPitGearsSoundInstance(control));
				}
			}
			case "decay_pit_chain" -> {
				if (context instanceof thebetweenlands.common.block.entity.DecayPitHangingChainBlockEntity chain) {
					playLocalSound(new DecayPitChainSoundInstance(chain));
				}
			}
			case "druid_altar" -> {
				if (context instanceof thebetweenlands.common.block.entity.DruidAltarBlockEntity altar) {
					playLocalSound(new BlockEntitySoundInstance<>(thebetweenlands.common.registries.SoundRegistry.DRUID_CHANT.get(), net.minecraft.sounds.SoundSource.BLOCKS, altar, entity -> entity.craftingProgress > 0));
				}
			}
			default -> {
			}
		}
	}

	public static void playLocalSound(SoundInstance instance) {
		Minecraft.getInstance().getSoundManager().play(instance);
	}


	public static java.util.List<thebetweenlands.common.world.event.RiftVariant> getRiftVariants() {
		return getRiftVariantLoader().getRiftVariants();
	}

	public static RiftVariantReloadListener getRiftVariantLoader() {
		return ClientRegistrationEvents.riftVariantListener;
	}

	public static AspectIconTextureManager getAspectIconManager() {
		return ClientRegistrationEvents.aspectIcons;
	}

	public static CircleGemTextureManager getCircleGemManager() {
		return ClientRegistrationEvents.circleGems;
	}

	public static void openGalleryScreen(GalleryFrame frame) {
		Minecraft.getInstance().setScreen(new GalleryFrameScreen(frame));
	}

	public static void onPilotEnterWeedwoodRowboat(Entity pilot) {
		WeedwoodRowboatHandler.INSTANCE.onPilotEnterWeedwoodRowboat(pilot);
	}

	public static void onPilotExitWeedwoodRowboat(WeedwoodRowboat rowboat, Entity pilot) {
		WeedwoodRowboatHandler.INSTANCE.onPilotExitWeedwoodRowboat(rowboat, pilot);
	}

	/**
	 * DO NOT USE DIRECTLY. Call via TheBetweenlands.createParticle as that will send particles to the client if called on the server
	 */
	@SuppressWarnings("unchecked")
	public static <T extends ParticleOptions> void createParticle(T options, Level level, double x, double y, double z, @Nullable ParticleArgs<?> args) {
		ResourceLocation location = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
		Particle particle;
		ParticleProvider<T> provider = (ParticleProvider<T>) Minecraft.getInstance().particleEngine.providers.get(location);
		if (provider instanceof ParticleFactory<?, T> factory) {
			particle = factory.create(options, (ClientLevel) level, x, y, z, args);
		} else {
			VanillaParticleFactory<T> factory = VanillaParticleFactory.create(provider);
			particle = factory.create(options, (ClientLevel) level, x, y, z, args);
		}

		if (particle != null) {
			Minecraft.getInstance().particleEngine.add(particle);
		}
	}
}
