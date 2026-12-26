$data modify storage villager_pickup:temp unlock set value {slot:"$(slot)"}
$data modify storage villager_pickup:temp unlock.villager set from entity @s $(path).components."minecraft:custom_data".villager_pickup.villager
function villager_pickup:guard/set_entity_data with storage villager_pickup:temp unlock
data remove storage villager_pickup:temp unlock
