package com.leafxup.disasters;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.List;
import java.util.Locale;

public class DisasterEffects {
    public static void tick(MinecraftServer server, int tick, String type, int secLeft) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();

        if ("link".equals(type) && players.size() > 1) {
            ServerPlayer p1 = players.get(0), p2 = players.get(1);
            if (tick == 1 && secLeft % 5 == 0) {
                double x1 = p1.getX(), y1 = p1.getY(), z1 = p1.getZ();
                p1.teleportTo(p2.getX(), p2.getY(), p2.getZ());
                p2.teleportTo(x1, y1, z1);
                DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:flash %.1f %.1f %.1f 0 0 0 1 1 force", x1, y1 + 1, z1));
                DisastersMod.cmd(server, "execute as @a at @s run playsound minecraft:entity.enderman.teleport master @s ~ ~ ~ 1 1.0");
            }
            if (tick % 4 == 0) {
                double dx = p2.getX() - p1.getX(), dy = p2.getY() - p1.getY(), dz = p2.getZ() - p1.getZ();
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist > 9) {
                    p1.setDeltaMovement((dx / dist) * 0.28, Math.max(0.15, (dy / dist) * 0.28), (dz / dist) * 0.28);
                    p2.setDeltaMovement(-(dx / dist) * 0.28, Math.max(0.15, -(dy / dist) * 0.28), -(dz / dist) * 0.28);
                    p1.hurtMarked = true;
                    p2.hurtMarked = true;
                }
            }
        }

        for (ServerPlayer p : players) {
            double x = p.getX(), y = p.getY(), z = p.getZ();
            String name = p.getGameProfile().getName();

            if ("meteor".equals(type)) {
                if (tick % 8 == 0) {
                    double rx = x + (Math.random() * 26 - 13), rz = z + (Math.random() * 26 - 13), ry = y + 24;
                    DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:fireball %.1f %.1f %.1f {ExplosionPower:1b,power:[0.0d,-0.28d,0.0d]}", rx, ry, rz));
                    DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:flash %.1f %.1f %.1f 0 0 0 1 1 force", rx, ry, rz));
                }
                if (tick == 10) DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:lightning_bolt %.1f %.1f %.1f", x + (Math.random() * 28 - 14), y, z + (Math.random() * 28 - 14)));
            }

            if ("volcano".equals(type)) {
                if (tick % 4 == 0) {
                    int rx = (int) Math.floor(x + (Math.random() * 24 - 12)), rz = (int) Math.floor(z + (Math.random() * 24 - 12)), ry = (int) Math.floor(y + 22);
                    String bName = Math.random() > 0.75 ? "minecraft:lava" : "minecraft:magma_block";
                    DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:flash %d %d %d 0 0 0 1 1 force", rx, ry, rz));
                    DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:lava %d %d %d 1.5 1 1.5 0.2 15 force", rx, ry, rz));
                    DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:falling_block %.1f %d %.1f {BlockState:{Name:\"%s\"},Time:1}", rx + 0.5, ry, rz + 0.5, bName));
                }
                if (tick % 6 == 0) DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:small_fireball %.1f %.1f %.1f {power:[0.0d,-0.35d,0.0d]}", x + (Math.random() * 20 - 10), y + 20, z + (Math.random() * 20 - 10)));
                if (tick % 10 == 0) DisastersMod.cmd(server, String.format(Locale.US, "playsound minecraft:entity.generic.explode master %s %.1f %.1f %.1f 0.7 0.5", name, x, y, z));
            }

            if ("acid".equals(type)) {
                if (tick % 2 == 0) {
                    DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:falling_spore_blossom %.1f %.1f %.1f 10 2 10 0.1 45 force", x, y + 9, z));
                    DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:happy_villager %.1f %.1f %.1f 8 0.5 8 0.05 18 force", x, y + 1, z));
                }
                if (tick % 4 == 0) {
                    BlockPos pos = BlockPos.containing(x + (Math.random() * 14 - 7), y + (Math.random() * 4 - 2), z + (Math.random() * 14 - 7));
                    BlockState state = p.level().getBlockState(pos);
                    if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || ForgeRegistries.BLOCKS.getKey(state.getBlock()).getPath().contains("leaves")) p.level().removeBlock(pos, false);
                }
                if (tick == 10 && p.level().canSeeSky(p.blockPosition().above())) {
                    DisastersMod.cmd(server, "damage " + name + " 1.5 minecraft:magic");
                    DisastersMod.cmd(server, "effect give " + name + " minecraft:poison 3 0 true");
                    DisastersMod.cmd(server, String.format(Locale.US, "playsound minecraft:block.fire.extinguish master %s %.1f %.1f %.1f 0.9 1.6", name, x, y, z));
                }
            }

            if ("gravity".equals(type) && tick == 1) {
                if (secLeft % 6 == 0) {
                    p.setDeltaMovement(0, 1.35, 0);
                    p.hurtMarked = true;
                    DisastersMod.cmd(server, "effect give " + name + " minecraft:slow_falling 3 0 true");
                } else if (secLeft % 6 == 3) {
                    p.setDeltaMovement(0, -1.6, 0);
                    p.hurtMarked = true;
                }
            }

            if ("tnt".equals(type) && tick % 12 == 0) {
                double rx = x + (Math.random() * 22 - 11), rz = z + (Math.random() * 22 - 11), ry = y + 20;
                DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:flash %.1f %.1f %.1f 0 0 0 1 1 force", rx, ry, rz));
                DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:tnt %.1f %.1f %.1f {Fuse:45b}", rx, ry, rz));
            }

            if ("freeze".equals(type)) {
                if (tick % 2 == 0) DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:snowflake %.1f %.1f %.1f 8 3 8 0.08 40 force", x, y + 5, z));
                if (tick % 4 == 0) {
                    BlockPos pos = BlockPos.containing(x + (Math.random() * 10 - 5), y - 1, z + (Math.random() * 10 - 5));
                    BlockState state = p.level().getBlockState(pos);
                    if (state.is(Blocks.WATER)) p.level().setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
                    else if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT)) p.level().setBlockAndUpdate(pos, Blocks.PACKED_ICE.defaultBlockState());
                }
                if (tick == 10) {
                    DisastersMod.cmd(server, "effect give " + name + " minecraft:slowness 3 1 true");
                    DisastersMod.cmd(server, "damage " + name + " 1.0 minecraft:freeze");
                }
            }

            if ("anvils".equals(type) && tick % 7 == 0) {
                int rx = (int) Math.floor(x + (Math.random() * 20 - 10)), rz = (int) Math.floor(z + (Math.random() * 20 - 10)), ry = (int) Math.floor(y + 18);
                DisastersMod.cmd(server, String.format(Locale.US, "particle minecraft:flash %d %d %d 0 0 0 1 1 force", rx, ry, rz));
                DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:falling_block %.1f %d %.1f {BlockState:{Name:\"minecraft:anvil\"},Time:1,HurtEntities:1b,FallHurtMax:40,FallHurtAmount:4.0}", rx + 0.5, ry, rz + 0.5));
            }

            if ("blind".equals(type)) {
                if (tick == 5) DisastersMod.cmd(server, "effect give " + name + " minecraft:darkness 4 0 true");
                if (tick == 10 && secLeft % 6 == 0) {
                    double angle = Math.random() * Math.PI * 2;
                    DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:phantom %.1f %.1f %.1f", x + Math.cos(angle) * 9, y + 8, z + Math.sin(angle) * 9));
                }
            }

            if ("quake".equals(type)) {
                if (tick % 4 == 0) {
                    p.setDeltaMovement((Math.random() - 0.5) * 0.65, 0, (Math.random() - 0.5) * 0.65);
                    p.hurtMarked = true;
                }
                if (tick % 10 == 0) DisastersMod.cmd(server, String.format(Locale.US, "playsound minecraft:entity.warden.sonic_boom master %s %.1f %.1f %.1f 0.45 0.5", name, x, y, z));
                if (tick % 2 == 0) {
                    BlockPos pos = BlockPos.containing(x + (Math.random() * 14 - 7), y - 1, z + (Math.random() * 14 - 7));
                    BlockState state = p.level().getBlockState(pos);
                    if (!state.isAir() && !state.is(Blocks.BEDROCK) && state.getFluidState().isEmpty()) {
                        String id = ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
                        p.level().removeBlock(pos, false);
                        DisastersMod.cmd(server, String.format(Locale.US, "summon minecraft:falling_block %.1f %.1f %.1f {BlockState:{Name:\"%s\"},Time:1,Motion:[%.2fd,%.2fd,%.2fd]}", pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, id, (Math.random() - 0.5) * 0.6, 0.55 + Math.random() * 0.45, (Math.random() - 0.5) * 0.6));
                    }
                }
            }
        }
    }
}
