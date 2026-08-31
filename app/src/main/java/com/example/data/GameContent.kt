package com.example.data

import com.example.R
import com.example.model.*

object GameContent {

    val chapters = listOf(
        ChapterInfo(
            id = 1,
            name = "Camp d'Entraînement",
            subtitle = "Fondations & Précision",
            location = "Base Tactique Delta - Fort Meade",
            environmentTheme = "TRAINING",
            minStarsRequired = 0,
            description = "Apprenez les bases du tir d'élite, la compensation du vent et l'acquisition rapide de cibles."
        ),
        ChapterInfo(
            id = 2,
            name = "Toits Urbains",
            subtitle = "Opération Nightfall",
            location = "Secteur Financier - Néo-Metropolis",
            environmentTheme = "URBAN",
            minStarsRequired = 15,
            description = "Éliminez les chefs de cartel et protégez les informateurs au milieu des gratte-ciels."
        ),
        ChapterInfo(
            id = 3,
            name = "Base Ennemie",
            subtitle = "Infiltration Alpha",
            location = "Complexe Fortifié - Montagnes d'Asie Centrale",
            environmentTheme = "BASE",
            minStarsRequired = 35,
            description = "Neutralisez les tireurs embusqués, les commandants et les communications ennemies."
        ),
        ChapterInfo(
            id = 4,
            name = "Désert de Shifting Sands",
            subtitle = "Guerre des Convois",
            location = "Raffinerie & Dépôt Pétrolier - Al-Zuhar",
            environmentTheme = "DESERT",
            minStarsRequired = 60,
            description = "Vent violent et mirages thermiques. Interceptez les convois d'armes et les officiers corrompus."
        ),
        ChapterInfo(
            id = 5,
            name = "Port Industriel",
            subtitle = "Cargo Fantôme",
            location = "Zone Portuaire Terminal 9 - Mer du Nord",
            environmentTheme = "PORT",
            minStarsRequired = 90,
            description = "Combat nocturne sous la pluie battante. Sécurisez la cargaison biologique et éliminez les trafiquants."
        ),
        ChapterInfo(
            id = 6,
            name = "Forteresse Polaire",
            subtitle = "Tempête Blanche",
            location = "Silo Balistique - Cercle Arctique",
            environmentTheme = "SNOW",
            minStarsRequired = 125,
            description = "Conditions extrêmes à -30°C. Neutralisez le chef suprême de l'organisation avant le lancement."
        )
    )

