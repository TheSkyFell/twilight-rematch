# Twilight Rematch

Fight The Twilight Forest's bosses again.

Twilight Forest bosses spawn once, from a spawner in their lair. When one dies, its lair is marked as conquered and
the boss is gone for good. This mod adds a **Rematch Sigil**: use it on any block inside a lair whose boss is dead, and
the boss's spawner comes back where the boss first appeared. The lair stops counting as conquered (its mark on the
magic map goes away) until the boss is beaten again.

## How it works

- When a Twilight Forest boss dies, the mod records where it came from (its spawner's position).
- A Rematch Sigil used inside that lair puts the spawner back at that spot. If the boss died before this mod was
  installed, there is no record yet, so the spawner goes on the face of the block you used the sigil on.
- The sigil does nothing, and isn't used up, if the boss is still alive in its lair, if its spawner is already back,
  or if something is in the way.
- Works for the Naga, the Twilight Lich, the Minoshroom, the Hydra, the Knight Phantoms, the Ur-Ghast, the Alpha Yeti
  and the Snow Queen.

## Recipes

- **Create:** sequenced assembly on a Magic Map Focus: deploy a naga scale, torchberries and a raven feather, then press.
- **Botania:** Runic Altar with a Magic Map Focus, a naga scale, torchberries, a raven feather, a Rune of Spring and a
  mana pearl (8,000 mana).
- **Neither installed:** a crafting table recipe with the same Twilight Forest items.

## For pack makers

Which bosses can be brought back is data: `data/<namespace>/rematch_bosses/<name>.json`

```json
{"entity": "twilightforest:naga", "spawner": "twilightforest:naga_boss_spawner", "structure": "twilightforest:naga_courtyard"}
```

The entity must be a Twilight Forest-style boss with a home point (`getRestrictionPoint`), and the structure one whose
start has a conquered flag (`isConquered` / `setConquered`). Entries for mods that aren't installed are ignored.
The recipes are ordinary data files and can be replaced with a data pack.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1
- The Twilight Forest 4.8 or newer

No compile-time dependency on The Twilight Forest: the mod reaches its bosses and lairs through their public methods.

## Licence

MIT. Made for the Create: Mint & Machine modpack.

This mod was made with the help of an AI assistant (Claude) and tested on a dedicated server.
