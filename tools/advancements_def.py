"""The 78 advancements: sections 7 (tobacco) and 16 (alcohol), plus extra milestones and the quest book.

Each: id -> dict(parent, icon, frame, criterion, title (en, fr, de), desc (en, fr, de), reward, hidden).
criterion: ("event", name) for the generic tobacco:event trigger, ("has", [items]) for inventory_changed (any of),
("has_all", [items]) for one criterion per item (all required), ("consume", [items]), ("placed", block),
("quality_s", None), ("consume_tag", tag).
reward: None, ("xp", n), ("tier", tier id) to unlock that tier's recipes, ("loot", table).
"""

A = {}


def adv(id, parent, icon, criterion, title, desc, frame="task", reward=None, hidden=False):
    A[id] = dict(parent=parent, icon=icon, frame=frame, criterion=criterion, title=title, desc=desc, reward=reward, hidden=hidden)


SEEDS = [f"tobacco:{v}_seeds" for v in ("virginia", "burley", "oriental", "criollo", "rustica", "crimson", "chorus")]

# ------------------------------------------------------------------ tobacco (section 7)
adv("root", None, "tobacco:virginia_seeds", ("has", SEEDS),
    ("Tabac & Co", "Tabac & Co", "Tabac & Co"), ("Get a tobacco seed", "Obtenir une graine de tabac", "Erhalte einen Tabaksamen"))
adv("green_thumb", "root", "tobacco:green_tobacco_leaf", ("has", ["tobacco:green_tobacco_leaf"]),
    ("Green Thumb", "La main verte", "Grüner Daumen"), ("Harvest your first leaf", "Récolter une première feuille", "Ernte dein erstes Blatt"), reward=("tier", "T1"))
adv("it_dries", "green_thumb", "tobacco:dried_tobacco_leaf", ("has", ["tobacco:dried_tobacco_leaf"]),
    ("Drying Out", "Ça sèche", "Es trocknet"), ("Dry a leaf", "Sécher une feuille", "Trockne ein Blatt"))
adv("roll_your_own", "it_dries", "tobacco:rolled_cigarette", ("has", ["tobacco:rolled_cigarette"]),
    ("Roll Your Own", "Rouler sa bosse", "Selbst gedreht"), ("Roll a cigarette", "Rouler une cigarette", "Drehe eine Zigarette"))
adv("first_puff", "roll_your_own", "tobacco:matches", ("consume_tag", "tobacco:products"),
    ("First Puff", "Première taffe", "Erster Zug"), ("Consume a product of the mod", "Consommer un produit du mod", "Konsumiere ein Produkt der Mod"))
adv("first_cough", "first_puff", "tobacco:ash", ("event", "first_cough"),
    ("Beginner's Cough", "Toux de débutant", "Anfängerhusten"), ("Cough for the first time", "Tousser pour la première fois", "Huste zum ersten Mal"))
adv("sneeze", "first_puff", "tobacco:snuff", ("event", "sneeze"),
    ("Achoo!", "Atchoum !", "Hatschi!"), ("Sneeze after a pinch of snuff", "Éternuer après une prise de schnouff", "Niese nach einer Prise Schnupftabak"))
adv("fermented_patience", "it_dries", "tobacco:fermented_tobacco_leaf", ("has", ["tobacco:fermented_tobacco_leaf"]),
    ("Fermented Patience", "Patience fermentée", "Fermentierte Geduld"), ("Get a fermented leaf", "Obtenir une feuille fermentée", "Erhalte ein fermentiertes Blatt"), reward=("tier", "T2"))
adv("gentleman", "fermented_patience", "tobacco:classic_cigar", ("event", "gentleman"),
    ("Gentleman", "Gentleman", "Gentleman"), ("Smoke a classic cigar", "Fumer un cigare classique", "Rauche eine klassische Zigarre"))
adv("sherlock", "fermented_patience", "tobacco:meerschaum_pipe", ("event", "sherlock"),
    ("Sherlock", "Sherlock", "Sherlock"), ("Smoke a meerschaum pipe", "Fumer une pipe en écume", "Rauche eine Meerschaumpfeife"))