    val weaponsCatalog = listOf(
        WeaponSpecs(
            id = "famas_f1",
            name = "FAMAS F1 Valorisé",
            typeName = "Fusil d'assaut Bullpup 5.56mm",
            caliber = "5.56x45mm NATO",
            baseDamage = 210,
            baseRange = 550,
            baseStability = 0.85f,
            baseReloadSec = 2.0f,
            maxZoom = 4.0f,
            noiseDb = 82,
            costGold = 0,
            costGems = 0,
            description = "Fusil d'assaut français emblématique à architecture bullpup compacte, poignée garde-main avec rail Picatinny et cadence de tir fulgurante.",
            manufacturer = "Manufacture d'Armes de Saint-Étienne",
            imageRes = R.drawable.img_rifle_m40a5,
            fireRateRpm = 1100,
            accuracyPercent = 86,
            category = "ASSAULT"
        ),
        WeaponSpecs(
            id = "desert_eagle_50",
            name = "Desert Eagle .50 AE",
            typeName = "Pistolet lourd semi-automatique",
            caliber = ".50 Action Express (12.7x33mmRB)",
            baseDamage = 280,
            baseRange = 320,
            baseStability = 0.60f,
            baseReloadSec = 1.8f,
            maxZoom = 2.0f,
            noiseDb = 98,
            costGold = 2500,
            costGems = 0,
            description = "Arme de poing mythique à culasse rotative et emprunt de gaz. Puissance d'impact colossale capable de stopper net n'importe quelle menace.",
            manufacturer = "Magnum Research / IMI",
            imageRes = R.drawable.img_rifle_svd,
            fireRateRpm = 300,
            accuracyPercent = 78,
            category = "PISTOL"
        ),
        WeaponSpecs(
            id = "m4a1_cqb",
            name = "M4A1 CQB Tactical",
            typeName = "Carabine d'assaut Forces Spéciales",
            caliber = "5.56x45mm NATO",
            baseDamage = 230,
            baseRange = 600,
            baseStability = 0.88f,
            baseReloadSec = 2.1f,
            maxZoom = 4.5f,
            noiseDb = 80,
            costGold = 6000,
            costGems = 15,
            description = "Plateforme d'assaut polyvalente avec garde-main quad-rail, crosse télescopique Magpul CTR et silencieux tactique détachable.",
            manufacturer = "Colt Defense (USA)",
            imageRes = R.drawable.img_rifle_m40a5,
            fireRateRpm = 850,
            accuracyPercent = 90,
            category = "ASSAULT"
        ),
        WeaponSpecs(
            id = "m40a5_scout",
            name = "USMC M40A5 Tactical",
            typeName = "Fusil de précision USMC",
            caliber = "7.62x51mm NATO (.308 Win)",
            baseDamage = 320,
            baseRange = 850,
            baseStability = 0.78f,
            baseReloadSec = 2.8f,
            maxZoom = 8.0f,
            noiseDb = 85,
            costGold = 8000,
            costGems = 20,
            description = "Fusil à verrou légendaire de l'US Marine Corps avec crosse tactique McMillan A4, bedding en fibre de verre et canon lourd flottant.",
            manufacturer = "USMC PWS / Remington",
            imageRes = R.drawable.img_rifle_m40a5,
            fireRateRpm = 45,
            accuracyPercent = 94,
            category = "SNIPER"
        ),
        WeaponSpecs(
            id = "svd_dragunov",
            name = "SVD Dragunov 7.62mm",
            typeName = "Fusil de tireur d'élite semi-auto",
            caliber = "7.62x54mmR",
            baseDamage = 260,
            baseRange = 900,
            baseStability = 0.72f,
            baseReloadSec = 2.2f,
            maxZoom = 10.0f,
            noiseDb = 90,
            costGold = 12000,
            costGems = 35,
            description = "Fusil sniper semi-automatique russe avec crosse squelette ajourée et lunette optique militaire PSO-1.",
            manufacturer = "Kalashnikov / Izhmash",
            imageRes = R.drawable.img_rifle_svd,
            fireRateRpm = 180,
            accuracyPercent = 91,
            category = "SNIPER"
        ),
        WeaponSpecs(
            id = "awm_magnum",
            name = "AWM .338 Lapua Magnum",
            typeName = "Fusil sniper longue portée L115A3",
            caliber = ".338 Lapua Magnum (8.6x70mm)",
            baseDamage = 420,
            baseRange = 1400,
            baseStability = 0.86f,
            baseReloadSec = 3.2f,
            maxZoom = 14.0f,
            noiseDb = 95,
            costGold = 22000,
            costGems = 60,
            description = "La référence britannique du tir extrême. Châssis ergonomique vert OD et précision chirurgicale à plus d'un kilomètre.",
            manufacturer = "Accuracy International (UK)",
            imageRes = R.drawable.img_rifle_awm,
            fireRateRpm = 40,
            accuracyPercent = 98,
            category = "SNIPER"
        ),
        WeaponSpecs(
            id = "barrett_m82",
            name = "Barrett M82A1 .50 BMG",
            typeName = "Fusil lourd anti-matériel",
            caliber = "12.7x99mm NATO (.50 Cal)",
            baseDamage = 580,
            baseRange = 1800,
            baseStability = 0.62f,
            baseReloadSec = 3.8f,
            maxZoom = 16.0f,
            noiseDb = 110,
            costGold = 35000,
            costGems = 120,
            description = "Monstre anti-matériel semi-automatique à frein de bouche massif en flèche. Transperce blindages lourds et structures fortifiées.",
            manufacturer = "Barrett Firearms (USA)",
            imageRes = R.drawable.img_rifle_barrett,
            fireRateRpm = 120,
            accuracyPercent = 92,
            category = "SNIPER"
        ),
        WeaponSpecs(
            id = "cheytac_m200",
            name = "CheyTac M200 Intervention",
            typeName = "Système de tir Sub-MOA Black Ops",
            caliber = ".408 CheyTac (10.36x77mm)",
            baseDamage = 540,
            baseRange = 2200,
            baseStability = 0.94f,
            baseReloadSec = 3.0f,
            maxZoom = 18.0f,
            noiseDb = 75,
            costGold = 50000,
            costGems = 250,
            description = "Système balistique suprême conçu pour les tirs clandestins au-delà de 2000 mètres. Précision balistique sub-MOA absolue.",
            manufacturer = "CheyTac USA",
            imageRes = R.drawable.img_rifle_cheytac,
            fireRateRpm = 35,
            accuracyPercent = 99,
            category = "SNIPER"
        ),
        WeaponSpecs(
            id = "mp5_sd",
            name = "MP5-SD Submachine Gun",
            typeName = "Pistolet-mitrailleur avec réducteur de son",
            caliber = "9x19mm Parabellum",
            baseDamage = 170,
            baseRange = 280,
            baseStability = 0.92f,
            baseReloadSec = 1.9f,
            maxZoom = 3.0f,
            noiseDb = 45,
            costGold = 15000,
            costGems = 45,
            description = "Arme d'infiltration silencieuse par excellence avec silencieux intégral intégré au canon pour les interventions en milieu confiné.",
            manufacturer = "Heckler & Koch",
            imageRes = R.drawable.img_rifle_m40a5,
            fireRateRpm = 800,
            accuracyPercent = 88,
            category = "SMG"
        )
    )

