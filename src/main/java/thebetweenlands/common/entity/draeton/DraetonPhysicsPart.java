package thebetweenlands.common.entity.draeton;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import thebetweenlands.api.entity.DraetonPuller;

/**
 * 飞艇的物理部件：拉索末端的拉索实体（PULLER）或者锚（ANCHOR）。
 * 位置/速度由 Draeton 驱动，实际实体只跟着部件走。
 */
public class DraetonPhysicsPart {

	public enum Type {
		PULLER, ANCHOR
	}

	public final Type type;

	public final Draeton carriage;

	@Nullable
	private Entity entity;

	public final int slot; // 这个部件属于哪个槽位

	public final int id; // 网络同步用的部件 id

	public double prevX, prevY, prevZ;
	public double x, y, z;
	public double motionX, motionY, motionZ;

	public int lerpSteps;
	public double lerpX, lerpY, lerpZ;

	public boolean isActive = true;

	public boolean grounded = false;

	public DraetonPhysicsPart(Type type, Draeton carriage, int id, int slot) {
		this.type = type;
		this.carriage = carriage;
		this.id = id;
		this.slot = slot;
	}

	public void setEntity(@Nullable DraetonPuller entity) {
		if (entity instanceof Entity e) {
			this.entity = e;
		}
	}

	@Nullable
	public Entity getEntity() {
		return this.entity;
	}

	// 拉索实体本体，需自行保证它实现了 DraetonPuller
	@Nullable
	@SuppressWarnings("unchecked")
	public <T extends Entity & DraetonPuller> T getPuller() {
		return (T) this.entity;
	}

	public AABB getAabb() {
		return this.carriage.getAabb(this);
	}

	private void setPosToAabb(AABB aabb) {
		this.carriage.setPosToAabb(this, aabb);
	}

	public float getWidth() {
		return this.carriage.getWidth(this);
	}

	public float getHeight() {
		return this.carriage.getHeight(this);
	}

	public void move(double x, double y, double z) {
		if (!this.carriage.canCollide(this)) {
			this.grounded = false;
			this.setPosToAabb(this.getAabb().move(x, y, z));
			return;
		}

		double ty = y;

		List<AABB> boxes = new ArrayList<>();

		for (VoxelShape shape : this.carriage.level().getBlockCollisions(null, this.getAabb().inflate(x, y, z))) {
			if (!shape.isEmpty()) {
				boxes.addAll(shape.toAabbs());
			}
		}

		if (y != 0.0D) {
			for (AABB box : boxes) {
				y = clipY(box, this.getAabb(), y);
			}
			this.setPosToAabb(this.getAabb().move(0.0D, y, 0.0D));
		}

		if (x != 0.0D) {
			for (AABB box : boxes) {
				x = clipX(box, this.getAabb(), x);
			}
			if (x != 0.0D) {
				this.setPosToAabb(this.getAabb().move(x, 0.0D, 0.0D));
			}
		}

		if (z != 0.0D) {
			for (AABB box : boxes) {
				z = clipZ(box, this.getAabb(), z);
			}
			if (z != 0.0D) {
				this.setPosToAabb(this.getAabb().move(0.0D, 0.0D, z));
			}
		}

		this.grounded = Math.abs(ty - y) > 0.0001f;
	}

	public void tickLerp() {
		if (this.lerpSteps > 0) {
			this.x = this.x + (this.lerpX - this.x) / (double) this.lerpSteps;
			this.y = this.y + (this.lerpY - this.y) / (double) this.lerpSteps;
			this.z = this.z + (this.lerpZ - this.z) / (double) this.lerpSteps;
			--this.lerpSteps;
		}
	}

	// 下面三个是被撞后的位移修正，语义与 1.12 AABB.calculate*Offset 一致

	private static double clipY(AABB obs, AABB mov, double y) {
		if (y == 0.0D || mov.maxX <= obs.minX || mov.minX >= obs.maxX || mov.maxZ <= obs.minZ || mov.minZ >= obs.maxZ) {
			return y;
		}
		if (y > 0.0D && obs.minY >= mov.maxY) {
			return Math.min(y, obs.minY - mov.maxY);
		}
		if (y < 0.0D && obs.maxY <= mov.minY) {
			return Math.max(y, obs.maxY - mov.minY);
		}
		return y;
	}

	private static double clipX(AABB obs, AABB mov, double x) {
		if (x == 0.0D || mov.maxY <= obs.minY || mov.minY >= obs.maxY || mov.maxZ <= obs.minZ || mov.minZ >= obs.maxZ) {
			return x;
		}
		if (x > 0.0D && obs.minX >= mov.maxX) {
			return Math.min(x, obs.minX - mov.maxX);
		}
		if (x < 0.0D && obs.maxX <= mov.minX) {
			return Math.max(x, obs.maxX - mov.minX);
		}
		return x;
	}

	private static double clipZ(AABB obs, AABB mov, double z) {
		if (z == 0.0D || mov.maxY <= obs.minY || mov.minY >= obs.maxY || mov.maxX <= obs.minX || mov.minX >= obs.maxX) {
			return z;
		}
		if (z > 0.0D && obs.minZ >= mov.maxZ) {
			return Math.min(z, obs.minZ - mov.maxZ);
		}
		if (z < 0.0D && obs.maxZ <= mov.minZ) {
			return Math.max(z, obs.maxZ - mov.minZ);
		}
		return z;
	}
}
