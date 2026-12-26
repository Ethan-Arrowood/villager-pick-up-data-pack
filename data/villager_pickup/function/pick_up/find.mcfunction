# Tag the first villager whose hitbox contains a point on the player's line of sight.
# The two dx=0 checks overlap only around the current point.
execute as @e[type=minecraft:villager,dx=0] positioned ~-0.99 ~-0.99 ~-0.99 if entity @s[dx=0] run tag @s add villager_pickup.target
execute if entity @e[type=minecraft:villager,tag=villager_pickup.target] run return 1
scoreboard players remove #steps villager_pickup 1
execute if score #steps villager_pickup matches 1.. positioned ^ ^ ^0.1 run function villager_pickup:pick_up/find
