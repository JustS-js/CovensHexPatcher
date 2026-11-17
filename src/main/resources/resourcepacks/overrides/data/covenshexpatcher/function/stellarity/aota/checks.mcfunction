# Coven's Hex: extra Altar of the Accursed recipes (called by Stellarity through #stellarity:aota_extra_recipes).
# Runs as the altar marker, at the altar. stellarity.misc = number of item stacks on the altar;
# every stack is tagged stellarity.aota.<namespace>.<id> and has its size in stellarity.aota.count.

# Ominous Spell Core: Spell Core + 4 Diamond Vapour (Enchanted) + 2 Enderite Shards
execute if score @s stellarity.misc matches 3 if entity @e[type=item,distance=..1.5,tag=stellarity.aota.trickster.spell_core,scores={stellarity.aota.count=1}] if entity @e[type=item,distance=..1.5,tag=stellarity.aota.enchanted.diamond_vapour,scores={stellarity.aota.count=4}] if entity @e[type=item,distance=..1.5,tag=stellarity.aota.stellarity.enderite_shard,scores={stellarity.aota.count=2}] run function covenshexpatcher:stellarity/aota/ominous_spell_core

# Torment Spell Core: Torment Spell Core Shell + Soul of the World (Enchanted) + 4 Enderite Shards
execute if score @s stellarity.misc matches 3 if entity @e[type=item,distance=..1.5,tag=stellarity.aota.trickster.inactive_spawner_spell_core,scores={stellarity.aota.count=1}] if entity @e[type=item,distance=..1.5,tag=stellarity.aota.enchanted.soul_of_the_world,scores={stellarity.aota.count=1}] if entity @e[type=item,distance=..1.5,tag=stellarity.aota.stellarity.enderite_shard,scores={stellarity.aota.count=4}] run function covenshexpatcher:stellarity/aota/torment_spell_core
