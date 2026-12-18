package thebetweenlands.api.entity;

import javax.annotation.Nullable;

import net.minecraft.world.entity.Entity;
import thebetweenlands.common.entity.draeton.Draeton;
import thebetweenlands.common.entity.draeton.DraetonPhysicsPart;

public interface DraetonPuller {

	@Nullable
	Draeton getCarriage();

	void setPuller(Draeton carriage, DraetonPhysicsPart puller);

	float getPull(float pull);

	float getCarriageDrag(float drag);

	float getDrag(float drag);

	Entity createReleasedEntity();

	void spawnReleasedEntity();
}
