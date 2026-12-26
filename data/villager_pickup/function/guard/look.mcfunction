execute if block ~ ~ ~ #villager_pickup:spawners run return run scoreboard players set #unsafe villager_pickup 1
execute as @e[type=minecraft:villager,dx=0] positioned ~-0.99 ~-0.99 ~-0.99 if entity @s[dx=0] run scoreboard players set #unsafe villager_pickup 1
execute if score #unsafe villager_pickup matches 1 run return 1
scoreboard players remove #steps villager_pickup 1
execute if score #steps villager_pickup matches 1.. positioned ^ ^ ^0.1 run function villager_pickup:guard/look
