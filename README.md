# Tabac & Co

*A semi-realistic tobacco and alcohol production mod for Minecraft 1.21.1 (NeoForge).*

| | |
| --- | --- |
| Mod id | `tobacco` |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.x (Java 21) |
| Required | [GeckoLib](https://modrinth.com/mod/geckolib) 4.9+ |
| Optional | JEI, Jade, Curios, Patchouli, Farmer's Delight, Serene Seasons |
| Languages | French (reference), English, German |
| Author | rere232 |

Tabac & Co adds two complete production chains, from the seed to the finished product:

- **Tobacco**: 7 varieties, curing, fermentation, 30 products in 9 families, nicotine, dependency, lung health and quitting.
- **Alcohol**: 7 new crops, brewing, winemaking, distillation with a cut mini-game, barrel aging, 38 drinks and cocktails, blood alcohol, hangovers and liver health.

Every product gives a real bonus, but the long-term cost (dependency, lungs, liver) is just as real. The question is always *is the bonus worth the price?* You can always quit, and quitting is rewarded.

> **Warning screen.** The mod shows a warning on first launch. It contains no real brands and no incentive messaging. It is meant for adult players, RP servers and technical survival.

![All tobacco products](docs/images/showcase_products.png)

![All drinks](docs/images/showcase_drinks.png)

---

## Table of contents

1. [Installation](#installation)
2. [Getting started](#getting-started)
3. [Tobacco branch](#tobacco-branch)
4. [Alcohol branch](#alcohol-branch)
5. [Quality](#quality)
6. [Machines and energy](#machines-and-energy)
7. [Player systems: nicotine, alcohol, health](#player-systems)
8. [Custom effects](#custom-effects)
9. [World: villagers, structures, loot, mobs](#world)
10. [Progression, quest book and advancements](#progression-and-advancements)
11. [Client: HUD and rendering](#client)
12. [Configuration](#configuration)
13. [Commands and game rules](#commands-and-game-rules)
14. [Mod compatibility](#mod-compatibility)
15. [Datapacks and modpacks](#datapacks-and-modpacks)
16. [Development](#development)
17. [Differences from the design document](#differences-from-the-design-document)

---

## Installation

1. Install NeoForge for Minecraft 1.21.1.
2. Put `tobacco-<version>.jar` and GeckoLib 4.9+ in your `mods` folder.
3. Optionally add JEI (to see every recipe), Jade, Curios and Patchouli.

The mod must be installed on both the server and the clients.

---

## Getting started

1. **Find seeds.** Break tall grass in savannas and jungles (2% chance), or look for wild tobacco, village chests, the wandering trader, or the Tobacco Planter villager.
2. **Plant** them on farmland with light ≥ 9. A crop has 8 growth stages; Virginia takes about 1.5 in-game days.
3. **Harvest** green leaves and craft a **Drying Rack**. Put 4 leaves on it and leave it in the sun for one day. Rain on an open-air rack makes leaves moldy.
4. Craft a **Rolling Table** and **Rolling Paper** (from sugar cane), then roll your first cigarette.
5. Light it with **Matches** or a **Lighter**, then hold right-click to smoke. A nicotine gauge appears next to the hunger bar.

For alcohol: find wild barley, hops or grapevines, then craft a **Screw Press**, a **Wooden Fermentation Vat** and some **Yeast** (brown mushroom + sugar + water). Mead and cider are the first drinks.

The in-game guide **"Almanach du planteur"** (Patchouli) explains every step, one chapter per tier.

You also get a **Quest Book** the first time you join. It turns all of this into a list of goals with rewards; see [Quest book](#quest-book).

### Your first recipes

| Tobacco | |
| --- | --- |
| ![Drying Rack recipe](docs/images/craft_drying_rack.png) | ![Rolling Table recipe](docs/images/craft_rolling_table.png) |
| ![Rolling Paper recipe](docs/images/craft_rolling_paper.png) | ![Matches recipe](docs/images/craft_matches.png) |

| Alcohol | |
| --- | --- |
| ![Screw Press recipe](docs/images/craft_screw_press.png) | ![Wooden Fermentation Vat recipe](docs/images/craft_wooden_vat.png) |
| ![Pot Still recipe](docs/images/craft_pot_still.png) | ![Yeast in the germinator](docs/images/recipe_yeast.png) |

| Quest book | |
| --- | --- |
| ![Quest Book recipe](docs/images/craft_quest_book.png) | Any seed works (`#c:seeds`). |

---

## Tobacco branch

### Varieties

| Variety | Native biome | Main use | Special |
| --- | --- | --- | --- |
| Virginia | Plains, savanna | Cigarettes | Fast growing, starter variety |
| Burley | Forests | Unfiltered cigarettes, chew | +20% nicotine |
| Oriental | Desert, badlands | Pipe tobacco, hookah | Grows without nearby water |
| Criollo | Jungle | Cigars | Grows 1.5× slower, +1 quality |
| Rustica | Taiga | Snuff, snus | Cold resistant, +50% nicotine |
| Crimson | Nether (crimson nylium) | Rare products | Only grows in the Nether |
| Chorus | End (end stone) | Rare products | Grows near chorus plants |

**Farming rules**
- In cold biomes crops grow half as fast, and snow kills unprotected plants (Rustica excepted).
- **Topping:** right-click a stage-6 plant with shears to get +1 leaf and a chance at +1 quality.
- **Harvest:** 1–3 green leaves, 0–2 seeds and a tobacco stalk. Stalks are generator fuel.

**Genetics.** Every seed carries three grades from 1 to 5: **yield**, **nicotine** and **aroma**. Read them with the **Magnifier** or with Jade.
- Each child seed has a 10% chance per grade to drift by one step.
- Two different varieties planted side by side have a 5% chance to give a **hybrid** seed, which takes the best grade of each parent.

### Processing chain

```
green leaf ──drying rack (1 day) / drying shed──▶ dried leaf
dried leaf ──fermentation barrel (3 days, hot & humid biomes are better)──▶ fermented leaf
fermented leaf ──chopper──▶ chopped tobacco      (cigarettes, pipe tobacco, cigars)
fermented leaf ──mortar──▶ tobacco powder        (snuff, snus)
tobacco ──extraction still──▶ liquid nicotine    (nicopods, e-liquid, patches, gums)
```

![From green leaf to rolled cigarette](docs/images/chain_tobacco.png)

**Recipe examples**

| | |
| --- | --- |
| ![Fermented leaves in the fermentation barrel](docs/images/recipe_fermented_leaves.png) | ![Chopped tobacco in the chopper](docs/images/recipe_chopped_tobacco.png) |
| ![Rolled cigarette at the rolling table](docs/images/recipe_rolled_cigarette.png) | ![Bidi at the rolling table](docs/images/recipe_bidi.png) |
| ![Factory cigarettes in the cigarette machine](docs/images/recipe_factory_cigarettes.png) | ![Nicopods in the filler](docs/images/recipe_nicopod_8mg.png) |

### Other ingredients

| Ingredient | How to get it | Used for |
| --- | --- | --- |
| Mint | Wild plant of humid biomes, can be farmed | Menthol products, molasses, mint tea |
| Salt | Salt pan: water evaporating in the sun | Snus |
| Molasses | Sugar cane + honey in the flavor infuser | Hookah |
| Hookah charcoal | Compressed charcoal | Hookah |
| Glycerin | Candle + slime ball | E-liquid, nicopods |
| Cellulose | Paper + bone meal | Snus pouches, nicopods |
| Liquid nicotine | Extraction still | Nicopods, vape, patches, gums |

### Products (quality C values)

| Product | Family | Tier | Bonus | Duration | Nicotine | Harm | Notes |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Rolled cigarette | Cigarette | T1 | Haste I | 60 s | +8 | −2 | Goes out in the rain |
| Bidi | Cigarette | T1 | Speed I | 40 s | +7 | −3 | Rolled in a jungle leaf, cheap |
| Unfiltered cigarette | Cigarette | T2 | Haste II | 60 s | +14 | −4 | The most harmful product |
| Factory cigarette | Cigarette | T3 | Haste I + Speed I | 90 s | +10 | −2 | Packs of 20 |
| Menthol cigarette | Cigarette | T3 | Haste I + max air +15% | 90 s | +10 | −2 | Needs mint |
| Slim cigarette | Cigarette | T3 | Haste I | 45 s | +6 | −1 | Little smoke, discreet |
| Cigarillo | Cigar | T2 | Strength I | 120 s | +12 | −3 | |
| Classic cigar | Cigar | T2 | Resistance I + Concentration I | 5 min | +15 | −3 | Needs a cigar cutter (−30% duration without) |
| Luxury cigar | Cigar | T5 | Resistance I + Concentration II + Luck | 8 min | +18 | −3 | Unaged cigar + 3 days in a humidor |
| Vintage cigar | Cigar | T5 | Luxury + Regeneration I | 10 min | +18 | −2 | Quality-S luxury cigar + 20 humidor days |
| Chorus cigar | Rare | T5 | Slow Falling + Concentration II | 4 min | +15 | −3 | End tobacco |
| Crimson cigarette | Rare | T5 | Fire Resistance + Haste II | 60 s | +16 | −5 | Nether tobacco; can ignite nearby blocks |
| Bamboo / wooden / meerschaum pipe | Pipe | T1–T3 | Calm I–II (+ Concentration) | 3–5 min | +10 | −2 to −1 | Durability 64 / 200 / 500 fillings |
| Flavoured pipe tobacco (honey, berry, cocoa, apple) | Pipe | T3 | Extra bonus per flavour | — | — | — | Loaded into a pipe |
| Hookah (block) | Hookah | T3 | Regeneration I to players within 4 blocks | 10 min per bowl | +6 / puff | −1 / puff | Up to 4 hoses, multiplayer |
| Molasses (apple, mint, watermelon, glow berry, chorus) | Hookah | T3 | Saturation / Night Vision / Slow Falling… | — | — | — | Loaded into the bowl |
| Loose snus / portion snus | Snus | T3 | Haste I (+ Concentration I) | 2–3 min | +10 / +12 | 0 | Smokeless, works underwater |
| Nicopod 4 / 8 / 16 mg | Pouch | T4 | Concentration I / II / III | 2–4 min | +6 / +12 / +20 | 0 | Tobacco-free; 16 mg builds dependency fastest |
| Snuff / menthol snuff | Snuff | T1 / T3 | Clarity (+ powder-snow immunity) | 30–60 s | +6 | 0 | Loud random sneeze |
| Chewing tobacco | Chew | T1 | Strength I | 90 s | +10 | 0 | You spit; villagers back away |
| E-cigarette | Vape | T4 | Haste I | per puff | +4 / puff | −0.5 | 50 puffs per refill, battery recharged on the charger |
| Disposable puff | Vape | T4 | Haste I | per puff | +4 / puff | −0.5 | 30 puffs, leaves recyclable waste |
| Nicotine patch | Quit aid | T4 | Removes withdrawal | 1 day | +2 / min | 0 | |
| Nicotine gum | Quit aid | T4 | Reduces withdrawal | 5 min | +5 | 0 | |

### Accessories

| Accessory | Role |
| --- | --- |
| Matches | Light any smoked product; one use, can fail in the rain |
| Lighter | 64 lights, refilled with a fire charge |
| Rolling paper / Filter | Required for cigarettes; a filter gives −1 harm |
| Cigar cutter (and golden version) | Opens a cigar properly |
| Cigarette holder (and golden version) | Worn: −20% harm |
| Cigarette case / cigar case / snuff box / snus box | Portable storage (20 cigarettes, 5 cigars, 10 pinches, 20 portions) |
| Ashtray (block) | Collects ash and butts and prevents fires. Ash is a weak fertilizer |
| Bee smoker | Calms bees without nicotine |
| E-liquid refill / vape charger | Refill and recharge the e-cigarette |
| Magnifier | Reads seed grades |
| Withdrawal notebook | Shows stage, quitting counter and lung health (sold by clerics) |

---

## Alcohol branch

### Crops

| Crop | Grows on | Used for | Notes |
| --- | --- | --- | --- |
| Barley | Farmland | Malt: beers, whisky | Cold resistant |
| Hops | Climbs a trellis | Beers | Harvest with shears; regrows |
| Red / white grapes | Trellis | Wines, marc | Likes sun; one harvest per season with Serene Seasons |
| Rice | Farmland under 1 block of water | Sake | Paddy field |
| Agave | Sand | Tequila | 4 days to grow; harvest the heart |
| Juniper | Grass (wild bush) | Gin | Berries are picked |
| Wormwood, anise | Farmland | Absinthe, pastis | Aromatic plants |

Cherries drop from cherry leaves (2%). Wild barley, hops, grapevine, wormwood and anise generate in the world.

### Intermediate ingredients

- **Malt**: barley sprouted in the germinator, then dried on the drying rack. Smelt it for **roasted malt**.
- **Yeast**: brown mushroom + sugar + water. One yeast gives 3.
- **Wort**: comes from the press or the brew kettle.
- **Marc and spent grain**: by-products. Marc makes marc brandy; spent grain feeds and breeds cows and pigs.
- **Cork, sparkling water**: from the bottler. Mash and wash are intermediate steps.

### Drinks

38 alcoholic drinks in 8 families, plus 7 soft drinks:

| Family | Drinks |
| --- | --- |
| Fermented | Mead, cider, berry wine, sake |
| Beer | Blonde, wheat, amber, stout, IPA, Nether beer |
| Wine | Red, white, rosé, sparkling, mulled wine, Grand Cru |
| Spirits | Vodka, whisky, aged single malt, white rum, aged rum, gin, tequila, absinthe, pastis, fire water |
| Brandy | Kirsch, apple brandy, marc brandy |
| Liqueur | Chorus, mint, crème de cacao, glow berry |
| Cocktail | Mojito, gin and tonic, grog, sailor's coffee brandy (made at the bar counter with a shaker) |
| Failed | Rotgut: no bonus, Poison + Blindness |
| Soft | Alcohol-free beer, red / white grape juice, apple juice, cherry juice, sparkling water, mint tea |

Some drinks have special behaviour:
- **Absinthe** causes light hallucinations.
- **Fire water** sets you on fire if you drink it without Fire Resistance.
- **Glow berry liqueur** makes you emit light.

**Vessels.** Drinks can be served in several containers:
- a bottle holds 4 servings;
- a mug, a wine glass or a shot glass holds 1 serving;
- a placed keg holds 8 servings;
- a canteen holds 3 servings.

To pour one serving from a bottle, sneak-use it while holding an empty mug or glass in the other hand.

### Production chain

```
fruit ──screw press / hydraulic press──▶ wort + marc
wort + yeast ──wooden vat (2 days) / steel vat (1 day, +1 quality)──▶ fermented drink
barley + water ──germinator──▶ sprouted barley ──drying rack──▶ malt
malt + water + hops ──brew kettle──▶ beer wort ──vat──▶ beer
fermented drink ──pot still (cut mini-game) / distillation column──▶ spirit
spirit / wine ──aging barrel / wine cellar──▶ aged version
```

![From apple to aged apple brandy](docs/images/chain_cider.png)

![From barley to blonde beer](docs/images/chain_beer.png)

**Recipe examples**

| | |
| --- | --- |
| ![Apple juice in the screw press](docs/images/recipe_apple_juice.png) | ![Cider in the fermentation vat](docs/images/recipe_cider.png) |
| ![Blonde beer wort in the brew kettle](docs/images/recipe_wort_blonde_beer.png) | ![Gin in the pot still](docs/images/recipe_gin.png) |
| ![Mojito at the bar counter](docs/images/recipe_mojito.png) | |

### The cut (pot still mini-game)

The pot still runs over a fire. A thermometer goes from 78 °C to 100 °C, and the run is split into three parts:

| Part | Temperature | If collected |
| --- | --- | --- |
| Heads (0–20%) | below 82 °C | Toxic: gives **rotgut** (if `methanol_enabled`) |
| Heart (20–80%) | 82–96 °C | The good spirit |
| Tails (80–100%) | above 96 °C | Flawed spirit, effects halved |

You choose when to start and when to stop collecting. Starting at 20–27% and stopping at 73–80% is a **perfect cut** and gives +1 quality. The FE distillation column cuts automatically and never makes rotgut, but it never goes above quality A. Quality S needs a perfect manual cut.

### Aging

Barrels and the wine cellar age drinks with time. Aging continues while the chunk is unloaded. Each aged day adds +5% effect duration, up to the wood's cap.

| Barrel wood | Effect |
| --- | --- |
| Oak | Standard, cap +50% |
| Dark oak | +1 Courage level for spirits |
| Cherry | Adds Luck to wines and brandies |
| Birch | Ages 25% faster, cap +30% |
| Nether wood | Adds Fire Resistance |

Some drinks turn into a new drink with age:
- Whisky becomes **aged single malt** after 20 days.
- White rum becomes **aged rum** after 10 days.
- A quality-S red wine becomes **Grand Cru** after 30 days.

The wine cellar (FE) ages 1.5× faster. The beer tap keeps beer fresh, which gives +10% effect.

---

## Quality

Every product and drink has a quality: **C**, **B**, **A** or **S**. Quality is carried as an item component through each step of the chain.

| Quality | Effect duration | Harm |
| --- | --- | --- |
| C | ×1.0 | ×1.0 |
| B | ×1.15 | ×0.9 |
| A | ×1.3 | ×0.8 |
| S | ×1.5 | ×0.7 |

Quality goes up from:
- topping;
- good seed grades;
- the Criollo variety;
- a biome that suits fermentation;
- the drying shed;
- the steel vat;
- a perfect distillation cut;
- careful chains with more steps.

The design rule is that **work pays**: the more steps a product needs, the stronger it is and the less harmful it is per point of bonus.

---

## Machines and energy

### Common rules for FE machines

- They use standard **NeoForge FE**, so they work with any FE mod (Mekanism, Thermal, Powah, Create addons…). The mod also ships its own **combustion generator**, **battery** and **copper cable**.
- Items, fluids and energy go through the standard capabilities, so hoppers, pipes and tanks from other mods work.
- **Redstone mode** is set in the GUI: always on, on with signal, or on without signal.
- **Faces** are configurable: input, output, energy.
- **Modules**:
  - speed module: ×2 speed, ×3 consumption;
  - efficiency module: −30% consumption.
- **Without power** a machine pauses and keeps its progress.

### Tobacco machines

![Tobacco machines and workstations](docs/images/showcase_tobacco_machines.png)

| Block | Power | FE/t | Buffer | Does |
| --- | --- | --- | --- | --- |
| Drying rack | Sun | — | — | 4 green leaves → dried in 1 day |
| Mortar and pestle | Manual | — | — | Dried leaf → powder (click to grind) |
| Fermentation barrel | Passive | — | — | Dried → fermented leaves in 3 days, biome bonus |
| Drying shed | Sun or FE | 20 | 10 000 | 32-leaf batches, faster, +1 quality |
| Tobacco chopper | Manual or FE | 20 | 10 000 | Fermented leaf → chopped tobacco |
| Combustion generator | Produces +40 FE/t | — | 20 000 | Burns coal, wood and tobacco stalks |
| Battery | Storage | — | 500 000 | Comparator output |
| Copper cable | Transport | — | — | Up to 1 000 FE/t, connects to other mods |
| Salt pan | Sun | — | — | Water → salt |
| Snus press | FE + water | 30 | 10 000 | Powder + salt + water → snus |
| Flavor infuser | FE | 40 | 10 000 | Flavoured tobacco, molasses, e-liquid |
| Cigarette machine | FE | 60 | 50 000 | Chopped tobacco + paper + filter → 20 cigarettes |
| Packager | FE | 30 | 10 000 | 20 cigarettes + paper → pack |
| Extraction still | FE + water | 80 | 50 000 | Tobacco → liquid nicotine |
| Filler | FE | 50 | 20 000 | Nicopods, puffs, patches, gums |
| Vape charger | FE | 20 | 5 000 | Recharges a vape |
| Vending machine | FE | 2 | 1 000 | Player-to-player shop |
| Humidor | FE | 5 | 5 000 | Ages cigars, 27 slots |
| Hookah | Hookah charcoal | — | — | 10-minute sessions, up to 4 players |

| | |
| --- | --- |
| ![Combustion Generator recipe](docs/images/craft_combustion_generator.png) | ![Cigarette Machine recipe](docs/images/craft_cigarette_machine.png) |

**Workstations** (manual, with their own GUI):
- Rolling table: cigarettes, bidis, chew.
- Cigar table: needs a cigar mold.
- Pipe workshop: makes and repairs pipes.
- Electronics bench: vapes and chargers.

**Decorative and utility blocks**:
- Ashtray.
- Tobacconist counter: the Tobacconist's job site.
- No Smoking sign: no smoked product can be used within 16 blocks.
- Liquid tank.

### Alcohol machines

![Alcohol machines](docs/images/showcase_alcohol_machines.png)

| Block | Power | FE/t | Buffer | Does |
| --- | --- | --- | --- | --- |
| Trellis | — | — | — | Support for hops and grapes |
| Screw press | Manual | — | — | Fruit → wort + marc |
| Wooden fermentation vat | Passive | — | — | Wort + yeast → drink in 2 days, biome bonus |
| Germinator | Passive + water | — | — | Barley → sprouted barley in 1 day |
| Brew kettle | Fire or FE + water | 40 | 10 000 | Malt + water + hops → beer wort |
| Pot still | Fire | — | — | Distillation with the cut mini-game |
| Aging barrels (5 woods) | Passive | — | — | Age drinks, 9 slots |
| Hydraulic press | FE | 40 | 10 000 | Like the screw press, 4× faster |
| Steel vat | FE | 20 | 10 000 | Fermentation in 1 day, +1 quality, no biome effect |
| Distillation column | FE | 80 | 50 000 | Automatic cut, max quality A |
| Bottler | FE + water | 30 | 10 000 | Bottling, sparkling water, sparkling wine |
| Beer tap | FE | 10 | 5 000 | Keg → mugs, fresh beer +10% |
| Wine cellar | FE | 5 | 5 000 | 27 bottles, ages 1.5× faster |
| Bar counter | Manual | — | — | Cocktails with the shaker; the Tavern Keeper's job site |
| Keg (placed) | — | — | — | Serves 8 portions |

All FE costs can be scaled with `fe_cost_multiplier`.

---

## Player systems

All player values are saved, synchronised to the client, and survive death. Use `/tobacco stats` to read them.

### Nicotine

| Value | Range | Goes up with | Goes down with | Effect |
| --- | --- | --- | --- | --- |
| Nicotine | 0–100 | Each dose | −1 every 30 s | Above 80: Nausea + Slowness. Above 100: Poison |
| Tolerance | 0–100 | Doses taken close together | −5 per day without a dose | Shortens bonuses, up to −60% |
| Dependency | Stage 0–4 | Cumulative nicotine | Days without a dose | Sets withdrawal severity |
| Lung health | 0–100 | +2 per day without smoking (+4 with a bed) | Smoked and vaped products | Air, sprint, max hearts |

**Dependency stages** (1 in-game day = 20 real minutes)

| Stage | Cumulative nicotine | Withdrawal after | Withdrawal effects |
| --- | --- | --- | --- |
| 0 · Non-smoker | — | — | None |
| 1 · Occasional | 100 | 2 days | Mining −10% |
| 2 · Regular | 400 | 1 day | Weakness I, light camera shake |
| 3 · Dependent | 1 000 | ½ day | Weakness I, Mining Fatigue I, inaccurate bow |
| 4 · Addicted | 2 500 | ¼ day | Weakness II, Fatigue II, Nausea fits, can't sleep without a dose |

**Lung health tiers**

| Health | Consequences |
| --- | --- |
| 100–80 | None |
| 79–60 | Underwater air −20%, occasional cough |
| 59–40 | Sprinting drains hunger 1.5× faster. Frequent cough: monsters within 16 blocks notice you, even when sneaking. Short Breath |
| 39–20 | −2 max hearts, air −50% |
| 19–0 | −4 max hearts, coughing fits interrupt bows and meals, slower natural regeneration |

**General rules**
- Milk clears current nicotine and bonuses, but not dependency or tolerance.
- Doses add up, so chaining products leads to an overdose.
- You can't smoke underwater, and rain puts out cigarettes and cigarillos.
- A dropped butt has a 10% chance to set nearby grass or leaves on fire (game rule `doCigaretteFire`).
- **Passive smoke** (optional): players within 3 blocks of a smoker get +1 nicotine every 10 s.

### Quitting

| Step | Days without a dose | Helpful aid |
| --- | --- | --- |
| Stage 4 → 3 | 5 | Patch (removes withdrawal) |
| Stage 3 → 2 | 4 | Gum or 4 mg nicopod |
| Stage 2 → 1 | 3 | Mint tea (reduces withdrawal for 2 min) |
| Stage 1 → 0 | 3 | None needed |

- Patches, gums and 4 mg nicopods count as "no dose" when used alone, but they slow the counter by 25%.
- **Relapse:** a smoked dose while quitting halves the counter of the current stage.
- **Cravings:** while in withdrawal, mod items glow in your inventory. Resisting 10 cravings gains 1 day on the counter.
- Sleeping in a bed while quitting doubles that night's lung recovery.

**Rewards for quitting**
- Lung health recovers.
- Villagers give −5% prices to a stage-0 player at 100 health.
- The advancement *Libre* grants the permanent **New Lungs** bonus (+10% air), which you keep even if you relapse.

### Alcohol

| Value | Range | Goes up with | Goes down with | Effect |
| --- | --- | --- | --- | --- |
| Blood alcohol | 0–100 | Each drink | −1 every 15 s | Sets the drunkenness stage |
| Alcohol tolerance | 0–100 | Regular drinking | −5 per sober day | Cuts bonuses and penalties by up to 30% |
| Alcohol dependency | Stage 0–4 | Cumulative alcohol | Sober days | Same thresholds and delays as nicotine |
| Liver health | 0–100 | +2 per sober day (+4 with a bed) | Drinking above 40 blood alcohol | Food, max hearts |

**Drunkenness stages**

| Blood alcohol | Stage | Effects |
| --- | --- | --- |
| 0–19 | Sober | Drink bonuses only |
| 20–39 | Tipsy | Free Courage I + Conviviality |
| 40–59 | Drunk | Camera sway, inaccurate bow, garbled chat (optional) |
| 60–79 | Very drunk | Slowness I, you stumble sideways, 5% per minute to drop the held item |
| 80–99 | Dead drunk | Blindness flashes, Nausea, horses and boats are hard to steer |
| 100 | Alcohol coma | You pass out for 30 s (black screen, defenceless), then wake up with Poison I + Weakness II |

**Hangover.** If blood alcohol went above 40, you wake up with Mining Fatigue I and Weakness I for half a day, and direct sunlight adds Slowness. Sleeping drunk always means a hangover, but it resets blood alcohol to 0. Remedies: water, mushroom stew, broth, or waiting.

**Liver health**

| Health | Consequences |
| --- | --- |
| 100–60 | None |
| 59–40 | Food saturation −20% |
| 39–20 | −2 max hearts, healing 25% less effective |
| 19–0 | −4 max hearts, Poison I for 5 s every 10 minutes |

**Interactions**
- Eating before drinking cuts the blood-alcohol peak by 30%.
- Milk does not lower blood alcohol (configurable).
- Cravings come twice as often when you are drunk.
- A cigar together with whisky or rum gives the **Gentleman** bonus (Concentration I + Courage I, 3 min).
- Alcohol withdrawal causes tremors, Weakness and, at stage 4, imaginary mob sounds at night.
- Quitting aids are water, juices, alcohol-free beer and mint tea. Clerics sell the *Sobriety Notebook*.
- Getting back to stage 0 from stage 4 grants the permanent **Steel Liver** bonus (+10% saturation).

---

## Custom effects

| Effect | Type | Detail |
| --- | --- | --- |
| Concentration I–III | Bonus | +10 / 20 / 30% experience gained; level III gives +1 level at the enchanting table |
| Calm I–II | Bonus | Bees, wolves and piglins stay neutral; monster detection range −15 / −30% |
| Clarity | Bonus | Immune to Nausea, Blindness and Darkness (Warden) |
| Warmth I–II | Bonus | No freezing in powder snow or cold biomes |
| Courage I–II | Bonus | 2 or 4 absorption hearts, −30% knockback |
| Conviviality I–II | Bonus | Villager prices −10 / −20%; nearby players share saturation |
| Glow | Bonus | The player emits light |
| Gentleman | Bonus | Cigar + whisky/rum combo |
| New Lungs / Steel Liver | Permanent | Rewards for quitting |
| Cough | Penalty | Noise that reveals your position |
| Short Breath | Penalty | Sprint limited to 6 s at a time |
| Bad Breath | Penalty | Villager prices +10% for 5 min (snus, nicopods, chew) |
| Withdrawal / Alcohol Withdrawal | Penalty | Depends on the dependency stage |
| Drunkenness, Hangover, Hallucinations | Penalty | See above |

---

## World

### Villagers

| Profession | Job site | Buys | Sells (novice → master) |
| --- | --- | --- | --- |
| Tobacco Planter | Drying rack | Green and dried leaves | Virginia & Burley seeds → Oriental → Criollo & Rustica → seeds graded 4/5 |
| Tobacconist | Tobacconist counter | Packs, cigars, chopped tobacco | Matches, paper → snus, cigarillos → manufacturing plans → luxury cigars, golden cigar cutter |
| Winemaker | Screw press | Grapes, empty bottles | Vine cuttings, yeast → wines → cherry barrels → Grand Crus |
| Tavern Keeper | Bar counter | Beers, spirits | Mugs, hops → beers → cocktail recipes → single malt |

Two more sources of trades:
- Clerics sell the withdrawal and sobriety notebooks.
- The wandering trader can sell rare seeds and exotic molasses.

Smoking a cigar gives −10% prices at the Tobacconist.

### Structures

| Structure | Where | Contents |
| --- | --- | --- |
| Tobacco farm | Plains and savanna villages | Fields, drying racks, Planter |
| Hookah lounge | Desert villages | Hookah, molasses |
| Tavern | All villages | Counter, kegs, Tavern Keeper |
| Vineyard | Plains villages | Rows of vines, press, Winemaker |
| Abandoned smokehouse | Dark forest | Racks, barrels, Burley seeds |
| Ruined factory | Plains, badlands (rare) | **Broken cigarette machine** to repair, manufacturing plans |
| Smugglers' boat | Ocean | Luxury cigars, packs, emeralds |
| Crimson plantation | Nether | Crimson seeds, nylium |
| Clandestine distillery | Swamp, dark forest | Pot still, rotgut, column plans |
| Vaulted cellar | Underground | Barrels of drinks already aged 10–40 days |
| Pirate wreck | Ocean | Aged rum, grog, kegs |

### Loot and mobs

- **Loot:**
  - matches and chewing tobacco in mineshafts;
  - dried tobacco in village chests;
  - a cigar case in shipwrecks;
  - crimson seeds in bastions.
- **Piglins** accept the **gold-banded cigar** and fire water as barter, with their own loot table (quartz, crimson seeds).
- **Pillager captains** smoke a cigar and can drop it (5%). Outpost pillagers keep kegs.
- **Wolves and foxes** run from thick smoke, and bees are calmed by a pipe or the bee smoker.
- A **horse** refuses to move under a dead-drunk rider.

---

## Progression and advancements

There are two independent tracks with 6 tiers each:

| Tobacco | Content | Alcohol | Content |
| --- | --- | --- | --- |
| T0 | Discovery: seeds | A0 | Discovery: wild crops, tavern bottles |
| T1 | Craft: rack, mortar, rolling table | A1 | Craft fermentation: press, wooden vat, trellis, keg |
| T2 | Fermentation, chopper, cigars, pipes | A2 | Brewery & vineyard: germinator, kettle, barrels |
| T3 | Manufacture (FE): generator, cigarette machine, snus, hookah | A3 | Distillery: pot still, spirits, liqueurs |
| T4 | Laboratory: extraction, nicopods, vape, quit aids | A4 | Industry (FE): column, steel vat, bottler, tap, cocktails |
| T5 | Prestige: Nether/End varieties, humidor, luxury cigars | A5 | Prestige: wine cellar, Grand Cru, single malt, fire water |

Recipes of each tier unlock with the matching advancement.

There are **78 advancements** in the *Tabac & Co* tab, with the alcohol ones in the *Cave* branch. They include progression, challenge and hidden advancements, for example:
- *Grand amateur*: drink all 38 drinks; the reward is a golden mug.
- *Libre*: quit tobacco entirely; grants New Lungs.
- *Trou noir*: fall into an alcohol coma (hidden).

Milestones added on top of the original 54:

| Tobacco | Alcohol | Quest book |
| --- | --- | --- |
| *Seed Bank*: the five Overworld seeds (+50 XP) | *Honey Wine*: a mead | *Field Notes*: get a quest book |
| *Not From Around Here*: a Nether or End seed | *Orchard Fresh*: a cider | *Mission Accomplished*: claim every quest (challenge, +300 XP) |
| *Pipe Dream*: carve a pipe | *Malted*: make malt | |
| *Salt of the Earth*: salt from a salt pan | *Rice Wine*: brew sake | |
| *It's Electric*: a combustion generator | *Barrel Bound*: an aging barrel | |
| *Pack of Twenty*: use the packager | *Cooper*: all five barrels (challenge, +100 XP) | |
| *Minty Fresh*: a menthol product | *Bubbly*: sparkling wine | |
| *Cloud Chaser*: an e-cigarette | *Desert Spirit*: tequila | |
| *Luxury Item*: a humidor-aged cigar | *Pirate's Treasure*: aged rum (+50 XP) | |
| *A Helping Hand*: a nicotine gum or patch | *Continuous Flow*: a distillation column | |
| *No Smoking*: place a No Smoking sign | *Shaken, Not Stirred*: a cocktail | |

### Quest book

The **Quest Book** gives every player a guided path through the mod. Each player gets one on first join (`give_quest_book`), and you can craft more from a book and any seed. Use it to open the quest screen:

- **Chapter tabs:** *Tobacco Road* (19 quests), *The Cellar* (19) and *Well-being* (9). The last one covers ashtrays, No Smoking signs, quit aids and staying sober.
- **Quest list:** ✔ means claimed, **!** means ready to claim. Greyed-out quests are locked until the quests they depend on are done.
- **Detail panel:** a description with hints, the tasks with live progress, the rewards, and a **Claim** button.

There are three kinds of tasks:
- **Advancement:** done as soon as you have the advancement.
- **Have:** carry the items. They are not taken.
- **Hand in:** carry the items. They are taken when you claim.

Rewards are items and XP, given once per player and kept through death. If you carry the book, a chat message tells you when a quest becomes ready. Claiming every quest grants *Mission Accomplished*. Datapacks can add, replace or remove quests (see [Quests](#quests-datatobaccoquestsidjson)).

---

## Client

**HUD**
- A nicotine gauge (leaves) next to the hunger bar, plus a dependency stage icon.
- An alcohol gauge.

**Effects on screen**
- A grey withdrawal vignette that gets stronger with the stage.
- When drunk, the camera sways and you stumble. A coma blacks out the screen.

**Rendering**
- In third person, cigarettes, cigars and pipes are drawn on the player's face. The ember glows on each puff.
- Placed hookahs show hoses running to every player using them.
- Mod items glow in your inventory during a craving.

**Animated items (GeckoLib).** Every consumable has a 3D Blockbench model and a use animation that plays while you consume it:
- the cigarette's ash grows and falls;
- the pipe's tobacco glows;
- the snus tin opens and a portion comes out;
- the snuff box opens and a pinch rises;
- the vape's LED lights up and a cloud comes out;
- the patch's backing peels off;
- a gum pellet pops out of the blister;
- the bottle's cork pops and its level drops;
- the wine glass swirls.

Embers and LEDs glow in the dark, and glass is translucent. Inventories, item frames and dropped items keep the flat 16×16 sprite.

**Machine screens** come in three styles: **wood** for artisan blocks (racks, barrels, presses, workstations, cases), **industrial steel** for FE machines, and **copper** for the brew kettle, pot still and distillation column. Every machine screen has:
- a status line that says what the machine is doing or why it stopped (no power, needs heat, needs sun, output full, turn the crank…); hover it for a hint;
- a side panel with the redstone mode and the side configuration, drawn as the faces of the block (front, back, left, right, top, bottom);
- tooltips on every gauge, and faded module icons in empty upgrade slots.

With JEI installed, click the progress arrow of any machine or workstation to see its recipes.

**Particles and sounds**
- Particles: smoke per family, coloured hookah smoke, vape clouds, falling ash, snuff powder, spit.
- Sounds: matches, lighter, inhale and exhale, cough (3 intensities), sneeze, hookah bubbling, ember sizzle, machines, fermentation bubbles.

---

## Configuration

Config files live in `config/`, and the server options are per world in `serverconfig/`. All options can also be edited in game through *Mods → Tabac & Co → Config*.

### Server: `tobacco-server.toml`

| Option | Default | Description |
| --- | --- | --- |
| `tobacco.health_enabled` | `true` | Lung health |
| `tobacco.addiction_enabled` | `true` | Nicotine dependency and withdrawal |
| `tobacco.addiction_speed` | `1.0` | Dependency speed multiplier (0–10) |
| `tobacco.realism_mode` | `EQUILIBRE` | `ARCADE` (×0.5), `EQUILIBRE` (×1), `REALISTE` (×1.5) on dependency and harm |
| `tobacco.passive_smoke` | `false` | Second-hand smoke between players |
| `tobacco.cigarette_fire` | `true` | Butts can start fires (also needs the game rule) |
| `tobacco.vape_overcharge_explosion` | `false` | A vape left on a full charger can rarely explode |
| `tobacco.disabled_families` | `[]` | Remove product families: `cigarette`, `cigar`, `pipe`, `hookah`, `snus`, `pouch`, `snuff`, `chew`, `vape`, `quit_aid` and drink families |
| `tobacco.daily_limit` | `10` | Uses per day when both health and addiction are disabled (0 = unlimited) |
| `tobacco.nicotine_decay_seconds` | `30` | Seconds per nicotine point lost |
| `tobacco.drying_time` | `24000` | Drying rack time in ticks |
| `tobacco.rain_mold_seconds` | `60` | Rain exposure before leaves go moldy (0 = never) |
| `tobacco.fe_cost_multiplier` | `1.0` | Multiplier on every machine's FE usage |
| `tobacco.give_quest_book` | `true` | Give each player a quest book the first time they join |
| `alcohol.alcohol_enabled` | `true` | The whole alcohol branch |
| `alcohol.alcohol_addiction_enabled` | `true` | Alcohol dependency and withdrawal |
| `alcohol.liver_health_enabled` | `true` | Liver health |
| `alcohol.alcohol_coma` | `true` | Coma at 100 blood alcohol |
| `alcohol.methanol_enabled` | `true` | Bad cuts give rotgut |
| `alcohol.drunk_chat` | `false` | Garble drunk players' chat |
| `alcohol.milk_clears_alcohol` | `false` | Milk resets blood alcohol |

### Client: `tobacco-client.toml`

| Option | Default | Description |
| --- | --- | --- |
| `warning_screen` | `true` | Show the warning screen on next launch |
| `hud_position` | `HOTBAR_RIGHT` | Where the gauges are drawn |
| `drunk_camera_intensity` | `1.0` | Camera sway (0 = off, accessibility) |
| `withdrawal_vignette` | `true` | Grey vignette during withdrawal |
| `reduced_particles` | `false` | Fewer smoke particles |

---

## Commands and game rules

All commands need op level 2.

```
/tobacco stats [player]                    show nicotine, tolerance, stage, lungs, alcohol, liver...
/tobacco set <value> <amount> [players]    value = nicotine | cumulative | tolerance | lung_health | stage
                                                   | alcohol | alcohol_tolerance | alcohol_stage | liver_health
/tobacco reset [players]                   reset every value
```

Game rule: `/gamerule doCigaretteFire true|false`.

---

## Mod compatibility

| Mod | Integration |
| --- | --- |
| **GeckoLib** (required) | Animated consumable models |
| JEI | Every station and machine recipe, with time, water, chances and power |
| Jade | Machine progress, energy, water, seed grades, keg contents |
| Curios | *Mouth* slot (cigarette holder) and *case* slot (cases, boxes) |
| Patchouli | Guide book *Almanach du planteur* |
| Farmer's Delight | Leaves and ingredients on the cutting board |
| Serene Seasons | Crops follow the seasons (grapes: one harvest per season) |
| Any FE mod | Machines, generator, battery and cables use standard FE |
| Pipe and tank mods | Items and fluids through standard capabilities |

All integrations except GeckoLib are optional: the related data only loads when the mod is present.

---

## Datapacks and modpacks

Balance lives in data, so a modpack can rebalance everything without touching code.

### Products: `data/tobacco/smokables/<id>.json`

```json
{
  "item": "tobacco:classic_cigar",
  "family": "cigar",
  "nicotine": 15,
  "harm": 3,
  "smoked": true,
  "effects": [
    { "effect": "minecraft:resistance", "duration": 300, "amplifier": 0 },
    { "effect": "tobacco:concentration", "duration": 300 }
  ],
  "flags": ["cigar"]
}
```

Fields:
- `nicotine` and `harm` are points per use; effect `duration` is in seconds.
- `smoked` means the product needs fire and is blocked by water, rain and No Smoking signs.
- `relief` gives seconds of withdrawal relief, and `clean_aid` makes the product count as "no dose" while quitting.
- `flags` lists special behaviours:

| Flag | Behaviour |
| --- | --- |
| `sneeze` | Random loud sneeze |
| `spit` | The player spits |
| `bad_breath` | Applies Bad Breath |
| `ignite` | Can set nearby blocks on fire |
| `water_ok` | Usable underwater |
| `cigar` | Counts as a cigar for the Gentleman bonus |
| `whisky_or_rum` | Counts as whisky/rum for the Gentleman bonus |
| `wine`, `cocktail`, `spirit` | Used for families and advancements |
| `fire_water` | Burns the drinker without Fire Resistance |
| `rotgut` | Failed distillation effects |
| `hallucinate` | Causes hallucinations |

### Drinks: `data/tobacco/drinks/<id>.json`

These use the same format with `alcohol` (points) instead of `nicotine`.

### Recipes

There are two custom recipe types, both visible in JEI.

`tobacco:station` is for manual workstations. Inputs are shapeless and can have counts; `tools` lists items that are not consumed.

```json
{
  "type": "tobacco:station",
  "station": "rolling_table",
  "inputs": [ { "item": "tobacco:dried_tobacco_leaf" }, { "item": "minecraft:jungle_leaves" }, { "item": "minecraft:string" } ],
  "tools": [],
  "result": { "id": "tobacco:bidi", "count": 3 },
  "accepts_filter": false,
  "copy_components": true
}
```

`tobacco:processing` is for machines:

```json
{
  "type": "tobacco:processing",
  "machine": "chopper",
  "inputs": [ { "item": "tobacco:fermented_tobacco_leaf" } ],
  "outputs": [ { "item": { "id": "tobacco:chopped_tobacco", "count": 2 } } ],
  "time": 100,
  "copy_components": true
}
```

Its optional fields are:
- `water`: mB of water consumed;
- `chance` on an output;
- `quality_bonus`;
- `result_from_target`: the output depends on the item being processed, e.g. aging conversions.

`copy_components` carries quality, variety and aging from the inputs to the result.

The two JSON examples above, as JEI shows them:

| | |
| --- | --- |
| ![Bidi station recipe](docs/images/recipe_bidi.png) | ![Chopper processing recipe](docs/images/recipe_chopped_tobacco.png) |

### Quests: `data/tobacco/quests/<id>.json`

One file per quest. Quests are sorted by `chapter`, then `order`. The title and description are the translation keys `quest.<namespace>.<id>.title` and `quest.<namespace>.<id>.description`, and a chapter's name is `quest.tobacco.chapter.<chapter>`. Any namespace works, so a datapack can add its own chapter.

```json
{
  "chapter": "tobacco",
  "order": 2,
  "icon": "tobacco:dried_tobacco_leaf",
  "requires": [ "tobacco:first_harvest" ],
  "tasks": [
    { "advancement": "tobacco:it_dries" },
    { "item": "tobacco:dried_tobacco_leaf", "count": 8, "consume": true }
  ],
  "rewards": { "items": [ { "id": "tobacco:matches", "count": 8 } ], "xp": 20 }
}
```

- Each task has either `advancement` or `item`. An item task is done while the player carries `count` of the item. With `consume: true`, those items are taken when the quest is claimed.
- `requires` lists quests that must be complete (done or claimed) before this one unlocks.
- `order`, `requires` and `rewards` are optional.

### Tags

The mod's item tags are in `data/tobacco/tags/item`, for example pipe tobacco, fire sources, fruits and yeast food. The `c:` common tags it adds are in `data/c/tags`.

---

## Development

### Requirements

- JDK 21. Set `JAVA_HOME` if your default JDK is older.
- Python 3 for the asset/data generators. They use only the standard library.
- Blockbench, to edit models (optional).

### Gradle

```
./gradlew build              # jar in build/libs/tobacco-<version>.jar
./gradlew runClient          # dev client, JEI included at runtime
./gradlew runServer
./gradlew runGameTestServer  # 14 automated GameTests
```

The **GameTests** cover:
- every item has a model, texture and translation;
- every product has balance data;
- structures and advancements load;
- harvest, drying and station recipes;
- fermentation, FE machines, the pot still cut and the full brewing chain;
- nicotine dosing and withdrawal;
- alcohol and coma;
- barrel aging.

### Project layout

```
src/main/java/ch/rere232/tobacco/
  TobaccoMod.java, TobaccoConfig.java   entry point, config
  registry/        blocks, items, block entities, menus, recipes, effects, sounds, components, attachments,
                   villagers, triggers, loot modifiers, creative tabs, game rules, tags
  block/           crops, trellis, drying rack, stations, hookah, keg, furniture
  machine/         MachineSpec framework (power modes, layouts), block entities, menus, energy, cables, pot still, aging
  item/            products, drinks, pipes, vapes, cases, lighters, tooltips, quality
  item/anim/       GeckoLib animated items
  product/         data-driven product definitions and consumption logic
  nicotine/, alcohol/   player systems (attachments + server tick)
  recipe/          tobacco:station and tobacco:processing
  world/           mob events, trades, village injection, effect events, stats
  loot/            global loot modifiers, harvest loot function
  network/         client sync payload
  command/         /tobacco
  compat/          JEI, Jade, Curios
  client/          screens, HUD, renderers, camera effects, warning screen
  gametest/        GameTests
src/main/resources/
  assets/tobacco/  models, blockstates, textures, geo/ + animations/ (GeckoLib), lang, sounds.json, Patchouli book
  data/tobacco/    recipes, loot tables, advancements, smokables, drinks, structures, worldgen, tags
tools/             Python generators and Blockbench projects
```

### Generated resources

Everything under `src/main/resources` is generated by the scripts in `tools/`. The shared tables (ids, names in 3 languages, colours) live in `tools/content.py`. Edit the scripts, not the generated JSON:

```
python tools/gen_textures.py     src/main/resources  # procedural 16x16 art (replace freely)
python tools/gen_geo_textures.py src/main/resources  # atlases of the animated consumables
python tools/gen_gui.py          src/main/resources  # GUI sprites: wood, industrial and copper themes
python tools/gen_data.py         src/main/resources  # models, blockstates, loot, tags, sounds, lang
python tools/gen_recipes.py      src/main/resources
python tools/gen_balance.py      src/main/resources  # smokables/ and drinks/
python tools/gen_progression.py  src/main/resources  # advancements (advancements_def.py) and quests (quests_def.py)
python tools/gen_world.py        src/main/resources  # worldgen, biome modifiers, template pools
python tools/gen_structures.py   src/main/resources  # structure .nbt files
python tools/gen_compat.py       src/main/resources  # Patchouli, Curios, Serene Seasons, Farmer's Delight
```

Translations are in `tools/lang.py` and `tools/lang_book.py`. On Windows, run Python with `-X utf8`.

The README images in `docs/images/` are rendered from the real recipes, models and textures (vanilla assets come from the MDK's Minecraft resources jar, so build once first). Rerun after changing recipes or art:

```
python tools/gen_readme_images.py                    # needs Pillow and numpy
```

### Blockbench models

Each model with real geometry has two files in `tools/models/`:
- `<name>.bbmodel`: the editable Blockbench project;
- `<name>.json`: its *Java Block/Item* export, which `gen_data.py` copies into the assets.

These models are:
- **Machines:** pot still, distillation column, brew kettle, combustion generator, cigarette machine, screw press, chopper, fermentation barrel, wooden vat, humidor, beer tap, drying shed, steel vat, extraction still, hydraulic press, aging barrel, snus press, flavor infuser, packager, filler, bottler, germinator, wine cellar, vending machine, battery, mortar, salt pan, vape charger, and the broken cigarette machine (no active state).
  - Each one gets facing rotations and an `_on` variant with a lit front.
  - The aging barrel is one geometry shared by the 5 woods.
- **Blocks:** drying rack, rolling table (also used by the cigar table), hookah, keg, pipe workshop, electronics bench, bar counter and tobacconist counter (both tile side by side), ashtray, liquid tank, no smoking sign.
- **Shared materials:** the models use `part_*` textures (steel, dark steel, brass, copper, rust, woods, glass, rubber belt, liquids, LEDs…) generated by `gen_textures.py`, plus each block's own `_front` / `_side` / `_top`. A face using a `*_front` texture switches to `*_front_on` while the machine works.
- **Animated consumables:** `tools/models/geo/<family>.bbmodel` (GeckoLib format). The families are `cigarette`, `cigar`, `pipe`, `tin`, `snus_pouch`, `snuff_box`, `chew`, `vape`, `puff`, `patch`, `gum`, `bottle`, `mug`, `wine_glass` and `shot_glass`.
  - Each has a looping `animation.<family>.use`.
  - Every item gets its own texture on a shared 64×64 atlas, plus a `_glowmask` for embers and LEDs.

After editing a block model, re-export its JSON into `tools/models/` and run `gen_data.py`. For GeckoLib models, export the `.geo.json` to `assets/tobacco/geo/item/` and the animations to `assets/tobacco/animations/item/`.

---

## Differences from the design document

The design document is `Cahier des charges — Mod Minecraft « Tabac & Co ».md` (in French). The mod differs from it in a few places:

- Salt comes from a **salt pan** block rather than a vanilla cauldron.
- The drying shed is a single block (32-leaf batches, sun or FE, +1 quality), not a 3×3×4 multiblock.
- The crimson plantation is a small standalone Nether structure, not a bastion annex. Bastion chests also get crimson seeds.
- The *Incendiaire* advancement counts fires started by butts, not burnt blocks.
- Not done yet: Create rotation for the chopper, EMI/REI/WTHIT plugins, and the Fabric port.
- Sounds reuse vanilla sound files through `sounds.json`. To use real recordings, edit that file.

## License

All Rights Reserved (see `mod_license` in `gradle.properties`). The license choice is still an open question in the design document.
