const COOLDOWN_SECONDS = 30
const EVENT_SECONDS = 30

let secondTick = 0
let timeLeft = COOLDOWN_SECONDS
let activeEvent = null
let eventDuration = 0

ServerEvents.loaded(event => {
    setupBossBar(event.server)
})

function setupBossBar(server) {
    server.runCommandSilent('bossbar add minecraft:disaster_timer {"text":"До катастрофы","color":"yellow"}')
    server.runCommandSilent('bossbar set minecraft:disaster_timer players @a')
    server.runCommandSilent(`bossbar set minecraft:disaster_timer max ${COOLDOWN_SECONDS}`)
    server.runCommandSilent(`bossbar set minecraft:disaster_timer value ${timeLeft}`)
}

ServerEvents.tick(event => {
    const server = event.server
    if (server.players.length === 0) return

    secondTick++
    if (secondTick >= 20) {
        secondTick = 0
        server.runCommandSilent('bossbar set minecraft:disaster_timer players @a')

        if (activeEvent === null) {
            timeLeft--
            server.runCommandSilent('bossbar set minecraft:disaster_timer color yellow')
            server.runCommandSilent(`bossbar set minecraft:disaster_timer max ${COOLDOWN_SECONDS}`)
            server.runCommandSilent(`bossbar set minecraft:disaster_timer value ${Math.max(0, timeLeft)}`)
            server.runCommandSilent(`bossbar set minecraft:disaster_timer name {"text":"⏳ Передышка: ${timeLeft} сек.","color":"yellow","bold":true}`)

            if (timeLeft === 3 || timeLeft === 2 || timeLeft === 1) {
                server.runCommandSilent(`title @a title {"text":"${timeLeft}","color":"red","bold":true}`)
                server.runCommandSilent('execute as @a at @s run playsound minecraft:block.note_block.pling master @s ~ ~ ~ 1 1.5')
            }

            if (!(timeLeft > 0)) {
                timeLeft = COOLDOWN_SECONDS
                const list = ['meteor', 'volcano', 'acid', 'gravity', 'tnt', 'freeze', 'anvils', 'blind', 'quake']
                if (server.players.length > 1) list.push('link')
                triggerDisaster(server, list[Math.floor(Math.random() * list.length)])
            }
        } else {
            eventDuration--
            server.runCommandSilent('bossbar set minecraft:disaster_timer color red')
            server.runCommandSilent(`bossbar set minecraft:disaster_timer max ${EVENT_SECONDS}`)
            server.runCommandSilent(`bossbar set minecraft:disaster_timer value ${Math.max(0, eventDuration)}`)
            server.runCommandSilent(`bossbar set minecraft:disaster_timer name {"text":"🔥 КАТАСТРОФА: ${eventDuration} сек.","color":"red","bold":true}`)

            if (!(eventDuration > 0)) {
                if (activeEvent === 'meteor') server.runCommandSilent('kill @e[type=minecraft:fireball]')
                if (activeEvent === 'acid' || activeEvent === 'freeze') server.runCommandSilent('weather clear')
                if (activeEvent === 'blind') server.runCommandSilent('time set day')
                activeEvent = null
                timeLeft = COOLDOWN_SECONDS
                server.runCommandSilent('title @a actionbar {"text":"✔ Катастрофа окончена! Передышка 30 сек.","color":"green","bold":true}')
            }
        }
    }

    if (activeEvent !== null && global.runDisasterTick) {
        global.runDisasterTick(server, secondTick, activeEvent, eventDuration)
    }
})

function triggerDisaster(server, type) {
    activeEvent = type
    eventDuration = EVENT_SECONDS

    const titles = {
        meteor: ['☄ МЕТЕОРИТНЫЙ ДОЖДЬ', 'Прячься под землю!', 'red'],
        volcano: ['🌋 ВУЛКАНОВЫЙ ДОЖДЬ', 'Извержение лавы и огня!', 'gold'],
        acid: ['🧪 КИСЛОТНЫЙ ДОЖДЬ', 'Срочно под крышу!', 'green'],
        link: ['🔗 СВЯЗЬ ИГРОКОВ', 'Обмен местами и магнит!', 'light_purple'],
        gravity: ['🌀 СБОЙ ГРАВИТАЦИИ', 'Держись за потолок!', 'aqua'],
        tnt: ['💣 ДИНАМИТНЫЙ ШТОРМ', 'С неба падает ТНТ!', 'dark_red'],
        freeze: ['❄ ЛЕДНИКОВЫЙ ПЕРИОД', 'Всё замерзает! Двигайся!', 'aqua'],
        anvils: ['🔨 НАКОВАЛЬНЕВЫЙ ГРАД', 'Береги голову!', 'gray'],
        blind: ['🌑 СОЛНЕЧНОЕ ЗАТМЕНИЕ', 'Тьма и фантомы!', 'dark_purple'],
        quake: ['🌋 ЗЕМЛЕТРЯСЕНИЕ', 'Земля уходит из-под ног!', 'gold']
    }

    const t = titles[type] || ['🔥 КАТАСТРОФА', 'Выживай!', 'red']
    if (type === 'acid' || type === 'freeze') server.runCommandSilent('weather rain 700')
    if (type === 'blind') server.runCommandSilent('time set midnight')

    server.runCommandSilent(`title @a title {"text":"${t[0]}","color":"${t[2]}","bold":true}`)
    server.runCommandSilent(`title @a subtitle {"text":"${t[1]}","color":"white"}`)
    server.runCommandSilent('execute as @a at @s run playsound minecraft:entity.ender_dragon.growl master @s ~ ~ ~ 1 0.8')
}

ServerEvents.commandRegistry(event => {
    const { commands: Commands, arguments: Arguments } = event
    event.register(
        Commands.literal('disaster')
            .requires(s => s.hasPermission(2))
            .then(Commands.argument('type', Arguments.WORD.create(event))
                .executes(ctx => {
                    triggerDisaster(ctx.source.server, Arguments.WORD.getResult(ctx, 'type'))
                    return 1
                })
            )
    )
})
