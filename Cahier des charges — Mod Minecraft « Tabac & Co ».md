# Cahier des charges — Mod Minecraft « Tabac & Co »

Dec 1, 2026 · @Rémi

## 1. Présentation du projet

« Tabac & Co » ajoute à Minecraft deux filières complètes, du semis à la manufacture : le tabac et la nicotine (sections 2 à 11), et l'alcool (sections 12 à 17). Les produits donnent de vrais bonus, mais la dépendance et la santé pulmonaire les font payer sur le long terme : le joueur doit toujours se demander si le bonus vaut le prix.

| Élément | Choix retenu |
| --- | --- |
| Nom de travail | Tabac & Co (modid : `tobacco`) |
| Version Minecraft | 1.21.1 (cible principale) |
| Loader | NeoForge en priorité ; Fabric via Architectury en option |
| Modes | Survie solo et multijoueur ; créatif pour les tests |
| Public | Joueurs adultes, serveurs RP et survie technique |
| Ton | Semi-réaliste, humour léger, aucune marque réelle |
| Langues | Français (référence), anglais, allemand |

**Principes de design**

1. Chaque produit a un usage clair : un bonus précis, une durée, un coût.
2. Les désavantages sont réels et progressifs, jamais punitifs dès la première prise.
3. Le travail paie : plus un produit demande d'étapes, plus il est puissant et moins il est nocif par point de bonus.
4. Tout est configurable : un serveur peut couper la santé, la dépendance ou des familles entières de produits.
5. On peut arrêter : le sevrage est une vraie mécanique de jeu, avec ses récompenses.

**Hors périmètre** : cannabis et autres drogues, marques commerciales réelles, tout message incitatif. Un écran d'avertissement s'affiche au premier lancement.

## 2. Catalogue des produits

Le mod compte 30 produits consommables répartis en 9 familles, plus 14 accessoires. Les valeurs ci-dessous sont celles de la qualité C ; la qualité S allonge les effets de 50 % et réduit la nocivité de 30 %. Les effets « Concentration », « Calme » et « Clarté » sont des effets propres au mod (définis en section 5).

| Produit | Famille | Palier | Effet positif | Durée | Nicotine (pts) | Nocivité (santé) | Particularité |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Cigarette roulée | Cigarette | T1 | Hâte I | 60 s | +8 | −2 | S'éteint sous la pluie |
| Bidi | Cigarette | T1 | Vitesse I | 40 s | +7 | −3 | Roulé dans une feuille de jungle, très bon marché |
| Cigarette sans filtre | Cigarette | T2 | Hâte II | 60 s | +14 | −4 | La plus nocive du jeu |
| Cigarette industrielle | Cigarette | T3 | Hâte I + Vitesse I | 90 s | +10 | −2 | Vendue en paquet de 20 |
| Cigarette mentholée | Cigarette | T3 | Hâte I + air max +15 % | 90 s | +10 | −2 | Demande de la menthe |
| Cigarette slim | Cigarette | T3 | Hâte I | 45 s | +6 | −1 | Peu de fumée : discrète |
| Cigarillo | Cigare | T2 | Force I | 120 s | +12 | −3 | Bon compromis prix/effet |
| Cigare classique | Cigare | T2 | Résistance I + Concentration I | 5 min | +15 | −3 | Coupe-cigare requis ; peut être éteint et repris |
| Cigare de luxe | Cigare | T5 | Résistance I + Concentration II + Chance | 8 min | +18 | −3 | 3 jours d'humidor |
| Cigare millésimé | Cigare | T5 | Comme le luxe + Régénération I | 10 min | +18 | −2 | 20 jours d'humidor, objet de prestige |
| Cigare Chorus | Rare | T5 | Chute lente + Concentration II | 4 min | +15 | −3 | Tabac de l'End |
| Cigarette Cramoisie | Rare | T5 | Résistance au feu + Hâte II | 60 s | +16 | −5 | Tabac du Nether ; peut enflammer les blocs voisins |
| Pipe en bambou | Pipe | T1 | Calme I | 3 min | +10 | −2 | Durabilité 64 bourrées |
| Pipe en bois | Pipe | T2 | Calme I + Concentration I | 4 min | +10 | −2 | Durabilité 200 |
| Pipe en écume | Pipe | T3 | Calme II + Concentration I | 5 min | +10 | −1 | Durabilité 500, quartz du Nether |
| Tabac à pipe aromatisé (miel, baies, cacao, pomme) | Pipe | T3 | Effet bonus selon l'arôme | — | — | — | Se charge dans une pipe |
| Chicha (bloc) | Chicha | T3 | Régénération I aux joueurs à 4 blocs | 10 min par bol | +6 par bouffée | −1 par bouffée | Jusqu'à 4 tuyaux, multijoueur |
| Mélasse aromatisée (pomme, menthe, pastèque, baies lumineuses, chorus) | Chicha | T3 | Pastèque : saturation ; baies : vision nocturne ; chorus : chute lente | — | — | — | Se charge dans le bol |
| Snus en vrac | Snus | T3 | Hâte I | 2 min | +10 | 0 | Moins cher que la portion |
| Snus en portion | Snus | T3 | Hâte I + Concentration I | 3 min | +12 | 0 | Sans fumée, utilisable sous l'eau |
| Nicopod 4 mg | Sachet nicotine | T4 | Concentration I | 2 min | +6 | 0 | Sans tabac |
| Nicopod 8 mg | Sachet nicotine | T4 | Concentration II | 3 min | +12 | 0 | Sans tabac |
| Nicopod 16 mg | Sachet nicotine | T4 | Concentration III | 4 min | +20 | 0 | Dépendance la plus rapide du jeu |
| Schnouff (tabac à priser) | Prise | T1 | Clarté | 30 s | +6 | 0 | Éternuement aléatoire et bruyant |
| Schnouff mentholé | Prise | T3 | Clarté + immunité au gel de la poudreuse | 60 s | +6 | 0 | Demande de la menthe |
| Tabac à chiquer | Chique | T1 | Force I | 90 s | +10 | 0 | Le joueur crache ; gêne les villageois |
| Cigarette électronique | Vape | T4 | Hâte I | par bouffée | +4 par bouffée | −0,5 | 50 bouffées par charge, rechargeable |
| Puff jetable | Vape | T4 | Hâte I | par bouffée | +4 par bouffée | −0,5 | 30 bouffées, laisse un déchet recyclable |
| Patch nicotine | Sevrage | T4 | Aucun bonus, supprime le manque | 1 jour | +2 par minute | 0 | Outil de sevrage |
| Gomme nicotine | Sevrage | T4 | Aucun bonus, réduit le manque | 5 min | +5 | 0 | Outil de sevrage |

**Accessoires**

