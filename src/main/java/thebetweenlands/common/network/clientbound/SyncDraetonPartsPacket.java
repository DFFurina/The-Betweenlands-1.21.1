package thebetweenlands.common.network.clientbound;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.entity.draeton.DraetonPhysicsPart;

/**
 * 同步飞艇的物理部件（拉索、锚）位置
 */
public class SyncDraetonPartsPacket implements CustomPacketPayload {
	public static final Type<SyncDraetonPartsPacket> TYPE = new Type<>(TheBetweenlands.prefix("sync_draeton_parts"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncDraetonPartsPacket> STREAM_CODEC = CustomPacketPayload.codec(SyncDraetonPartsPacket::write, SyncDraetonPartsPacket::new);

	private final int entityId;
	private final List<Entry> parts;

	public record Entry(int id, int type, int slot, float x, float y, float z, float mx, float my, float mz) {
	}

	public SyncDraetonPartsPacket(Draeton draeton) {
		this.entityId = draeton.getId();
		this.parts = new ArrayList<>();

		for (DraetonPhysicsPart part : draeton.physicsParts) {
			this.parts.add(new Entry(part.id, part.type.ordinal(), part.slot, (float) part.x, (float) part.y, (float) part.z, (float) part.motionX, (float) part.motionY, (float) part.motionZ));
		}
	}

	private SyncDraetonPartsPacket(RegistryFriendlyByteBuf buf) {
		this.entityId = buf.readVarInt();
		int count = buf.readVarInt();
		this.parts = new ArrayList<>(count);

		for (int i = 0; i < count; i++) {
			this.parts.add(new Entry(buf.readVarInt(), buf.readByte(), buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat()));
		}
	}

	private void write(RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(this.entityId);
		buf.writeVarInt(this.parts.size());

		for (Entry entry : this.parts) {
			buf.writeVarInt(entry.id());
			buf.writeByte(entry.type());
			buf.writeVarInt(entry.slot());
			buf.writeFloat(entry.x());
			buf.writeFloat(entry.y());
			buf.writeFloat(entry.z());
			buf.writeFloat(entry.mx());
			buf.writeFloat(entry.my());
			buf.writeFloat(entry.mz());
		}
	}

	public static void handle(SyncDraetonPartsPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			Entity entity = context.player().level().getEntity(packet.entityId);

			if (!(entity instanceof Draeton draeton)) {
				return;
			}

			for (Entry entry : packet.parts) {
				DraetonPhysicsPart part = draeton.getPhysicsPartById(entry.id());

				if (part == null) {
					DraetonPhysicsPart.Type type = entry.type() == DraetonPhysicsPart.Type.ANCHOR.ordinal() ? DraetonPhysicsPart.Type.ANCHOR : DraetonPhysicsPart.Type.PULLER;
					draeton.addPhysicsPart(type, entry.id(), entry.slot(), entry.x(), entry.y(), entry.z(), entry.mx(), entry.my(), entry.mz());
				} else {
					draeton.setPacketRelativePartPosition(part, entry.x(), entry.y(), entry.z(), entry.mx(), entry.my(), entry.mz());
				}
			}
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
