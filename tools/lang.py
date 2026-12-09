"""All translations (en_us, fr_fr, de_de). French is the reference language of the spec."""
import content as C
from advancements_def import A as ADVANCEMENTS
from quests_def import CHAPTERS as QUEST_CHAPTERS, Q as QUESTS

NS = "tobacco"
EN, FR, DE = {}, {}, {}


def t(key, en, fr, de):
    EN[key], FR[key], DE[key] = en, fr, de


# ------------------------------------------------------------------ names
for table, prefix in ((C.TOBACCO_PRODUCTS, "item"), (C.TOBACCO_MATERIALS, "item"), (C.ACCESSORIES, "item"), (C.ALCOHOL_ITEMS, "item")):
    for i, (en, fr, de) in table.items():
        t(f"{prefix}.{NS}.{i}", en, fr, de)
for d, (en, fr, de, *_rest) in C.DRINKS.items():
    t(f"item.{NS}.{d}", en, fr, de)
for v, (en, fr, de, *_rest) in C.VARIETIES.items():
    t(f"item.{NS}.{v}_seeds", f"{en} Tobacco Seeds", f"Graines de tabac {fr}", f"{de}-Tabaksamen")
    t(f"block.{NS}.{v}_tobacco", f"{en} Tobacco", f"Tabac {fr}", f"{de}-Tabak")
    t(f"variety.{NS}.{v}", en, fr, de)
for b, (en, fr, de, *_rest) in C.BLOCKS.items():
    t(f"block.{NS}.{b}", en, fr, de)
for b, (en, fr, de, *_rest) in list(C.CROPS.items()) + list(C.BUSHES.items()) + list(C.WILD.items()):
    t(f"block.{NS}.{b}", en, fr, de)
t(f"block.{NS}.keg", "Keg", "Tonnelet", "Fässchen")
for e, (en, fr, de) in C.MOD_EFFECTS.items():
    t(f"effect.{NS}.{e}", en, fr, de)
for p, (en, fr, de) in C.PROFESSIONS.items():
    t(f"entity.minecraft.villager.{NS}.{p}", en, fr, de)
for liquid, (en, fr, de) in {"wort": ("Wort for %s", "Moût pour %s", "Würze für %s"), "mash": ("Mash for %s", "Trempe pour %s", "Maische für %s"),
                             "wash": ("Wash for %s", "Vin de distillation pour %s", "Brennwein für %s")}.items():
    t(f"item.{NS}.{liquid}.of", en, fr, de)
for vessel, (en, fr, de) in {"mug": ("Mug of %s", "Chope de %s", "Krug %s"), "wine_glass": ("Glass of %s", "Verre de %s", "Glas %s"),
                             "shot_glass": ("Shot of %s", "Shot de %s", "Schnaps: %s")}.items():
    t(f"item.{NS}.vessel.{vessel}", en, fr, de)

t(f"itemGroup.{NS}", "Tabac & Co", "Tabac & Co", "Tabac & Co")
t(f"itemGroup.{NS}.cellar", "Tabac & Co — Cellar", "Tabac & Co — Cave", "Tabac & Co — Keller")
STATIONS = {"rolling_table": ("Rolling Table", "Table de roulage", "Zigarettenwerkbank"), "cigar_table": ("Cigar Table", "Table à cigares", "Zigarrentisch"),
            "pipe_workshop": ("Pipe Workshop", "Atelier de pipier", "Pfeifenwerkstatt"), "electronics_bench": ("Electronics Bench", "Établi d'électronique", "Elektronikwerkbank"),
            "bar_counter": ("Bar Counter", "Comptoir de bar", "Bartresen")}
for s, names in STATIONS.items():
    t(f"container.{NS}.{s}", *names)

# ------------------------------------------------------------------ tooltips
t("tooltip.tobacco.quality", "Quality: %s", "Qualité : %s", "Qualität: %s")
for q in "cbas":
    t(f"quality.tobacco.{q}", q.upper(), q.upper(), q.upper())
