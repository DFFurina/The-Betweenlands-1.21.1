package thebetweenlands.client.model.entity;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import thebetweenlands.client.model.MowzieModelBase;
import thebetweenlands.common.entity.monster.BoulderSprite;

public class BoulderSpriteModel extends MowzieModelBase<BoulderSprite> {

	private final ModelPart mosstacheLeft1;
	private final ModelPart mossbushLeft1;
	private final ModelPart nosewings;
	private final ModelPart lebushybeard;
	private final ModelPart mossbushRight1;
	private final ModelPart legRight;
	private final ModelPart blockMain;
	private final ModelPart nosetip;
	private final ModelPart mosstacheRight1;
	private final ModelPart legLeft;
	private final ModelPart browRight;
	private final ModelPart actualbush;
	private final ModelPart lebushybeardSideleft;
	private final ModelPart extrabush;
	private final ModelPart nosebridge;
	private final ModelPart browLeft;
	private final ModelPart mosstacheLeft2;
	private final ModelPart mosstacheRight2;
	private final ModelPart lebushybeardSideright;
	private final ModelPart brow1;

	public BoulderSpriteModel(ModelPart root) {
		super(root);
		this.blockMain = root.getChild("block_main");
		this.mosstacheLeft1 = root.getChild("block_main").getChild("mosstache_left1");
		this.mossbushLeft1 = root.getChild("block_main").getChild("mosstache_left1").getChild("mossbush_left1");
		this.nosewings = root.getChild("block_main").getChild("nosebridge").getChild("nosetip").getChild("nosewings");
		this.lebushybeard = root.getChild("block_main").getChild("lebushybeard");
		this.mossbushRight1 = root.getChild("block_main").getChild("mosstache_right1").getChild("mossbush_right1");
		this.legRight = root.getChild("block_main").getChild("leg_right");
		this.nosetip = root.getChild("block_main").getChild("nosebridge").getChild("nosetip");
		this.mosstacheRight1 = root.getChild("block_main").getChild("mosstache_right1");
		this.legLeft = root.getChild("block_main").getChild("leg_left");
		this.browRight = root.getChild("block_main").getChild("brow1").getChild("brow_right");
		this.actualbush = root.getChild("block_main").getChild("lebushybeard").getChild("actualbush");
		this.lebushybeardSideleft = root.getChild("block_main").getChild("lebushybeard").getChild("lebushybeard_sideleft");
		this.extrabush = root.getChild("block_main").getChild("lebushybeard").getChild("extrabush");
		this.nosebridge = root.getChild("block_main").getChild("nosebridge");
		this.browLeft = root.getChild("block_main").getChild("brow1").getChild("brow_left");
		this.mosstacheLeft2 = root.getChild("block_main").getChild("mosstache_left1").getChild("mosstache_left2");
		this.mosstacheRight2 = root.getChild("block_main").getChild("mosstache_right1").getChild("mosstache_right2");
		this.lebushybeardSideright = root.getChild("block_main").getChild("lebushybeard").getChild("lebushybeard_sideright");
		this.brow1 = root.getChild("block_main").getChild("brow1");
	}