    val skillsCatalog = listOf(
        TacticalSkillInfo(
            id = "steady_hands",
            name = "Mains Stables",
            description = "Réduit le tremblement naturel du fusil et la dérive de visée.",
            effectDescription = "-15% oscillation par niveau"
        ),
        TacticalSkillInfo(
            id = "eagle_eye",
            name = "Œil de Faucon",
            description = "Accélère la transition du zoom de la lunette et améliore le contraste des cibles.",
            effectDescription = "+20% vitesse de visée"
        ),
        TacticalSkillInfo(
            id = "iron_lungs",
            name = "Poumons d'Acier",
            description = "Prolonge la durée de concentration et le blocage de respiration.",
            effectDescription = "+2.0s de ralenti du temps"
        ),
        TacticalSkillInfo(
            id = "rapid_chamber",
            name = "Réarmement Éclair",
            description = "Accélère la cadence de réarmement du verrou et le changement de chargeur.",
            effectDescription = "-15% temps de rechargement"
        ),
        TacticalSkillInfo(
            id = "high_caliber",
            name = "Calibre Perforant",
            description = "Augmente les dégâts corporels et la tolérance aux tirs hors tête.",
            effectDescription = "+10% dégâts par niveau"
        ),
        TacticalSkillInfo(
            id = "wind_reader",
            name = "Lecture du Vent",
            description = "Affiche une aide visuelle fine sur le réticule pour anticiper la dérive du vent.",
            effectDescription = "Indicateur balistique augmenté"
        )
    )

    // Pre-generate 60 Missions across the 6 Chapters (10 per chapter)
    fun getAllMissions(): List<MissionIntel> {
        val list = mutableListOf<MissionIntel>()

        val chapterNames = listOf("Entraînement", "Toits Urbains", "Base Ennemie", "Désert", "Port Industriel", "Forteresse Polaire")
        val environmentTypes = listOf("TRAINING", "URBAN", "BASE", "DESERT", "PORT", "SNOW")

        for (chap in 1..6) {
            val chapName = chapterNames[chap - 1]
            val env = environmentTypes[chap - 1]

            for (m in 1..10) {
                val missionId = "ch${chap}_m${m}"
                val isBoss = (m == 10)
                val distance = 200 + (chap * 120) + (m * 25)
                val windSpeed = if (chap == 1) (m * 0.4f) else (1.5f + (chap * 1.2f) + (m * 0.3f))
                val windAngle = ((m * 47) % 360).toFloat()
                val goldReward = 400 + (chap * 250) + (m * 80)
                val gemsReward = if (isBoss) 15 else (if (m % 3 == 0) 3 else 1)
                val xpReward = 150 + (chap * 80) + (m * 30)

                val (title, briefing, targetName, targetRole, clue, primaryObj) = getMissionStory(chap, m, chapName, isBoss)

                val targets = generateTargetsForMission(missionId, chap, m, isBoss)

                list.add(
                    MissionIntel(
                        id = missionId,
                        chapterId = chap,
                        missionNumber = m,
                        title = title,
                        briefing = briefing,
                        targetName = targetName,
                        targetRole = targetRole,
                        targetClue = clue,
                        distanceMeters = distance,
                        windSpeedMps = windSpeed,
                        windDirectionDeg = windAngle,
                        timeLimitSec = if (isBoss) 60 else (50 + m * 2),
                        rewardGold = goldReward,
                        rewardGems = gemsReward,
                        rewardXp = xpReward,
                        primaryObjective = primaryObj,
                        secondaryObjective1 = "Tir fatal en pleine tête",
                        secondaryObjective2 = "Compléter en moins de 35s",
                        isBossMission = isBoss,
                        targets = targets
                    )
                )
            }
        }
        return list
    }