| Accessoire | Rôle |
| --- | --- |
| Allumettes | Allument tout produit fumé ; 1 usage, craquent sous la pluie |
| Briquet | 64 allumages, rechargeable avec une charge de feu |
| Papier à rouler | Fait à partir de canne à sucre ; requis pour cigarettes et bidis |
| Filtres | Laine blanche ou charbon ; −1 nocivité sur la cigarette |
| Coupe-cigare | Ouvre un cigare ; sans lui, le cigare tire mal (−30 % durée) |
| Fume-cigarette | Accessoire porté : −20 % de nocivité, cosmétique |
| Étui à cigarettes | Petit inventaire de 20 cigarettes |
| Étui à cigares | Garde 5 cigares sans qu'ils sèchent |
| Tabatière | Inventaire de schnouff, 10 prises |
| Boîte à snus | 20 portions de snus ou de nicopods |
| Cendrier (bloc) | Récupère cendres et mégots ; évite les incendies |
| Enfumoir | Calme les abeilles sans consommer de nicotine |
| Recharge e-liquide | Remplit la cigarette électronique |
| Chargeur | Recharge la vape à l'énergie FE |

## 3. Agriculture et matières premières

Tout part de la graine de tabac : elle pousse en 8 stades, puis la feuille passe par le séchage, la fermentation et le hachage. Chaque étape influence la qualité finale (C, B, A ou S).

**Obtention des graines** : herbe haute de savane et de jungle (2 % de chance), coffres de village, marchand ambulant, villageois Planteur.

**Culture**

- Terre labourée, lumière ≥ 9, 8 stades de croissance (environ 1,5 jour de jeu pour la Virginie).
- Biomes froids : croissance divisée par 2 ; la neige détruit les plants non protégés.
- Écimage : clic droit avec des cisailles au stade 6 = +1 feuille et +1 niveau de qualité possible.
- Récolte : 1 à 3 feuilles vertes et 0 à 2 graines.