	public static LayerDefinition create() {
		MeshDefinition definition = new MeshDefinition();
		PartDefinition partDefinition = definition.getRoot();

		var blockMain = partDefinition.addOrReplaceChild("block_main", CubeListBuilder.create().texOffs(0, 0).addBox(-8F, -8.5F, -6.5F, 16, 16, 13),
			PartPose.offsetAndRotation(0F, 12.6F, 1.8F, -0.045553F, 0F, 0F));
		var mosstacheLeft1 = blockMain.addOrReplaceChild("mosstache_left1", CubeListBuilder.create().texOffs(0, 61).addBox(0F, -3F, -3F, 4, 3, 3),
			PartPose.offsetAndRotation(0F, 6F, -6.5F, 0F, 0F, 0.091106F));
		var mossbushLeft1 = mosstacheLeft1.addOrReplaceChild("mossbush_left1", CubeListBuilder.create().texOffs(36, 61).addBox(-0.5F, -3.5F, -3.5F, 5, 4, 4),
			PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		var mosstacheLeft2 = mosstacheLeft1.addOrReplaceChild("mosstache_left2", CubeListBuilder.create().texOffs(15, 61).addBox(0F, -3F, -2.99F, 5, 3, 5),
			PartPose.offsetAndRotation(4F, 0F, 0F, 0F, 0F, -0.273144F));
		var lebushybeard = blockMain.addOrReplaceChild("lebushybeard", CubeListBuilder.create().texOffs(0, 81).addBox(-8.5F, -4F, -3F, 17, 4, 4),
			PartPose.offsetAndRotation(0F, 7.5F, -6.5F, -0.091106F, 0F, 0F));
		var actualbush = lebushybeard.addOrReplaceChild("actualbush", CubeListBuilder.create().texOffs(0, 91).addBox(-7.5F, 0F, 0F, 15, 4, 8),
			PartPose.offsetAndRotation(0F, 0F, -3F, 0.136659F, 0F, 0F));
		var lebushybeardSideleft = lebushybeard.addOrReplaceChild("lebushybeard_sideleft", CubeListBuilder.create().texOffs(43, 81).addBox(-3F, -4F, 0F, 3, 4, 5),
			PartPose.offsetAndRotation(8.5F, 0F, 1F, 0.091106F, 0F, 0F));
		var extrabush = lebushybeard.addOrReplaceChild("extrabush", CubeListBuilder.create().texOffs(47, 91).addBox(-2.5F, -2.5F, -0.4F, 5, 5, 1),
			PartPose.offsetAndRotation(0F, 0F, -3F, 0.136659F, 0F, 0F));
		var lebushybeardSideright = lebushybeard.addOrReplaceChild("lebushybeard_sideright", CubeListBuilder.create().texOffs(60, 81).addBox(0F, -4F, 0F, 3, 4, 5),
			PartPose.offsetAndRotation(-8.5F, 0F, 1F, 0.091106F, 0F, 0F));
		var legRight = blockMain.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(84, 0).addBox(-3F, 0F, -6F, 6, 4, 6),
			PartPose.offsetAndRotation(-4F, 7.5F, 2.5F, 0.045553F, 0F, 0F));
		var mosstacheRight1 = blockMain.addOrReplaceChild("mosstache_right1", CubeListBuilder.create().texOffs(0, 71).addBox(-4F, -3F, -3F, 4, 3, 3),
			PartPose.offsetAndRotation(0F, 6F, -6.5F, 0F, 0F, -0.091106F));
		var mossbushRight1 = mosstacheRight1.addOrReplaceChild("mossbush_right1", CubeListBuilder.create().texOffs(36, 71).addBox(-4.5F, -3.5F, -3.5F, 5, 4, 4),
			PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
		var mosstacheRight2 = mosstacheRight1.addOrReplaceChild("mosstache_right2", CubeListBuilder.create().texOffs(15, 71).addBox(-5F, -3F, -3F, 5, 3, 5),
			PartPose.offsetAndRotation(-4F, 0F, 0F, 0F, 0F, 0.273144F));
		var legLeft = blockMain.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(59, 0).addBox(-3F, 0F, -6F, 6, 4, 6),
			PartPose.offsetAndRotation(4F, 7.5F, 2.5F, 0.045553F, 0F, 0F));
		var nosebridge = blockMain.addOrReplaceChild("nosebridge", CubeListBuilder.create().texOffs(0, 50).addBox(-2F, -6F, -4F, 4, 6, 4),
			PartPose.offsetAndRotation(0F, 0.5F, -6.5F, -0.091106F, 0F, 0F));
		var nosetip = nosebridge.addOrReplaceChild("nosetip", CubeListBuilder.create().texOffs(17, 50).addBox(-2.01F, 0F, 0F, 4, 3, 4),
			PartPose.offsetAndRotation(0F, 0F, -4F, 0.182038F, 0F, 0F));
		var nosewings = nosetip.addOrReplaceChild("nosewings", CubeListBuilder.create().texOffs(34, 50).addBox(-4F, 0F, 0F, 8, 4, 4),
			PartPose.offsetAndRotation(0F, -1F, 1F, 0F, 0F, 0F));
		var brow1 = blockMain.addOrReplaceChild("brow1", CubeListBuilder.create().texOffs(0, 31).addBox(-8F, 0F, -2F, 16, 4, 2),
			PartPose.offsetAndRotation(0F, -8.5F, -6.5F, 0F, 0F, 0F));
		var browRight = brow1.addOrReplaceChild("brow_right", CubeListBuilder.create().texOffs(31, 38).addBox(-8F, 0F, -1F, 8, 4, 7),
			PartPose.offsetAndRotation(-1F, 2F, -2F, 0F, 0F, 0.045553F));
		var browLeft = brow1.addOrReplaceChild("brow_left", CubeListBuilder.create().texOffs(0, 38).addBox(0F, 0F, -1F, 8, 4, 7),
			PartPose.offsetAndRotation(1F, 2F, -2F, 0F, 0F, -0.045553F));

		return LayerDefinition.create(definition, 128, 128);
	}

	@Override
	public void setupAnim(BoulderSprite entity, float limbSwing, float limbSwingAmount, float ageInTicks, float partialTick, float netHeadYaw, float headPitch) {
		this.resetPose();

		float globalSpeed = 2.0F;
		float globalDegree = 0.8F;
		float legDegree = 0.8F;

		walk(this.legLeft, 0.5F * globalSpeed, 0.8F * legDegree, false, -2.0F, 0.6F * legDegree, limbSwing, limbSwingAmount);
		walk(this.legRight, 0.5F * globalSpeed, 0.8F * legDegree, true, -2.0F, 0.6F * legDegree, limbSwing, limbSwingAmount);

		bob(this.blockMain, 0.5F * globalSpeed, 2.0F, true, limbSwing, limbSwingAmount);
		swing(this.blockMain, globalSpeed * 0.5F, globalDegree * 0.6F, false, 2.8F, 0.0F, limbSwing + 1.5F, limbSwingAmount);
		flap(this.blockMain, globalSpeed * 0.5F, globalDegree * 0.3F, false, 2.8F, 0.0F, limbSwing - 1.25F, limbSwingAmount);
		walk(this.blockMain, globalSpeed * 0.5F, globalDegree * 0.15F, false, 0.2F, 0.0F, limbSwing * 1.1F, limbSwingAmount);

		float rollAnimationWeight = entity.getRollAnimationWeight(partialTick);
		float bobWeight = rollAnimationWeight * (1.0F - entity.getRollAnimationInAirWeight(partialTick));
		float rollAnimation = 0.415F + entity.getRollAnimation(partialTick);

		this.blockMain.y += (-(float) Math.abs(Math.sin((rollAnimation + 0.6F) * Math.PI)) * 0.8F + 0.3F) * bobWeight;
		float rollRotX = (float) ((rollAnimation + ((Math.sin((rollAnimation + 0.5F) * Math.PI * 2) + 1) * 0.05F + 0.5F) * 1.1F) * Math.PI * 2) % ((float) Math.PI * 2);
		this.blockMain.xRot = rollRotX - 0.045553093477052F * (1 - bobWeight);
	}
}