t("tooltip.tobacco.variety", "Variety: %s", "Variété : %s", "Sorte: %s")
t("tooltip.tobacco.genetics", "Yield %s · Nicotine %s · Aroma %s", "Rendement %s · Nicotine %s · Arôme %s", "Ertrag %s · Nikotin %s · Aroma %s")
t("tooltip.tobacco.genetics_hidden", "Grades: use a magnifier", "Notes : utilisez une loupe", "Noten: benutze eine Lupe")
t("tooltip.tobacco.hybrid", "Hybrid", "Hybride", "Hybride")
t("tooltip.tobacco.filtered", "Filtered", "Avec filtre", "Mit Filter")
t("tooltip.tobacco.needs_fire", "Needs matches or a lighter", "Demande des allumettes ou un briquet", "Benötigt Streichhölzer oder ein Feuerzeug")
t("tooltip.tobacco.needs_cutter", "Open it with a cigar cutter", "À ouvrir avec un coupe-cigare", "Mit einem Zigarrenschneider öffnen")
t("tooltip.tobacco.smokeless", "Smokeless", "Sans fumée", "Rauchfrei")
t("tooltip.tobacco.pipe", "%s fillings left", "%s bourrées restantes", "Noch %s Füllungen")
t("tooltip.tobacco.vape_liquid", "E-liquid: %s / %s puffs", "E-liquide : %s / %s bouffées", "E-Liquid: %s / %s Züge")
t("tooltip.tobacco.vape_charge", "Battery: %s / %s puffs", "Batterie : %s / %s bouffées", "Akku: %s / %s Züge")
t("tooltip.tobacco.vape_refill", "Refill: use it with an e-liquid in the other hand", "Recharge : utiliser avec un e-liquide dans l'autre main",
  "Nachfüllen: mit E-Liquid in der anderen Hand benutzen")
t("tooltip.tobacco.pack", "%s cigarettes left", "%s cigarettes restantes", "Noch %s Zigaretten")
t("tooltip.tobacco.case", "%s / %s", "%s / %s", "%s / %s")
t("tooltip.tobacco.servings", "Servings: %s / %s", "Portions : %s / %s", "Portionen: %s / %s")
t("tooltip.tobacco.aged", "Aged %s days %s", "Vieilli %s jours %s", "%s Tage gereift %s")
t("tooltip.tobacco.flawed", "Tails left in: effects halved", "Queues gardées : effets réduits de moitié", "Mit Nachlauf: halbe Wirkung")
t("tooltip.tobacco.fresh", "Fresh from the tap", "Fraîche à la tireuse", "Frisch gezapft")
t("tooltip.tobacco.alcohol_free", "Alcohol-free", "Sans alcool", "Alkoholfrei")
t("tooltip.tobacco.empty", "Empty", "Vide", "Leer")
t("tooltip.tobacco.contains", "%s (%s / %s)", "%s (%s / %s)", "%s (%s / %s)")
for w, (en, fr, de) in {"oak": ("(oak)", "(chêne)", "(Eiche)"), "dark_oak": ("(dark oak)", "(chêne noir)", "(Schwarzeiche)"), "cherry": ("(cherry)", "(cerisier)", "(Kirsche)"),
                        "birch": ("(birch)", "(bouleau)", "(Birke)"), "nether": ("(Nether wood)", "(bois du Nether)", "(Netherholz)")}.items():
    t(f"wood.tobacco.{w}", en, fr, de)

