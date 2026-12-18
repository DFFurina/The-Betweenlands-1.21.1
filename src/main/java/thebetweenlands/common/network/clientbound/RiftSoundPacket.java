package thebetweenlands.common.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.registries.SoundRegistry;

import java.util.Locale;
import java.util.function.Function;

public record RiftSoundPacket(RiftSoundType soundType) implements CustomPacketPayload {

	public static final Type<RiftSoundPacket> TYPE = new Type<>(TheBetweenlands.prefix("rift_sound"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RiftSoundPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.fromCodec(RiftSoundType.CODEC), RiftSoundPacket::soundType, RiftSoundPacket::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(RiftSoundPacket packet, IPayloadContext context) {
		if (context.flow().isClientbound()) {
			context.enqueueWork(() -> TheBetweenlands.callClient("playRiftSound", packet));
		}
	}

	public enum RiftSoundType implements StringRepresentable {
		CREAK(SoundRegistry.RIFT_CREAK.get(), level -> level.getRandom().nextFloat() * 0.3F + 0.7F),
		OPEN(SoundRegistry.RIFT_OPEN.get(), level -> 1.0F);

		private final SoundEvent event;
		private final Function<Level, Float> pitch;

		@SuppressWarnings("deprecation") // -Werror specified
		public static final StringRepresentable.EnumCodec<RiftSoundType> CODEC = StringRepresentable.fromEnum(RiftSoundType::values);

		RiftSoundType(SoundEvent event, Function<Level, Float> pitch) {
			this.event = event;
			this.pitch = pitch;
		}

		public SoundEvent getSoundEvent() {
			return this.event;
		}

		public float getPitch(Level level) {
			return this.pitch.apply(level);
		}

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}
}