adv("zen_beekeeper", "sherlock", "minecraft:honey_bottle", ("event", "zen_beekeeper"),
    ("Zen Beekeeper", "Apiculteur zen", "Zen-Imker"), ("Harvest honey without angering the bees thanks to Calm", "Récolter du miel sans fâcher les abeilles grâce au Calme",
                                                      "Ernte Honig, ohne die Bienen zu verärgern"))
adv("swedish", "fermented_patience", "tobacco:portion_snus", ("event", "swedish"),
    ("The Swedish Way", "À la suédoise", "Auf Schwedisch"), ("Use snus", "Utiliser du snus", "Benutze Snus"))
adv("beneath_surface", "swedish", "tobacco:loose_snus", ("event", "beneath_surface"),
    ("Beneath the Surface", "Sous la surface", "Unter der Oberfläche"), ("Take snus underwater", "Prendre du snus sous l'eau", "Nimm Snus unter Wasser"))
adv("hookah_party", "fermented_patience", "tobacco:hookah", ("event", "hookah_party"),
    ("Hookah Night", "Soirée chicha", "Shisha-Abend"), ("Share a hookah with 4 players", "Partager une chicha à 4 joueurs", "Teile eine Shisha mit 4 Spielern"), reward=("xp", 50))
adv("tobacco_shop", "fermented_patience", "tobacco:tobacconist_counter", ("event", "tobacco_shop"),
    ("The Tobacco Shop", "Le bureau de tabac", "Der Tabakladen"), ("Trade with a tobacconist", "Commercer avec un Buraliste", "Handle mit einem Tabakhändler"))
adv("secret_plans", "tobacco_shop", "tobacco:manufacturing_plans", ("has", ["tobacco:manufacturing_plans"]),
    ("Secret Plans", "Plans secrets", "Geheime Pläne"), ("Get the manufacturing plans", "Obtenir les plans de manufacture", "Erhalte die Manufakturpläne"), reward=("tier", "T3"))
adv("chemist", "secret_plans", "tobacco:nicotine_vial", ("has", ["tobacco:nicotine_vial"]),
    ("Chemist", "Chimiste", "Chemiker"), ("Extract liquid nicotine", "Extraire de la nicotine liquide", "Extrahiere Flüssignikotin"), reward=("tier", "T4"))
adv("hybrid", "green_thumb", "tobacco:magnifier", ("event", "hybrid"),
    ("Hybrid", "Hybride", "Hybride"), ("Get a hybrid seed", "Obtenir une graine hybride", "Erhalte einen Hybridsamen"))
adv("hellfire", "chemist", "tobacco:crimson_cigarette", ("event", "hellfire"),
    ("Hellfire", "Flammes de l'enfer", "Höllenfeuer"), ("Smoke a Crimson Cigarette in the Nether", "Fumer une Cigarette Cramoisie dans le Nether", "Rauche eine Karmesin-Zigarette im Nether"))
adv("beyond", "hellfire", "tobacco:chorus_cigar", ("event", "beyond"),
    ("Beyond", "Au-delà", "Jenseits"), ("Smoke a Chorus Cigar in the End", "Fumer un Cigare Chorus dans l'End", "Rauche eine Chorus-Zigarre im End"))
adv("vintage", "chemist", "tobacco:vintage_cigar", ("has", ["tobacco:vintage_cigar"]),
    ("Time Does Its Work", "Le temps fait bien les choses", "Gut Ding will Weile haben"), ("Take a vintage cigar out of the humidor", "Sortir un cigare millésimé de l'humidor",
                                                                                  "Nimm eine Jahrgangszigarre aus dem Humidor"), reward=("xp", 100))
adv("quality_s", "fermented_patience", "tobacco:fermented_tobacco_leaf", ("quality_s", None),
    ("Quality S", "Qualité S", "Qualität S"), ("Produce quality S tobacco", "Produire un tabac de qualité S", "Stelle Tabak der Qualität S her"))
