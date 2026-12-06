package thebetweenlands.client.model.entity;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import thebetweenlands.client.model.MowzieModelBase;
import thebetweenlands.common.entity.creature.GiantToad;

public class GiantToadModel extends MowzieModelBase<GiantToad> {

	private final ModelPart legBackRight2;
	private final ModelPart eyebrowRight4;
	private final ModelPart eyebrowLeft2;
	private final ModelPart footFrontRight2;
	private final ModelPart beardthingRight3;
	private final ModelPart toeBackRight4;
	private final ModelPart legBackRight1;
	private final ModelPart sexyToadButt;
	private final ModelPart snout2;
	private final ModelPart footFrontLeft2;
	private final ModelPart toeBackRight1;
	private final ModelPart footBackRight2;
	private final ModelPart footFrontLeft1;
	private final ModelPart beardthingLeft2;
	private final ModelPart footBackLeft1;
	private final ModelPart eyebrowLeft3;
	private final ModelPart footBackLeft2;
	private final ModelPart toeBackLeft1;
	private final ModelPart beardthingLeft1;
	private final ModelPart legBackLeft1;
	private final ModelPart headBase;
	private final ModelPart snout1;
	private final ModelPart toeFrontLeft2;
	private final ModelPart toeFrontRight2;
	private final ModelPart legFrontLeft2;
	private final ModelPart legFrontRight2;
	private final ModelPart tubbyneck;
	private final ModelPart legBackLeft2;
	private final ModelPart footBackRight1;
	private final ModelPart lowerJaw;
	private final ModelPart eyeleft1;
	private final ModelPart toeFrontLeft4;
	private final ModelPart eyebrowLeft4;
	private final ModelPart toeFrontRight1;
	private final ModelPart bodyBase;
	private final ModelPart eyebrowLeft1;
	private final ModelPart legFrontLeft1;
	private final ModelPart toeFrontLeft3;
	private final ModelPart footFrontRight1;
	private final ModelPart beardthingRight2;
	private final ModelPart eyebrowRight3;
	private final ModelPart eyebrowRight2;
	private final ModelPart beardthingLeft3;
	private final ModelPart eyeright1;
	private final ModelPart toeBackRight2;
	private final ModelPart beardthingRight1;
	private final ModelPart eyebrowRight1;
	private final ModelPart toeFrontRight4;
	private final ModelPart toeFrontRight3;
	private final ModelPart toeBackLeft4;
	private final ModelPart toeFrontLeft1;
	private final ModelPart legFrontRight1;
	private final ModelPart toeBackLeft3;
	private final ModelPart toeBackRight3;
	private final ModelPart toeBackLeft2;