# ------------------------------------------------------------------ messages
M = {
    "underwater": ("You can't smoke underwater", "Impossible de fumer sous l'eau", "Unter Wasser kann man nicht rauchen"),
    "rain": ("The rain puts it out", "La pluie l'éteint", "Der Regen löscht sie aus"),
    "no_fire": ("You need matches or a lighter", "Il vous faut des allumettes ou un briquet", "Du brauchst Streichhölzer oder ein Feuerzeug"),
    "no_pipe_tobacco": ("No pipe tobacco in your inventory", "Pas de tabac à pipe dans l'inventaire", "Kein Pfeifentabak im Inventar"),
    "vape_empty": ("The e-liquid is empty", "L'e-liquide est vide", "Das E-Liquid ist leer"),
    "vape_flat": ("The battery is flat: use a vape charger", "La batterie est vide : utilisez un chargeur", "Der Akku ist leer: benutze ein Ladegerät"),
    "vape_refilled": ("E-cigarette refilled", "Cigarette électronique rechargée", "E-Zigarette nachgefüllt"),
    "no_smoking_zone": ("No smoking here", "Interdit de fumer ici", "Rauchen hier verboten"),
    "disabled": ("This product is disabled on this server", "Ce produit est désactivé sur ce serveur", "Dieses Produkt ist auf diesem Server deaktiviert"),
    "daily_limit": ("Daily limit reached", "Limite quotidienne atteinte", "Tageslimit erreicht"),
    "lighter_refilled": ("Lighter refilled", "Briquet rechargé", "Feuerzeug nachgefüllt"),
    "craving": ("You are craving a smoke...", "Une envie vous prend...", "Du hast Lust auf eine..."),
    "craving_resisted": ("Ten cravings resisted: one day gained on your quit counter", "Dix envies résistées : un jour gagné sur le compteur",
                         "Zehn Verlangen widerstanden: ein Tag gewonnen"),
    "stage_down": ("Dependency down to: %s", "Dépendance redescendue : %s", "Abhängigkeit gesunken: %s"),
    "alcohol_stage_down": ("Alcohol dependency down to: %s", "Dépendance à l'alcool redescendue : %s", "Alkoholabhängigkeit gesunken: %s"),
    "cant_sleep": ("You can't sleep without a smoke", "Impossible de dormir sans une prise", "Ohne Zigarette kannst du nicht schlafen"),
    "coma": ("You passed out...", "Vous vous êtes évanoui...", "Du bist ohnmächtig geworden..."),
    "magnifier": ("Yield %s · Nicotine %s · Aroma %s", "Rendement %s · Nicotine %s · Arôme %s", "Ertrag %s · Nikotin %s · Aroma %s"),
    "notebook.nicotine": ("Stage: %s · Clean days: %s · Lungs: %s · Nicotine: %s", "Stade : %s · Jours sans prise : %s · Poumons : %s · Nicotine : %s",
                          "Stufe: %s · Tage ohne: %s · Lunge: %s · Nikotin: %s"),
    "notebook.alcohol": ("Stage: %s · Sober days: %s · Liver: %s · Blood alcohol: %s", "Stade : %s · Jours sobres : %s · Foie : %s · Alcoolémie : %s",
                         "Stufe: %s · Nüchterne Tage: %s · Leber: %s · Blutalkohol: %s"),
    "hookah.full": ("All 4 hoses are taken", "Les 4 tuyaux sont pris", "Alle 4 Schläuche sind belegt"),
    "vending.offline": ("The vending machine has no power", "Le distributeur n'a pas d'énergie", "Der Automat hat keinen Strom"),
    "vending.empty": ("Nothing for sale", "Rien à vendre", "Nichts zu verkaufen"),
    "vending.price": ("Price: %s × %s", "Prix : %s × %s", "Preis: %s × %s"),
    "vending.full": ("The cash box is full", "La caisse est pleine", "Die Kasse ist voll"),
    "tap.empty": ("No beer on tap (or no power)", "Pas de bière à la tireuse (ou pas d'énergie)", "Kein Bier im Zapfhahn (oder kein Strom)"),
    "tank": ("%s: %s / %s mB", "%s : %s / %s mB", "%s: %s / %s mB"),
    "tank.empty": ("Empty tank", "Réservoir vide", "Leerer Tank"),
    "broken": ("Repair it: %s iron ingots, then a redstone dust", "À réparer : %s lingots de fer, puis une poudre de redstone",
               "Reparieren: %s Eisenbarren, dann ein Redstone-Staub"),
}
for k, v in M.items():
    t(f"message.tobacco.{k}", *v)

STAGES = [("Non-smoker", "Non-fumeur", "Nichtraucher"), ("Occasional", "Occasionnel", "Gelegentlich"), ("Regular", "Habitué", "Gewohnheit"),
          ("Dependent", "Dépendant", "Abhängig"), ("Addicted", "Accro", "Süchtig")]
ASTAGES = [("Sober", "Sobre", "Nüchtern"), ("Occasional", "Occasionnel", "Gelegentlich"), ("Regular", "Habitué", "Gewohnheit"),
           ("Dependent", "Dépendant", "Abhängig"), ("Addicted", "Accro", "Süchtig")]
for i, s in enumerate(STAGES):
    t(f"stage.tobacco.{i}", *s)