adv("production_chain", "secret_plans", "tobacco:packager", ("event", "production_chain"),
    ("Production Line", "Chaîne de production", "Fließband"), ("Make a pack without intervention, from field to packager", "Produire un paquet sans intervention, du champ à l'emballeuse",
                                                                "Stelle eine Schachtel ohne Eingriff her, vom Feld bis zur Verpackung"), frame="challenge", reward=("xp", 200))
adv("collector", "chemist", "tobacco:golden_cigarette_holder", ("event", "collector"),
    ("Collector", "Collectionneur", "Sammler"), ("Consume each of the 30 products", "Consommer chacun des 30 produits", "Konsumiere jedes der 30 Produkte"),
    frame="challenge", reward=("loot", "tobacco:rewards/collector"))
adv("week_without", "first_puff", "tobacco:nicotine_patch", ("event", "week_without"),
    ("A Week Without", "Une semaine sans", "Eine Woche ohne"), ("Go 7 days without nicotine after stage 2", "Tenir 7 jours sans nicotine après le stade 2",
                                                               "Halte 7 Tage ohne Nikotin durch (nach Stufe 2)"), frame="challenge", reward=("xp", 100))
adv("free", "week_without", "tobacco:withdrawal_notebook", ("event", "free"),
    ("Free", "Libre", "Frei"), ("Go back to stage 0 from stage 4", "Revenir au stade 0 depuis le stade 4", "Kehre von Stufe 4 zu Stufe 0 zurück"), frame="challenge")
adv("addict", "first_puff", "tobacco:cigarette_pack", ("event", "addict"),
    ("Hooked", "Accro", "Süchtig"), ("Reach stage 4", "Atteindre le stade 4", "Erreiche Stufe 4"), hidden=True)
adv("coal_lungs", "addict", "minecraft:coal", ("event", "coal_lungs"),
    ("Coal Lungs", "Poumons de charbon", "Kohlelunge"), ("Survive a night with less than 20 lung health", "Survivre une nuit avec moins de 20 de santé pulmonaire",
                                                        "Überlebe eine Nacht mit weniger als 20 Lungengesundheit"), hidden=True)
adv("arsonist", "first_puff", "tobacco:cigarette_butt", ("event", "arsonist"),
    ("Arsonist", "Incendiaire", "Brandstifter"), ("Start 50 fires with cigarette butts", "Déclencher 50 incendies avec des mégots", "Lege 50 Brände mit Zigarettenstummeln"), hidden=True)
adv("good_citizen", "first_puff", "tobacco:ashtray", ("event", "good_citizen"),
    ("Good Citizen", "Bon citoyen", "Guter Bürger"), ("Use an ashtray 100 times", "Utiliser un cendrier 100 fois", "Benutze 100 Mal einen Aschenbecher"), hidden=True)

# ------------------------------------------------------------------ alcohol (section 16), "Cave" branch
BEERS = [f"tobacco:{b}" for b in ("blonde_beer", "wheat_beer", "amber_beer", "stout", "ipa", "nether_beer")]
adv("cheers", "root", "tobacco:blonde_beer", ("event", "cheers"),
    ("Cheers!", "Santé !", "Prost!"), ("Drink your first alcoholic drink", "Boire une première boisson alcoolisée", "Trinke dein erstes alkoholisches Getränk"))
adv("yeast_mother", "cheers", "tobacco:yeast", ("has", ["tobacco:yeast"]),
    ("Mother of All Drinks", "La mère de toutes les boissons", "Mutter aller Getränke"), ("Get some yeast", "Obtenir une levure", "Erhalte Hefe"), reward=("tier", "A1"))
adv("home_brewer", "yeast_mother", "tobacco:amber_beer", ("has", BEERS),
    ("Home Brewer", "Brasseur maison", "Hobbybrauer"), ("Brew a beer", "Brasser une bière", "Braue ein Bier"))
