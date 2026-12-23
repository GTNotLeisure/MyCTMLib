# MyCTMLib

Connected textures and JSON models for Minecraft 1.7.10.

## JSON models

Edit `pack.mcmeta` at the root of an active resource pack using UTF-8. For an existing pack, merge the `myctmlib` section into its metadata.

```json
{
  "pack": {
    "pack_format": 1,
    "description": "MyCTMLib model settings"
  },
  "myctmlib": {
    "enableMinecraftJsonModels": {
      "redstone_torch": true,
      "repeater": true,
      "comparator": true
    },
    "enableProjectRedJsonModels": true,
    "enableBeeJsonModels": true,
    "enableBeeGuiJsonModels": true,
    "enableKubaTechJsonModels": {
      "mega_industrial_apiary": true
    },
    "enableAe2JsonModels": {
      "drive": true,
      "chest": true,
      "wireless_access_point": true,
      "charger": true,
      "inscriber": true,
      "advanced_inscriber": true,
      "molecular_assembler": true,
      "tiny_tnt": true,
      "crank": true,
      "quartz_fixture": true,
      "sky_chest": true,
      "smooth_sky_chest": true,
      "meteorite_compass": true,
      "matter_cannon": true,
      "network_tool": true,
      "advanced_network_tool": true,
      "color_applicator": true
    },
    "enableBotaniaJsonModels": {
      "runic_altar": true,
      "apothecary": true,
      "mana_distributor": true,
      "brewery": true,
      "corporea_index": true,
      "life_imbuer": true,
      "eye_of_the_ancients": true,
      "corporea_crystal_cube": true,
      "hovering_hourglass": true,
      "livingwood_avatar": true,
      "mana_blaster": true,
      "mana_spreader": true,
      "redstone_spreader": true,
      "elven_spreader": true,
      "gaia_spreader": true,
      "mana_pool": true,
      "pump": true,
      "mana_pylon": true,
      "gaia_pylon": true,
      "natura_pylon": true
    },
    "enableAutomagyJsonModels": {
      "redstone_inversion_torch": true
    },
    "enableGCJsonModels": {
      "rocket_tier_1": true,
      "rocket_tier_2": true,
      "rocket_tier_3": true,
      "rocket_tier_4": true,
      "nasa_workbench": true
    },
    "enableForestryJsonModels": {
      "bottler": true,
      "carpenter": true,
      "centrifuge": true,
      "fermenter": true,
      "moistener": true,
      "squeezer": true,
      "still": true,
      "escritoire": true
    }
  }
}
```

- Set each model switch to `true` or `false`. Models default to disabled when no active pack enables them.
- Enable the pack under **Options > Resource Packs**, then press **F3 + T** to apply changes.
- Higher-priority packs override individual switches. An omitted switch can inherit a lower-priority value; use `false` to explicitly disable it. Server packs have the highest priority.
- Models will fall back to their original rendering if loading fails.

### Bee models

Each switch defaults to `false` independently. Existing packs that want GUI bees must add `enableBeeGuiJsonModels`.

| Switch | Scope |
| --- | --- |
| `enableBeeJsonModels` | Actual bee items in inventories, hands, frames and the world |
| `enableBeeGuiJsonModels` | Empty slots, filters, hints, buttons, the Beealyzer fertility icon, the Binnie Field Kit bee background and the OpenComputers beekeeper upgrade icon |
| `enableKubaTechJsonModels.mega_industrial_apiary` | Four flying bees in an active Mega Industrial Apiary |

The Binnie Field Kit shows the bee being analyzed behind the chromosome buttons. Only the bee region of `assets/binniecore/textures/gui/breeding.png` is replaced. Keep the original image for other species and for fallback when the GUI switch is off or the bee model is unavailable.

The Forestry Genome Imprinter draws a drone hint in each empty input and output slot. Both hints use `assets/forestry/textures/gui/imprinter.png.mcmeta`, with coordinates relative to each 16 × 16 slot. Forestry supplies the slot positions. Adding a specimen hides only that slot's hint. The species previews and occupied slots use the regular item renderer.

