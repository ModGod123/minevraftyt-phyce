package dev.phyce.play;

import dev.phyce.core.Catalog;
import dev.phyce.entity.Thrown;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

final class ThrownItem extends Stuff {
	ThrownItem(Properties p, Catalog.Entry e) { super(p, e); }

	@Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack s = player.getItemInHand(hand);
		if (level instanceof ServerLevel world) {
			Thrown t = new Thrown(world, player, s.copyWithCount(1), entry.item()); t.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.15f, 0.5f); world.addFreshEntity(t);
			world.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.7f, 0.6f);
		}
		player.getCooldowns().addCooldown(s, 16); s.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
