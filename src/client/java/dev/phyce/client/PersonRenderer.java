package dev.phyce.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.phyce.Phyce;
import dev.phyce.entity.Person;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.*;

final class PersonRenderer extends LivingEntityRenderer<Person, PersonRenderer.State, PersonModel> {
	static final class State extends HumanoidRenderState { String kind = "m1", act = "stand"; float solid = 1, hurt; int lost, dye = 0xffffff; }

	private final PersonModel person, wizard; private final net.minecraft.client.renderer.item.ItemModelResolver items;

	PersonRenderer(EntityRendererProvider.Context c) { super(c, new PersonModel(c.bakeLayer(PersonModel.PERSON)), 0.4f); person = model; wizard = new PersonModel(c.bakeLayer(PersonModel.WIZARD)); items = c.getItemModelResolver(); addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this)); }

	@Override public State createRenderState() { return new State(); }

	@Override public void extractRenderState(Person p, State s, float partial) {
		super.extractRenderState(p, s, partial);
		s.kind = p.kind(); s.act = p.act(); s.dye = p.dye(); s.scale = p.tall();
		net.minecraft.client.renderer.entity.state.ArmedEntityRenderState.extractArmedEntityRenderState(p, s, items, partial);
		if (p instanceof dev.phyce.entity.Folk f) { s.lost = f.lost(); s.hurt = dev.phyce.core.Rules.on("gore.wounds") && dev.phyce.core.Rules.on("gore.on") ? 1 - f.getHealth() / f.getMaxHealth() : 0; s.isPassenger = false; if (s.deathTime > 0) { s.deathTime = 0; s.act = "down"; } } else { s.lost = 0; s.hurt = 0; }
		// People nobody else can see fade in and out.
		s.solid = p.solid() >= 1 && !s.act.equals("gone") ? 1 : Math.min(p.solid(), 1) * Math.clamp((s.act.equals("gone") ? s.solid - 0.06f : s.ageInTicks / 24), 0, 1);
	}

	@Override public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		model = s.kind.startsWith("w") ? wizard : person;
		pose.pushPose();
		if (s.act.equals("float")) pose.translate(0, 0.28 + Mth.sin(s.ageInTicks * 0.07f) * 0.12, 0);
		if (s.act.equals("down")) { pose.rotate(com.mojang.math.Axis.YP.rotationDegrees(180 - s.bodyRot)); pose.translate(0, 0.14, 0.85); pose.rotate(com.mojang.math.Axis.XP.rotationDegrees(-90)); pose.rotate(com.mojang.math.Axis.YP.rotationDegrees(-180 + s.bodyRot)); }
		else if (s.act.equals("drive")) pose.translate(0, -0.62, 0);
		super.submit(s, pose, out, camera); pose.popPose();
	}

	@Override public Identifier getTextureLocation(State s) {
		var you = Minecraft.getInstance().player;
		return s.kind.equals("you") && you != null ? you.getSkin().body().texturePath() : Phyce.id("textures/entity/" + (s.kind.equals("you") ? "m1" : s.kind) + ".png");
	}

	@Override protected RenderType getRenderType(State s, boolean visible, boolean seeThrough, boolean glowing) { return s.solid < 1 ? RenderTypes.entityTranslucent(getTextureLocation(s)) : super.getRenderType(s, visible, seeThrough, glowing); }
	@Override protected int getModelTint(State s) { return (int) (s.solid * 255) << 24 | (s.hurt > 0 ? net.minecraft.util.ARGB.srgbLerp(s.hurt * 0.45f, 0xff000000 | s.dye, 0xff8a1212) & 0xffffff : s.dye); }
	@Override protected boolean shouldShowName(Person p, double distance) { return false; }
}
