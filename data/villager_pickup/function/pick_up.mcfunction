# Runs as and at a player who sneak + right-clicked a villager.
advancement revoke @s only villager_pickup:pick_up
execute if items entity @s weapon.mainhand * run return fail

# The advancement doesn't say which villager was clicked, so trace the player's view to find it.
tag @e[type=minecraft:villager,tag=villager_pickup.target] remove villager_pickup.target
scoreboard players set #steps villager_pickup 80
execute anchored eyes positioned ^ ^ ^ run function villager_pickup:pick_up/find
execute unless entity @e[type=minecraft:villager,tag=villager_pickup.target] run return fail

execute as @e[type=minecraft:villager,tag=villager_pickup.target,limit=1] run function villager_pickup:pick_up/read
function villager_pickup:pick_up/give with storage villager_pickup:temp args

# Only remove the villager once the egg is in the player's hand.
execute unless items entity @s weapon.mainhand minecraft:villager_spawn_egg[minecraft:custom_data~{villager_pickup:{egg:1b}}] run return fail
execute as @e[type=minecraft:villager,tag=villager_pickup.target,limit=1] at @s run function villager_pickup:pick_up/remove
data remove storage villager_pickup:temp args

# Keep the egg locked briefly, so holding right-click doesn't place it straight away.
scoreboard players set @s villager_pickup 10
playsound minecraft:entity.item.pickup neutral @a ~ ~ ~ 0.6 0.8