for i, s in enumerate(ASTAGES):
    t(f"stage.tobacco.alcohol.{i}", *s)

t("commands.tobacco.stats", "%s — nicotine %s, tolerance %s, stage %s (cumulative %s), lung health %s, clean days %s",
  "%s — nicotine %s, tolérance %s, stade %s (cumul %s), santé pulmonaire %s, jours sans prise %s",
  "%s — Nikotin %s, Toleranz %s, Stufe %s (gesamt %s), Lunge %s, Tage ohne %s")
t("commands.tobacco.stats_alcohol", "alcohol %s, tolerance %s, stage %s (cumulative %s), liver health %s, sober days %s",
  "alcool %s, tolérance %s, stade %s (cumul %s), santé du foie %s, jours sobres %s",
  "Alkohol %s, Toleranz %s, Stufe %s (gesamt %s), Leber %s, nüchterne Tage %s")
t("commands.tobacco.set", "Set %s to %s for %s player(s)", "%s réglé à %s pour %s joueur(s)", "%s auf %s gesetzt für %s Spieler")
t("commands.tobacco.reset", "Reset data for %s player(s)", "Données réinitialisées pour %s joueur(s)", "Daten für %s Spieler zurückgesetzt")

# ------------------------------------------------------------------ GUI
G = {
    "crank": ("Crank", "Manivelle", "Kurbel"),
    "crank_hint": ("Click to work the machine by hand (or sneak + right-click the block)", "Cliquez pour actionner la machine à la main (ou accroupi + clic droit sur le bloc)", "Klicken, um die Maschine von Hand zu betreiben (oder Schleichen + Rechtsklick auf den Block)"),
    "energy": ("%s / %s FE", "%s / %s FE", "%s / %s FE"),
    "water": ("Water: %s / %s mB", "Eau : %s / %s mB", "Wasser: %s / %s mB"),
    "burn": ("Burning: %s%%", "Combustion : %s %%", "Brennt: %s %%"),
    "humidity": ("Humidity %s%%", "Humidité %s %%", "Feuchte %s %%"),
    "temperature": ("%s °C", "%s °C", "%s °C"),
    "zone.heads": ("Heads", "Têtes", "Vorlauf"),
    "zone.heart": ("Heart", "Cœur", "Mittellauf"),
    "zone.tails": ("Tails", "Queues", "Nachlauf"),
    "cut_start": ("Collect", "Récolter", "Auffangen"),
    "cut_stop": ("Cut", "Couper", "Abtrennen"),
    "cut_waiting": ("Wait for the heart, then Collect", "Attendez le cœur, puis Récolter", "Warte auf den Mittellauf, dann Auffangen"),
    "cut_collecting": ("Collecting... Cut before the tails", "Récolte... Coupez avant les queues", "Auffangen... vor dem Nachlauf abtrennen"),
    "cut_done": ("Cut done", "Coupe faite", "Abgetrennt"),
    "redstone.always": ("Always", "Toujours", "Immer"),
    "redstone.high": ("Signal", "Signal", "Signal"),
    "redstone.low": ("No signal", "Sans signal", "Ohne Signal"),
    "face.none": ("None", "Aucune", "Keine"),
    "face.input": ("Input", "Entrée", "Eingang"),
    "face.output": ("Output", "Sortie", "Ausgang"),
    "face.both": ("Both", "Les deux", "Beides"),
    "face.none.desc": ("Closed to hoppers and pipes", "Fermée aux entonnoirs et tuyaux", "Für Trichter und Rohre geschlossen"),
    "face.input.desc": ("Hoppers and pipes can insert items here", "Entonnoirs et tuyaux peuvent insérer ici", "Trichter und Rohre können hier einfügen"),
    "face.output.desc": ("Finished items can be pulled out here", "Les produits finis peuvent être extraits ici", "Fertige Gegenstände können hier entnommen werden"),
    "face.both.desc": ("Insert ingredients and pull products here", "Insérer les ingrédients et extraire les produits ici", "Zutaten einfügen und Produkte entnehmen"),
    "side_tooltip": ("%s side (%s): %s", "Côté %s (%s) : %s", "Seite %s (%s): %s"),
    "side.front": ("front", "avant", "vorne"),
    "side.back": ("back", "arrière", "hinten"),
    "side.left": ("left", "gauche", "links"),
    "side.right": ("right", "droit", "rechts"),
    "side.top": ("top", "haut", "oben"),
    "side.bottom": ("bottom", "bas", "unten"),
    "side.front.short": ("F", "Av", "V"),
    "side.back.short": ("B", "Ar", "H"),
    "side.left.short": ("L", "G", "L"),
    "side.right.short": ("R", "D", "R"),
    "side.top.short": ("T", "H", "O"),
    "side.bottom.short": ("Bo", "B", "U"),
    "sides": ("Sides", "Côtés", "Seiten"),
    "redstone": ("Redstone", "Redstone", "Redstone"),
    "redstone.always.desc": ("Runs whatever the redstone signal", "Fonctionne quel que soit le signal", "Läuft unabhängig vom Signal"),
    "redstone.high.desc": ("Runs only while powered by redstone", "Fonctionne seulement avec un signal redstone", "Läuft nur mit Redstone-Signal"),
    "redstone.low.desc": ("Stops while powered by redstone", "S'arrête quand elle reçoit un signal redstone", "Stoppt bei Redstone-Signal"),
    "click_to_change": ("Click to change", "Cliquez pour changer", "Klicken zum Ändern"),
    "energy_title": ("Energy", "Énergie", "Energie"),
    "energy_usage": ("Uses %s FE/t while working", "Consomme %s FE/t en marche", "Verbraucht %s FE/t im Betrieb"),
    "progress": ("Progress: %s%%", "Progression : %s %%", "Fortschritt: %s %%"),
    "upgrade_slot": ("Upgrade slot", "Emplacement d'amélioration", "Upgrade-Platz"),
    "upgrade_speed": ("Speed module: x2 speed, x3 FE", "Module de vitesse : vitesse x2, FE x3", "Geschwindigkeitsmodul: Tempo x2, FE x3"),
    "upgrade_efficiency": ("Efficiency module: -30% FE", "Module d'efficacité : -30 % de FE", "Effizienzmodul: -30 % FE"),
    "sponge": ("Wet sponge", "Éponge mouillée", "Nasser Schwamm"),
    "humidity_hint": ("Cigars age between 60% and 75%. FE keeps it there; a wet sponge refreshes it once.",
                      "Les cigares vieillissent entre 60 et 75 %. Le FE la maintient ; une éponge mouillée la remonte une fois.",
                      "Zigarren reifen zwischen 60 und 75 %. FE hält sie dort; ein nasser Schwamm hebt sie einmal an."),
    "cut_help": ("Collect once the needle enters the green heart, cut before it leaves it.",
                 "Récoltez quand l'aiguille entre dans le cœur vert, coupez avant qu'elle n'en sorte.",
                 "Auffangen, wenn die Nadel den grünen Mittellauf erreicht, vor dem Verlassen abtrennen."),
    "price": ("Price", "Prix", "Preis"),
    "price_hint": ("Put the price of one item here (e.g. 3 emeralds)", "Placez ici le prix d'un objet (ex. 3 émeraudes)", "Preis pro Gegenstand hier ablegen (z. B. 3 Smaragde)"),
    "earnings": ("Earnings", "Recettes", "Einnahmen"),
    "status.idle": ("Idle", "En attente", "Bereit"),
    "status.idle.hint": ("Add the ingredients of a recipe (click the arrow with JEI to see them)", "Ajoutez les ingrédients d'une recette (cliquez sur la flèche avec JEI)", "Zutaten eines Rezepts einlegen (mit JEI auf den Pfeil klicken)"),
    "status.working": ("Working", "En marche", "Läuft"),
    "status.working.hint": ("Everything is fine", "Tout va bien", "Alles in Ordnung"),
    "status.no_power": ("No power", "Pas d'énergie", "Keine Energie"),
    "status.no_power.hint": ("Connect a generator, a battery or any FE source", "Branchez un générateur, une batterie ou toute source de FE", "Generator, Batterie oder FE-Quelle anschließen"),
    "status.no_heat": ("Needs heat", "Chaleur requise", "Braucht Hitze"),
    "status.no_heat.hint": ("Place a fire, lit campfire, lava or magma under the block", "Placez un feu, un feu de camp allumé, de la lave ou du magma sous le bloc", "Feuer, Lagerfeuer, Lava oder Magma unter den Block setzen"),
    "status.no_sun": ("Needs sun", "Soleil requis", "Braucht Sonne"),
    "status.no_sun.hint": ("Works by day, without rain, under open sky", "Fonctionne le jour, sans pluie, à ciel ouvert", "Arbeitet tagsüber, ohne Regen, unter freiem Himmel"),
    "status.redstone": ("Redstone off", "Redstone : arrêt", "Redstone: aus"),
    "status.redstone.hint": ("Change the redstone mode in the side panel", "Changez le mode redstone dans le panneau latéral", "Redstone-Modus im Seitenfeld ändern"),
    "status.output_full": ("Output full", "Sortie pleine", "Ausgabe voll"),
    "status.output_full.hint": ("Take the products out", "Retirez les produits", "Produkte entnehmen"),
    "status.crank": ("Work by hand", "À actionner", "Von Hand"),
    "status.crank.hint": ("Click the crank button (or sneak + right-click the block)", "Cliquez sur la manivelle (ou accroupi + clic droit sur le bloc)", "Kurbel klicken (oder Schleichen + Rechtsklick auf den Block)"),
    "status.no_fuel": ("No fuel", "Sans combustible", "Kein Brennstoff"),
    "status.no_fuel.hint": ("Coal, wood or dried tobacco stalks", "Charbon, bois ou tiges de tabac séchées", "Kohle, Holz oder getrocknete Tabakstängel"),
    "status.energy_full": ("Full", "Plein", "Voll"),
    "status.energy_full.hint": ("Energy buffer full: connect machines or a battery", "Réserve pleine : branchez des machines ou une batterie", "Speicher voll: Maschinen oder Batterie anschließen"),
    "status.aging": ("Aging", "Vieillit", "Reift"),
    "status.aging.hint": ("Time passes even while the chunk is unloaded", "Le temps compte même chunk déchargé", "Die Zeit läuft auch bei entladenem Chunk"),
    "status.too_dry": ("Too dry", "Trop sec", "Zu trocken"),
    "status.too_dry.hint": ("Power it with FE or put a wet sponge in the sponge slot", "Alimentez en FE ou placez une éponge mouillée", "Mit FE versorgen oder nassen Schwamm einlegen"),
}
for k, v in G.items():
    t(f"gui.tobacco.{k}", *v)