adv("winemaker", "yeast_mother", "tobacco:red_grapes", ("has", ["tobacco:red_grape_juice", "tobacco:white_grape_juice"]),
    ("Winemaker", "Vigneron", "Winzer"), ("Press grapes", "Presser du raisin", "Presse Trauben"), reward=("tier", "A2"))
adv("cherry_time", "heart_of_run", "tobacco:kirsch", ("has", ["tobacco:kirsch"]),
    ("Cherry Time", "Le temps des cerises", "Kirschblütenzeit"), ("Distil a kirsch", "Distiller un kirsch", "Brenne ein Kirschwasser"))
adv("heart_of_run", "winemaker", "tobacco:pot_still", ("event", "perfect_cut"),
    ("Heart of the Run", "Cœur de chauffe", "Herzstück"), ("Make a perfect cut at the pot still", "Réussir une coupe parfaite à l'alambic", "Gelinge ein perfekter Schnitt an der Brennblase"),
    reward=("tier", "A3"))
adv("green_fairy", "heart_of_run", "tobacco:absinthe", ("event", "green_fairy"),
    ("The Green Fairy", "La fée verte", "Die grüne Fee"), ("Drink an absinthe", "Boire une absinthe", "Trinke einen Absinth"))
adv("sommelier", "winemaker", "tobacco:wine_glass", ("event", "sommelier"),
    ("Sommelier", "Sommelier", "Sommelier"), ("Taste 5 different wines", "Goûter 5 vins différents", "Probiere 5 verschiedene Weine"))
adv("mixologist", "heart_of_run", "tobacco:shaker", ("event", "mixologist"),
    ("Mixologist", "Mixologue", "Mixologe"), ("Make 10 different cocktails", "Préparer 10 cocktails différents", "Mixe 10 verschiedene Cocktails"), reward=("xp", 100))
adv("round_for_everyone", "home_brewer", "tobacco:beer_tap", ("event", "round_for_everyone"),
    ("A Round for Everyone", "Tournée générale", "Lokalrunde"), ("Serve 4 players at the beer tap within a minute", "Servir 4 joueurs à la tireuse en 1 min",
                                                                 "Bediene 4 Spieler an der Zapfanlage in einer Minute"), reward=("xp", 50))
adv("nothing_lost", "heart_of_run", "tobacco:marc", ("has", ["tobacco:marc_brandy"]),
    ("Nothing Goes to Waste", "Rien ne se perd", "Nichts geht verloren"), ("Distil marc brandy", "Distiller du marc de raisin", "Brenne Tresterbrand"))
adv("fire_water", "heart_of_run", "tobacco:fire_water", ("event", "fire_water_nether"),
    ("Fire Water", "Eau-de-feu", "Feuerwasser"), ("Drink fire water in the Nether", "Boire de l'eau-de-feu dans le Nether", "Trinke Feuerwasser im Nether"))
adv("grand_cru", "sommelier", "tobacco:grand_cru", ("has", ["tobacco:grand_cru"]),
    ("Grand Cru", "Grand cru", "Grand Cru"), ("Age a quality S wine for 30 days", "Vieillir un vin de qualité S pendant 30 jours", "Lagere einen Wein der Qualität S 30 Tage"), reward=("xp", 150))
adv("single_malt", "heart_of_run", "tobacco:single_malt", ("has", ["tobacco:single_malt"]),
    ("Single Malt", "Single malt", "Single Malt"), ("Age a whisky for 20 days", "Vieillir un whisky 20 jours", "Lagere einen Whisky 20 Tage"), reward=("xp", 100))
adv("gentleman_complete", "single_malt", "tobacco:luxury_cigar", ("event", "gentleman_complete"),
    ("The Complete Gentleman", "Gentleman complet", "Vollendeter Gentleman"), ("Have the cigar + whisky bonus active", "Avoir le bonus cigare + whisky actif",
                                                                                 "Habe den Zigarre-und-Whisky-Bonus aktiv"))
