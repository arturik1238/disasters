package com.leafxup.disasters;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Mod("leafxup_disasters")
public class DisastersMod {
    public static final int COOLDOWN_SECONDS = 30;
    public static final int EVENT_SECONDS = 30;

    public static int secondTick = 0;
    public static int timeLeft = COOLDOWN_SECONDS;
    public static String activeEvent = null;
    public static int eventDuration = 0;
    public static final Random RANDOM = new Random();

    public DisastersMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("disaster")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("type", StringArgumentType.word())
                    .executes(ctx -> {
                        triggerDisaster(ctx.getSource().getServer(), StringArgumentType.getString(ctx, "type"));
                        return 1;
                    })
                )
        );
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        secondTick++;
        if (secondTick >= 20) {
            secondTick = 0;
            cmd(server, "bossbar add minecraft:disaster_timer {\"text\":\"До катастрофы\",\"color\":\"yellow\"}");
            cmd(server, "bossbar set minecraft:disaster_timer players @a");

            if (activeEvent == null) {
                timeLeft--;
                cmd(server, "bossbar set minecraft:disaster_timer color yellow");
                cmd(server, "bossbar set minecraft:disaster_timer max " + COOLDOWN_SECONDS);
                cmd(server, "bossbar set minecraft:disaster_timer value " + Math.max(0, timeLeft));
                cmd(server, "bossbar set minecraft:disaster_timer name {\"text\":\"⏳ Передышка: " + timeLeft + " сек.\",\"color\":\"yellow\",\"bold\":true}");

                if (timeLeft == 3 || timeLeft == 2 || timeLeft == 1) {
                    cmd(server, "title @a title {\"text\":\"" + timeLeft + "\",\"color\":\"red\",\"bold\":true}");
                    cmd(server, "execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1.5");
                }

                if (!(timeLeft > 0)) {
                    timeLeft = COOLDOWN_SECONDS;
                    List<String> list = new ArrayList<>(List.of("meteor", "volcano", "acid", "gravity", "tnt", "freeze", "anvils", "blind", "quake"));
                    if (players.size() > 1) list.add("link");
                    triggerDisaster(server, list.get(RANDOM.nextInt(list.size())));
                }
            } else {
                eventDuration--;
                cmd(server, "bossbar set minecraft:disaster_timer color red");
                cmd(server, "bossbar set minecraft:disaster_timer max " + EVENT_SECONDS);
                cmd(server, "bossbar set minecraft:disaster_timer value " + Math.max(0, eventDuration));
                cmd(server, "bossbar set minecraft:disaster_timer name {\"text\":\"🔥 КАТАСТРОФА: " + eventDuration + " сек.\",\"color\":\"red\",\"bold\":true}");

                if (!(eventDuration > 0)) {
                    if ("meteor".equals(activeEvent)) cmd(server, "kill @e[type=minecraft:fireball]");
                    if ("acid".equals(activeEvent) || "freeze".equals(activeEvent)) cmd(server, "weather clear");
                    if ("blind".equals(activeEvent)) cmd(server, "time set day");
                    activeEvent = null;
                    timeLeft = COOLDOWN_SECONDS;
                    cmd(server, "title @a actionbar {\"text\":\"✔ Катастрофа окончена! Передышка 30 сек.\",\"color\":\"green\",\"bold\":true}");
                }
            }
        }

        if (activeEvent != null) {
            DisasterEffects.tick(server, secondTick, activeEvent, eventDuration);
        }
    }

    public static void triggerDisaster(MinecraftServer server, String type) {
        activeEvent = type;
        eventDuration = EVENT_SECONDS;

        String title = "🔥 КАТАСТРОФА";
        String sub = "Выживай!";
        String color = "red";

        switch (type) {
            case "meteor" -> { title = "☄ МЕТЕОРИТНЫЙ ДОЖДЬ"; sub = "Прячься под землю!"; color = "red"; }
            case "volcano" -> { title = "🌋 ВУЛКАНОВЫЙ ДОЖДЬ"; sub = "Извержение лавы и огня!"; color = "gold"; }
            case "acid" -> { title = "🧪 КИСЛОТНЫЙ ДОЖДЬ"; sub = "Срочно под крышу!"; color = "green"; cmd(server, "weather rain 700"); }
            case "link" -> { title = "🔗 СВЯЗЬ ИГРОКОВ"; sub = "Обмен местами и магнит!"; color = "light_purple"; }
            case "gravity" -> { title = "🌀 СБОЙ ГРАВИТАЦИИ"; sub = "Держись за потолок!"; color = "aqua"; }
            case "tnt" -> { title = "💣 ДИНАМИТНЫЙ ШТОРМ"; sub = "С неба падает ТНТ!"; color = "dark_red"; }
            case "freeze" -> { title = "❄ ЛЕДНИКОВЫЙ ПЕРИОД"; sub = "Всё замерзает! Двигайся!"; color = "aqua"; cmd(server, "weather rain 700"); }
            case "anvils" -> { title = "🔨 НАКОВАЛЬНЕВЫЙ ГРАД"; sub = "Береги голову!"; color = "gray"; }
            case "blind" -> { title = "🌑 СОЛНЕЧНОЕ ЗАТМЕНИЕ"; sub = "Тьма и фантомы!"; color = "dark_purple"; cmd(server, "time set midnight"); }
            case "quake" -> { title = "🌋 ЗЕМЛЕТРЯСЕНИЕ"; sub = "Земля уходит из-под ног!"; color = "gold"; }
        }

        cmd(server, "title @a title {\"text\":\"" + title + "\",\"color\":\"" + color + "\",\"bold\":true}");
        cmd(server, "title @a subtitle {\"text\":\"" + sub + "\",\"color\":\"white\"}");
        cmd(server, "execute as @a at @s run playsound minecraft:entity.ender_dragon.growl master @s ~ ~ ~ 1 0.8");
    }

    public static void cmd(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }
}