for d, names in {"down": ("bottom", "bas", "unten"), "up": ("top", "haut", "oben"), "north": ("north", "nord", "Norden"),
                 "south": ("south", "sud", "Süden"), "west": ("west", "ouest", "Westen"), "east": ("east", "est", "Osten")}.items():
    t(f"direction.tobacco.{d}", *names)

t("screen.tobacco.warning.title", "Tabac & Co — Warning", "Tabac & Co — Avertissement", "Tabac & Co — Warnung")
t("screen.tobacco.warning.text",
  "This mod depicts tobacco and alcohol in a fictional game setting. It is intended for adult players and does not promote smoking or drinking. "
  "In real life, tobacco and alcohol are addictive and seriously harm your health. Need help quitting? Talk to a doctor or a local helpline.",
  "Ce mod représente le tabac et l'alcool dans un cadre de jeu fictif. Il s'adresse à des joueurs adultes et n'incite ni à fumer ni à boire. "
  "Dans la vraie vie, le tabac et l'alcool rendent dépendant et nuisent gravement à la santé. Besoin d'aide pour arrêter ? Parlez-en à un médecin, "
  "appelez Tabac Info Service (39 89) ou Alcool Info Service (0 980 980 930).",
  "Diese Mod zeigt Tabak und Alkohol in einem fiktiven Spielumfeld. Sie richtet sich an erwachsene Spieler und fordert weder zum Rauchen noch zum "
  "Trinken auf. Im echten Leben machen Tabak und Alkohol süchtig und schaden der Gesundheit schwer. Hilfe beim Aufhören? Sprich mit einer Ärztin "
  "oder einem Arzt oder einer Beratungsstelle.")
