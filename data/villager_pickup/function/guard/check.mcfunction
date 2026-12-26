# Runs as and at a player holding a villager egg.
# Locks the egg while the player looks at a spawner or another villager. Otherwise a click would
# turn the spawner into a villager spawner, or swap the stored villager for a new baby.
scoreboard players set #unsafe villager_pickup 0
execute if score @s villager_pickup matches 1.. run scoreboard players set #unsafe villager_pickup 1
execute if score @s villager_pickup matches 1.. run scoreboard players remove @s villager_pickup 1
scoreboard players set #steps villager_pickup 80
execute if score #unsafe villager_pickup matches 0 anchored eyes positioned ^ ^ ^ run function villager_pickup:guard/look

execute if score #unsafe villager_pickup matches 1 run return run function villager_pickup:guard/lock
execute if items entity @s weapon.mainhand minecraft:villager_spawn_egg[minecraft:custom_data~{villager_pickup:{egg:1b}},!minecraft:entity_data] run function villager_pickup:guard/unlock {slot:"weapon.mainhand",path:"SelectedItem"}
execute if items entity @s weapon.offhand minecraft:villager_spawn_egg[minecraft:custom_data~{villager_pickup:{egg:1b}},!minecraft:entity_data] run function villager_pickup:guard/unlock {slot:"weapon.offhand",path:"equipment.offhand"}
