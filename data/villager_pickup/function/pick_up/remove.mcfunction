# Runs as and at the villager. The egg already holds its equipment, so don't let it drop too.
item replace entity @s armor.head with minecraft:air
item replace entity @s armor.chest with minecraft:air
item replace entity @s armor.legs with minecraft:air
item replace entity @s armor.feet with minecraft:air
item replace entity @s weapon.mainhand with minecraft:air
item replace entity @s weapon.offhand with minecraft:air
execute if data entity @s leash run summon minecraft:item ~ ~ ~ {Item:{id:"minecraft:lead",count:1}}
particle minecraft:poof ~ ~1 ~ 0.2 0.4 0.2 0.02 10
ride @s dismount

# Killing it (rather than discarding it) frees its bed and workstation for other villagers.
# Do it far below the world so nobody sees or hears it.
tp @s ~ -10000 ~
kill @s