    data class MissionStory(
        val title: String,
        val briefing: String,
        val targetName: String,
        val targetRole: String,
        val clue: String,
        val primaryObjective: String
    )

    private fun getMissionStory(chap: Int, m: Int, chapName: String, isBoss: Boolean): MissionStory {
        return when (chap) {
            1 -> {
                when (m) {
                    1 -> MissionStory("Premier Tir", "Neutralisez la cible mobile sur le pas de tir sans toucher les cibles d'entraînement civiles.", "Mannequin d'Élite Alpha", "Cible d'entraînement", "Silhouette rouge au centre du champ de tir", "Éliminer la cible d'entraînement")
                    2 -> MissionStory("Ajustement au Vent", "Apprenez à compenser une brise latérale de 2.5 m/s.", "Cible Tactique Mobile", "Cible en mouvement", "Porte un dossard jaune et se déplace de gauche à droite", "Neutraliser la cible en mouvement")
                    10 -> MissionStory("Examen Final Delta", "Épreuve de qualification du camp. Trois instructeurs d'élite simulent une prise d'otages.", "Major Armstrong", "Instructeur en Chef", "Visière pare-balles noire, supervise l'exercice près de la tour", "Neutraliser le Major Armstrong")
                    else -> MissionStory("Exercice #$m : Calibration", "Prouvez votre réactivité face à des cibles dissimulées derrière des barricades.", "Instructeur Tactique $m", "Garde instructeur", "Gilet pare-balles tactique près des barils", "Neutraliser la cible principale")
                }
            }
            2 -> {
                when (m) {
                    1 -> MissionStory("Vigilance sur les Toits", "Un guetteur du syndicat surveille le boulevard depuis une terrasse de verre.", "Nikolai 'Le Spectre'", "Guetteur de toit", "Manteau sombre et béret rouge sur le toit de gauche", "Éliminer le guetteur avant qu'il ne donne l'alerte")
                    5 -> MissionStory("L'Échange Nocturne", "Une transaction d'armes a lieu sous les néons de l'héliport. Évitez les civils.", "Viktor Vane", "Trafiquant d'armes", "Costume gris, tient une mallette métallique argentée", "Neutraliser Viktor Vane sans blesser les passants")
                    10 -> MissionStory("Boss : Le Parrain d'Asphalt", "Le chef suprême du réseau tente de s'enfuir en hélicoptère depuis la tour centrale.", "Don Salvatore Rossi", "Chef du Syndicat Urbain", "Costume blanc distinctif sous les projecteurs de l'hélisurface", "Éliminer Don Salvatore Rossi avant le décollage")
                    else -> MissionStory("Embuscade Urbaine #$m", "Un commando armé menace un témoin protégé sur un balcon.", "Lieutenant du Syndicat $m", "Tireur d'élite ennemi", "Casquette tactique et lunettes de visée laser", "Neutraliser la cible hostile")
                }
            }
            3 -> {
                when (m) {
                    1 -> MissionStory("Garde du mirador", "La base fortifiée est gardée par des sentinelles en hauteur. Neutralisez le poste de guet.", "Sentinelle Nord", "Garde de mirador", "En uniforme de camouflage désert sur la tour d'observation", "Éliminer le garde de mirador")
                    10 -> MissionStory("Boss : Général Vargus", "Le commandant du bastion prépare une frappe de missiles. Neutralisez-le à travers la vitre blindée.", "Général Boris Vargus", "Commandant de la Forteresse", "Uniforme militaire avec médailles d'or sur la passerelle", "Éliminer le Général Vargus")
                    else -> MissionStory("Infiltration Base #$m", "Neutralisez les officiers de transmission avant l'envoi du signal d'alerte.", "Capitaine de Patrouille $m", "Officier de garnison", "Béret vert militaire inspectant le générateur électrique", "Éliminer l'officier ennemi")
                }
            }
            4 -> {
                when (m) {
                    1 -> MissionStory("Raffinerie en Feu", "Tempête de sable imminente. Des mercenaires sabotent le pipeline pétrolier.", "Saboteur en Chef", "Spécialiste explosifs", "Combinaison ignifugée près des réservoirs sous pression", "Neutraliser le saboteur avant explosion")
                    10 -> MissionStory("Boss : L'Émir du Sable", "Le seigneur de guerre dirige le convoi blindé d'extraction.", "Émir Tariq Al-Hakim", "Seigneur de Guerre", "Keffieh blanc et doré sur le véhicule de tête", "Neutraliser l'Émir Tariq")
                    else -> MissionStory("Poste Désertique #$m", "Éliminez les vigiles postés le long des pipelines avant l'assaut au sol.", "Garde du Convoi $m", "Mercenaire désertique", "Treillis camouflage sable patrouillant près des barils", "Neutraliser la cible")
                }
            }
            5 -> {
                when (m) {
                    1 -> MissionStory("Grue Portuaire", "Pluie battante et visibilité réduite. Un tireur d'élite ennemi est perché sur la grue portuaire.", "Tireur Fantôme", "Sniper d'élite ennemi", "Perché au sommet de la grue jaune numéro 4", "Éliminer le sniper ennemi sur la grue")
                    10 -> MissionStory("Boss : Le Commodore Noir", "Le cerveau du trafic d'armes maritime s'apprête à larguer les amarres du cargo.", "Commodore Klaus Richter", "Baron de la Flotte Noire", "Imperméable noir et casquette de marine sur la passerelle du navire", "Neutraliser le Commodore Klaus Richter")
                    else -> MissionStory("Quai Maritime #$m", "Neutralisez les gardes escortant les conteneurs d'armes biologiques.", "Superviseur des Docks $m", "Contremaître corrompu", "Gilet haute visibilité orange près des conteneurs bleus", "Éliminer la cible désignée")
                }
            }
            else -> {
                when (m) {
                    1 -> MissionStory("Sentinelle des Glaces", "Tempête de neige à -25°C. Les capteurs thermiques détectent une patrouille ennemie.", "Chasseur Polaire", "Garde d'élite Arctique", "Parka blanche thermique près de l'antenne radar", "Éliminer le garde polaire")
                    10 -> MissionStory("Boss Suprême : Le Chancelier Zéro", "Ultime confrontation au cœur du silo balistique polaire. L'avenir du monde libre repose sur cette balle.", "Chancelier Malakor", "Dirigeant de l'Opération Apocalypse", "Armure d'exosquelette tactique sombre devant la console de lancement", "Éliminer le Chancelier Malakor")
                    else -> MissionStory("Secteur Glaciaire #$m", "Désactivez les défenses avancées du silo souterrain en abattant les ingénieurs.", "Ingénieur Balistique $m", "Scientifique ennemi", "Combinaison thermique rouge et casque de communication", "Neutraliser la cible")
                }
            }
        }
    }

