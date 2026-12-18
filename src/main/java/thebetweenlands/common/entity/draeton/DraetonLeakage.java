package thebetweenlands.common.entity.draeton;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/**
 * 飞艇气球上的一个破洞。pos/dir 是气球局部坐标，age 用于老化。
 */
public class DraetonLeakage {
	public final Vec3 pos, dir;

	public int age;

	public DraetonLeakage(Vec3 pos, Vec3 dir, int age) {
		this.pos = pos;
		this.dir = dir;
		this.age = age;
	}

	// 存档用
	public CompoundTag save() {
		CompoundTag tag = new CompoundTag();
		tag.putFloat("x", (float) this.pos.x);
		tag.putFloat("y", (float) this.pos.y);
		tag.putFloat("z", (float) this.pos.z);
		tag.putFloat("dx", (float) this.dir.x);
		tag.putFloat("dy", (float) this.dir.y);
		tag.putFloat("dz", (float) this.dir.z);
		tag.putInt("age", this.age);
		return tag;
	}

	public static DraetonLeakage load(CompoundTag tag) {
		return new DraetonLeakage(new Vec3(tag.getFloat("x"), tag.getFloat("y"), tag.getFloat("z")), new Vec3(tag.getFloat("dx"), tag.getFloat("dy"), tag.getFloat("dz")), tag.getInt("age"));
	}
}
