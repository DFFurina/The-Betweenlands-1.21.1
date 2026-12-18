package thebetweenlands.common.network.clientbound;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import thebetweenlands.common.TheBetweenlands;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.entity.draeton.DraetonLeakage;

/**
 * 同步飞艇气球上的破洞
 */
public class SyncDraetonLeakagesPacket implements CustomPacketPayload {
	public static final Type<SyncDraetonLeakagesPacket> TYPE = new Type<>(TheBetweenlands.prefix("sync_draeton_leakages"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncDraetonLeakagesPacket> STREAM_CODEC = CustomPacketPayload.codec(SyncDraetonLeakagesPacket::write, SyncDraetonLeakagesPacket::new);

	private final int entityId;
	private final List<LeakEntry> leaks;

	public record LeakEntry(float x, float y, float z, float dx, float dy, float dz, int age) {
	}

	public SyncDraetonLeakagesPacket(Draeton draeton) {
		this.entityId = draeton.getId();
		this.leaks = new ArrayList<>();

		for (DraetonLeakage leak : draeton.getLeakages()) {
			this.leaks.add(new LeakEntry((float) leak.pos.x, (float) leak.pos.y, (float) leak.pos.z, (float) leak.dir.x, (float) leak.dir.y, (float) leak.dir.z, leak.age));
		}
	}

	private SyncDraetonLeakagesPacket(RegistryFriendlyByteBuf buf) {
		this.entityId = buf.readVarInt();
		int count = buf.readVarInt();
		this.leaks = new ArrayList<>(count);

		for (int i = 0; i < count; i++) {
			this.leaks.add(new LeakEntry(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt()));
		}
	}

	private void write(RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(this.entityId);
		buf.writeVarInt(this.leaks.size());

		for (LeakEntry entry : this.leaks) {
			buf.writeFloat(entry.x());
			buf.writeFloat(entry.y());
			buf.writeFloat(entry.z());
			buf.writeFloat(entry.dx());
			buf.writeFloat(entry.dy());
			buf.writeFloat(entry.dz());
			buf.writeVarInt(entry.age());
		}
	}

	public static void handle(SyncDraetonLeakagesPacket packet, IPayloadContext context) {
		context.enqueueWork(() -> {
			Entity entity = context.player().level().getEntity(packet.entityId);

			if (!(entity instanceof Draeton draeton)) {
				return;
			}

			List<DraetonLeakage> leaks = new ArrayList<>(packet.leaks.size());

			for (LeakEntry entry : packet.leaks) {
				leaks.add(new DraetonLeakage(new Vec3(entry.x(), entry.y(), entry.z()), new Vec3(entry.dx(), entry.dy(), entry.dz()), entry.age()));
			}

			draeton.setLeakages(leaks);
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
