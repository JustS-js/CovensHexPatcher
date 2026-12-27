# The new core keeps the input core's components (inscribed spell, name).
data remove storage covenshexpatcher:aota core
data modify storage covenshexpatcher:aota core set from entity @n[type=item,distance=..1.5,tag=stellarity.aota.trickster.torment_spell_core_shell] Item.components
summon item ~ ~.1 ~ {Item:{id:"trickster:torment_spell_core",count:1},Tags:["covenshexpatcher.aota.out"]}
execute if data storage covenshexpatcher:aota core run data modify entity @n[type=item,distance=..1.5,tag=covenshexpatcher.aota.out] Item.components set from storage covenshexpatcher:aota core
tag @e[type=item,distance=..1.5,tag=covenshexpatcher.aota.out] remove covenshexpatcher.aota.out
data remove storage covenshexpatcher:aota core
function stellarity:mechanics/altar_of_accursed/crafting/global_effects
