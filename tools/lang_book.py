"""Translations for the JEI / Jade integrations and the Patchouli book (Almanach du planteur)."""


def add(t):
    t("jei.tobacco.time", "Time: %s", "Durée : %s", "Dauer: %s")
    t("jei.tobacco.water", "Water: %s mB", "Eau : %s mB", "Wasser: %s mB")
    t("jei.tobacco.tool_kept", "Tool kept (loses durability)", "Outil conservé (s'use)", "Werkzeug bleibt (nutzt sich ab)")
    t("jei.tobacco.filter_ok", "Optional filter: -1 harm", "Filtre facultatif : -1 nocivité", "Optionaler Filter: -1 Schaden")
    t("jei.tobacco.from_target", "Result: the drink of the input", "Résultat : la boisson de l'entrée", "Ergebnis: das Getränk der Zutat")
    t("jade.tobacco.progress", "Progress: %s%%", "Progression : %s %%", "Fortschritt: %s %%")
    t("config.jade.plugin_tobacco.machine", "Tabac & Co machines", "Machines Tabac & Co", "Tabac & Co Maschinen")
    t("config.jade.plugin_tobacco.tobacco_grades", "Tobacco seed grades", "Notes des graines de tabac", "Tabaksamen-Noten")

    t("book.tobacco.almanac.name", "Planter's Almanac", "Almanach du planteur", "Almanach des Pflanzers")
    t("book.tobacco.almanac.landing",
      "Everything about tobacco, from seed to factory, and about the cellar. Products give real bonuses, but dependency and health make you pay in the long run.",
      "Tout sur le tabac, du semis à la manufacture, et sur la cave. Les produits donnent de vrais bonus, mais la dépendance et la santé les font payer sur le long terme.",
      "Alles über Tabak, vom Samen bis zur Manufaktur, und über den Keller. Die Produkte geben echte Boni, doch Abhängigkeit und Gesundheit fordern langfristig ihren Preis.")
    t("book.tobacco.almanac.cat.tobacco", "Tobacco", "Tabac", "Tabak")
    t("book.tobacco.almanac.cat.tobacco.desc", "Tiers T0 to T5 and your health.", "Paliers T0 à T5 et santé.", "Stufen T0 bis T5 und Gesundheit.")
    t("book.tobacco.almanac.cat.alcohol", "Cellar", "Cave", "Keller")
    t("book.tobacco.almanac.cat.alcohol.desc", "Tiers A0 to A5.", "Paliers A0 à A5.", "Stufen A0 bis A5.")
    for cid, (title, p1, p2) in BOOK.items():
        t(f"book.tobacco.almanac.{cid}", *title)
        t(f"book.tobacco.almanac.{cid}.p1", *p1)
        t(f"book.tobacco.almanac.{cid}.p2", *p2)


