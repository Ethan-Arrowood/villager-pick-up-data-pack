# The egg starts locked: no entity_data, so it can't spawn anything. guard/check unlocks it.
$item replace entity @s weapon.mainhand with minecraft:villager_spawn_egg[!minecraft:entity_data,minecraft:max_stack_size=1,minecraft:item_name=$(name),minecraft:lore=$(lore),minecraft:custom_data={villager_pickup:{egg:1b,villager:$(villager)}}]
