global.runDisasterTick = (server, tick, type, secLeft) => {
    const players = server.players

    if (type === 'link' && players.length > 1) {
        if (tick === 1 && secLeft % 5 === 0) {
            const p1 = players[0], p2 = players[1]
            const x1 = p1.x, y1 = p1.y, z1 = p1.z
            p1.teleportTo(p2.x, p2.y, p2.z)
            p2.teleportTo(x1, y1, z1)
            server.runCommandSilent(`particle minecraft:flash ${x1.toFixed(1)} ${(y1 + 1).toFixed(1)} ${z1.toFixed(1)} 0 0 0 1 1 force`)
            server.runCommandSilent('execute as @a at @s run playsound minecraft:entity.enderman.teleport master @s ~ ~ ~ 1 1.0')
        }
        if (tick % 4 === 0) {
            const p1 = players[0], p2 = players[1]
            const dx = p2.x - p1.x, dy = p2.y - p1.y, dz = p2.z - p1.z
            const dist = Math.sqrt(dx * dx + dy * dy + dz * dz)
            if (dist > 9) {
                p1.setMotion((dx / dist) * 0.28, Math.max(0.15, (dy / dist) * 0.28), (dz / dist) * 0.28)
                p2.setMotion(-(dx / dist) * 0.28, Math.max(0.15, -(dy / dist) * 0.28), -(dz / dist) * 0.28)
                p1.hurtMarked = true; p2.hurtMarked = true
            }
        }
    }

    players.forEach(p => {
        const x = p.x, y = p.y, z = p.z

        if (type === 'meteor') {
            if (tick % 8 === 0) {
                const rx = (x + (Math.random() * 26 - 13)).toFixed(1), rz = (z + (Math.random() * 26 - 13)).toFixed(1), ry = (y + 24).toFixed(1)
                server.runCommandSilent(`summon minecraft:fireball ${rx} ${ry} ${rz} {ExplosionPower:1b,power:[0.0d,-0.28d,0.0d]}`)
                server.runCommandSilent(`particle minecraft:flash ${rx} ${ry} ${rz} 0 0 0 1 1 force`)
            }
            if (tick === 10) server.runCommandSilent(`summon minecraft:lightning_bolt ${(x + (Math.random() * 28 - 14)).toFixed(1)} ${y.toFixed(1)} ${(z + (Math.random() * 28 - 14)).toFixed(1)}`)
        }

        if (type === 'volcano') {
            if (tick % 4 === 0) {
                const rx = Math.floor(x + (Math.random() * 24 - 12)), rz = Math.floor(z + (Math.random() * 24 - 12)), ry = Math.floor(y + 22)
                server.runCommandSilent(`particle minecraft:flash ${rx} ${ry} ${rz} 0 0 0 1 1 force`)
                server.runCommandSilent(`particle minecraft:lava ${rx} ${ry} ${rz} 1.5 1 1.5 0.2 15 force`)
                const bName = Math.random() > 0.75 ? 'minecraft:lava' : 'minecraft:magma_block'
                server.runCommandSilent(`summon minecraft:falling_block ${rx + 0.5} ${ry} ${rz + 0.5} {BlockState:{Name:"${bName}"},Time:1}`)
            }
            if (tick % 6 === 0) server.runCommandSilent(`summon minecraft:small_fireball ${(x + (Math.random() * 20 - 10)).toFixed(1)} ${(y + 20).toFixed(1)} ${(z + (Math.random() * 20 - 10)).toFixed(1)} {power:[0.0d,-0.35d,0.0d]}`)
            if (tick % 10 === 0) server.runCommandSilent(`playsound minecraft:entity.generic.explode master ${p.username} ${x} ${y} ${z} 0.7 0.5`)
        }

        if (type === 'acid') {
            if (tick % 2 === 0) {
                server.runCommandSilent(`particle minecraft:falling_spore_blossom ${x.toFixed(1)} ${(y + 9).toFixed(1)} ${z.toFixed(1)} 10 2 10 0.1 45 force`)
                server.runCommandSilent(`particle minecraft:happy_villager ${x.toFixed(1)} ${(y + 1).toFixed(1)} ${z.toFixed(1)} 8 0.5 8 0.05 18 force`)
            }
            if (tick % 4 === 0) {
                const bx = Math.floor(x + (Math.random() * 14 - 7)), bz = Math.floor(z + (Math.random() * 14 - 7)), by = Math.floor(y + (Math.random() * 4 - 2))
                const id = p.level.getBlock(bx, by, bz).id
                if (id === 'minecraft:grass_block' || id === 'minecraft:short_grass' || id === 'minecraft:grass' || id.includes('leaves')) server.runCommandSilent(`setblock ${bx} ${by} ${bz} minecraft:air`)
            }
            if (tick === 10 && p.level.canSeeSky(p.block.pos.above())) {
                server.runCommandSilent(`damage ${p.username} 1.5 minecraft:magic`)
                server.runCommandSilent(`effect give ${p.username} minecraft:poison 3 0 true`)
                server.runCommandSilent(`playsound minecraft:block.fire.extinguish master ${p.username} ${x} ${y} ${z} 0.9 1.6`)
            }
        }

        if (type === 'gravity' && tick === 1) {
            if (secLeft % 6 === 0) {
                p.setMotion(0, 1.35, 0); p.hurtMarked = true
                server.runCommandSilent(`effect give ${p.username} minecraft:slow_falling 3 0 true`)
            } else if (secLeft % 6 === 3) {
                p.setMotion(0, -1.6, 0); p.hurtMarked = true
            }
        }

        if (type === 'tnt' && tick % 12 === 0) {
            const rx = (x + (Math.random() * 22 - 11)).toFixed(1), rz = (z + (Math.random() * 22 - 11)).toFixed(1), ry = (y + 20).toFixed(1)
            server.runCommandSilent(`particle minecraft:flash ${rx} ${ry} ${rz} 0 0 0 1 1 force`)
            server.runCommandSilent(`summon minecraft:tnt ${rx} ${ry} ${rz} {Fuse:45b}`)
        }

        if (type === 'freeze') {
            if (tick % 2 === 0) server.runCommandSilent(`particle minecraft:snowflake ${x.toFixed(1)} ${(y + 5).toFixed(1)} ${z.toFixed(1)} 8 3 8 0.08 40 force`)
            if (tick % 4 === 0) {
                const bx = Math.floor(x + (Math.random() * 10 - 5)), bz = Math.floor(z + (Math.random() * 10 - 5)), by = Math.floor(y - 1)
                const id = p.level.getBlock(bx, by, bz).id
                if (id === 'minecraft:water') server.runCommandSilent(`setblock ${bx} ${by} ${bz} minecraft:ice`)
                else if (id === 'minecraft:grass_block' || id === 'minecraft:dirt') server.runCommandSilent(`setblock ${bx} ${by} ${bz} minecraft:packed_ice`)
            }
            if (tick === 10) {
                server.runCommandSilent(`effect give ${p.username} minecraft:slowness 3 1 true`)
                server.runCommandSilent(`damage ${p.username} 1.0 minecraft:freeze`)
            }
        }

        if (type === 'anvils' && tick % 7 === 0) {
            const rx = Math.floor(x + (Math.random() * 20 - 10)), rz = Math.floor(z + (Math.random() * 20 - 10)), ry = Math.floor(y + 18)
            server.runCommandSilent(`particle minecraft:flash ${rx} ${ry} ${rz} 0 0 0 1 1 force`)
            server.runCommandSilent(`summon minecraft:falling_block ${rx + 0.5} ${ry} ${rz + 0.5} {BlockState:{Name:"minecraft:anvil"},Time:1,HurtEntities:1b,FallHurtMax:40,FallHurtAmount:4.0}`)
        }

        if (type === 'blind') {
            if (tick === 5) server.runCommandSilent(`effect give ${p.username} minecraft:darkness 4 0 true`)
            if (tick === 10 && secLeft % 6 === 0) {
                const angle = Math.random() * Math.PI * 2
                const mx = (x + Math.cos(angle) * 9).toFixed(1), mz = (z + Math.sin(angle) * 9).toFixed(1)
                server.runCommandSilent(`summon minecraft:phantom ${mx} ${(y + 8).toFixed(1)} ${mz}`)
            }
        }

        if (type === 'quake') {
            // Трясёт только по горизонтали (X и Z), вертикаль (Y = 0) не трогаем, чтобы не подлетать
            if (tick % 4 === 0) {
                p.setMotion((Math.random() - 0.5) * 0.65, 0, (Math.random() - 0.5) * 0.65)
                p.hurtMarked = true
            }
            if (tick % 10 === 0) {
                server.runCommandSilent(`playsound minecraft:entity.warden.sonic_boom master ${p.username} ${x} ${y} ${z} 0.45 0.5`)
            }
            // Подбрасываем блоки земли/камня вокруг в воздух с разлётом в стороны
            if (tick % 2 === 0) {
                const bx = Math.floor(x + (Math.random() * 14 - 7)), bz = Math.floor(z + (Math.random() * 14 - 7)), by = Math.floor(y - 1)
                const id = p.level.getBlock(bx, by, bz).id
                if (id !== 'minecraft:air' && id !== 'minecraft:cave_air' && id !== 'minecraft:bedrock' && id !== 'minecraft:water' && id !== 'minecraft:lava') {
                    const mx = ((Math.random() - 0.5) * 0.6).toFixed(2)
                    const my = (0.55 + Math.random() * 0.45).toFixed(2)
                    const mz = ((Math.random() - 0.5) * 0.6).toFixed(2)
                    server.runCommandSilent(`setblock ${bx} ${by} ${bz} minecraft:air`)
                    server.runCommandSilent(`summon minecraft:falling_block ${bx + 0.5} ${by + 1.1} ${bz + 0.5} {BlockState:{Name:"${id}"},Time:1,Motion:[${mx}d,${my}d,${mz}d]}`)
                }
            }
        }
    })
}
