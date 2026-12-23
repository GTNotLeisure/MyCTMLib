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
- `enableKubaTechJsonModels.mega_industrial_apiary` enables four flying bees inside an active KubaTech Mega Industrial Apiary. It defaults to `false` and works independently of `enableBeeJsonModels`.

Bee slot colors can be supplied by the same `pack.mcmeta`. The `light` and `dark` objects are selected from the slot texture brightness, so resource packs can keep separate colors for bright and dark UI themes.

```json
{
  "myctmlib": {
    "enableBeeJsonModels": true,
    "beeGuiColors": {
      "light": {
        "drone_slot": "#C7C7C7",
        "queen_slot": "#C7C7C7"
      },
      "dark": {
        "drone_slot": "#686868",
        "queen_slot": "#686868"
      }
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