adv("rough_morning", "cheers", "minecraft:mushroom_stew", ("event", "rough_morning"),
    ("Rough Morning", "Lendemain difficile", "Harter Morgen"), ("Have a hangover", "Avoir la gueule de bois", "Habe einen Kater"))
adv("connoisseur", "mixologist", "tobacco:golden_mug", ("event", "connoisseur"),
    ("Great Connoisseur", "Grand amateur", "Großer Kenner"), ("Drink each of the 38 drinks", "Boire chacune des 38 boissons", "Trinke jedes der 38 Getränke"),
    frame="challenge", reward=("loot", "tobacco:rewards/connoisseur"))
adv("cellar_master", "grand_cru", "tobacco:wine_cellar", ("event", "cellar_master"),
    ("Cellar Master", "Maître de chai", "Kellermeister"), ("Fill a wine cellar with grands crus", "Remplir une cave à vin de grands crus", "Fülle einen Weinkühlschrank mit Grands Crus"),
    frame="challenge", reward=("xp", 200))
adv("sobriety", "rough_morning", "minecraft:potion", ("event", "sobriety"),
    ("Sobriety", "Sobriété", "Nüchternheit"), ("Stay sober for 14 days after stage 2", "Rester 14 jours sobre après le stade 2", "Bleibe 14 Tage nüchtern (nach Stufe 2)"),
    frame="challenge", reward=("xp", 100))
adv("new_liver", "sobriety", "tobacco:sobriety_notebook", ("event", "new_liver"),
    ("New Liver", "Foie neuf", "Neue Leber"), ("Go back to stage 0 from stage 4", "Revenir au stade 0 depuis le stade 4", "Kehre von Stufe 4 zu Stufe 0 zurück"), frame="challenge")
adv("rotgut", "cheers", "tobacco:rotgut", ("event", "rotgut"),
    ("Rotgut", "Tord-boyaux", "Fusel"), ("Drink rotgut", "Boire un tord-boyaux", "Trinke Fusel"), hidden=True)
adv("black_hole", "cheers", "minecraft:black_dye", ("event", "black_hole"),
    ("Blackout", "Trou noir", "Filmriss"), ("Fall into an alcohol coma", "Tomber dans le coma éthylique", "Falle ins Alkoholkoma"), hidden=True)
adv("tipsy_captain", "cheers", "minecraft:oak_boat", ("event", "tipsy_captain"),
    ("Tipsy Captain", "Capitaine pompette", "Beschwipster Kapitän"), ("Sail 100 blocks while very drunk", "Naviguer 100 blocs en bateau en étant très ivre",
                                                                     "Fahre 100 Blöcke Boot, während du sehr betrunken bist"), hidden=True)
adv("fire_and_flame", "fire_water", "minecraft:blaze_powder", ("event", "fire_and_flame"),
    ("All Fired Up", "Tout feu tout flamme", "Feuer und Flamme"), ("Catch fire drinking fire water", "S'enflammer en buvant de l'eau-de-feu", "Fange Feuer beim Trinken von Feuerwasser"), hidden=True)

# ------------------------------------------------------------------ extra milestones (tobacco)
OVERWORLD_SEEDS = SEEDS[:5]
adv("seed_bank", "root", "tobacco:criollo_seeds", ("has_all", OVERWORLD_SEEDS),
    ("Seed Bank", "Grainothèque", "Samenbank"), ("Collect the five Overworld tobacco seeds", "Réunir les cinq graines de tabac de l'Overworld",
                                                 "Sammle die fünf Tabaksamen der Oberwelt"), reward=("xp", 50))
adv("otherworldly", "seed_bank", "tobacco:crimson_seeds", ("has", ["tobacco:crimson_seeds", "tobacco:chorus_seeds"]),
    ("Not From Around Here", "Venu d'ailleurs", "Nicht von hier"), ("Get a Nether or End tobacco seed", "Obtenir une graine de tabac du Nether ou de l'End",
                                                                   "Erhalte einen Tabaksamen aus dem Nether oder dem End"))
