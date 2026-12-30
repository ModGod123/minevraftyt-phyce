package dev.phyce.play;

import dev.phyce.core.*;
import dev.phyce.entity.*;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Puts somebody, or one of the walk's creatures, where you point. */
final class Egg extends Stuff {
	Egg(Properties p, Catalog.Entry e) { super(p, e); }

	/** The person that entry is about, ready to be put into the world. */
	static Folk person(ServerLevel level, Catalog.Entry e) {
		Map<String, String> d = Catalog.details(e.details()); String skin = d.get("skin"), job = d.get("job"); Folk f = new Folk(Kit.FOLK, level);
		if (e.variant().equals("walker")) skin = Town.passer(level.getRandom()); if (e.variant().startsWith("gang")) skin = "gang" + d.get("gang") + "abc".charAt(level.getRandom().nextInt(3)); if (e.variant().equals("officer")) skin = level.getRandom().nextBoolean() ? "cop" : "cop2";
		f.as(switch (job) { case "wizard" -> Folk.Job.WIZARD; case "cop" -> Folk.Job.COP; case "swat" -> Folk.Job.SWAT; case "gang" -> Folk.Job.GANG; default -> Folk.Job.PASSER; }, Integer.parseInt(d.getOrDefault("gang", "-1")), skin);
		if (job.equals("giant")) f.look(skin, 4.2f, 1, 0xffffff); if (job.equals("boss")) { f.look(skin, 1.15f, 1, 0xffffff); f.strong(100); }
		if (!e.variant().equals("walker") && f.job == Folk.Job.PASSER) f.mood("stand"); f.who = e.variant(); return f;
	}

	@Override public InteractionResult use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) { return InteractionResult.PASS; }
	@Override public InteractionResult useOn(UseOnContext c) {
		if (c.getLevel() instanceof ServerLevel level) {
			Catalog.Entry e = Kit.entry(c.getItemInHand()); Vec3 at = c.getClickLocation(); Entity made;
			if (e.kind().equals("creature")) { made = new Beast(Kit.BEAST, level).of(e.variant()); if (!e.variant().equals("stag")) at = at.add(0, e.variant().equals("whale") ? 14 : 2.4, 0); } else { Folk f = person(level, e); f.kept = true; made = f; }
			made.snapTo(at.x, at.y, at.z, c.getRotation() + 180, 0); if (made instanceof Folk f) { f.setYBodyRot(f.getYRot()); f.setYHeadRot(f.getYRot()); } level.addFreshEntity(made); c.getItemInHand().consume(1, c.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}
}