    private fun generateTargetsForMission(missionId: String, chap: Int, m: Int, isBoss: Boolean): List<TacticalTarget> {
        val targets = mutableListOf<TacticalTarget>()

        // Primary VIP Target
        val primaryX = 0.45f + ((m * 17) % 30) / 100f
        val primaryY = 0.45f + ((m * 11) % 25) / 100f
        val primarySpeed = if (chap == 1) 0f else (0.015f + (m * 0.003f))

        targets.add(
            TacticalTarget(
                id = "${missionId}_vip",
                name = if (isBoss) "BOSS CIBLE PRIORITAIRE" else "Cible Principale",
                type = if (isBoss) TargetType.VIP_TARGET else TargetType.HIGH_OFFICER,
                baseNormalizedX = primaryX,
                baseNormalizedY = primaryY,
                patrolDistanceX = if (isBoss) 0.12f else 0.08f,
                patrolSpeed = primarySpeed,
                health = if (isBoss) 250 else 100,
                maxHealth = if (isBoss) 250 else 100,
                isPrimaryTarget = true,
                appearanceDescription = "Cible désignée par le QG"
            )
        )

        // Bodyguards / Patrolling Sentinels
        val guardCount = when {
            chap == 1 -> 1
            chap in 2..3 -> 2
            else -> 3
        }

        for (g in 1..guardCount) {
            val guardX = (0.20f + (g * 0.22f) + (m * 0.03f)) % 0.85f
            val guardY = 0.40f + (g * 0.08f)
            targets.add(
                TacticalTarget(
                    id = "${missionId}_guard_$g",
                    name = "Garde d'Escorte #$g",
                    type = TargetType.GUARD_PATROL,
                    baseNormalizedX = guardX,
                    baseNormalizedY = guardY,
                    patrolDistanceX = 0.15f,
                    patrolSpeed = 0.02f + (g * 0.005f),
                    health = 100,
                    maxHealth = 100,
                    isPrimaryTarget = false,
                    appearanceDescription = "Soldat ennemi armé"
                )
            )
        }

        // Explosive Red Barrels in some missions
        if (m % 2 == 0 || isBoss) {
            targets.add(
                TacticalTarget(
                    id = "${missionId}_barrel",
                    name = "Baril Explosif",
                    type = TargetType.EXPLOSIVE_BARREL,
                    baseNormalizedX = primaryX + 0.06f,
                    baseNormalizedY = primaryY + 0.04f,
                    health = 20,
                    maxHealth = 20,
                    isPrimaryTarget = false,
                    appearanceDescription = "Conteneur inflammable"
                )
            )
        }

        // Hostage or Civilian in urban/port missions to test precision!
        if (chap in listOf(2, 5) && m in listOf(3, 5, 8)) {
            targets.add(
                TacticalTarget(
                    id = "${missionId}_civilian",
                    name = "Civil / Otage (NE PAS TIRER)",
                    type = TargetType.CIVILIAN_WORKER,
                    baseNormalizedX = primaryX - 0.09f,
                    baseNormalizedY = primaryY + 0.02f,
                    patrolDistanceX = 0.05f,
                    patrolSpeed = 0.01f,
                    health = 50,
                    maxHealth = 50,
                    isPrimaryTarget = false,
                    isHostage = true,
                    appearanceDescription = "Civil innocent vêtu de bleu"
                )
            )
        }

        return targets
    }

