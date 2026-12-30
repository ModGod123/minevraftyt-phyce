package dev.phyce.client;

import dev.phyce.Phyce;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.util.Mth;

/** A person, with the player's own proportions so that skins fit. Wizards add a hat, a beard and a robe from the lower half of a taller texture. */
final class PersonModel extends HumanoidModel<PersonRenderer.State> {
	static final ModelLayerLocation PERSON = new ModelLayerLocation(Phyce.id("person"), "main"), WIZARD = new ModelLayerLocation(Phyce.id("wizard"), "main");

	PersonModel(ModelPart root) { super(root); }

	static LayerDefinition person() { return LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64); }

	static LayerDefinition wizard() {
		MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false); PartDefinition head = mesh.getRoot().getChild("head"), body = mesh.getRoot().getChild("body");
		CubeListBuilder hat = CubeListBuilder.create().texOffs(0, 64).addBox(-7, -9, -7, 14, 1, 14).texOffs(0, 80).addBox(-4.5f, -13, -4.5f, 9, 4, 9).texOffs(0, 94).addBox(-3, -17, -2.5f, 6, 4, 6).texOffs(26, 94).addBox(-1.5f, -20, 0, 3, 3, 3);
		head.addOrReplaceChild("tall_hat", hat, PartPose.rotation(-0.06f, 0, 0));
		head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(40, 80).addBox(-3, -1, -4.6f, 6, 8, 2), PartPose.ZERO);
		body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 104).addBox(-5, 9, -3.5f, 10, 14, 7), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 128);
	}

	@Override public void setupAnim(PersonRenderer.State s) {
		super.setupAnim(s); float t = s.ageInTicks;
		if (s.act.equals("dance")) {
			rightArm.xRot = -2.4f + Mth.sin(t * 0.35f) * 0.5f; leftArm.xRot = -2.4f - Mth.sin(t * 0.35f) * 0.5f; rightArm.zRot = 0.35f; leftArm.zRot = -0.35f;
			body.yRot = Mth.sin(t * 0.18f) * 0.3f; head.zRot = Mth.sin(t * 0.35f) * 0.18f; rightLeg.xRot = Mth.sin(t * 0.35f) * 0.4f; leftLeg.xRot = -Mth.sin(t * 0.35f) * 0.4f;
		} else if (s.act.equals("float")) { rightArm.zRot = 0.5f + Mth.sin(t * 0.06f) * 0.15f; leftArm.zRot = -rightArm.zRot; head.xRot = 0.25f; }
	}
}