BOOK = {
    "t0": (("T0 · Discovery", "T0 · Découverte", "T0 · Entdeckung"),
           ("Tobacco seeds drop from savanna and jungle grass, village chests and wandering traders. Other varieties come from forests (Burley), dead bushes (Oriental), jungles (Criollo) and taigas (Rustica).",
            "Les graines tombent de l'herbe de savane et de jungle, des coffres de village et du marchand ambulant. Les autres variétés viennent des forêts (Burley), des buissons morts (Oriental), des jungles (Criollo) et des taïgas (Rustica).",
            "Tabaksamen fallen aus Savannen- und Dschungelgras, Dorftruhen und von fahrenden Händlern. Andere Sorten kommen aus Wäldern (Burley), toten Büschen (Orient), Dschungeln (Criollo) und Taigas (Rustica)."),
           ("Plant on farmland, light 9 or more. Top the plant with shears at stage 6 for an extra leaf and +1 quality. Seeds have three grades (yield, nicotine, aroma), readable with a magnifier. Two varieties side by side can give a hybrid.",
            "Plantez sur terre labourée, lumière 9 ou plus. Écimez aux cisailles au stade 6 : +1 feuille et +1 qualité. Les graines ont trois notes (rendement, nicotine, arôme) visibles à la loupe. Deux variétés côte à côte peuvent donner un hybride.",
            "Auf Ackerboden pflanzen, Licht 9 oder mehr. Mit der Schere ab Stufe 6 köpfen: +1 Blatt und +1 Qualität. Samen haben drei Noten (Ertrag, Nikotin, Aroma), mit der Lupe lesbar. Zwei Sorten nebeneinander können Hybride ergeben.")),
    "t1": (("T1 · Craft", "T1 · Artisanat", "T1 · Handwerk"),
           ("Dry leaves on a drying rack for one day (rain on an open rack makes them moldy). Roll them at the rolling table with rolling paper; a filter lowers the harm. Light with matches or a lighter.",
            "Séchez les feuilles un jour sur un séchoir (la pluie à l'air libre les fait moisir). Roulez-les à la table de roulage avec du papier ; un filtre réduit la nocivité. Allumez avec allumettes ou briquet.",
            "Blätter einen Tag auf dem Trockengestell trocknen (Regen lässt sie schimmeln). Am Drehtisch mit Papier drehen; ein Filter senkt den Schaden. Mit Streichhölzern oder Feuerzeug anzünden."),
           ("The mortar turns dried leaves into snuff. Chewing tobacco and bidis are rolled too. Put butts in an ashtray: thrown on the ground they can start a fire.",
            "Le mortier transforme les feuilles séchées en schnouff. La chique et les bidis se roulent aussi. Mettez vos mégots dans un cendrier : jetés au sol, ils peuvent mettre le feu.",
            "Der Mörser macht aus getrockneten Blättern Schnupftabak. Kautabak und Bidis werden ebenfalls gedreht. Stummel gehören in den Aschenbecher: auf dem Boden lösen sie Brände aus.")),
    "t2": (("T2 · Fermentation", "T2 · Fermentation", "T2 · Fermentation"),
           ("A fermentation barrel turns 16 dried leaves into fermented leaves in 3 days, faster and better in hot, humid biomes. The chopper makes chopped tobacco; the drying shed dries faster with +1 quality.",
            "Le tonneau de fermentation transforme 16 feuilles séchées en 3 jours, plus vite et mieux en biome chaud et humide. Le hachoir fait le tabac haché ; le hangar de séchage sèche plus vite avec +1 qualité.",
            "Das Fermentationsfass macht aus 16 getrockneten Blättern in 3 Tagen fermentierte, in heißen feuchten Biomen schneller und besser. Der Schneider macht Schnitttabak; der Trockenschuppen trocknet schneller mit +1 Qualität."),
           ("Cigars are made at the cigar table with a mold and Criollo leaves; open them with a cutter. Pipes are made at the pipe workshop and filled with pipe tobacco.",
            "Les cigares se font à la table à cigares avec un moule et du Criollo ; ouvrez-les au coupe-cigare. Les pipes se font à l'atelier de pipier et se bourrent de tabac à pipe.",
            "Zigarren entstehen am Zigarrentisch mit einer Form und Criollo; mit dem Schneider öffnen. Pfeifen entstehen in der Pfeifenwerkstatt und werden mit Pfeifentabak gestopft.")),
    "t3": (("T3 · Manufacture", "T3 · Manufacture", "T3 · Manufaktur"),
           ("Manufacturing plans (tobacconists, ruined factories) unlock the FE machines. Power them with the combustion generator, batteries and copper cables, or with any FE mod.",
            "Les plans de manufacture (buralistes, manufactures en ruine) débloquent les machines FE. Alimentez-les avec le générateur, les batteries et les câbles, ou n'importe quel mod FE.",
            "Manufakturpläne (Tabakhändler, Fabrikruinen) schalten die FE-Maschinen frei. Versorgt sie mit Generator, Batterien und Kupferkabeln oder jeder FE-Mod."),
           ("Machines have redstone control, configurable faces and speed / efficiency modules. The cigarette machine and the packager can run a fully automated chain.",
            "Les machines ont un contrôle redstone, des faces configurables et des modules de vitesse et d'efficacité. Machine à cigarettes et emballeuse permettent une chaîne automatisée.",
            "Maschinen haben Redstone-Steuerung, einstellbare Seiten und Geschwindigkeits- und Effizienzmodule. Zigarettenmaschine und Verpackung ermöglichen eine automatische Kette.")),
    "t4": (("T4 · Laboratory", "T4 · Laboratoire", "T4 · Labor"),
           ("The extraction still makes liquid nicotine. The filler turns it into nicopods, puffs, patches and gums; the electronics bench makes e-cigarettes and chargers.",
            "L'alambic d'extraction produit la nicotine liquide. La remplisseuse en fait des nicopods, puffs, patchs et gommes ; l'établi d'électronique fait vapes et chargeurs.",
            "Die Extraktionsdestille macht Flüssignikotin. Die Abfüllmaschine macht daraus Nicopods, Puffs, Pflaster und Kaugummis; die Elektronikwerkbank E-Zigaretten und Ladegeräte."),
           ("Patches and gums help you quit: they count as 'no dose' but slow the descent a little.",
            "Patchs et gommes aident au sevrage : ils comptent comme « sans prise » mais ralentissent un peu la descente.",
            "Pflaster und Kaugummis helfen beim Aufhören: Sie zählen als „ohne Dosis“, verlangsamen den Abstieg aber etwas.")),
    "t5": (("T5 · Prestige", "T5 · Prestige", "T5 · Prestige"),
           ("A humidor (wet sponge or FE) turns unaged cigars into luxury cigars in 3 days, and quality S luxury cigars into vintage cigars in 20 days.",
            "L'humidor (éponge humide ou FE) affine les cigares non affinés en cigares de luxe en 3 jours, puis les cigares de luxe de qualité S en millésimés en 20 jours.",
            "Der Humidor (nasser Schwamm oder FE) reift ungereifte Zigarren in 3 Tagen zu Luxuszigarren und Luxuszigarren der Qualität S in 20 Tagen zu Jahrgangszigarren."),
           ("Crimson tobacco only grows in the Nether on crimson nylium; Chorus tobacco on end stone near chorus plants.",
            "Le tabac Cramoisi ne pousse que dans le Nether sur nylium cramoisi ; le tabac Chorus sur pierre de l'End près des chorus.",
            "Karmesintabak wächst nur im Nether auf Karmesin-Nyzel; Chorustabak auf Endstein bei Choruspflanzen.")),
    "health": (("Dependency and health", "Dépendance et santé", "Abhängigkeit und Gesundheit"),
               ("Nicotine above 80: nausea; above 100: poison. Dependency rises in 4 stages; withdrawal weakens you more at each stage. Below 80 lung health: coughing, then short breath, then fewer hearts.",
                "Nicotine au-dessus de 80 : nausée ; au-dessus de 100 : poison. La dépendance monte en 4 stades ; le manque affaiblit davantage à chaque stade. Sous 80 de santé pulmonaire : toux, puis souffle court, puis moins de cœurs.",
                "Nikotin über 80: Übelkeit; über 100: Gift. Die Abhängigkeit steigt in 4 Stufen; der Entzug schwächt mit jeder Stufe mehr. Unter 80 Lungengesundheit: Husten, dann Kurzatmigkeit, dann weniger Herzen."),
               ("Quitting always works: each stage goes down after a few clean days, and lungs recover 2 points a day (4 with a bed). Clerics sell a withdrawal notebook. Going from stage 4 back to 0 gives 'New Lungs'.",
                "Arrêter marche toujours : chaque stade redescend après quelques jours sans prise, et les poumons regagnent 2 points par jour (4 avec un lit). Le prêtre vend un carnet de sevrage. Revenir au stade 0 depuis le 4 donne « Poumons neufs ».",
                "Aufhören klappt immer: Jede Stufe sinkt nach einigen Tagen ohne Dosis, die Lunge erholt sich um 2 Punkte pro Tag (4 mit Bett). Geistliche verkaufen ein Entzugsheft. Von Stufe 4 auf 0 gibt „Neue Lunge“.")),
    "a0": (("A0 · Discovery", "A0 · Découverte", "A0 · Entdeckung"),
           ("Find wild barley, hops and grapevines, juniper in taigas, agave in deserts, wormwood and anise in flowery places. Taverns and vineyards appear in villages.",
            "Trouvez orge, houblon et vigne sauvages, genièvre en taïga, agave au désert, absinthe et anis dans les prairies fleuries. Tavernes et vignobles apparaissent dans les villages.",
            "Finde wilde Gerste, Hopfen und Weinreben, Wacholder in der Taiga, Agave in der Wüste, Wermut und Anis auf Blumenwiesen. Tavernen und Weinberge erscheinen in Dörfern."),
           ("Hops and grapes climb a trellis standing on soil. Rice grows on soil under one block of water.",
            "Houblon et vigne grimpent sur un treillis posé sur la terre. Le riz pousse sur terre sous un bloc d'eau.",
            "Hopfen und Reben ranken an einem Rankgitter auf Erde. Reis wächst auf Erde unter einem Block Wasser.")),
    "a1": (("A1 · Fermentation", "A1 · Fermentation", "A1 · Gärung"),
           ("Yeast grows in a germinator from a brown mushroom, sugar and water. Press fruit with the screw press, then ferment the juice with yeast in a wooden vat: cider, wine, mead...",
            "La levure se fait au germoir avec un champignon brun, du sucre et de l'eau. Pressez les fruits au pressoir à vis, puis faites fermenter le jus avec la levure dans une cuve en bois : cidre, vin, hydromel...",
            "Hefe wächst im Keimkasten aus braunem Pilz, Zucker und Wasser. Obst in der Spindelpresse pressen, dann den Saft mit Hefe im Holzbottich vergären: Cidre, Wein, Met..."),
           ("Fill a keg with bottles and serve mugs, glasses and shots from it.",
            "Remplissez un tonnelet avec des bouteilles et servez-y chopes, verres et shots.",
            "Fülle ein Fässchen mit Flaschen und zapfe Krüge, Gläser und Schnäpse.")),
    "a2": (("A2 · Brewing", "A2 · Brasserie", "A2 · Brauerei"),
           ("Sprout barley in the germinator, then dry it on a drying rack into malt. Boil malt, hops and water in the brew kettle (over a fire) to make wort, then ferment it.",
            "Faites germer l'orge au germoir, puis séchez-la au séchoir pour obtenir le malt. Faites bouillir malt, houblon et eau dans la bouilloire (sur un feu) pour le moût, puis faites-le fermenter.",
            "Keime Gerste im Keimkasten und trockne sie auf dem Gestell zu Malz. Koche Malz, Hopfen und Wasser im Braukessel (über Feuer) zu Würze und vergäre sie."),
           ("Aging barrels age wine and spirits, even while unloaded: +5% duration per day. Each wood adds something.",
            "Les fûts font vieillir vins et spiritueux, même chunk déchargé : +5 % de durée par jour. Chaque bois apporte un bonus.",
            "Fässer lassen Wein und Spirituosen reifen, auch entladen: +5 % Dauer pro Tag. Jedes Holz bringt einen Bonus.")),
    "a3": (("A3 · Distillery", "A3 · Distillerie", "A3 · Brennerei"),
           ("The pot still distils a fermented wash over a fire. Watch the thermometer: press Collect when the heart begins and Cut before the tails.",
            "L'alambic à repasse distille un vin de distillation sur un feu. Surveillez le thermomètre : Récolter au début du cœur, Couper avant les queues.",
            "Die Brennblase destilliert Brennwein über Feuer. Beobachte das Thermometer: Auffangen bei Beginn des Mittellaufs, Abtrennen vor dem Nachlauf."),
           ("Keeping the heads gives rotgut; keeping the tails halves the effects; a perfect cut gives +1 quality.",
            "Garder les têtes donne du tord-boyaux ; garder les queues divise les effets par deux ; une coupe parfaite donne +1 qualité.",
            "Vorlauf behalten ergibt Fusel; Nachlauf behalten halbiert die Wirkung; ein perfekter Schnitt gibt +1 Qualität.")),
    "a4": (("A4 · Industry", "A4 · Industrie", "A4 · Industrie"),
           ("FE machines: hydraulic press, steel vat (+1 quality), distillation column (automatic cut, quality A at most), bottler, beer tap (+10% effects), and the bar counter for shaken cocktails.",
            "Machines FE : pressoir hydraulique, cuve inox (+1 qualité), colonne de distillation (coupe automatique, qualité A max), embouteilleuse, tireuse (+10 % d'effet) et comptoir de bar pour les cocktails au shaker.",
            "FE-Maschinen: hydraulische Presse, Edelstahltank (+1 Qualität), Destillationskolonne (automatischer Schnitt, höchstens A), Abfüllanlage, Zapfanlage (+10 % Wirkung) und der Bartresen für Cocktails mit Shaker."),
           ("Eating before drinking cuts the peak by 30%. Above 40 alcohol you wake up with a hangover.",
            "Manger avant de boire réduit le pic de 30 %. Au-delà de 40 d'alcoolémie, gueule de bois au réveil.",
            "Essen vor dem Trinken senkt den Spitzenwert um 30 %. Über 40 Alkoholpunkten gibt es morgens einen Kater.")),
    "a5": (("A5 · Prestige", "A5 · Prestige", "A5 · Prestige"),
           ("Grand cru: a quality S red wine aged 30 days. Single malt: whisky aged 20 days. Aged rum: white rum aged 10 days. The wine cellar ages bottles 1.5x faster.",
            "Grand cru : un vin rouge de qualité S vieilli 30 jours. Single malt : whisky vieilli 20 jours. Rhum vieux : rhum blanc vieilli 10 jours. La cave à vin vieillit 1,5 fois plus vite.",
            "Grand Cru: Rotwein der Qualität S, 30 Tage gereift. Single Malt: Whisky, 20 Tage. Gereifter Rum: weißer Rum, 10 Tage. Der Weinkühlschrank reift 1,5-mal schneller."),
           ("Fire water and Nether beer need Nether ingredients. A cigar with a whisky or a rum gives the Gentleman bonus.",
            "Eau-de-feu et bière de Nether demandent des ingrédients du Nether. Un cigare avec un whisky ou un rhum donne le bonus Gentleman.",
            "Feuerwasser und Netherbier brauchen Nether-Zutaten. Eine Zigarre mit Whisky oder Rum gibt den Gentleman-Bonus.")),
}