    val dailyContracts = listOf(
        DailyContract(
            id = "daily_1",
            title = "Chasse aux Snipers",
            description = "Éliminez 5 tireurs d'élite ennemis avec un tir à la tête.",
            requirement = "5 Headshots",
            rewardGold = 1200,
            rewardGems = 10,
            progress = 3,
            targetProgress = 5,
            isClaimed = false
        ),
        DailyContract(
            id = "daily_2",
            title = "Précision Chirurgicale",
            description = "Réussissez 3 missions consécutives avec 100% de précision.",
            requirement = "3 Missions parfaites",
            rewardGold = 1800,
            rewardGems = 15,
            progress = 1,
            targetProgress = 3,
            isClaimed = false
        ),
        DailyContract(
            id = "daily_3",
            title = "Tir Longue Portée",
            description = "Neutralisez une cible à plus de 500 mètres de distance.",
            requirement = "Distance > 500m",
            rewardGold = 2500,
            rewardGems = 20,
            progress = 1,
            targetProgress = 1,
            isClaimed = false
        ),
        DailyContract(
            id = "daily_4",
            title = "Démolition Tactique",
            description = "Faites exploser 2 barils inflammables pour éliminer des gardes.",
            requirement = "2 Explosions de barils",
            rewardGold = 1500,
            rewardGems = 10,
            progress = 2,
            targetProgress = 2,
            isClaimed = true
        )
    )

