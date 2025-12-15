package me.PirotKiller.customspawn.events;

import me.PirotKiller.customspawn.Customspawn;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Zombie;
import me.PirotKiller.customspawn.ai.ZombieBreakBlockGoal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Customspawn.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide())
            return;

        if (event.getEntity() instanceof IronGolem golem) {
            // Check if it's a natural spawn (not player made, not command, etc.)
            // Actually, we want to increase spawn rate in villages.
            // Village golems are usually spawned with MOB_SUMMONED or STRUCTURE?
            // Let's check if it has the "PlayerCreated" tag. IronGolem has
            // isPlayerCreated().
            if (golem.isPlayerCreated())
                return;

            // Check if we already handled this golem to prevent infinite loop
            if (golem.getPersistentData().getBoolean("customspawn_processed"))
                return;

            // Mark this golem as processed
            golem.getPersistentData().putBoolean("customspawn_processed", true);

            // Check if in a village
            ServerLevel level = (ServerLevel) event.getLevel();
            BlockPos pos = golem.blockPosition();
            if (level.structureManager().getStructureWithPieceAt(pos, net.minecraft.tags.StructureTags.VILLAGE)
                    .isValid()) {
                // It is in a village. Spawn 1-2 more.
                int extra = level.random.nextInt(2) + 1; // 1 or 2
                for (int i = 0; i < extra; i++) {
                    IronGolem newGolem = EntityType.IRON_GOLEM.create(level);
                    if (newGolem != null) {
                        newGolem.moveTo(pos.getX() + level.random.nextGaussian() * 2, pos.getY(),
                                pos.getZ() + level.random.nextGaussian() * 2, 0, 0);
                        newGolem.getPersistentData().putBoolean("customspawn_processed", true); // Mark new ones too
                        level.addFreshEntity(newGolem);
                    }
                }
            }
        } else if (event.getEntity() instanceof Zombie zombie) {
            zombie.goalSelector.addGoal(1, new ZombieBreakBlockGoal(zombie));
        }
    }
}