adv("pipe_dream", "fermented_patience", "tobacco:wooden_pipe", ("has", ["tobacco:bamboo_pipe", "tobacco:wooden_pipe", "tobacco:meerschaum_pipe"]),
    ("Pipe Dream", "Rêve de fumée", "Pfeifentraum"), ("Carve a pipe at the pipe workshop", "Tailler une pipe à l'atelier de pipier",
                                                      "Schnitze eine Pfeife in der Pfeifenwerkstatt"))
adv("salt_of_the_earth", "fermented_patience", "tobacco:salt", ("has", ["tobacco:salt"]),
    ("Salt of the Earth", "Le sel de la terre", "Salz der Erde"), ("Collect salt from a salt pan", "Récolter du sel dans un marais salant",
                                                                   "Gewinne Salz in einer Salzpfanne"))
adv("its_electric", "secret_plans", "tobacco:combustion_generator", ("has", ["tobacco:combustion_generator"]),
    ("It's Electric", "Courant continu", "Unter Strom"), ("Craft a combustion generator", "Fabriquer un générateur à combustion",
                                                          "Baue einen Verbrennungsgenerator"))
adv("pack_of_twenty", "its_electric", "tobacco:cigarette_pack", ("has", ["tobacco:cigarette_pack", "tobacco:menthol_cigarette_pack", "tobacco:slim_cigarette_pack"]),
    ("Pack of Twenty", "Paquet de vingt", "Zwanzigerpack"), ("Pack cigarettes with the packager", "Emballer des cigarettes avec l'emballeuse",
                                                             "Verpacke Zigaretten mit der Verpackungsmaschine"))
adv("minty_fresh", "secret_plans", "tobacco:menthol_cigarette", ("has", ["tobacco:menthol_cigarette", "tobacco:menthol_snuff"]),
    ("Minty Fresh", "Fraîcheur mentholée", "Minzfrisch"), ("Make a menthol product", "Fabriquer un produit mentholé", "Stelle ein Mentholprodukt her"))
adv("cloud_chaser", "chemist", "tobacco:e_cigarette", ("has", ["tobacco:e_cigarette"]),
    ("Cloud Chaser", "Chasseur de nuages", "Wolkenjäger"), ("Build an e-cigarette", "Assembler une cigarette électronique", "Baue eine E-Zigarette"))
adv("luxury_item", "chemist", "tobacco:luxury_cigar", ("has", ["tobacco:luxury_cigar"]),
    ("Luxury Item", "Article de luxe", "Luxusartikel"), ("Age a cigar in the humidor", "Affiner un cigare dans l'humidor", "Lass eine Zigarre im Humidor reifen"))
adv("helping_hand", "first_puff", "tobacco:nicotine_gum", ("consume", ["tobacco:nicotine_gum", "tobacco:nicotine_patch"]),
    ("A Helping Hand", "Un coup de pouce", "Eine helfende Hand"), ("Use a nicotine gum or patch", "Utiliser une gomme ou un patch à la nicotine",
                                                                  "Benutze einen Nikotinkaugummi oder ein Nikotinpflaster"))
adv("no_smoking", "first_puff", "tobacco:no_smoking_sign", ("placed", "tobacco:no_smoking_sign"),
    ("No Smoking", "Interdit de fumer", "Rauchen verboten"), ("Place a No Smoking sign", "Poser un panneau Interdit de fumer",
                                                              "Stelle ein Rauchverbotsschild auf"))

# ------------------------------------------------------------------ extra milestones (alcohol)
BARRELS = [f"tobacco:{w}_aging_barrel" for w in ("oak", "dark_oak", "cherry", "birch", "nether")]
adv("honey_wine", "yeast_mother", "tobacco:mead", ("has", ["tobacco:mead"]),
    ("Honey Wine", "Vin de miel", "Honigwein"), ("Ferment a mead", "Fermenter un hydromel", "Vergäre einen Met"))