#### Positioning and coloring a GUI bee

Place a `.png.mcmeta` next to the icon. Keep `enableBeeGuiJsonModels` in `pack.mcmeta` and move any old `beeGuiColors` settings into the drone and queen PNG metadata. Press **F3 + T** to reload. For example, `assets/vendingmachine/textures/gui/icons/bees.png.mcmeta` positions the bee on the left of the 20 × 16 icon.

```json
{
  "myctmlib": {
    "beeRegion": [0, 0, 20, 16],
    "beeCenter": [5, 9.5],
    "beeSize": 10,
    "beeScale": 0.82,
    "beeOutlineColor": "#19D0EC",
    "beeBodyColor": "#FFDC16",
    "beeInFront": true
  }
}
```

| Field in `myctmlib` | Meaning | Default |
| --- | --- | --- |
| `beeRegion` | Reference rectangle in texture pixels, ordered as left, top, width, height | `[0, 0, 16, 16]` |
| `beeCenter` | Center measured from the top left of the texture, with positive Y down | Center of the region |
| `beeSize` | Nominal size in the same pixels | Shorter side of the region |
| `beeScale` | Multiplier applied to the nominal size | `1` |
| `beeOutlineColor`, `beeBodyColor` | RGB colors of the two model layers | Native colors when both are absent |
| `beeColor`, `beeBrightness` | Overall RGB multiplier and brightness, excluding the crown | `"#FFFFFF"`, `1` |
| `beeInFront` | Draw the bee above a layered icon | `false` |


### Bee species textures

Enable `enableBeeJsonModels` for actual items or `enableBeeGuiJsonModels` for species filters. Add a directory under `assets/myctmlib/textures/items/bees/` in a folder or ZIP pack. The active Forestry species selects the directory. A full UID such as `forestry.speciesforest/` takes priority over the short name `forest/`. Use lowercase names. For example, `forest/bee_body.png` replaces only the Forest bee's body.

Each layer uses the most specific available file in the selected directory. For a queen, `queen_body.png` takes priority over `bee_body.png`. Missing layers retain their ordinary textures, UVs and Forestry colors. Valid prefixes are `drone`, `princess`, `queen`, `larvae` and the shared `bee`. Valid suffixes are `_body.png`, `_outline.png` (stripes and legs), `_rim.png` (outer edge) and `_body2.png` (details). Crown faces require `princess_body2.png` or `queen_body2.png` and otherwise keep the original crown.

New directories are enabled by default. Set `enableBeeVariants.forest` to `false` to disable the example. Use the same directory name under `beeVariantColors` for custom color multipliers. Press **F3 + T** after adding or removing files in an active pack. Reloading clears cached models and species lookups, including misses, and rescans the directories.

#### Bundled GregTech variants

These two skins are opt-in. The existing drone, princess, queen and larvae models keep their geometry and flight animation. Generic empty slots and the Infinity Catalyst bee retain their usual appearance.

```json
{
  "myctmlib": {
    "enableBeeJsonModels": true,
    "enableBeeVariants": {
      "cosmic_neutronium": true,
      "infinity": true,
      "cosmic_neutronium_effects": true,
      "infinity_effects": true
    },
    "beeVariantColors": {
      "cosmic_neutronium": { "body": "#FFFFFF", "outline": "#FFFFFF" },
      "infinity": { "body": "#FFFFFF", "outline": "#FFFFFF" }
    }
  }
}
```

## Credit

| Model and Texture Original Repositories | License |
| --- | --- |
| [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) | [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/) |
| [Forestry: CE](https://github.com/thedarkcolour/ForestryCE?tab=readme-ov-file)  | [LGPL 3.0](https://opensource.org/license/lgpl-3-0) |
| [Stellaris](https://github.com/st0x0ef/stellaris) | [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/) |
| [Galacticraft 5](https://github.com/TeamGalacticraft/Galacticraft) | [MIT](https://opensource.org/license/mit) |
| [Botania](https://github.com/VazkiiMods/Botania) | [Botania License](https://github.com/VazkiiMods/Botania?tab=License-1-ov-file) |