| Variété | Biome d'origine | Usage principal | Particularité |
| --- | --- | --- | --- |
| Virginie | Plaines, savane | Cigarettes | Pousse vite, variété de départ |
| Burley | Forêts | Sans filtre, chique | +20 % de nicotine |
| Oriental | Désert, badlands | Tabac à pipe, chicha | Pousse sans eau à proximité |
| Criollo | Jungle | Cigares | Pousse 1,5× plus lentement, qualité +1 |
| Rustica | Taïga | Schnouff, snus | Résiste au froid, +50 % de nicotine |
| Cramoisi | Nether (nylium cramoisi) | Produits rares | Pousse seulement dans le Nether |
| Chorus | End (pierre de l'End) | Produits rares | Pousse près des plantes chorus |

**Hybridation** : deux variétés plantées côte à côte donnent 5 % de chance d'obtenir une graine hybride. Chaque graine porte trois notes de 1 à 5 (rendement, nicotine, arôme), visibles avec une loupe ou dans Jade.

**Chaîne de transformation**

1. Feuille verte → séchoir (1 jour de jeu) → feuille séchée. La pluie sur un séchoir à l'air libre fait moisir la feuille.
2. Feuille séchée → tonneau de fermentation (3 jours) → feuille fermentée. Un biome chaud et humide accélère et améliore la fermentation.
3. Feuille fermentée → hachoir → tabac haché, ou → mortier → poudre (schnouff, snus).

**Autres ingrédients**

| Ingrédient | Obtention | Utilisé pour |
| --- | --- | --- |
| Menthe | Nouvelle plante des biomes humides | Mentholés, mélasse, thé de sevrage |
| Sel | Eau en chaudron au soleil (évaporation) | Snus |
| Mélasse | Canne à sucre + miel dans l'infuseur | Chicha |
| Charbon de chicha | Charbon de bois compressé | Chicha |
| Glycérine | Bougie + boule de slime | E-liquide, nicopods |
| Cellulose | Papier + os en poudre | Sachets de snus et nicopods |
| Nicotine liquide | Alambic d'extraction | Nicopods, vape, patchs, gommes |

## 4. Machines et blocs

Le mod ajoute 25 blocs fonctionnels, du simple séchoir manuel aux machines alimentées en FE. Toutes les machines automatisées fonctionnent à l'énergie FE (Forge Energy) : elles se branchent sur n'importe quel mod compatible FE. Le mod fournit aussi son propre générateur, sa batterie et ses câbles, pour rester jouable sans autre mod d'énergie. Les blocs manuels et passifs restent sans énergie.

| Bloc | Palier | Énergie | Conso (FE/t) | Tampon (FE) | Entrée → sortie | Remarque |
| --- | --- | --- | --- | --- | --- | --- |
| Séchoir (claie) | T1 | Soleil | — | — | 4 feuilles vertes → séchées, 1 jour | Moisissure si pluie à l'air libre |
| Mortier et pilon | T1 | Manuel | — | — | Feuille séchée → schnouff, poudre | 5 clics par prise |
| Table de roulage | T1 | Manuel | — | — | Recettes cigarettes, bidis, chiques | Interface dédiée, livre de recettes |
| Cendrier | T1 | — | — | — | Récupère cendres et mégots | Cendre = engrais faible |
| Tonneau de fermentation | T2 | — | — | — | 16 feuilles séchées → fermentées, 3 jours | Le biome influe sur la qualité |
| Hangar de séchage (multibloc 3×3×4) | T2 | Soleil ; chauffage FE en option | 20 | 10 000 | 32 feuilles, temps −50 % (−75 % chauffé) | Qualité +1 |
| Hachoir à tabac | T2 | Manuel, FE ou rotation (Create) | 20 | 10 000 | Feuille fermentée → tabac haché | — |
| Table à cigares | T2 | Manuel | — | — | Cigarillos, cigares | Demande un moule à cigare |
| Atelier de pipier | T2 | Manuel | — | — | Fabrication et réparation de pipes | — |
| Générateur à combustion | T3 | Produit du FE | +40 | 20 000 | Charbon, bois, tiges de tabac séchées → FE | Les tiges de récolte servent de combustible |
| Batterie | T3 | Stockage | — | 500 000 | — | Affiche la charge, comparateur compatible |
| Câble en cuivre | T3 | Transport | — | — | Jusqu'à 1 000 FE/t | Se connecte aux machines d'autres mods |
| Presse à snus | T3 | FE | 30 | 10 000 | Poudre + sel + eau → snus | Portion ou vrac |
| Infuseur d'arômes | T3 | FE | 40 | 10 000 | Tabac + arôme → aromatisé, mélasse, e-liquide | — |
| Machine à cigarettes | T3 | FE | 60 | 50 000 | Tabac haché + papier + filtre → 20 cigarettes | Automatisable par entonnoir |
| Emballeuse | T3 | FE | 30 | 10 000 | 20 cigarettes + papier → paquet | — |
| Chicha | T3 | Charbon de chicha | — | — | Mélasse → 10 min de session | 1 à 4 tuyaux |
| Alambic d'extraction | T4 | FE + eau | 80 | 50 000 | Tabac → nicotine liquide | Une fiole renversée empoisonne |
| Remplisseuse | T4 | FE | 50 | 20 000 | Nicotine + cellulose → nicopods, puffs, patchs | — |
| Établi d'électronique | T4 | Manuel | — | — | Vape, chargeur | — |
| Chargeur de vape | T4 | FE | 20 | 5 000 | Recharge une vape en 10 s | — |
| Distributeur automatique | T4 | FE | 2 | 1 000 | Vente entre joueurs | Prix réglé par le propriétaire |
| Humidor | T5 | Éponge ou FE | 5 | 5 000 | Vieillit les cigares, 27 emplacements | Alimenté, il garde seul l'humidité à 60–75 % |
| Comptoir de buraliste | — | — | — | — | Poste de travail du villageois Buraliste | — |
| Panneau « Interdit de fumer » | — | — | — | — | Zone non-fumeur de 16 blocs | Pour les serveurs |

**Règles communes aux machines FE**

- Compatibles avec tout mod FE (Mekanism, Thermal, Powah, Create Crafts & Additions, etc.) par la capacité énergie standard de NeoForge.
- Contrôle par redstone réglable dans l'interface : toujours active, active avec signal, active sans signal.
- Faces configurables : entrée, sortie, énergie.
- Améliorations : module de vitesse (×2 vitesse, ×3 consommation) et module d'efficacité (−30 % consommation, vitesse inchangée).
- Sans énergie, la machine se met en pause et garde sa progression.

## 5. Nicotine, dépendance, avantages et désavantages

Quatre valeurs cachées pilotent le mod : la nicotine (court terme), la tolérance, la dépendance (moyen terme) et la santé pulmonaire (long terme). Le HUD n'affiche que la jauge de nicotine et une icône d'état ; le reste se lit dans le guide ou par la commande `/tobacco stats`.

| Valeur | Plage | Monte avec | Descend avec | Effet |
| --- | --- | --- | --- | --- |
| Nicotine | 0–100 | Chaque prise | −1 toutes les 30 s | Au-dessus de 80 : Nausée et Lenteur. Au-dessus de 100 : Poison 10 s |
| Tolérance | 0–100 | Prises rapprochées | −5 par jour sans prise | Raccourcit les bonus, jusqu'à −60 % |
| Dépendance | Stades 0 à 4 | Nicotine cumulée | Jours sans prise | Fixe la gravité du manque |
| Santé pulmonaire | 0–100 | +2 par jour sans fumer | Produits fumés et vapotés | Air, sprint, cœurs max |

**Stades de dépendance** (1 jour de jeu = 20 min réelles)

| Stade | Seuil (nicotine cumulée) | Manque après | Effets du manque |
| --- | --- | --- | --- |
| 0 · Non-fumeur | — | — | Aucun |
| 1 · Occasionnel | 100 | 2 jours | Minage −10 % |
| 2 · Habitué | 400 | 1 jour | Faiblesse I, léger tremblement de la caméra |
| 3 · Dépendant | 1 000 | ½ jour | Faiblesse I, Fatigue de minage I, tirs à l'arc imprécis |
| 4 · Accro | 2 500 | ¼ de jour | Faiblesse II, Fatigue II, crises de Nausée, sommeil impossible sans prise |

**Paliers de santé pulmonaire**

| Santé | Conséquences |
| --- | --- |
| 100–80 | Aucune |
| 79–60 | Air sous l'eau −20 %, toux occasionnelle |
| 59–40 | Le sprint vide la faim 1,5× plus vite ; toux fréquente, entendue par les mobs à 16 blocs, même accroupi |
| 39–20 | −2 cœurs max, air −50 % |
| 19–0 | −4 cœurs max, crises de toux qui interrompent l'arc et les repas, régénération naturelle ralentie |

**Effets propres au mod**

| Effet | Type | Détail |
| --- | --- | --- |
| Concentration I–III | Bonus | +10/20/30 % d'expérience gagnée ; la table d'enchantement propose +1 niveau au rang III |
| Calme I–II | Bonus | Abeilles, loups et piglins ne deviennent pas hostiles ; rayon de détection des monstres −15/−30 % |
| Clarté | Bonus | Immunité à Nausée, Cécité et Obscurité (Warden) |
| Toux | Malus | Bruit qui révèle la position ; annule la discrétion |
| Souffle court | Malus | Sprint limité à 6 s d'affilée |
| Haleine | Malus | Prix des villageois +10 % pendant 5 min |
| Manque | Malus | Selon le stade de dépendance |

**Avantages et désavantages par famille**

| Famille | Avantages | Désavantages |
| --- | --- | --- |
| Cigarettes | Bonus rapides, faciles à produire en masse | Santé pulmonaire, fumée visible de loin, mégot qui peut déclencher un incendie |
| Cigares | Bonus forts et longs, prestige auprès des villageois (−10 % prix chez le buraliste) | Longs à produire, chers, se consument tant qu'ils sont allumés |
| Pipe | Seul accès au Calme II, durable | Lente à bourrer, pas de sprint pendant qu'on fume |
| Chicha | Bonus de groupe, très sociale | Bloc fixe, beaucoup de nicotine en session |
| Snus et nicopods | Sans fumée, utilisables sous l'eau, discrets | Dépendance la plus rapide ; Haleine |
| Schnouff | Clarté instantanée, utile contre le Warden | Très court ; éternuement bruyant |
| Chique | Force immédiate et bon marché | Crachats ; les villageois proches s'éloignent |
| Vape | Réutilisable, peu nocive | Recharge redstone ; tolérance qui monte vite |

**Règles transversales**

- Le lait retire les bonus et la nicotine en cours, mais pas la dépendance ni la tolérance.
- Les nicotines s'additionnent : enchaîner plusieurs produits mène à la surdose.
- Impossible de fumer sous l'eau ; la pluie éteint cigarettes et cigarillos.
- Un mégot jeté au sol a 10 % de chance d'enflammer l'herbe ou les feuilles voisines (règle de jeu `doCigaretteFire`).
- Fumée passive (option) : un joueur à moins de 3 blocs d'un fumeur reçoit +1 nicotine toutes les 10 s.

## 6. Progression par paliers

La progression compte 6 paliers, de T0 à T5, calés sur celle du jeu de base : bois et pierre, puis fer et redstone, puis Nether et End. Chaque passage dépend d'une condition précise, indiquée à droite des flèches.

&#91;embedded content: progression · 6 paliers et leurs conditions de passage\]

Les recettes d'un palier se débloquent avec le succès correspondant. À partir de T2, le joueur peut se spécialiser : cigares et pipes artisanaux (qualité, prestige) ou production industrielle (volume, automatisation). Repères de temps : T0 à T2 pendant les 3 premiers jours de jeu, T3 et T4 au milieu de partie, T5 en fin de partie.

## 7. Achievements (advancements)

Un onglet d'advancements dédié, « Tabac & Co », compte 30 succès : 22 de progression, 4 défis et 4 cachés. Les succès de progression débloquent aussi les recettes du livre de recettes.

| Succès | Condition | Type | Récompense |
| --- | --- | --- | --- |
| Tabac & Co | Obtenir une graine de tabac | Racine | — |
| La main verte | Récolter une première feuille | Progression | Recettes T1 |
| Ça sèche | Sécher une feuille | Progression | — |
| Rouler sa bosse | Rouler une cigarette | Progression | — |
| Première taffe | Consommer un produit du mod | Progression | — |
| Toux de débutant | Tousser pour la première fois | Progression | — |
| Atchoum ! | Éternuer après une prise de schnouff | Progression | — |
| Patience fermentée | Obtenir une feuille fermentée | Progression | Recettes T2 |
| Gentleman | Fumer un cigare classique | Progression | — |
| Sherlock | Fumer une pipe en écume | Progression | — |
| Apiculteur zen | Récolter du miel sans fâcher les abeilles grâce au Calme | Progression | — |
| À la suédoise | Utiliser du snus | Progression | — |
| Sous la surface | Prendre du snus sous l'eau | Progression | — |
| Soirée chicha | Partager une chicha à 4 joueurs | Progression | 50 XP |
| Le bureau de tabac | Commercer avec un Buraliste | Progression | — |
| Plans secrets | Obtenir les plans de manufacture | Progression | Recettes T3 |
| Chimiste | Extraire de la nicotine liquide | Progression | Recettes T4 |
| Hybride | Obtenir une graine hybride | Progression | — |
| Flammes de l'enfer | Fumer une Cigarette Cramoisie dans le Nether | Progression | — |
| Au-delà | Fumer un Cigare Chorus dans l'End | Progression | — |
| Le temps fait bien les choses | Sortir un cigare millésimé de l'humidor | Progression | 100 XP |
| Qualité S | Produire un tabac de qualité S | Progression | — |
| Chaîne de production | Produire un paquet sans intervention, du champ à l'emballeuse | Défi | 200 XP |
| Collectionneur | Consommer chacun des 30 produits | Défi | Fume-cigarette doré (cosmétique) |
| Une semaine sans | Tenir 7 jours sans nicotine après le stade 2 | Défi | 100 XP |
| Libre | Revenir au stade 0 depuis le stade 4 | Défi | Bonus permanent « Poumons neufs » : air +10 % |
| Accro | Atteindre le stade 4 | Caché | — |
| Poumons de charbon | Survivre une nuit avec moins de 20 de santé pulmonaire | Caché | — |
| Incendiaire | Brûler 50 blocs de forêt avec un mégot | Caché | — |
| Bon citoyen | Utiliser un cendrier 100 fois | Caché | — |

## 8. Économie, villageois, structures et butin

Deux métiers de villageois, six structures et des ajouts aux tables de butin rendent le tabac présent dans le monde dès la première exploration, sans qu'il faille tout fabriquer soi-même.

**Nouveaux métiers**

| Métier | Poste de travail | Achète | Vend (de novice à maître) |
| --- | --- | --- | --- |
| Planteur de tabac | Séchoir | Feuilles vertes, séchées | Graines Virginie et Burley → Oriental → Criollo et Rustica → graines notées 4/5 |
| Buraliste | Comptoir de buraliste | Paquets, cigares, tabac haché | Allumettes, papier → snus, cigarillos → plans de manufacture → cigares de luxe, coupe-cigare en or |

**Réactions des mobs**

- Le marchand ambulant peut vendre des graines rares et des mélasses exotiques.
- Les piglins acceptent le « cigare bagué d'or » en troc, avec une table de butin dédiée (quartz, graines Cramoisies).
- Le capitaine pillard fume un cigare (cosmétique) et peut le lâcher à sa mort (5 %).
- Loups et renards fuient la fumée épaisse ; les abeilles sont calmées par la pipe et l'enfumoir.

**Structures**

| Structure | Biome | Contenu |
| --- | --- | --- |
| Ferme de tabac | Villages des plaines et de la savane | Champs, hangar de séchage, Planteur |
| Fumoir abandonné | Forêt noire | Séchoirs, tonneaux, graines Burley, pages de recettes |
| Salon de chicha | Villages du désert | Chicha, mélasses, coussins |
| Manufacture en ruine | Plaines, badlands (rare) | Machines cassées à réparer, plans de manufacture |
| Bateau de contrebandiers | Océan | Cigares de luxe, paquets, émeraudes |
| Plantation cramoisie | Bastion (salle annexe) | Graines Cramoisies, nylium |

**Butin ajouté** : allumettes et chiques dans les mines abandonnées, tabac séché dans les coffres de village, étui à cigares dans les épaves.

**Multijoueur** : le distributeur automatique permet de vendre entre joueurs ; le panneau « Interdit de fumer » empêche toute consommation fumée dans un rayon de 16 blocs (spawn, mairie).

## 9. Sevrage et santé

Arrêter est toujours possible et rapporte des avantages concrets : santé pulmonaire qui remonte, prix plus bas chez les villageois et le bonus permanent « Poumons neufs ». Un sevrage complet depuis le stade 4 prend environ 15 jours de jeu.

| Passage | Jours sans prise requis | Aide possible |
| --- | --- | --- |
| Stade 4 → 3 | 5 | Patch : supprime le manque |
| Stade 3 → 2 | 4 | Gomme ou nicopod 4 mg |
| Stade 2 → 1 | 3 | Thé à la menthe (réduit le manque 2 min) |
| Stade 1 → 0 | 3 | Aucune nécessaire |

**Règles du sevrage**

- Patchs, gommes et nicopods 4 mg comptent comme « sans prise » s'ils sont seuls utilisés, mais ralentissent la descente de 25 %.
- Rechute : une prise d'un produit fumé pendant le sevrage remet à moitié le compteur du stade en cours.
- Envies : pendant le manque, les objets du mod brillent dans l'inventaire ; résister 10 fois à une envie fait gagner 1 jour sur le compteur.
- Le prêtre villageois vend le « Carnet de sevrage » : il affiche le stade, le compteur et la santé pulmonaire.
- Dormir dans un lit pendant le sevrage compte double pour la récupération de santé cette nuit-là.

**Avantages du non-fumeur**

- Santé pulmonaire : +2 par jour, +4 avec un lit.
- Villageois : −5 % sur les prix pour un joueur à 100 de santé et au stade 0.
- Succès « Libre » et bonus « Poumons neufs » (air +10 %), conservé même en cas de rechute.

Les serveurs peuvent désactiver dépendance et santé ; les produits ne gardent alors que leurs bonus et une limite d'usage par jour.

## 10. Spécifications techniques

Le mod cible NeoForge 1.21.1 (Java 21), alimente ses machines en FE et définit ses produits en JSON, pour que les modpacks puissent tout rééquilibrer sans toucher au code.

**Architecture**

- Valeurs du joueur (nicotine, tolérance, dépendance, santé) : *data attachments* persistants, synchronisés au client par un paquet réseau dédié, mis à jour toutes les 20 ticks.
- Qualité, variété, arôme, charge de vape, durabilité de pipe : *data components* sur les items.
- Produits pilotés par datapack : `data/tobacco/smokables/<produit>.json` (nicotine, durée, effets, nocivité, particules, son).
- Recettes des machines : types de recettes personnalisés en JSON, visibles dans JEI/EMI.
- Effets personnalisés enregistrés comme `MobEffect` ; règle de jeu `doCigaretteFire`.
- Tests automatisés : GameTests pour les recettes, les jauges et la fermentation.

**Configuration (serveur)**

| Option | Défaut | Description |
| --- | --- | --- |
| `health_enabled` | true | Active la santé pulmonaire |
| `addiction_enabled` | true | Active dépendance et manque |
| `addiction_speed` | 1.0 | Multiplicateur de vitesse de dépendance |
| `realism_mode` | equilibre | arcade / equilibre / realiste |
| `passive_smoke` | false | Fumée passive entre joueurs |
| `cigarette_fire` | true | Les mégots peuvent mettre le feu |
| `vape_overcharge_explosion` | false | Explosion rare d'une vape surchargée |
| `disabled_families` | \[\] | Familles de produits retirées du jeu |
| `warning_screen` | true | Écran d'avertissement au premier lancement (client) |
| `hud_position` | hotbar\_right | Position de la jauge (client) |

**Commandes** : `/tobacco stats <joueur>`, `/tobacco set <valeur> <nombre>`, `/tobacco reset <joueur>` (niveau d'op 2). L'option serveur \`fe\_cost\_multiplier\` (1.0 par défaut) ajuste la consommation FE de toutes les machines.

**Compatibilités prévues**

| Mod | Intégration |
| --- | --- |
| JEI / EMI / REI | Toutes les recettes de machines |
| Jade / WTHIT | Progression des machines, notes des graines |
| Create | Hachoir entraîné par rotation ; machines alimentées en FE par les addons Create |
| Farmer's Delight | Feuilles sur la planche à découper |
| Curios / Accessories | Emplacements « bouche » et « étui » |
| Patchouli | Guide en jeu « Almanach du planteur » |
| Serene Seasons | Croissance selon la saison |

**Performance** : machines à faible coût de tick, particules limitées côté client (option), aucun calcul lourd par tick.

**Distribution** : aucune marque réelle ; écran d'avertissement ; vérifier les règles de contenu de Modrinth et CurseForge avant publication. Question ouverte : licence (MIT ou tous droits réservés).

## 11. Assets, sons, particules et interface

Le style suit le vanilla : textures 16×16, palette proche du jeu de base. Il faut environ 120 textures d'items, 25 de blocs et 56 de plants (7 variétés × 8 stades).

**Rendu et animations**

- Cigarette, cigare et pipe rendus sur le visage du joueur en vue à la troisième personne, avec une braise qui rougeoie à chaque bouffée.
- Animation du bras qui porte le produit à la bouche ; animation de prise pour le schnouff.
- Chicha animée : eau qui bouillonne, tuyaux visibles entre le bloc et chaque joueur.

**Particules**

| Particule | Produit |
| --- | --- |
| Fumée blanche fine | Cigarettes |
| Fumée épaisse bleutée | Cigares, pipe |
| Fumée colorée selon l'arôme | Chicha |
| Vapeur dense qui se dissipe vite | Vape |
| Cendre qui tombe | Tous les produits fumés |
| Poudre brune | Schnouff |
| Crachat | Chique |

**Sons** : allumette, briquet à molette, inspiration, expiration, toux (3 intensités), éternuement, glouglou de chicha, grésillement de braise, machine à cigarettes, bulles de fermentation.

**Interface**

- Jauge de nicotine discrète à côté de la barre de faim (icône feuille) et icône d'état de dépendance.
- Vignette grise sur les bords de l'écran en manque, plus marquée selon le stade.
- Une interface par machine, au style vanilla, avec barre de progression.
- Guide Patchouli « Almanach du planteur » : un chapitre par palier, qui se débloque avec les succès.
- Écran d'avertissement au premier lancement, désactivable.

## 12. Alcools : catalogue des boissons

La filière alcool compte 38 boissons en 8 familles, plus 4 boissons sans alcool qui servent au sevrage. Comme pour le tabac, la qualité S allonge les effets de 50 % ; un vieillissement en fût ajoute un bonus selon l'âge. Les effets « Chaleur », « Courage » et « Convivialité » sont propres au mod (section 15).

| Boisson | Famille | Palier | Effet positif | Durée | Alcool (pts) | Particularité |
| --- | --- | --- | --- | --- | --- | --- |
| Hydromel | Fermenté | A1 | Régénération I | 60 s | +8 | Miel + eau, la plus ancienne recette |
| Cidre | Fermenté | A1 | Vitesse I | 90 s | +6 | Pommes pressées |
| Vin de baies | Fermenté | A1 | Saturation légère | 60 s | +8 | Baies sucrées |
| Bière blonde | Bière | A2 | Force I | 2 min | +6 | Orge maltée + houblon |
| Bière blanche | Bière | A2 | Force I + Saturation | 2 min | +6 | Blé + orge |
| Bière ambrée | Bière | A2 | Force I + Chaleur I | 2 min | +7 | Malt torréfié |
| Bière brune (stout) | Bière | A2 | Force I + Résistance I | 2 min | +8 | Malt très torréfié + cacao |
| IPA | Bière | A2 | Force II | 90 s | +9 | Double houblon |
| Bière de Nether | Bière | A5 | Résistance au feu + Force I | 3 min | +10 | Champignons cramoisis |
| Vin rouge | Vin | A2 | Régénération I + Convivialité | 3 min | +10 | Raisin rouge, vieillit en fût |
| Vin blanc | Vin | A2 | Régénération I + Respiration aquatique | 3 min | +10 | Raisin blanc |
| Vin rosé | Vin | A2 | Régénération I + Vitesse I | 2 min | +9 | Raisin rouge, macération courte |
| Vin mousseux | Vin | A4 | Convivialité II + Saut I | 3 min | +10 | Seconde fermentation en bouteille |
| Vin chaud | Vin | A2 | Chaleur II + Régénération I | 3 min | +8 | Vin rouge + miel + épices, chauffé |
| Grand cru | Vin | A5 | Régénération II + Convivialité II + Chance | 6 min | +12 | Qualité S + 30 jours de fût |
| Saké | Fermenté | A2 | Concentration I + Clarté | 2 min | +10 | Riz |
| Vodka | Spiritueux | A3 | Chaleur II + Courage I | 60 s | +18 | Pommes de terre, distillée deux fois |
| Whisky | Spiritueux | A3 | Courage I + Résistance I | 2 min | +18 | Malt d'orge, vieilli en fût de chêne |
| Single malt vieilli | Spiritueux | A5 | Courage II + Résistance I + Concentration I | 4 min | +18 | 20 jours de fût minimum |
| Rhum blanc | Spiritueux | A3 | Vitesse II | 60 s | +18 | Canne à sucre |
| Rhum vieux | Spiritueux | A5 | Vitesse I + Grâce du dauphin | 3 min | +18 | 10 jours de fût |
| Gin | Spiritueux | A3 | Clarté + Vision nocturne | 90 s | +17 | Baies de genièvre |
| Tequila | Spiritueux | A3 | Courage I + Hâte I | 60 s | +18 | Agave du désert |
| Kirsch | Eau-de-vie | A3 | Régénération I + Chance | 60 s | +17 | Cerises des bosquets de cerisiers |
| Eau-de-vie de pomme | Eau-de-vie | A3 | Chaleur I + Régénération I | 60 s | +17 | Cidre distillé |
| Marc de raisin | Eau-de-vie | A3 | Courage I | 60 s | +17 | Résidus du pressoir, rien ne se perd |
| Absinthe | Spiritueux | A3 | Concentration II + Vision nocturne | 2 min | +22 | Plante d'absinthe ; hallucinations visuelles légères |
| Pastis | Spiritueux | A3 | Clarté + Chaleur I | 2 min | +14 | Anis, se boit allongé d'eau |
| Eau-de-feu | Spiritueux | A5 | Résistance au feu + Force II | 2 min | +25 | Poudre de blaze ; brûle si on boit sans Résistance au feu |
| Liqueur de Chorus | Liqueur | A5 | Chute lente + Concentration I | 2 min | +12 | Fruits de chorus, se boit dans l'End |
| Liqueur de menthe | Liqueur | A3 | Clarté + Vitesse I | 60 s | +10 | Menthe (partagée avec le tabac) |
| Crème de cacao | Liqueur | A3 | Saturation + Courage I | 60 s | +10 | Cacao + sucre |
| Liqueur de baies lumineuses | Liqueur | A3 | Vision nocturne + Lueur | 3 min | +10 | Fait briller le joueur |
| Mojito | Cocktail | A4 | Vitesse I + Clarté + Convivialité | 3 min | +12 | Rhum + menthe + sucre, au shaker |
| Gin-tonic | Cocktail | A4 | Vision nocturne + Concentration I | 3 min | +12 | Gin + eau gazeuse |
| Grog | Cocktail | A4 | Chaleur II + Régénération I | 3 min | +12 | Rhum + miel + eau chaude |
| Café-cognac du marin | Cocktail | A4 | Hâte I + Courage I | 2 min | +14 | Eau-de-vie + cacao chaud |
| Tord-boyaux | Raté | A3 | Aucun | — | +20 | Distillation mal coupée : Poison + Cécité 30 s |

**Boissons sans alcool** : bière sans alcool (Force I courte, 0 pt), jus de raisin, jus de pomme, eau gazeuse. Elles comptent pour le sevrage et pour les cocktails.

**Contenants** : chope (bière, 1 portion), verre à vin, verre à shot, bouteille (4 portions), tonnelet (8 portions, se pose), gourde (3 portions, se porte à la ceinture).

## 13. Cultures et ingrédients de l'alcool

La filière alcool ajoute 7 cultures et réutilise les ressources vanilla (blé, pommes, canne à sucre, miel, baies, pommes de terre). Le séchoir et la menthe du tabac servent aussi ici : les deux filières se renforcent.

| Culture | Biome d'origine | Pousse sur | Usage | Particularité |
| --- | --- | --- | --- | --- |
| Orge | Plaines, collines | Terre labourée | Malt : bières, whisky | Résiste au froid |
| Houblon | Forêts | Grimpe sur un treillis (2 blocs) | Bières | Récolte aux cisailles, la plante repousse |
| Vigne (rouge et blanche) | Plaines, collines ensoleillées | Treillis, en ligne | Vins, marc | 1 récolte par saison avec Serene Seasons ; aime les pentes et le soleil |
| Riz | Marais, jungle | Terre labourée sous 1 bloc d'eau | Saké | Rizière |
| Agave | Désert, badlands | Sable | Tequila | 4 jours de croissance, se récolte au cœur (piña) |
| Genièvre | Taïga | Herbe | Gin | Buisson sauvage, baies récoltables |
| Absinthe et anis | Prairies fleuries | Terre labourée | Absinthe, pastis | Plantes aromatiques |

**Fruits ajoutés** : cerises sur les feuilles de cerisier (2 % à la cueillette), raisin des vignes sauvages en forêt.

**Ingrédients intermédiaires**

| Ingrédient | Obtention | Utilisé pour |
| --- | --- | --- |
| Malt | Orge germée (germoir) puis séchée (séchoir du tabac) | Bières, whisky |
| Malt torréfié | Malt dans un four | Bières ambrées et brunes |
| Levure | Champignon brun + sucre + eau, 1 jour | Toute fermentation ; se multiplie (1 levure donne 3) |
| Moût | Pressoir ou bouilloire de brassage | Base de toutes les boissons fermentées |
| Marc | Résidu du pressoir | Marc de raisin, engrais, nourriture animale |
| Drêche | Résidu du brassage | Nourriture pour vaches et cochons (+reproduction) |
| Eau gazeuse | Eau + poudre d'os dans l'embouteilleuse | Cocktails |
| Bouchon | Planche + cisailles | Bouteilles |

**Fûts de vieillissement** : le bois choisi change l'arôme et le bonus de vieillissement.

| Bois du fût | Bonus |
| --- | --- |
| Chêne | Standard, durée des effets +5 % par jour (max +50 %) |
| Chêne noir | +1 niveau de Courage pour les spiritueux |
| Cerisier | +Chance pour les vins et eaux-de-vie |
| Bouleau | Vieillissement 25 % plus rapide, bonus plafonné à +30 % |
| Cramoisi ou biscornu (Nether) | Effet Résistance au feu ajouté |

## 14. Brasserie et distillerie : machines

La filière alcool ajoute 16 blocs. Comme pour le tabac, les versions artisanales sont manuelles ou au feu, et toutes les versions automatisées tournent au FE avec les mêmes règles (contrôle redstone, faces, modules). Les liquides passent par la capacité fluide standard de NeoForge : tuyaux et réservoirs d'autres mods fonctionnent.

| Bloc | Palier | Énergie | Conso (FE/t) | Tampon (FE) | Entrée → sortie | Remarque |
| --- | --- | --- | --- | --- | --- | --- |
| Pressoir à vis | A1 | Manuel | — | — | Fruits → moût + marc | 8 clics par fournée |
| Cuve de fermentation en bois | A1 | — | — | — | Moût + levure → boisson fermentée, 2 jours | 4 seaux ; le biome joue sur la qualité |
| Germoir | A2 | — | — | — | Orge + eau → orge germée, 1 jour | Le malt se sèche ensuite au séchoir |
| Bouilloire de brassage | A2 | Feu ou FE | 40 | 10 000 | Malt + eau + houblon → moût de bière | Le moment d'ajout du houblon change l'amertume |
| Fût de vieillissement | A2 | — | — | — | Vin, spiritueux → version vieillie | Le temps compte même chunk déchargé |
| Alambic à repasse | A3 | Feu | — | — | Boisson fermentée → spiritueux | Mini-jeu de coupe (ci-dessous) |
| Treillis | A1 | — | — | — | Support de vigne et de houblon | Bois + ficelle |
| Comptoir de bar | A4 | Manuel | — | — | Interface cocktails avec shaker | Poste de travail du Tavernier |
| Pressoir hydraulique | A4 | FE | 40 | 10 000 | Fruits → moût, 4× plus rapide | Automatisable |
| Cuve inox thermorégulée | A4 | FE | 20 | 10 000 | Moût + levure → fermenté, 1 jour | Qualité +1, insensible au biome |
| Colonne de distillation | A4 | FE | 80 | 50 000 | Fermenté → spiritueux | Coupe automatique, jamais de tord-boyaux |
| Embouteilleuse | A4 | FE | 30 | 10 000 | Liquide + bouteille + bouchon → bouteille | Fait aussi l'eau gazeuse et le mousseux |
| Tireuse à bière | A4 | FE | 10 | 5 000 | Tonnelet → chopes | Garde la bière fraîche : effet +10 % |
| Cave à vin | A5 | FE | 5 | 5 000 | Stocke 27 bouteilles | Vieillissement 1,5× plus rapide |
| Réservoir à liquide | A4 | — | — | — | Stocke 16 seaux | Se relie aux machines |
| Tonnelet (posé) | A1 | — | — | — | Sert 8 portions | Bloc décoratif et pratique |

**Mini-jeu de coupe (alambic à repasse)**

La distillation sort en trois parties, et le joueur choisit quand passer de l'une à l'autre en regardant le thermomètre de l'interface.

1. **Têtes** (début) : toxiques. Gardées, elles donnent du tord-boyaux.
2. **Cœur** (milieu) : le bon spiritueux. Une coupe parfaite donne la qualité +1.
3. **Queues** (fin) : goût raté, effet réduit de moitié. On peut les repasser dans la fournée suivante.

La colonne de distillation FE fait la coupe automatiquement, mais ne dépasse pas la qualité A : la qualité S demande une coupe manuelle parfaite.

## 15. Alcoolémie, ivresse et santé du foie

L'alcool suit la même logique que la nicotine, avec ses propres jauges : bonus forts mais courts à faible dose, puis malus de contrôle en cas d'excès, gueule de bois le lendemain, dépendance et santé du foie sur la durée.

| Valeur | Plage | Monte avec | Descend avec | Effet |
| --- | --- | --- | --- | --- |
| Alcoolémie | 0–100 | Chaque boisson | −1 toutes les 15 s | Fixe le stade d'ivresse |
| Tolérance à l'alcool | 0–100 | Consommation régulière | −5 par jour sobre | Réduit les bonus et les malus de 30 % au maximum |
| Dépendance à l'alcool | Stades 0 à 4 | Alcool cumulé | Jours sobres | Fixe la gravité du manque |
| Santé du foie | 0–100 | +2 par jour sobre | Excès (au-delà de 40 d'alcoolémie) | Nourriture, cœurs max |

**Stades d'ivresse**

| Alcoolémie | Stade | Effets |
| --- | --- | --- |
| 0–19 | Sobre | Bonus des boissons seulement |
| 20–39 | Pompette | Courage I et Convivialité offerts en plus |
| 40–59 | Ivre | Caméra qui oscille légèrement, tir à l'arc imprécis, messages du tchat déformés (option) |
| 60–79 | Très ivre | Lenteur I, la marche dévie, 5 % de chance par minute de lâcher l'objet en main |
| 80–99 | Ivre mort | Cécité par moments, Nausée, monture et bateau difficiles à diriger |
| 100 | Coma éthylique | Le joueur s'évanouit 30 s (écran noir, sans défense), se réveille avec Poison I et Faiblesse II |

**Gueule de bois** : si l'alcoolémie a dépassé 40, le joueur se réveille avec Fatigue de minage I et Faiblesse I pendant une demi-journée. Le soleil direct ajoute Lenteur. Remèdes : eau, soupe de champignons, bouillon, ou simplement attendre.

**Dépendance à l'alcool** : mêmes seuils et mêmes délais que la nicotine (section 5). Le manque donne des tremblements (visée instable), Faiblesse, et au stade 4 des sons de mobs imaginaires la nuit.

**Santé du foie**

| Santé | Conséquences |
| --- | --- |
| 100–60 | Aucune |
| 59–40 | Saturation des aliments −20 % |
| 39–20 | −2 cœurs max, potions de soin 25 % moins efficaces |
| 19–0 | −4 cœurs max, Poison I de 5 s toutes les 10 min |

**Effets propres à la filière alcool**

| Effet | Type | Détail |
| --- | --- | --- |
| Chaleur I–II | Bonus | Pas de gel dans la poudreuse ni dans les biomes froids ; II : immunité au ralentissement par le froid |
| Courage I–II | Bonus | 2 ou 4 cœurs d'absorption, recul subi −30 % |
| Convivialité I–II | Bonus | Prix des villageois −10/−20 % ; en multijoueur, les joueurs proches partagent la saturation |
| Lueur | Bonus | Le joueur émet de la lumière (niveau 8) |
| Ivresse | Malus | Selon le stade d'ivresse |
| Gueule de bois | Malus | Voir ci-dessus |

**Interactions et règles**

- Manger avant de boire réduit le pic d'alcoolémie de 30 %.
- Le lait ne fait pas baisser l'alcoolémie (réglable).
- Tabac et alcool ensemble : l'envie de fumer double quand on est ivre ; cigare + whisky ou rhum donne le bonus « Gentleman » (Concentration I + Courage I, 3 min).
- Un joueur ivre qui dort dans un lit se réveille forcément avec la gueule de bois, mais l'alcoolémie tombe à 0.
- L'eau-de-feu bue sans Résistance au feu enflamme le joueur 3 s.
- Accessibilité : l'oscillation de caméra et le flou se règlent ou se coupent côté client.

## 16. Progression et achievements de l'alcool

La filière alcool a 6 paliers, de A0 à A5, qui avancent au même rythme que ceux du tabac. Les deux arbres sont indépendants, mais partagent le séchoir, la menthe, le générateur et les câbles.

1. **A0 · Découverte** : trouver des bouteilles dans les tavernes de village, du houblon, de l'orge et des vignes sauvages. *Passage : récolter une plante de la filière.*
2. **A1 · Fermentation artisanale** : pressoir à vis, cuve en bois, treillis, tonnelet. Boissons : hydromel, cidre, vin de baies. *Passage : obtenir une première levure.*
3. **A2 · Brasserie et vignoble** : germoir, bouilloire de brassage, fûts. Boissons : toutes les bières, vins, vin chaud, saké. *Passage : fabriquer un alambic à repasse (cuivre).*
4. **A3 · Distillerie** : alambic à repasse. Boissons : vodka, whisky, rhum, gin, tequila, eaux-de-vie, absinthe, pastis, liqueurs. *Passage : réussir une coupe parfaite.*
5. **A4 · Industrie (FE)** : pressoir hydraulique, cuve inox, colonne de distillation, embouteilleuse, tireuse, comptoir de bar. Boissons : mousseux, cocktails. *Passage : entrer dans le Nether.*
6. **A5 · Prestige** : cave à vin, fûts du Nether. Boissons : grand cru, single malt, rhum vieux, bière de Nether, eau-de-feu, liqueur de Chorus.

**Achievements de l'alcool** (onglet « Tabac & Co », branche « Cave ») : 24 succès.

| Succès | Condition | Type | Récompense |
| --- | --- | --- | --- |
| Santé ! | Boire une première boisson alcoolisée | Progression | — |
| La mère de toutes les boissons | Obtenir une levure | Progression | Recettes A1 |
| Brasseur maison | Brasser une bière | Progression | — |
| Vigneron | Presser du raisin | Progression | Recettes A2 |
| Le temps des cerises | Distiller un kirsch | Progression | — |
| Cœur de chauffe | Réussir une coupe parfaite à l'alambic | Progression | Recettes A3 |
| La fée verte | Boire une absinthe | Progression | — |
| Sommelier | Goûter 5 vins différents | Progression | — |
| Mixologue | Préparer 10 cocktails différents | Progression | 100 XP |
| Tournée générale | Servir 4 joueurs à la tireuse en 1 min | Progression | 50 XP |
| Rien ne se perd | Distiller du marc de raisin | Progression | — |
| Eau-de-feu | Boire de l'eau-de-feu dans le Nether | Progression | — |
| Grand cru | Vieillir un vin de qualité S pendant 30 jours | Progression | 150 XP |
| Single malt | Vieillir un whisky 20 jours | Progression | 100 XP |
| Gentleman complet | Avoir le bonus cigare + whisky actif | Progression | — |
| Lendemain difficile | Avoir la gueule de bois | Progression | — |
| Grand amateur | Boire chacune des 38 boissons | Défi | Chope d'or (cosmétique) |
| Maître de chai | Remplir une cave à vin de grands crus | Défi | 200 XP |
| Sobriété | Rester 14 jours sobre après le stade 2 | Défi | 100 XP |
| Foie neuf | Revenir au stade 0 depuis le stade 4 | Défi | Bonus permanent « Foie d'acier » : saturation +10 % |
| Tord-boyaux | Boire un tord-boyaux | Caché | — |
| Trou noir | Tomber dans le coma éthylique | Caché | — |
| Capitaine pompette | Naviguer 100 blocs en bateau en étant très ivre | Caché | — |
| Tout feu tout flamme | S'enflammer en buvant de l'eau-de-feu | Caché | — |

## 17. Alcool : monde, sevrage et configuration

Deux métiers, cinq structures et un sevrage calqué sur celui du tabac complètent la filière. Tout se coupe séparément du tabac dans la configuration.

**Nouveaux métiers**

| Métier | Poste de travail | Achète | Vend (de novice à maître) |
| --- | --- | --- | --- |
| Vigneron | Pressoir à vis | Raisin, bouteilles vides | Plants de vigne, levure → vins → fûts de cerisier → grands crus |
| Tavernier | Comptoir de bar | Bières, spiritueux | Chopes, houblon → bières → recettes de cocktails → single malt |

**Structures**

| Structure | Biome | Contenu |
| --- | --- | --- |
| Taverne de village | Tous les villages | Comptoir, tonnelets, Tavernier, chambres |
| Vignoble | Plaines et collines | Rangs de vigne, pressoir, Vigneron |
| Distillerie clandestine | Marais, forêt noire | Alambic, tord-boyaux, plans de la colonne de distillation |
| Cave voûtée | Souterraine, sous les villages | Fûts déjà vieillis de 10 à 40 jours |
| Épave de pirates | Océan | Rhum vieux, grog, tonnelets |

**Réactions des mobs** : les piglins acceptent l'eau-de-feu en troc ; les pillards des avant-postes gardent des tonnelets ; un cheval refuse d'avancer si son cavalier est ivre mort.

**Sevrage de l'alcool** : mêmes paliers et mêmes délais que le tabac (section 9). Aides : eau, jus, bière sans alcool, thé à la menthe. Le prêtre vend le « Carnet de sobriété ». La santé du foie remonte de 2 par jour sobre, 4 avec un lit.

**Configuration ajoutée (serveur, sauf mention)**

| Option | Défaut | Description |
| --- | --- | --- |
| `alcohol_enabled` | true | Active toute la filière alcool |
| `alcohol_addiction_enabled` | true | Dépendance et manque |
| `liver_health_enabled` | true | Santé du foie |
| `alcohol_coma` | true | Coma éthylique à 100 |
| `methanol_enabled` | true | Tord-boyaux en cas de mauvaise coupe |
| `drunk_chat` | false | Déforme les messages du tchat des joueurs ivres |
| `drunk_camera_intensity` | 1.0 | Intensité de l'oscillation, 0 pour couper (client) |
| `milk_clears_alcohol` | false | Le lait remet l'alcoolémie à 0 |

## 18. Roadmap et critères de validation

Le développement se fait en 10 versions : 6 pour le tabac, 3 pour l'alcool, puis la v1.0 qui finalise les deux filières. Chaque version n'est publiée que si ses critères sont remplis, en solo et sur serveur dédié.

1. **v0.1 — Base jouable** : plant Virginie, séchoir, table de roulage, cigarette roulée, allumettes, jauge de nicotine. *Critère : une cigarette se fabrique et se fume en survie, la jauge se sauvegarde et se synchronise.*
2. **v0.2 — Artisanat** : fermentation, hachoir, pipe, cigarillo, cigare, schnouff, chique, variétés Burley, Oriental, Criollo, Rustica. *Critère : les 4 qualités sont obtenables et modifient bien les effets.*
3. **v0.3 — Dépendance et santé** : 5 stades, manque, santé pulmonaire, effets propres au mod, sevrage. *Critère : un cycle complet dépendance puis sevrage est jouable sans bug, toutes les options de config fonctionnent.*
4. **v0.4 — Manufacture** : machines FE, générateur, batterie et câbles, paquets, snus, chicha multijoueur, arômes. *Critère : une chaîne automatisée du champ au paquet tourne 1 h sans perte d'items.*
5. **v0.5 — Laboratoire** : alambic, nicopods, vape, puffs, patchs et gommes. *Critère : tous les produits T4 ont recette, effet et texture.*
6. **v0.6 — Monde vivant** : villageois, structures, butin, succès, guide Patchouli. *Critère : les 30 succès sont obtenables, les structures apparaissent sans couper de chunk.*
7. **v1.0 — Prestige et finition** : variétés Nether et End, hybridation, humidor, compatibilités, équilibrage, traductions. *Critère : aucune chute de TPS mesurable avec 50 machines actives ; avis de 5 testeurs sur l'équilibrage.*

**Extension alcool**, développée entre la v0.6 et la v1.0 :

1. **v0.7 — Fermentation et brasserie** : orge, houblon, vigne, pressoir, cuves, germoir, bouilloire, fûts, bières, vins, cidre, hydromel, alcoolémie et ivresse. *Critère : une bière et un vin se produisent en survie ; les 6 stades d'ivresse fonctionnent en solo et en multijoueur.*
2. **v0.8 — Distillation et cocktails** : alambic et mini-jeu de coupe, spiritueux, liqueurs, comptoir de bar, machines FE de la filière, liquides compatibles avec les tuyaux d'autres mods. *Critère : chaque spiritueux est obtenable, la colonne FE tourne 1 h sans perte de liquide.*
3. **v0.9 — Monde et équilibrage croisé** : Vigneron, Tavernier, structures, gueule de bois, dépendance, santé du foie, sevrage, 24 succès, interactions tabac + alcool. *Critère : un cycle complet ivresse puis gueule de bois puis sevrage est jouable sans bug.*

**Questions ouvertes**

- [ ] Licence du mod (MIT ou tous droits réservés) ?
- [ ] Portage Fabric dès la v1.0 ou plus tard ?
- [ ] Nom définitif du mod ?
- [ ] Fumée passive activée par défaut sur les serveurs ?
