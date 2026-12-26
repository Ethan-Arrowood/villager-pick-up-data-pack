execute as @a if items entity @s weapon.* minecraft:villager_spawn_egg[minecraft:custom_data~{villager_pickup:{egg:1b}}] at @s run function villager_pickup:guard/check