	public GiantToadModel(ModelPart root) {
		super(root);
		this.bodyBase = root.getChild("body_base");
		this.legBackRight2 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2");
		this.eyebrowRight4 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_right1").getChild("eyebrow_right3").getChild("eyebrow_right4");
		this.eyebrowLeft2 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_left1").getChild("eyebrow_left2");
		this.footFrontRight2 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1").getChild("foot_front_right2");
		this.beardthingRight3 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("lower_jaw").getChild("beardthing_right3");
		this.toeBackRight4 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1").getChild("foot_back_right2").getChild("toe_back_right4");
		this.legBackRight1 = root.getChild("body_base").getChild("leg_back_right1");
		this.sexyToadButt = root.getChild("body_base").getChild("sexy_toad_butt");
		this.snout2 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("snout1").getChild("snout2");
		this.footFrontLeft2 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1").getChild("foot_front_left2");
		this.toeBackRight1 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1").getChild("foot_back_right2").getChild("toe_back_right1");
		this.footBackRight2 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1").getChild("foot_back_right2");
		this.footFrontLeft1 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1");
		this.beardthingLeft2 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("beardthing_left1").getChild("beardthing_left2");
		this.footBackLeft1 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1");
		this.eyebrowLeft3 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_left1").getChild("eyebrow_left3");
		this.footBackLeft2 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1").getChild("foot_back_left2");
		this.toeBackLeft1 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1").getChild("foot_back_left2").getChild("toe_back_left1");
		this.beardthingLeft1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("beardthing_left1");
		this.legBackLeft1 = root.getChild("body_base").getChild("leg_back_left1");
		this.headBase = root.getChild("body_base").getChild("tubbyneck").getChild("head_base");
		this.snout1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("snout1");
		this.toeFrontLeft2 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1").getChild("foot_front_left2").getChild("toe_front_left2");
		this.toeFrontRight2 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1").getChild("foot_front_right2").getChild("toe_front_right2");
		this.legFrontLeft2 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2");
		this.legFrontRight2 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2");
		this.tubbyneck = root.getChild("body_base").getChild("tubbyneck");
		this.legBackLeft2 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2");
		this.footBackRight1 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1");
		this.lowerJaw = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("lower_jaw");
		this.eyeleft1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyeleft1");
		this.toeFrontLeft4 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1").getChild("foot_front_left2").getChild("toe_front_left4");
		this.eyebrowLeft4 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_left1").getChild("eyebrow_left3").getChild("eyebrow_left4");
		this.toeFrontRight1 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1").getChild("foot_front_right2").getChild("toe_front_right1");
		this.eyebrowLeft1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_left1");
		this.legFrontLeft1 = root.getChild("body_base").getChild("leg_front_left1");
		this.toeFrontLeft3 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1").getChild("foot_front_left2").getChild("toe_front_left3");
		this.footFrontRight1 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1");
		this.beardthingRight2 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("beardthing_right1").getChild("beardthing_right2");
		this.eyebrowRight3 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_right1").getChild("eyebrow_right3");
		this.eyebrowRight2 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_right1").getChild("eyebrow_right2");
		this.beardthingLeft3 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("lower_jaw").getChild("beardthing_left3");
		this.eyeright1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyeright1");
		this.toeBackRight2 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1").getChild("foot_back_right2").getChild("toe_back_right2");
		this.beardthingRight1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("beardthing_right1");
		this.eyebrowRight1 = root.getChild("body_base").getChild("tubbyneck").getChild("head_base").getChild("eyebrow_right1");
		this.toeFrontRight4 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1").getChild("foot_front_right2").getChild("toe_front_right4");
		this.toeFrontRight3 = root.getChild("body_base").getChild("leg_front_right1").getChild("leg_front_right2").getChild("foot_front_right1").getChild("foot_front_right2").getChild("toe_front_right3");
		this.toeBackLeft4 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1").getChild("foot_back_left2").getChild("toe_back_left4");
		this.toeFrontLeft1 = root.getChild("body_base").getChild("leg_front_left1").getChild("leg_front_left2").getChild("foot_front_left1").getChild("foot_front_left2").getChild("toe_front_left1");
		this.legFrontRight1 = root.getChild("body_base").getChild("leg_front_right1");
		this.toeBackLeft3 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1").getChild("foot_back_left2").getChild("toe_back_left3");
		this.toeBackRight3 = root.getChild("body_base").getChild("leg_back_right1").getChild("leg_back_right2").getChild("foot_back_right1").getChild("foot_back_right2").getChild("toe_back_right3");
		this.toeBackLeft2 = root.getChild("body_base").getChild("leg_back_left1").getChild("leg_back_left2").getChild("foot_back_left1").getChild("foot_back_left2").getChild("toe_back_left2");
	}

