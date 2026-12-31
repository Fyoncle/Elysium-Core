<div align="center">

<img src="https://cdn.modrinth.com/data/cached_images/d40adbf6cf2abc56c43341e893a47de9250ec4d8.png" alt="Elysium Core Banner" width="90%">

***
This mod is the core mod of [Elysium Days](https://modrinth.com/modpack/elysium-days) modpack for fixing issues with mods, adding compatibility, and more.

Most features can be toggled in the config using [Fzzy Config](https://modrinth.com/mod/fzzy-config).

<a href="https://discord.gg/WFpDr7zY8Z" rel="noopener nofollow ugc">
<img src="https://github.com/Fyoncle/Elysium-Days/blob/main/discord.png?raw=true" alt="Discord Icon"></a>
<a href="https://github.com/Fyoncle/Elysium-Core/issues" rel="noopener nofollow ugc">
<img src="https://github.com/Fyoncle/Elysium-Days/blob/main/github.png?raw=true" alt="GitHub"></a>

</div>

### Required Dependencies:
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Fzzy Config](https://modrinth.com/mod/fzzy-config)

### Optional Dependencies:
Everything else is optional and only gets registered conditionally. Full list of changes below.

***

<details>
<summary>List of Changes</summary>

### Features & Aesthetics

| Area | What it adds |
|---|---|
| Main Menu | Elysium Days logo, Wiki and Discord buttons, Kinetic Hosting button, and a new panorama. |
| Taskbar / Window | Elysium Days icon on the taskbar. |
| Startup Screens | A RAM warning screen and a welcome screen. |
| Create World Screen | A rearranged layout, hidden world versions, better colors, better readability, plus prettier banners for [Modern World Creation](https://modrinth.com/mod/modern-world-creation). |
| Inventory | A configurable position for the recipe book. |
| GUI Layout | Centers most GUIs at GUI Scale 2 and 3. |
| Outlines | A selection outline when looking at entities (armor stands, item frames, paintings, end crystals and cushions). |
| Flowers | Torchflowers and Eye Blossoms now actually cast light. |
| Hurt Overlay | Worn heads now show the flashing hurt overlay too. |

### Compatibility & Fixes

| Mod(s) | Type | What it does |
|---|---|---|
| [Fabric API](https://github.com/FabricMC/fabric-api/issues/3656) | Fix | Prevents unnecessary resource reloads when leaving the resource pack screen without changing the selected packs or their order. |
| [EMI](https://modrinth.com/mod/emi) | Compat | Adds EMI configuration tweaks for the modpack. |
| [Exposure](https://modrinth.com/mod/exposure) | Compatibility | Adds support for Better Archeology brushes in photograph aging and displays the recipe in EMI. |
| [Horseman](https://modrinth.com/mod/horseman) | Compatibility | Displays the copper horn crafting recipe in EMI. |
| [Chopper's Delight](https://modrinth.com/mod/choppers-delight) + [EMI](https://modrinth.com/mod/emi) | Compat | Displays decorated cutting board crafting recipes with matching wood types and banner patterns in EMI. |
| [Vanilla Backport](https://modrinth.com/mod/vanillabackport) + [EMI](https://modrinth.com/mod/emi) | Compat | Displays bundle dyeing recipes in EMI. |
| [Supplementaries](https://modrinth.com/mod/supplementaries) + [Vanilla Backport](https://modrinth.com/mod/vanillabackport) + [EMI](https://modrinth.com/mod/emi) | Compat | Displays bundle color removal recipes using soap in EMI. |
| [Field Guide](https://modrinth.com/mod/field-guide) | Compat | Adds Field Guide configuration tweaks (entity blacklist). |
| [End Remastered](https://modrinth.com/mod/endrem) + [The Lost Castle](https://modrinth.com/mod/the-lost-castle) | Compat | Adds custom Eye of Ender warning translations so both mods work together. |
| [End Remastered](https://modrinth.com/mod/endrem) + [Datapatched](https://modrinth.com/mod/datapatched) | Feature | Adds 2 loot tables for End Remastered eyes, injected through Datapatched. |
| [Ender Dragon Revamp](https://www.curseforge.com/minecraft/texture-packs/ender-dragon-revamp) + [Grindy Elytras](https://modrinth.com/mod/grindy-elytras) | Compat | Makes the Grindy Elytras fragment texture match the Ender Dragon Revamp look. |
| [Ender Dragon Revamp](https://www.curseforge.com/minecraft/texture-packs/ender-dragon-revamp) | Fix | Fixes texture inconsistencies in the resource pack. |
| [Dimensional Tears](https://modrinth.com/mod/dimensional-tears) | Compat / Fix | Adds a warning message. Fixes the bottles still being drinkable regardless of the config, because they extend Honey Bottle. |
| [Rustic Delight](https://modrinth.com/mod/rustic-delight) + [More Delight](https://modrinth.com/mod/more-delight) | Compat | Makes the two Delight addons work together. |
| [Vanilla Backport](https://modrinth.com/mod/vanillabackport) + [Bygone Nether](https://modrinth.com/mod/bygonenether) | Compat | Lets Skeleton Horses and Wither Skeleton Horses use Vanilla Backport's swimming horses feature. |
| [Bygone Nether](https://modrinth.com/mod/bygonenether) + [Superb Steeds](https://modrinth.com/mod/superb-steeds) | Fix | Rebalances Wither Skeleton Horses so they work better with Superb Steeds. |
| [Superb Steeds](https://modrinth.com/mod/superb-steeds) | Fix | Fixes the entity attributes issue [#9](https://github.com/MoriyaShiine/superb-steeds/issues/9). |
| [Sortilege](https://modrinth.com/mod/sortilege) + [You're in Grave Danger](https://modrinth.com/mod/yigd) | Compat | Makes Sortilege's soulbound enchantment work with the grave mod. |
| [Tips](https://modrinth.com/mod/tips) | Feature | Adds 1 secret tip. |
| [Penchant](https://modrinth.com/mod/penchant) + [Reliable Remover](https://modrinth.com/mod/reliable-remover) | Compat | Hides enchantments removed by Reliable Remover from Penchant's enchanting table. |
| [Penchant](https://modrinth.com/mod/penchant) + [ReArm](https://modrinth.com/mod/rearm) | Compat | Makes enchantment tweaks of ReArm work with Penchant's enchanting table |
| [Bookshelf Inspector](https://modrinth.com/mod/bookshelf-inspector) + [Penchant](https://modrinth.com/mod/penchant) | Feature | Implements [#39](https://github.com/lukasabbe/bookshelf-inspector/issues/39), hiding book enchantment levels in favor of [Penchant](https://modrinth.com/mod/penchant). |
| [Enchantment Insights](https://modrinth.com/mod/enchantment-insights) + [Penchant](https://modrinth.com/mod/penchant) | Feature | Implements [#34](https://github.com/Fuzss/enchantment-insights/issues/34), hiding book enchantment levels in favor of [Penchant](https://modrinth.com/mod/penchant). |
| [Held Item Info](https://modrinth.com/mod/held-item-info) | Feature | Implements [#54](https://github.com/A5b84/held-item-info/issues/54), adding a vertical offset while mounted. Also hides book enchantment levels in favor of [Penchant](https://modrinth.com/mod/penchant). |
| [Snow! Real Magic!](https://modrinth.com/mod/snow-real-magic) | Fix | Fixes problems with some of its block tags. |
| [Snow Pig](https://modrinth.com/mod/snowpig-fabric) + [Fresh Animations: Details](https://modrinth.com/resourcepack/fresh-animations-details) | Fix | Fixes Snow Pig's textures when used with Fresh Animations: Details. |
| [Particle Interactions](https://modrinth.com/mod/particle-interactions) | Fix | Fixes issue [#72](https://github.com/Enchanted-Games/block-place-particles/issues/72), as their z-fight mixin is not thread-safe. |
| [Tide 2](https://modrinth.com/mod/tide) | Fix | Fixes issue [#91](https://github.com/Lightning-64/Tide-2/issues/91), the fishing hook culling bug. |
| [Better Mob Models](https://modrinth.com/resourcepack/better-mob-models) + [Darkest Ages Mobs + Fresh Animations](https://www.curseforge.com/minecraft/texture-packs/darkest-ages-mobs-fresh-animations/files/all?page=1&pageSize=20&showAlphaFiles=hide) | Fix | Fixes a JEM issue with the Wither Skull when both packs are used. |
| [Shield Expansion](https://modrinth.com/mod/shield-expansion) + [Guarding](https://modrinth.com/mod/guarding) + [ReArm](https://modrinth.com/mod/rearm) | Fix | Makes Shield Expansion's shields compatible with the enchantments from Guarding and ReArm. |
| [Drodi's Illagers FA](https://modrinth.com/resourcepack/drodis-illagers-fresh-animation) + [Friends & Foes](https://modrinth.com/mod/friends-and-foes) | Fix | Removes the duplicate Iceologer that Drodi's pack adds, and applies Drodi's models and textures to the Friends & Foes Iceologer instead. |
| [World Play Time](https://modrinth.com/mod/world-play-time) | Feature | Adds drop shadow to the world play time text for better readability. |
| [Snowy Spirit](https://modrinth.com/mod/snowy-spirit) + [EMI](https://modrinth.com/mod/emi) | Fix | Fixes an issue where the cookie variants flicker on recipe viewers such as [EMI](https://modrinth.com/mod/emi) |
| [Snowy Spirit](https://modrinth.com/mod/snowy-spirit) + [Punchy!](https://modrinth.com/mod/punchy-fpa) | Fix | Fixes gingerbread cookie variants flickering when held in either hand. |
| [Async Locator Refined](https://modrinth.com/mod/async-locator-refined) | Fix | Fixes issue [#13](https://github.com/alvaro842/AsyncLocator-Refined/issues/13), falling back to default locator if a container was broken with a unloaded map in it. |
| [Subterrous](https://modrinth.com/mod/subterrous) | Tweak | Disables Wolfram ore generation and makes their axolotl variants spawn alongside [More Axolotl Variants](https://modrinth.com/mod/mavm) ones |
| [NiftyCarts](https://modrinth.com/mod/niftycarts) | Compatibility | Adds seed drill support for crops from Farmer's Delight, Rustic Delight and Bountiful Fares. |
| [Punchy!](https://modrinth.com/mod/punchy-fpa) | Compatibility | Adds compatibility for Better Archeology brushes, Supplementaries slingshots and lunch baskets, Farmer's Delight skillets, Horseman and It Takes a Pillage horns, and modded lantern physics. |
| [Farmer's Knives](https://modrinth.com/mod/farmers-knives) | Fix | Fixes knives missing from the creative tab and restores fire resistance for Advanced Netherite knives on Fabric. |
| [Paxi Extra](https://modrinth.com/mod/paxi-extra) | Feature | Hides automatically managed resource packs from the selection screen while keeping them enabled. |
| [SolLib](https://github.com/Lyof429/SolLib) | Fix | Fixes incorrect sign and hanging sign block entity validation, preventing repeated warnings and rendering compatibility issues with Optimised Block Entities. |
| [Streams Reflowing](https://modrinth.com/mod/streams-reflowing) + [Nature's Spirit](https://modrinth.com/mod/natures-spirit) | Compat | Generates pink sand and pink sandstone slab scenery in Drylands and Tropical Shores while preserving regular sandstone slab scenery on other beaches, also removes tropical trees. |
| [Snow! Real Magic!](https://modrinth.com/mod/snow-real-magic) | Compat / Tweak | Adds snow under tree canopies during world generation and snowfall, using SRM's native snowlogging to preserve plants. Inspired by [Snow Under Trees](https://github.com/bl4ckscor3/SnowUnderTrees). |
| [Iceberg](https://modrinth.com/mod/iceberg) + [Item Highlighter](https://modrinth.com/mod/item-highlighter) | Compat | Disables Iceberg's unnecessary tooltip rendering hooks while preserving new-item highlighting, avoiding interference with other tooltip mods. |
| [Ping Wheel](https://modrinth.com/mod/ping-wheel) + [Open Parties and Claims](https://modrinth.com/mod/open-parties-and-claims) | Compat | Restricts pings to the sender, their party members and their Simple Voice Chat group members, preventing public broadcasts. |
| [Vanilla Backport](https://modrinth.com/mod/vanillabackport) | Compat / Fix | Allows floating mounts to swim without riders and prevents involuntary underwater dismounting. |
| [AstroCraft](https://modrinth.com/mod/astrocraft) | Compat | Preserves biome-dependent sky coloring while retaining AstroCraft's celestial rendering. |
| [Refield](https://modrinth.com/mod/refield) + [More Banner Features](https://modrinth.com/mod/more-banner-features) | Compat | Removes the misleading maximum banner layers tooltip when Refield is installed. |
| [Classic Farlands](https://modrinth.com/mod/classic-farlands) + [C2ME](https://modrinth.com/mod/c2me-fabric) | Compat | Fixes Far Lands generation at custom distances while retaining C2ME's Java Perlin optimizations for normal terrain. |
| [Simple Voice Chat](https://modrinth.com/mod/simple-voice-chat) | Tweak | Disables voice chat in private singleplayer worlds while preserving LAN and multiplayer functionality. |
| [LAN Server Properties](https://github.com/rikka0w0/LanServerProperties) | Tweak | Replaces Player Reporting with an Edit LAN button while hosting a LAN world, instead of adding a separate icon. |
| [CIT Resewn](https://modrinth.com/mod/cit-resewn) | Optimization | Optimizes potion texture condition checks by avoiding unnecessary NBT conversion and JSON parsing. |
| [EMI](https://modrinth.com/mod/emi) | Optimization | Enables cached item rendering for potions and tipped arrows to reduce recipe viewer FPS drops. |
| Several Mods | Fix | Fixes many mods not properly utilizing tags |

</details>
<div align="center">

***

### Special Thanks

<img src="https://github.com/Fyoncle/Elysium-Days/blob/main/heart.png?raw=true" alt="Heart">

</div>

[Lancet-crow](https://github.com/Lancet-crow) and [Shizotoaster](https://github.com/shizotoaster) for their contributions while making this mod, without them it wouldn't be possible.

[Vixel](https://modrinth.com/user/Vixel) for letting me use his pixel arts in this mod! His pixel art is used with permission and remains licensed under CC BY-NC-SA 4.0.

[Snow Pig](https://modrinth.com/mod/snowpig-fabric) for their LGPL-3.0-only textures, modified here under the same license for compatibility with [Fresh Animations: Details](https://modrinth.com/resourcepack/fresh-animations-details).

And credits to these mods for the ideas behind some features, all reimplemented from scratch in this mod:

- [Entity Selection Outlines](https://modrinth.com/mod/entity-outlines)
- [Heads Hurt Too!](https://modrinth.com/mod/heads-hurt-too)
- [Glowing Torchflower](https://modrinth.com/mod/glowing-torchflower) and [Glowing Eyeblossom](https://modrinth.com/mod/glowing-eyeblossom)
- [Snow Under Trees](https://github.com/bl4ckscor3/SnowUnderTrees)

***

### License
Code is licensed under LGPL-3.0-only, except Vixel's pixel art (used with permission, CC BY-NC-SA 4.0) and Crydigo's Elytra textures (modified and used with permission, ARR).

***

[![Kinetic Hosting](https://raw.githubusercontent.com/Fyoncle/Elysium-Days/main/kinetic_banner.png)](https://www.kinetichosting.com/modpacks/elysium-days/order)