adv("orchard_fresh", "yeast_mother", "tobacco:cider", ("has", ["tobacco:cider"]),
    ("Orchard Fresh", "Fraîcheur du verger", "Frisch vom Obstgarten"), ("Ferment a cider", "Fermenter un cidre", "Vergäre einen Cidre"))
adv("malted", "yeast_mother", "tobacco:malt", ("has", ["tobacco:malt"]),
    ("Malted", "Maltage", "Gemälzt"), ("Turn sprouted barley into malt", "Transformer de l'orge germée en malt", "Verarbeite gekeimte Gerste zu Malz"))
adv("rice_wine", "yeast_mother", "tobacco:sake", ("has", ["tobacco:sake"]),
    ("Rice Wine", "Vin de riz", "Reiswein"), ("Brew sake", "Brasser du saké", "Braue Sake"))
adv("barrel_bound", "winemaker", "tobacco:oak_aging_barrel", ("has", BARRELS),
    ("Barrel Bound", "Mise en fût", "Ab ins Fass"), ("Craft an aging barrel", "Fabriquer un fût de vieillissement", "Baue ein Reifefass"))
adv("cooper", "barrel_bound", "tobacco:nether_aging_barrel", ("has_all", BARRELS),
    ("Cooper", "Tonnelier", "Böttcher"), ("Own all five aging barrels", "Posséder les cinq fûts de vieillissement", "Besitze alle fünf Reifefässer"),
    frame="challenge", reward=("xp", 100))
adv("bubbly", "sommelier", "tobacco:sparkling_wine", ("has", ["tobacco:sparkling_wine"]),
    ("Bubbly", "Ça pétille", "Prickelnd"), ("Make sparkling wine at the bottler", "Faire un vin pétillant à l'embouteilleuse",
                                            "Stelle Schaumwein in der Abfüllanlage her"))
adv("desert_spirit", "heart_of_run", "tobacco:tequila", ("has", ["tobacco:tequila"]),
    ("Desert Spirit", "Esprit du désert", "Wüstengeist"), ("Distil tequila", "Distiller de la tequila", "Brenne Tequila"))
adv("pirates_treasure", "heart_of_run", "tobacco:aged_rum", ("has", ["tobacco:aged_rum"]),
    ("Pirate's Treasure", "Trésor de pirate", "Piratenschatz"), ("Age a white rum for 10 days", "Vieillir un rhum blanc pendant 10 jours",
                                                                 "Lagere einen weißen Rum 10 Tage"), reward=("xp", 50))
adv("continuous_flow", "heart_of_run", "tobacco:distillation_column", ("has", ["tobacco:distillation_column"]),
    ("Continuous Flow", "Flux continu", "Kontinuierlicher Fluss"), ("Build a distillation column", "Construire une colonne de distillation",
                                                                    "Baue eine Destillationskolonne"))
adv("shaken", "heart_of_run", "tobacco:mojito", ("has", ["tobacco:mojito", "tobacco:gin_tonic", "tobacco:grog", "tobacco:sailors_coffee"]),
    ("Shaken, Not Stirred", "Au shaker", "Geschüttelt, nicht gerührt"), ("Mix a cocktail at the bar counter", "Préparer un cocktail au comptoir",
                                                                          "Mixe einen Cocktail an der Theke"))

# ------------------------------------------------------------------ quest book
adv("field_notes", "root", "tobacco:quest_book", ("has", ["tobacco:quest_book"]),
    ("Field Notes", "Carnet de terrain", "Feldnotizen"), ("Get a quest book", "Obtenir un carnet de quêtes", "Erhalte ein Questbuch"))
adv("quest_master", "field_notes", "tobacco:golden_mug", ("event", "quest_master"),
    ("Mission Accomplished", "Mission accomplie", "Mission erfüllt"), ("Claim every quest in the quest book", "Réclamer toutes les quêtes du carnet",
                                                                       "Schließe jede Quest im Questbuch ab"), frame="challenge", reward=("xp", 300))

assert len(A) == 78, len(A)