	public static LayerDefinition create() {
		MeshDefinition definition = new MeshDefinition();
		PartDefinition partDefinition = definition.getRoot();

		var bodyBase = partDefinition.addOrReplaceChild("body_base", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, -2F, -2F, 18, 12, 18),
			PartPose.offsetAndRotation(0F, 6.3F, -2F, -0.318697F, 0F, 0F));
		var legBackRight1 = bodyBase.addOrReplaceChild("leg_back_right1", CubeListBuilder.create().texOffs(198, 0).addBox(-5F, -3F, -4F, 5, 12, 9),
			PartPose.offsetAndRotation(-8F, 4F, 16F, -1.548107F, 0.318697F, 0.318697F));
		var legBackRight2 = legBackRight1.addOrReplaceChild("leg_back_right2", CubeListBuilder.create().texOffs(198, 22).addBox(-2F, 0F, 0F, 4, 8, 4),
			PartPose.offsetAndRotation(-2F, 9F, 5F, 2.640683F, 0F, 0F));
		var footBackRight1 = legBackRight2.addOrReplaceChild("foot_back_right1", CubeListBuilder.create().texOffs(198, 35).addBox(0F, 0F, -1.99F, 4, 3, 4),
			PartPose.offsetAndRotation(-2F, 8F, 2F, 0F, 0F, -0.227591F));
		var footBackRight2 = footBackRight1.addOrReplaceChild("foot_back_right2", CubeListBuilder.create().texOffs(198, 43).addBox(-2.01F, 0F, -10F, 4, 3, 10),
			PartPose.offsetAndRotation(2F, 3F, 2F, -0.682947F, 0F, 0F));
		var toeBackRight4 = footBackRight2.addOrReplaceChild("toe_back_right4", CubeListBuilder.create().texOffs(198, 81).addBox(-1F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(2F, 0F, -6F, 0.273144F, -0.637394F, 0F));
		var toeBackRight1 = footBackRight2.addOrReplaceChild("toe_back_right1", CubeListBuilder.create().texOffs(198, 57).addBox(0F, 0F, -6F, 1, 2, 6),
			PartPose.offsetAndRotation(1F, 0F, -10F, 0.227591F, -0.551699F, -0.103149F));
		var toeBackRight2 = footBackRight2.addOrReplaceChild("toe_back_right2", CubeListBuilder.create().texOffs(198, 66).addBox(0F, 0F, -5F, 1, 2, 5),
			PartPose.offsetAndRotation(-0.5F, 0F, -10F, 0.273144F, -0.273144F, -0.056025F));
		var toeBackRight3 = footBackRight2.addOrReplaceChild("toe_back_right3", CubeListBuilder.create().texOffs(198, 74).addBox(0.01F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(-2F, 0F, -10F, 0.273144F, 0F, 0F));
		var sexyToadButt = bodyBase.addOrReplaceChild("sexy_toad_butt", CubeListBuilder.create().texOffs(0, 48).addBox(-7F, 0F, 0F, 14, 10, 6),
			PartPose.offsetAndRotation(0F, -2F, 16F, -0.500909F, 0F, 0F));
		var legBackLeft1 = bodyBase.addOrReplaceChild("leg_back_left1", CubeListBuilder.create().texOffs(169, 0).addBox(0F, -3F, -4F, 5, 12, 9),
			PartPose.offsetAndRotation(8F, 4F, 16F, -1.548107F, -0.318697F, -0.318697F));
		var legBackLeft2 = legBackLeft1.addOrReplaceChild("leg_back_left2", CubeListBuilder.create().texOffs(169, 22).addBox(-2F, 0F, 0F, 4, 8, 4),
			PartPose.offsetAndRotation(2F, 9F, 5F, 2.640683F, 0F, 0F));
		var footBackLeft1 = legBackLeft2.addOrReplaceChild("foot_back_left1", CubeListBuilder.create().texOffs(169, 35).addBox(-4F, 0F, -1.99F, 4, 3, 4),
			PartPose.offsetAndRotation(2F, 8F, 2F, 0F, 0F, 0.227591F));
		var footBackLeft2 = footBackLeft1.addOrReplaceChild("foot_back_left2", CubeListBuilder.create().texOffs(169, 43).addBox(-1.99F, 0F, -10F, 4, 3, 10),
			PartPose.offsetAndRotation(-2F, 3F, 2F, -0.682947F, 0F, 0F));
		var toeBackLeft1 = footBackLeft2.addOrReplaceChild("toe_back_left1", CubeListBuilder.create().texOffs(169, 57).addBox(-1F, 0F, -6F, 1, 2, 6),
			PartPose.offsetAndRotation(-1F, 0F, -10F, 0.227591F, 0.546288F, 0.103149F));
		var toeBackLeft4 = footBackLeft2.addOrReplaceChild("toe_back_left4", CubeListBuilder.create().texOffs(169, 81).addBox(0F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(-2F, 0F, -6F, 0.273144F, 0.637394F, 0F));
		var toeBackLeft3 = footBackLeft2.addOrReplaceChild("toe_back_left3", CubeListBuilder.create().texOffs(169, 74).addBox(-1.01F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(2F, 0F, -10F, 0.273144F, 0F, 0F));
		var toeBackLeft2 = footBackLeft2.addOrReplaceChild("toe_back_left2", CubeListBuilder.create().texOffs(169, 66).addBox(-1F, 0F, -5F, 1, 2, 5),
			PartPose.offsetAndRotation(0.5F, 0F, -10F, 0.273144F, 0.273144F, 0.056025F));
		var tubbyneck = bodyBase.addOrReplaceChild("tubbyneck", CubeListBuilder.create().texOffs(0, 31).addBox(-8F, 0F, -6F, 16, 10, 6),
			PartPose.offsetAndRotation(0F, -2F, -2F, 0.227591F, 0F, 0F));
		var headBase = tubbyneck.addOrReplaceChild("head_base", CubeListBuilder.create().texOffs(73, 0).addBox(-6F, 0F, -6F, 12, 10, 6),
			PartPose.offsetAndRotation(0F, 0F, -6F, 0.227591F, 0F, 0F));
		var beardthingLeft1 = headBase.addOrReplaceChild("beardthing_left1", CubeListBuilder.create().texOffs(110, 16).addBox(0F, 0F, -1.99F, 2, 3, 4),
			PartPose.offsetAndRotation(4F, 10F, -4F, 0F, 0F, -0.136659F));
		var beardthingLeft2 = beardthingLeft1.addOrReplaceChild("beardthing_left2", CubeListBuilder.create().texOffs(110, 24).addBox(0F, 0F, -1.98F, 2, 3, 4),
			PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, -0.409803F));
		var snout1 = headBase.addOrReplaceChild("snout1", CubeListBuilder.create().texOffs(73, 17).addBox(-5F, 0F, -6F, 10, 5, 6),
			PartPose.offsetAndRotation(0F, 0F, -6F, 0.318697F, 0F, 0F));
		var snout2 = snout1.addOrReplaceChild("snout2", CubeListBuilder.create().texOffs(73, 29).addBox(-5F, 0F, -5F, 10, 5, 5),
			PartPose.offsetAndRotation(0F, 0F, -6F, 0.591841F, 0F, 0F));
		var lowerJaw = headBase.addOrReplaceChild("lower_jaw", CubeListBuilder.create().texOffs(73, 40).addBox(-5F, -5F, -6F, 10, 5, 6),
			PartPose.offsetAndRotation(0F, 10F, -6F, -0.091106F, 0F, 0F));
		var beardthingRight3 = lowerJaw.addOrReplaceChild("beardthing_right3", CubeListBuilder.create().texOffs(110, 8).addBox(-2F, 0F, -1.99F, 2, 3, 4),
			PartPose.offsetAndRotation(-3F, 0F, -4F, 0F, 0F, 0.136659F));
		var beardthingLeft3 = lowerJaw.addOrReplaceChild("beardthing_left3", CubeListBuilder.create().texOffs(110, 0).addBox(0F, 0F, -1.99F, 2, 3, 4),
			PartPose.offsetAndRotation(3F, 0F, -4F, 0F, 0F, -0.136659F));
		var eyeleft1 = headBase.addOrReplaceChild("eyeleft1", CubeListBuilder.create().texOffs(60, 0).addBox(-1F, -1F, -2F, 3, 3, 3),
			PartPose.offsetAndRotation(5F, 1.5F, -3F, 0F, 0.136659F, -0.091106F));
		var eyebrowLeft1 = headBase.addOrReplaceChild("eyebrow_left1", CubeListBuilder.create().texOffs(52, 31).addBox(0F, -1F, -3F, 3, 2, 7),
			PartPose.offsetAndRotation(4F, 1F, -3F, -0.136659F, 0.136659F, -0.7285F));
		var eyebrowLeft2 = eyebrowLeft1.addOrReplaceChild("eyebrow_left2", CubeListBuilder.create().texOffs(52, 41).addBox(0F, -0.99F, 0F, 3, 2, 4),
			PartPose.offsetAndRotation(0F, 0F, 4F, 0F, 0.273144F, 0F));
		var eyebrowLeft3 = eyebrowLeft1.addOrReplaceChild("eyebrow_left3", CubeListBuilder.create().texOffs(52, 48).addBox(-3F, -1.01F, -4F, 3, 2, 4),
			PartPose.offsetAndRotation(3F, 0F, -3F, 0F, 0.409803F, 0F));
		var eyebrowLeft4 = eyebrowLeft3.addOrReplaceChild("eyebrow_left4", CubeListBuilder.create().texOffs(52, 55).addBox(-3F, -1.02F, -4F, 3, 2, 4),
			PartPose.offsetAndRotation(0F, 0F, -4F, 0F, 0.774054F, 0F));
		var eyeright1 = headBase.addOrReplaceChild("eyeright1", CubeListBuilder.create().texOffs(60, 7).addBox(-2F, -1F, -2F, 3, 3, 3),
			PartPose.offsetAndRotation(-5F, 1.5F, -3F, 0F, -0.136659F, 0.091106F));
		var beardthingRight1 = headBase.addOrReplaceChild("beardthing_right1", CubeListBuilder.create().texOffs(110, 32).addBox(-2F, 0F, -1.99F, 2, 3, 4),
			PartPose.offsetAndRotation(-4F, 10F, -4F, 0F, 0F, 0.136659F));
		var beardthingRight2 = beardthingRight1.addOrReplaceChild("beardthing_right2", CubeListBuilder.create().texOffs(110, 40).addBox(-2F, 0F, -1.98F, 2, 3, 4),
			PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0.409803F));
		var eyebrowRight1 = headBase.addOrReplaceChild("eyebrow_right1", CubeListBuilder.create().texOffs(52, 62).addBox(-3F, -1F, -3F, 3, 2, 7),
			PartPose.offsetAndRotation(-4F, 1F, -3F, -0.136659F, -0.136659F, 0.7285F));
		var eyebrowRight3 = eyebrowRight1.addOrReplaceChild("eyebrow_right3", CubeListBuilder.create().texOffs(52, 79).addBox(0F, -1.01F, -4F, 3, 2, 4),
			PartPose.offsetAndRotation(-3F, 0F, -3F, 0F, -0.409803F, 0F));
		var eyebrowRight4 = eyebrowRight3.addOrReplaceChild("eyebrow_right4", CubeListBuilder.create().texOffs(52, 86).addBox(0F, -1.02F, -4F, 3, 2, 4),
			PartPose.offsetAndRotation(0F, 0F, -4F, 0F, -0.774054F, 0F));
		var eyebrowRight2 = eyebrowRight1.addOrReplaceChild("eyebrow_right2", CubeListBuilder.create().texOffs(52, 72).addBox(-3F, -0.99F, 0F, 3, 2, 4),
			PartPose.offsetAndRotation(0F, 0F, 4F, 0F, -0.273144F, 0F));
		var legFrontLeft1 = bodyBase.addOrReplaceChild("leg_front_left1", CubeListBuilder.create().texOffs(123, 0).addBox(0F, -3F, -3F, 4, 10, 7),
			PartPose.offsetAndRotation(7.5F, 6F, -1F, 0.318697F, 0.591841F, -0.136659F));
		var legFrontLeft2 = legFrontLeft1.addOrReplaceChild("leg_front_left2", CubeListBuilder.create().texOffs(123, 18).addBox(-2.01F, 0F, -4F, 4, 6, 4),
			PartPose.offsetAndRotation(2F, 7F, 1F, -0.546288F, 0F, 0F));
		var footFrontLeft1 = legFrontLeft2.addOrReplaceChild("foot_front_left1", CubeListBuilder.create().texOffs(123, 29).addBox(-4F, 0F, -1.99F, 4, 2, 4),
			PartPose.offsetAndRotation(2F, 6F, -2F, 0F, 0F, 0.36425F));
		var footFrontLeft2 = footFrontLeft1.addOrReplaceChild("foot_front_left2", CubeListBuilder.create().texOffs(123, 36).addBox(-2.01F, -2F, -5F, 4, 2, 5),
			PartPose.offsetAndRotation(-2F, 2F, 2F, 0.409803F, 0F, 0F));
		var toeFrontLeft2 = footFrontLeft2.addOrReplaceChild("toe_front_left2", CubeListBuilder.create().texOffs(123, 51).addBox(-1F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(0.5F, -2F, -5F, 0.273144F, 0.273144F, 0.056025F));
		var toeFrontLeft4 = footFrontLeft2.addOrReplaceChild("toe_front_left4", CubeListBuilder.create().texOffs(123, 64).addBox(0F, 0F, -3F, 1, 2, 3),
			PartPose.offsetAndRotation(-2F, -2F, -2.5F, 0.182038F, 0.956091F, 0F));
		var toeFrontLeft3 = footFrontLeft2.addOrReplaceChild("toe_front_left3", CubeListBuilder.create().texOffs(123, 58).addBox(-1.01F, 0F, -3F, 1, 2, 3),
			PartPose.offsetAndRotation(2F, -2F, -5F, 0.273144F, 0F, 0F));
		var toeFrontLeft1 = footFrontLeft2.addOrReplaceChild("toe_front_left1", CubeListBuilder.create().texOffs(123, 44).addBox(-1F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(-1F, -2F, -5F, 0.227591F, 0.546288F, 0.103149F));
		var legFrontRight1 = bodyBase.addOrReplaceChild("leg_front_right1", CubeListBuilder.create().texOffs(146, 0).addBox(-4F, -3F, -3F, 4, 10, 7),
			PartPose.offsetAndRotation(-7.5F, 6F, -1F, 0.318697F, -0.591841F, 0.136659F));
		var legFrontRight2 = legFrontRight1.addOrReplaceChild("leg_front_right2", CubeListBuilder.create().texOffs(146, 18).addBox(-1.99F, 0F, -4F, 4, 6, 4),
			PartPose.offsetAndRotation(-2F, 7F, 1F, -0.546288F, 0F, 0F));
		var footFrontRight1 = legFrontRight2.addOrReplaceChild("foot_front_right1", CubeListBuilder.create().texOffs(146, 29).addBox(0F, 0F, -1.99F, 4, 2, 4),
			PartPose.offsetAndRotation(-2F, 6F, -2F, 0F, 0F, -0.36425F));
		var footFrontRight2 = footFrontRight1.addOrReplaceChild("foot_front_right2", CubeListBuilder.create().texOffs(146, 36).addBox(-1.99F, -2F, -5F, 4, 2, 5),
			PartPose.offsetAndRotation(2F, 2F, 2F, 0.409803F, 0F, 0F));
		var toeFrontRight2 = footFrontRight2.addOrReplaceChild("toe_front_right2", CubeListBuilder.create().texOffs(146, 51).addBox(0F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(-0.5F, -2F, -5F, 0.273144F, -0.273144F, -0.056025F));
		var toeFrontRight1 = footFrontRight2.addOrReplaceChild("toe_front_right1", CubeListBuilder.create().texOffs(146, 44).addBox(0F, 0F, -4F, 1, 2, 4),
			PartPose.offsetAndRotation(1F, -2F, -5F, 0.227591F, -0.546288F, -0.103149F));
		var toeFrontRight4 = footFrontRight2.addOrReplaceChild("toe_front_right4", CubeListBuilder.create().texOffs(146, 64).addBox(0F, 0F, -3F, 1, 2, 3),
			PartPose.offsetAndRotation(2F, -2F, -2.5F, 0.182038F, -0.956091F, 0F));
		var toeFrontRight3 = footFrontRight2.addOrReplaceChild("toe_front_right3", CubeListBuilder.create().texOffs(146, 58).addBox(0.01F, 0F, -3F, 1, 2, 3),
			PartPose.offsetAndRotation(-2F, -2F, -5F, 0.273144F, 0F, 0F));

		return LayerDefinition.create(definition, 256, 128);
	}

	@Override
	public void setupAnim(GiantToad entity, float limbSwing, float limbSwingAmount, float ageInTicks, float partialTick, float netHeadYaw, float headPitch) {
		this.resetPose();
		float frame = entity.tickCount + partialTick;
		float leapingProgress = entity.getLeapProgress(partialTick);
		float swimProgress = entity.getSwimProgress(partialTick);
		float inWaterProgress = entity.getWaterStanceProgress(partialTick);
		//Fixes some z-fighting
		this.snout2.xScale = 0.998F;
		this.snout2.yScale = 0.998F;
		this.snout2.zScale = 0.998F;
		//Idle animation
		bob(this.bodyBase, 0.07f, 0.1f, false, frame, 1);
		bob(this.legBackLeft1, 0.07f, -0.1f, false, frame, 1);
		bob(this.legBackRight1, 0.07f, -0.1f, false, frame, 1);
		bob(this.legFrontLeft1, 0.07f, -0.1f, false, frame, 1);
		bob(this.legFrontRight1, 0.07f, -0.1f, false, frame, 1);
		walk(this.headBase, 0.07f, 0.035f, false, 1, 0, frame, 1);
		walk(this.beardthingLeft1, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.beardthingRight1, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.beardthingLeft2, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.beardthingRight2, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.beardthingLeft3, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.beardthingRight3, 0.07f, -0.15f, false, 1.8f, 0, frame, 1);
		walk(this.eyebrowLeft1, 0.07f, 0.1f, false, 1f, 0, frame, 1);
		walk(this.eyebrowLeft3, 0.07f, -0.1f, false, 1f, 0, frame, 1);
		walk(this.eyebrowLeft2, 0.1f, 0.2f, false, 2, 0, frame, 1);
		bob(this.eyebrowLeft1, 0.07f, 0.2f, false, frame, 1);
		walk(this.eyebrowRight1, 0.07f, 0.1f, false, 1f, 0, frame, 1);
		walk(this.eyebrowRight3, 0.07f, -0.1f, false, 1f, 0, frame, 1);
		walk(this.eyebrowRight2, 0.1f, 0.2f, false, 2, 0, frame, 1);
		bob(this.eyebrowRight1, 0.07f, 0.2f, false, frame, 1);
		//Water stance
		bob(this.bodyBase, 0.1f, 0.6f * inWaterProgress, false, frame, 1);
		this.bodyBase.xRot += 0.25 * inWaterProgress;
		this.headBase.xRot -= 0.4 * inWaterProgress;
		this.headBase.z += 2.5F * inWaterProgress;
		this.legBackLeft1.xRot += 0.8 * inWaterProgress;
		this.legBackRight1.xRot += 0.8 * inWaterProgress;
		this.legFrontLeft1.xRot -= 0.6 * inWaterProgress;
		this.legFrontRight1.xRot -= 0.6 * inWaterProgress;
		this.legFrontLeft2.yRot -= 0.6 * inWaterProgress;
		this.legFrontRight2.yRot += 0.6 * inWaterProgress;
		//Swimming
		if (swimProgress - 0.05F > leapingProgress) {
			this.bodyBase.xRot += 0.2 * swimProgress;

			this.legBackLeft1.yRot += -0.1F * swimProgress;
			this.legBackRight1.yRot += 0.1F * swimProgress;
			this.legBackLeft1.xRot += 1.8 * swimProgress;
			this.legBackRight1.xRot += 1.8 * swimProgress;
			this.legBackLeft1.zRot -= 1.2 * swimProgress;
			this.legBackRight1.zRot += 1.2 * swimProgress;
			this.footBackLeft1.xRot += 2 * swimProgress;
			this.footBackRight1.xRot += 2 * swimProgress;
			this.legBackLeft2.xRot -= 2 * swimProgress;
			this.legBackRight2.xRot -= 2 * swimProgress;

			this.legFrontLeft1.xRot += 0.8 * 2 * swimProgress;
			this.legFrontLeft1.zRot += 0.4 * swimProgress;
			this.legFrontLeft2.yRot -= 1.8 * 2 * swimProgress;
			this.footFrontLeft1.xRot += 1 * swimProgress;
			this.footFrontLeft1.yRot += 1.5 * swimProgress;
			this.footFrontLeft1.zRot -= 1.5 * swimProgress;

			this.legFrontRight1.xRot += 0.8 * 2 * swimProgress;
			this.legFrontRight1.zRot -= 0.4 * swimProgress;
			this.legFrontRight2.yRot += 1.8 * 2 * swimProgress;
			this.footFrontRight1.xRot += 1 * swimProgress;
			this.footFrontRight1.yRot -= 1.5 * swimProgress;
			this.footFrontRight1.zRot += 1.5 * swimProgress;
		} else {
			//Jumping
			this.bodyBase.xRot += 0.2 * leapingProgress;

			this.legBackLeft1.xRot += 2.3 * leapingProgress;
			this.legBackRight1.xRot += 2.3 * leapingProgress;
			this.legBackLeft1.zRot -= 0.2 * leapingProgress;
			this.legBackRight1.zRot += 0.2 * leapingProgress;
			this.footBackLeft1.xRot += 2 * leapingProgress;
			this.footBackRight1.xRot += 2 * leapingProgress;
			this.legBackLeft2.xRot -= 2 * leapingProgress;
			this.legBackRight2.xRot -= 2 * leapingProgress;

			this.legFrontLeft1.xRot -= 0.8 * leapingProgress;
			this.legFrontRight1.xRot -= 0.8 * leapingProgress;
			this.legFrontLeft2.zRot -= 0.8 * leapingProgress;
			this.legFrontRight2.zRot += 0.8 * leapingProgress;
		}
	}
}