t("screen.tobacco.warning.dont_show", "Don't show again", "Ne plus afficher", "Nicht mehr anzeigen")

SUBS = {"match_strike": ("Match strikes", "Allumette craquée", "Streichholz zündet"), "lighter_flick": ("Lighter clicks", "Briquet", "Feuerzeug klickt"),
        "inhale": ("Someone inhales", "Inspiration", "Jemand inhaliert"), "exhale": ("Someone exhales smoke", "Expiration de fumée", "Rauch wird ausgeatmet"),
        "cough_light": ("Light cough", "Petite toux", "Leichter Husten"), "cough_medium": ("Cough", "Toux", "Husten"),
        "cough_heavy": ("Coughing fit", "Quinte de toux", "Hustenanfall"), "sneeze": ("Sneeze", "Éternuement", "Niesen"),
        "spit": ("Someone spits", "Crachat", "Jemand spuckt"), "hookah_bubble": ("Hookah bubbles", "Glouglou de chicha", "Shisha blubbert"),
        "ember_sizzle": ("Ember sizzles", "Grésillement de braise", "Glut knistert"), "cigarette_machine": ("Cigarette machine runs", "Machine à cigarettes",
                                                                                                            "Zigarettenmaschine läuft"),
        "fermentation_bubbles": ("Fermentation bubbles", "Bulles de fermentation", "Gärblasen"), "hiccup": ("Hiccup", "Hoquet", "Schluckauf"),
        "cork_pop": ("Cork pops", "Bouchon qui saute", "Korken knallt")}