    val operators = listOf(
        OperatorProfile(
            id = "spectre",
            name = "Spectre (Alex Mercer)",
            callsign = "SPECTRE-01",
            role = "Opérateur Commando Spécialisé",
            unit = "USMC Scout Sniper Reconnaissance",
            imageRes = R.drawable.img_operator_hero,
            specialTrait = "+15% Stabilité au tir & Recul diminué",
            gearDescription = "Casque tactique FAST avec monture NVG, lunettes balistiques foncées, gilet pare-balles MOLLE Cordura olive, genouillères renforcées et fusil d'assaut M4A1 avec optique holographique.",
            quote = "Précision chirurgicale. Pas de bavure.",
            precisionStat = 0.92f,
            stabilityStat = 0.95f,
            armorStat = 0.88f,
            mobilityStat = 0.85f,
            isUnlocked = true,
            unlockLevel = 1
        ),
        OperatorProfile(
            id = "valkyrie",
            name = "Valkyrie (Elena Rostova)",
            callsign = "VALKYRIE-04",
            role = "Éclaireuse & Tireuse d'Élite Furtive",
            unit = "SASR Reconnaissance d'Élite",
            imageRes = R.drawable.img_operator_recon_female,
            specialTrait = "+25% Vitesse de visée & Détection rapide",
            gearDescription = "Écharpe chèche militaire respirante, gilet de combat allégé, pantalon multi-cam avec protections ergonomiques, fusil semi-automatique à cadence fluide.",
            quote = "Une seule balle, un seul souffle.",
            precisionStat = 0.96f,
            stabilityStat = 0.88f,
            armorStat = 0.78f,
            mobilityStat = 0.96f,
            isUnlocked = true,
            unlockLevel = 2
        ),
        OperatorProfile(
            id = "sentinel",
            name = "Sentinel (Klaus Richter)",
            callsign = "SENTINEL-09",
            role = "Assaut Lourd & Spécialiste Blindé",
            unit = "GSG-9 Unité d'Intervention Lourde",
            imageRes = R.drawable.img_operator_heavy_sentinel,
            specialTrait = "+35% Blindage & Immunité au souffle d'explosion",
            gearDescription = "Casque intégral hermétique à visière luminescente bleue et doubles tubulures de respiration filtrantes, harnais tactique renforcé, blindage d'épaules et combinaison urbaine hivernale.",
            quote = "Forteresse imprenable. Ligne de front infranchissable.",
            precisionStat = 0.85f,
            stabilityStat = 0.98f,
            armorStat = 0.99f,
            mobilityStat = 0.72f,
            isUnlocked = true,
            unlockLevel = 4
        ),
        OperatorProfile(
            id = "sandstorm",
            name = "Sandstorm (Tariq Al-Mansoor)",
            callsign = "SANDSTORM-07",
            role = "Sniper Désertique Ultra-Longue Portée",
            unit = "Forces Spéciales Desert Recon",
            imageRes = R.drawable.img_operator_desert_marksman,
            specialTrait = "+30% Compensation balistique & Résistance au vent extrême",
            gearDescription = "Tenue de combat camouflage digital désert, casque balistique MICH avec jumelles de vision nocturne NVG relevables, masque tactique et gilet désert avec antenne radio longue portée.",
            quote = "Le vent est mon allié, la distance mon armure.",
            precisionStat = 0.98f,
            stabilityStat = 0.90f,
            armorStat = 0.82f,
            mobilityStat = 0.86f,
            isUnlocked = true,
            unlockLevel = 6
        )
    )

    val hostileBosses = listOf(
        HostileBossProfile(
            id = "boss_malikov",
            name = "Commandant Viktor Malikov",
            alias = "Le Boucher de Néo-Metropolis",
            faction = "Milice Privée Black Talon PMC",
            threatLevel = "EXTRÊME // NIVEAU 5",
            imageRes = R.drawable.img_enemy_commander,
            weaponLoadout = "Fusil d'assaut tactique lourd calibre 7.62x39mm customisé avec silencieux et viseur laser rouge.",
            tacticalArmor = "Gilet pare-balles lourd en céramique avec insigne rouge de commandement, gants d'intervention et genouillères d'assaut urbain.",
            tacticalIntel = "Ancien officier des forces spéciales reconverti dans le mercenariat. Dirige ses troupes à découvert et utilise des couvertures mobiles.",
            bountyGold = 15000,
            bountyGems = 120
        ),
        HostileBossProfile(
            id = "boss_reaper",
            name = "L'Ombre (Ghost Reaper)",
            alias = "Tireur Fantôme du Cartel",
            faction = "Syndicat Clandestin Viper",
            threatLevel = "CRITIQUE // NIVEAU 4",
            imageRes = R.drawable.img_operator_dossier,
            weaponLoadout = "Fusil de précision silencieux .338 Lapua Magnum avec lunette thermique.",
            tacticalArmor = "Combinaison Ghillie furtive avec absorption infrarouge.",
            tacticalIntel = "Change de position de tir après chaque détonation. Repérable uniquement par le reflet de son optique.",
            bountyGold = 12000,
            bountyGems = 90
        )
    )
}
