# Runs as the villager. Builds the arguments for pick_up/give.
tag @s remove villager_pickup.target
data remove storage villager_pickup:temp args
data modify storage villager_pickup:temp args.villager set from entity @s
tag @s add villager_pickup.target
data modify storage villager_pickup:temp args.villager.id set value "minecraft:villager"

# Tied to the old location or to other entities. Brain holds the bed, workstation, and meeting point.
data remove storage villager_pickup:temp args.villager.UUID
data remove storage villager_pickup:temp args.villager.Pos
data remove storage villager_pickup:temp args.villager.Motion
data remove storage villager_pickup:temp args.villager.Rotation
data remove storage villager_pickup:temp args.villager.Brain
data remove storage villager_pickup:temp args.villager.Passengers
data remove storage villager_pickup:temp args.villager.leash
data remove storage villager_pickup:temp args.villager.home_pos
data remove storage villager_pickup:temp args.villager.home_radius
data remove storage villager_pickup:temp args.villager.fall_distance
data remove storage villager_pickup:temp args.villager.last_hurt_by_mob
data remove storage villager_pickup:temp args.villager.last_hurt_by_player

# The click opened the trade window, which adds this player's discount to every offer.
# Gossip keeps the discount itself. Without this, it would stack on each pickup.
data remove storage villager_pickup:temp args.villager.Offers.Recipes[].specialPrice

# The game copies an egg's custom_data to the villager. Drop it, or eggs would nest.
data remove storage villager_pickup:temp args.villager.data.villager_pickup

# Item name: the villager's custom name, or its profession.
data modify storage villager_pickup:temp args.name set value {text:"",extra:[]}
data modify storage villager_pickup:temp args.profession set string storage villager_pickup:temp args.villager.VillagerData.profession 10
execute if data storage villager_pickup:temp args.villager.CustomName run data modify storage villager_pickup:temp args.name.extra append from storage villager_pickup:temp args.villager.CustomName
execute unless data storage villager_pickup:temp args.villager.CustomName run function villager_pickup:pick_up/profession_name with storage villager_pickup:temp args

# Lore: trade level, or "Baby".
data modify storage villager_pickup:temp args.lore set value []
data modify storage villager_pickup:temp args.level set from storage villager_pickup:temp args.villager.VillagerData.level
execute unless data storage villager_pickup:temp args{profession:"none"} unless data storage villager_pickup:temp args{profession:"nitwit"} run function villager_pickup:pick_up/level_lore with storage villager_pickup:temp args
execute store result score #age villager_pickup run data get storage villager_pickup:temp args.villager.Age
execute if score #age villager_pickup matches ..-1 run data modify storage villager_pickup:temp args.lore append value {text:"Baby",color:"gray",italic:false}