for k, v in SUBS.items():
    t(f"subtitles.tobacco.{k}", *v)

# ------------------------------------------------------------------ advancements
for aid, a in ADVANCEMENTS.items():
    t(f"advancements.tobacco.{aid}.title", *a["title"])
    t(f"advancements.tobacco.{aid}.description", *a["desc"])

# ------------------------------------------------------------------ quest book
for qid, q in QUESTS.items():
    t(f"quest.tobacco.{qid}.title", *q["title"])
    t(f"quest.tobacco.{qid}.description", *q["desc"])
t("item.tobacco.quest_book.tooltip", "Quests, tasks and rewards. Use to open.", "Quêtes, tâches et récompenses. Utiliser pour ouvrir.",
  "Quests, Aufgaben und Belohnungen. Zum Öffnen benutzen.")
for cid, (_icon, *names) in QUEST_CHAPTERS.items():
    t(f"quest.tobacco.chapter.{cid}", *names)
for k, v in {
    "title": ("Quest Book", "Carnet de quêtes", "Questbuch"),
    "tasks": ("Tasks", "Tâches", "Aufgaben"),
    "rewards": ("Rewards", "Récompenses", "Belohnungen"),
    "requires": ("Complete first:", "Terminez d'abord :", "Zuerst abschließen:"),
    "claim": ("Claim", "Réclamer", "Abholen"),
    "claimed": ("Claimed", "Réclamée", "Abgeholt"),
    "in_progress": ("In progress", "En cours", "In Arbeit"),
    "locked": ("Locked", "Verrouillée", "Gesperrt"),
    "ready": ("Ready to claim!", "Prête à réclamer !", "Bereit zum Abholen!"),
    "advancement": ("Advancement: %s", "Progrès : %s", "Fortschritt: %s"),
    "have": ("Have %2$s× %1$s", "Avoir %2$s× %1$s", "Besitze %2$s× %1$s"),
    "deliver": ("Hand in %2$s× %1$s", "Remettre %2$s× %1$s", "Gib %2$s× %1$s ab"),
    "xp": ("%s XP", "%s XP", "%s EP"),
    "progress": ("%s/%s quests", "%s/%s quêtes", "%s/%s Quests"),
    "empty": ("No quests in this chapter.", "Aucune quête dans ce chapitre.", "Keine Quests in diesem Kapitel."),
    "claimed_message": ("Quest complete: %s", "Quête terminée : %s", "Quest abgeschlossen: %s"),
    "ready_message": ("A quest is ready to claim in your quest book: %s", "Une quête est prête dans votre carnet : %s",
                      "Eine Quest in deinem Questbuch ist bereit: %s"),
}.items():
    t(f"quest.tobacco.ui.{k}", *v)

# ------------------------------------------------------------------ config
CFG = {
    "tobacco": ("Tobacco", "Tabac", "Tabak"), "alcohol": ("Alcohol", "Alcool", "Alkohol"),
    "health_enabled": ("Lung health", "Santé pulmonaire", "Lungengesundheit"),
    "addiction_enabled": ("Dependency and withdrawal", "Dépendance et manque", "Abhängigkeit und Entzug"),
    "addiction_speed": ("Dependency speed", "Vitesse de dépendance", "Abhängigkeitsgeschwindigkeit"),
    "realism_mode": ("Realism mode", "Mode de réalisme", "Realismusmodus"),
    "passive_smoke": ("Passive smoke", "Fumée passive", "Passivrauchen"),
    "cigarette_fire": ("Cigarette butts start fires", "Les mégots mettent le feu", "Stummel lösen Brände aus"),
    "vape_overcharge_explosion": ("Overcharged vapes can explode", "Les vapes surchargées peuvent exploser", "Überladene Vapes können explodieren"),
    "disabled_families": ("Disabled product families", "Familles de produits désactivées", "Deaktivierte Produktfamilien"),
    "daily_limit": ("Daily limit (health and dependency off)", "Limite quotidienne (santé et dépendance coupées)", "Tageslimit (Gesundheit und Abhängigkeit aus)"),
    "nicotine_decay_seconds": ("Nicotine decay (seconds per point)", "Baisse de nicotine (secondes par point)", "Nikotinabbau (Sekunden pro Punkt)"),
    "drying_time": ("Drying time (ticks)", "Temps de séchage (ticks)", "Trocknungszeit (Ticks)"),
    "rain_mold_seconds": ("Rain exposure before mold (seconds)", "Pluie avant moisissure (secondes)", "Regen bis Schimmel (Sekunden)"),
    "fe_cost_multiplier": ("FE cost multiplier", "Multiplicateur de coût FE", "FE-Kostenmultiplikator"),
    "give_quest_book": ("Give a quest book on first join", "Donner un carnet de quêtes à la première connexion", "Questbuch beim ersten Beitritt geben"),
    "alcohol_enabled": ("Alcohol branch", "Filière alcool", "Alkoholzweig"),
    "alcohol_addiction_enabled": ("Alcohol dependency", "Dépendance à l'alcool", "Alkoholabhängigkeit"),
    "liver_health_enabled": ("Liver health", "Santé du foie", "Lebergesundheit"),
    "alcohol_coma": ("Alcohol coma", "Coma éthylique", "Alkoholkoma"),
    "methanol_enabled": ("Rotgut from bad cuts", "Tord-boyaux si mauvaise coupe", "Fusel bei schlechtem Schnitt"),
    "drunk_chat": ("Drunk chat", "Tchat d'ivrogne", "Betrunkener Chat"),
    "milk_clears_alcohol": ("Milk clears alcohol", "Le lait efface l'alcool", "Milch baut Alkohol ab"),
    "warning_screen": ("Warning screen", "Écran d'avertissement", "Warnbildschirm"),
    "hud_position": ("Gauge position", "Position de la jauge", "Position der Anzeige"),
    "drunk_camera_intensity": ("Camera sway intensity", "Intensité de l'oscillation", "Stärke des Kamerawackelns"),
    "withdrawal_vignette": ("Withdrawal vignette", "Vignette de manque", "Entzugsvignette"),
    "reduced_particles": ("Fewer particles", "Moins de particules", "Weniger Partikel"),
}
for k, v in CFG.items():
    t(f"tobacco.configuration.{k}", *v)
t("tobacco.configuration.title", "Tabac & Co", "Tabac & Co", "Tabac & Co")
t("tobacco.configuration.section.tobacco.server.toml", "Server", "Serveur", "Server")
t("tobacco.configuration.section.tobacco.server.toml.title", "Tabac & Co — Server", "Tabac & Co — Serveur", "Tabac & Co — Server")
t("tobacco.configuration.section.tobacco.client.toml", "Client", "Client", "Client")
t("tobacco.configuration.section.tobacco.client.toml.title", "Tabac & Co — Client", "Tabac & Co — Client", "Tabac & Co — Client")

import lang_book  # noqa: E402

lang_book.add(t)

LANG = {"en_us": EN, "fr_fr": FR, "de_de": DE}
