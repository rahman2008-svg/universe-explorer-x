package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.sqrt

// Represent a planet data model for the 3D Planet Explorer
data class PlanetData(
    val name: String,
    val bengaliName: String,
    val type: String, // Planet, Star, Moon, Asteroid
    val colorHex: String,
    val size: String, // relative to earth or in km
    val mass: String,
    val gravity: String,
    val temperature: String,
    val atmosphere: String,
    val facts: List<String>,
    val history: String,
    val features: List<String> // e.g. ["Olympus Mons", "Valles Marineris"]
)

// Rocket design options
data class RocketDesign(
    val engine: String = "Raptor-X v3",
    val fuelTank: String = "Medium Deuterium",
    val boosters: Int = 2,
    val payload: String = "Crew Capsule II"
)

// Mars Colony status
data class MarsColonyState(
    val water: Int = 100,
    val food: Int = 100,
    val oxygen: Int = 100,
    val energy: Int = 100,
    val population: Int = 10
)

class SpaceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SpaceRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SpaceRepository(database.spaceDao())
        
        viewModelScope.launch {
            repository.populateInitialDataIfNeeded()
        }
    }

    // Database reactive streams
    val profile: StateFlow<ProfileEntity?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val customPlanets: StateFlow<List<CustomPlanetEntity>> = repository.customPlanets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val missions: StateFlow<List<SpaceMissionEntity>> = repository.missions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // UI States
    var currentTab = mutableStateOf("explore") // explore, build, learn, missions, profile
    var selectedPlanet = mutableStateOf<PlanetData?>(null)
    var skyMapCategory = mutableStateOf("Constellations") // Constellations, Stars, Moon Phases, Eclipse
    var timeTravelEra = mutableStateOf("Present Day") // Big Bang, Formation, Dinosaur, Present, Future

    // Rocket Builder UI States
    var rocketDesign = mutableStateOf(RocketDesign())
    var rocketLaunchState = mutableStateOf("Idle") // Idle, Launching, Success, Failed
    var launchProgress = mutableStateOf(0.0f)
    var launchSpeed = mutableStateOf(0)
    var launchAltitude = mutableStateOf(0f)
    var launchLog = mutableStateOf(listOf<String>())

    // Tycoon Builder states
    var marsColony = mutableStateOf(MarsColonyState())
    var activeColonyModule = mutableStateOf("Habitation") // Habitation, Greenhouse, Solar Panel, Water Extractor

    // Space Station Builder states
    var stationModules = mutableStateOf(listOf("Living Module", "Solar Array"))

    // Moon Base Builder states
    var moonBaseModules = mutableStateOf(listOf("Habitat Dome"))

    // Solar System Quiz UI States
    var quizQuestions = listOf(
        QuizQuestion("Which is the largest planet in our solar system?", listOf("Saturn", "Jupiter", "Neptune", "Uranus"), 1),
        QuizQuestion("What is the average temperature on Venus?", listOf("460°C", "150°C", "-50°C", "0°C"), 0),
        QuizQuestion("Which space telescope was launched in Dec 2021?", listOf("Hubble", "Kepler", "James Webb", "Spitzer"), 2),
        QuizQuestion("What gives Mars its reddish color?", listOf("Iron Oxide (Rust)", "Methane", "Volcanic Ash", "Red Clay"), 0),
        QuizQuestion("What is the boundary surrounding a Black Hole called?", listOf("Singularity", "Accretion Disk", "Event Horizon", "Wormhole"), 2)
    )
    var currentQuestionIndex = mutableStateOf(0)
    var selectedAnswerIndex = mutableStateOf(-1)
    var quizScore = mutableStateOf(0)
    var isQuizFinished = mutableStateOf(false)

    // Physics Lab Simulator Slider States
    var physicsPlanetMass = mutableStateOf(1.0f) // relative to Earth
    var physicsOrbitRadius = mutableStateOf(1.0f) // AU
    var calculatedGravity = derivedStateOf { 9.8f * physicsPlanetMass.value }
    var calculatedEscapeVelocity = derivedStateOf { 11.2f * sqrt(physicsPlanetMass.value) }
    var calculatedOrbitPeriod = derivedStateOf { sqrt(physicsOrbitRadius.value * physicsOrbitRadius.value * physicsOrbitRadius.value) * 365.25f }

    // Hardcoded rich planetary information
    val planetsList = listOf(
        PlanetData(
            name = "Sun",
            bengaliName = "সূর্য",
            type = "Star",
            colorHex = "#FFD700",
            size = "1,392,700 km",
            mass = "333,000 Earths",
            gravity = "274 m/s²",
            temperature = "5,500°C (Surface) - 15,000,000°C (Core)",
            atmosphere = "73% Hydrogen, 25% Helium",
            facts = listOf(
                "Contains 99.86% of all the mass in the entire Solar System.",
                "Sunlight takes 8 minutes and 20 seconds to reach Earth.",
                "Has layers: Core, Radiative Zone, Convective Zone, Photosphere, Chromosphere, Corona."
            ),
            history = "Worshipped as a god in ancient civilizations. Modern solar science began with Galileo's telescopic observation of sunspots in 1610.",
            features = listOf("Core Nuclear Reactor", "Sunspots & Solar Flares", "Solar Wind Corona")
        ),
        PlanetData(
            name = "Mercury",
            bengaliName = "বুধ",
            type = "Planet",
            colorHex = "#888888",
            size = "4,879 km",
            mass = "0.055 Earths",
            gravity = "3.7 m/s²",
            temperature = "-180°C to 430°C",
            atmosphere = "Extremely thin Exosphere (Oxygen, Sodium, Hydrogen)",
            facts = listOf(
                "The closest planet to the Sun and the smallest in our Solar System.",
                "A year is only 88 Earth days, but a single solar day lasts 176 Earth days.",
                "It has absolute zero ice hidden inside deep shadowed polar craters."
            ),
            history = "Observed by Sumerians in 3000 BC. Visited by Mariner 10 in 1974 and MESSENGER in 2008.",
            features = listOf("Caloris Basin Crater", "Wrinkle Ridges (Scarp)", "Shadowed Ice Caps")
        ),
        PlanetData(
            name = "Venus",
            bengaliName = "শুক্র",
            type = "Planet",
            colorHex = "#E3BB76",
            size = "12,104 km",
            mass = "0.815 Earths",
            gravity = "8.87 m/s²",
            temperature = "460°C",
            atmosphere = "Thick, toxic 96% CO2, with Sulfuric Acid clouds",
            facts = listOf(
                "The hottest planet in the Solar System due to a runaway greenhouse effect.",
                "Rotates backwards (retrograde) compared to most other planets.",
                "Atmospheric pressure is 92 times greater than Earth's sea level."
            ),
            history = "Often called the Morning or Evening Star. First spacecraft to land and transmit was Soviet Venera 7 in 1970.",
            features = listOf("Maxwell Montes Mountain", "Maat Mons Volcano", "Sulfuric Acid Canyons")
        ),
        PlanetData(
            name = "Earth",
            bengaliName = "পৃথিবী",
            type = "Planet",
            colorHex = "#2B65EC",
            size = "12,742 km",
            mass = "1.0 Earths",
            gravity = "9.81 m/s²",
            temperature = "-88°C to 58°C",
            atmosphere = "78% Nitrogen, 21% Oxygen, 1% Argon",
            facts = listOf(
                "The only known planet in the universe to support complex organic life.",
                "Water covers 71.4% of the Earth's active planetary surface.",
                "Protected by a powerful magnetosphere generated by its liquid iron outer core."
            ),
            history = "Formed 4.54 billion years ago. Humanity has explored its continents, deep oceans, and advanced into space.",
            features = listOf("Active Plate Tectonics", "Liquid Oceans & Continents", "Oxygen Ozone Shield")
        ),
        PlanetData(
            name = "Mars",
            bengaliName = "মঙ্গল",
            type = "Planet",
            colorHex = "#C1440E",
            size = "6,779 km",
            mass = "0.107 Earths",
            gravity = "3.71 m/s²",
            temperature = "-153°C to 20°C",
            atmosphere = "Thin 95% Carbon Dioxide",
            facts = listOf(
                "Home to Olympus Mons, the tallest volcano in the entire Solar System (3x Everest).",
                "Has two tiny, asteroid-like moons named Phobos and Deimos.",
                "Liquid water once flowed in massive river networks and ancient lake beds."
            ),
            history = "Known as the Red Planet. Successfully explored by Viking, Curiosity, Perseverance, and many orbiters.",
            features = listOf("Olympus Mons Volcano", "Valles Marineris Canyon", "Polar Carbon Ice Caps")
        ),
        PlanetData(
            name = "Jupiter",
            bengaliName = "বৃহস্পতি",
            type = "Planet",
            colorHex = "#D8A373",
            size = "139,820 km",
            mass = "318 Earths",
            gravity = "24.79 m/s²",
            temperature = "-110°C",
            atmosphere = "90% Hydrogen, 10% Helium",
            facts = listOf(
                "A gas giant so massive it is more than twice the size of all other planets combined.",
                "The famous Great Red Spot is a giant cosmic hurricane wider than Earth that has raged for centuries.",
                "Has at least 95 confirmed moons, including Europa which possesses a deep liquid ocean."
            ),
            history = "Discovered by Galileo in 1610 with his telescope, identifying Io, Europa, Ganymede, and Callisto.",
            features = listOf("Great Red Spot Hurricane", "Europa Sub-Ice Ocean", "Metallic Hydrogen Core")
        ),
        PlanetData(
            name = "Saturn",
            bengaliName = "শনি",
            type = "Planet",
            colorHex = "#E2BF7D",
            size = "116,460 km",
            mass = "95 Earths",
            gravity = "10.44 m/s²",
            temperature = "-140°C",
            atmosphere = "96% Hydrogen, 3% Helium",
            facts = listOf(
                "Most famous for its spectacular ring system composed of ice and rock particles.",
                "The least dense planet in the Solar System — it would float on a giant body of water.",
                "Its massive moon Titan has lakes of liquid methane and a thick hydrocarbon atmosphere."
            ),
            history = "First observed by Galileo in 1610. Cassini-Huygens orbited from 2004 to 2017, landing on Titan.",
            features = listOf("Ice-Rock Ring Belts", "Titan Hydrocarbon Lakes", "Hexagonal North Pole Jet")
        ),
        PlanetData(
            name = "Uranus",
            bengaliName = "ইউরেনাস",
            type = "Planet",
            colorHex = "#D1F3F5",
            size = "50,724 km",
            mass = "14.5 Earths",
            gravity = "8.69 m/s²",
            temperature = "-195°C",
            atmosphere = "Hydrogen, Helium, and Methane Ice",
            facts = listOf(
                "An 'ice giant' that rotates completely on its side, with its axis tilted at 98 degrees.",
                "Methane in its upper atmosphere absorbs red light, giving it a brilliant cyan-blue hue.",
                "It has 13 narrow, dark planetary rings and 28 moons named after literary characters."
            ),
            history = "Discovered by William Herschel in 1781. The only spacecraft to visit Uranus was Voyager 2 in 1986.",
            features = listOf("98-Degree Extreme Tilt", "Diamond Rain Core", "Methane Blue Exosphere")
        ),
        PlanetData(
            name = "Neptune",
            bengaliName = "নেপচুন",
            type = "Planet",
            colorHex = "#4B9CD3",
            size = "49,244 km",
            mass = "17.1 Earths",
            gravity = "11.15 m/s²",
            temperature = "-200°C",
            atmosphere = "Hydrogen, Helium, and Methane Ice",
            facts = listOf(
                "The most distant planet in our Solar System, with a year lasting 165 Earth years.",
                "Experiences the most violent winds in the solar system, reaching up to 2,100 km/h.",
                "Has a giant active moon named Triton that orbits backwards in a retrograde path."
            ),
            history = "Discovered mathematically by Urbain Le Verrier in 1846 before being seen in a telescope. Visited by Voyager 2 in 1989.",
            features = listOf("Supersonic Wind Currents", "Triton Retrograde Orbit", "Great Dark Spot Storm")
        )
    )

    // Daily facts list
    val dailyFacts = listOf(
        "Neutron stars are so dense that a single teaspoon of their material would weigh 6 billion tons on Earth.",
        "One day on Venus is longer than one entire year on Venus.",
        "The footprints left by Apollo astronauts on the Moon will remain there for at least 100 million years.",
        "Space is completely silent because there is no air or atmosphere for sound waves to travel through.",
        "There are more trees on Earth than stars in the Milky Way galaxy."
    )

    // Space News list
    val spaceNews = listOf(
        SpaceNewsItem("NASA's Artemis III Update", "Engineers complete structural testing on Lunar Gateway modules.", "NASA", "2 Hours ago"),
        SpaceNewsItem("SpaceX Starship Launch Prep", "Static fire test of Super Heavy booster scheduled for tomorrow.", "SpaceX", "5 Hours ago"),
        SpaceNewsItem("JWST Captures Gravitational Lens", "Astronomers observe a perfect 'Einstein Ring' galaxy 12 billion light years away.", "ESA", "1 Day ago"),
        SpaceNewsItem("Mars Water Ice Mapping", "New radar data confirms sub-surface glaciers under Utopia Planitia.", "JAXA", "2 Days ago")
    )

    // Action: Complete a Space Mission
    fun completeMission(mission: SpaceMissionEntity) {
        viewModelScope.launch {
            val updated = mission.copy(isCompleted = true, progress = 1.0f)
            repository.updateMission(updated)

            // Grant rewards
            profile.value?.let { currentProfile ->
                val nextCoins = currentProfile.coins + mission.coinsReward
                val nextParts = currentProfile.rocketParts + mission.partsReward
                val nextMissionsCount = currentProfile.missionsCompleted + 1
                
                // Determine new role based on career ladder
                val nextRole = when {
                    nextMissionsCount >= 5 -> "Space Commander"
                    nextMissionsCount >= 4 -> "Astronaut"
                    nextMissionsCount >= 3 -> "Mission Specialist"
                    nextMissionsCount >= 2 -> "Space Cadet"
                    else -> "Earth Student"
                }

                val nextLevel = 1 + (nextMissionsCount / 2)

                val updatedProfile = currentProfile.copy(
                    coins = nextCoins,
                    rocketParts = nextParts,
                    missionsCompleted = nextMissionsCount,
                    role = nextRole,
                    level = nextLevel
                )
                repository.saveProfile(updatedProfile)

                // Check and unlock accomplishments
                if (nextMissionsCount == 1) {
                    unlockAchievement("first_steps")
                }
                if (nextMissionsCount >= 5) {
                    unlockAchievement("space_commander")
                }
            }
        }
    }

    // Action: Claim Daily Reward
    fun claimDailyReward() {
        viewModelScope.launch {
            profile.value?.let { currentProfile ->
                val updatedProfile = currentProfile.copy(
                    coins = currentProfile.coins + 50,
                    fuel = currentProfile.fuel + 20
                )
                repository.saveProfile(updatedProfile)
            }
        }
    }

    // Action: Unlock an Achievement
    private suspend fun unlockAchievement(id: String) {
        val list = repository.achievements.firstOrNull() ?: emptyList()
        val match = list.find { it.id == id }
        if (match != null && !match.isUnlocked) {
            val updated = match.copy(isUnlocked = true, unlockTime = System.currentTimeMillis())
            repository.updateAchievement(updated)

            // Reward 50 coins
            profile.value?.let { currentProfile ->
                repository.saveProfile(currentProfile.copy(coins = currentProfile.coins + 50))
            }
        }
    }

    // Action: Add custom planet
    fun forgeCustomPlanet(name: String, size: Float, colorHex: String, rings: Boolean, atmosphere: String, moons: Int, gravity: Float) {
        viewModelScope.launch {
            val newPlanet = CustomPlanetEntity(
                name = name,
                size = size,
                colorHex = colorHex,
                hasRings = rings,
                atmosphereType = atmosphere,
                moonsCount = moons,
                gravity = gravity
            )
            repository.addCustomPlanet(newPlanet)
            unlockAchievement("planet_creator")
            
            // Charge 50 coins to create a planet
            profile.value?.let { currentProfile ->
                if (currentProfile.coins >= 50) {
                    repository.saveProfile(currentProfile.copy(coins = currentProfile.coins - 50))
                }
            }
        }
    }

    // Action: Delete custom planet
    fun deleteCustomPlanet(planet: CustomPlanetEntity) {
        viewModelScope.launch {
            repository.deleteCustomPlanet(planet)
        }
    }

    // Action: Rocket Builder Customizations
    fun selectRocketEngine(engine: String) {
        rocketDesign.value = rocketDesign.value.copy(engine = engine)
    }

    fun selectRocketFuel(fuel: String) {
        rocketDesign.value = rocketDesign.value.copy(fuelTank = fuel)
    }

    fun selectRocketBoosters(boosters: Int) {
        rocketDesign.value = rocketDesign.value.copy(boosters = boosters)
    }

    fun selectRocketPayload(payload: String) {
        rocketDesign.value = rocketDesign.value.copy(payload = payload)
    }

    // Action: Rocket Launch Simulation
    fun launchRocket() {
        if (rocketLaunchState.value == "Launching") return
        
        viewModelScope.launch {
            val p = profile.value
            if (p == null || p.fuel < 15 || p.rocketParts < 1) {
                rocketLaunchState.value = "Failed"
                launchLog.value = listOf("Error: Insufficient Helium-3 fuel or rocket parts in inventory!")
                return@launch
            }

            // Deduct cost
            repository.saveProfile(p.copy(
                fuel = p.fuel - 15,
                rocketParts = p.rocketParts - 1
            ))

            rocketLaunchState.value = "Launching"
            launchProgress.value = 0.0f
            launchSpeed.value = 0
            launchAltitude.value = 0f
            launchLog.value = listOf("T-Minus 3... Igniting dual Raptor engines.", "T-Minus 1... Solid boosters armed.")

            delay(1000)
            launchLog.value = launchLog.value + "LIFTOFF! Clearing launch pad pad-39A."
            launchProgress.value = 0.2f
            launchSpeed.value = 1200
            launchAltitude.value = 5.2f

            delay(1000)
            launchLog.value = launchLog.value + "Max-Q reached. Aerodynamic stress nominal."
            launchProgress.value = 0.5f
            launchSpeed.value = 4500
            launchAltitude.value = 35.8f

            delay(1000)
            launchLog.value = launchLog.value + "MECO (Main Engine Cut Off). Separating stage 1."
            launchProgress.value = 0.8f
            launchSpeed.value = 18200
            launchAltitude.value = 110.5f

            delay(1000)
            // Launch success depends on booster balance and luck
            val isSuccess = rocketDesign.value.boosters >= 2 || (1..10).random() > 3
            if (isSuccess) {
                rocketLaunchState.value = "Success"
                launchProgress.value = 1.0f
                launchSpeed.value = 27500
                launchAltitude.value = 320.0f
                launchLog.value = launchLog.value + "SUCCESS! Payload deployed into stable low orbit. Earth telemetry secured."
                
                // Reward coins and unlock achievement
                repository.saveProfile(profile.value!!.copy(
                    coins = profile.value!!.coins + 150
                ))
                unlockAchievement("rocket_builder")
            } else {
                rocketLaunchState.value = "Failed"
                launchLog.value = launchLog.value + "CRITICAL FAILURE: Booster asymmetry triggered attitude loss. Payload lost."
            }
        }
    }

    fun resetRocketLaunch() {
        rocketLaunchState.value = "Idle"
        launchProgress.value = 0f
        launchSpeed.value = 0
        launchAltitude.value = 0f
        launchLog.value = emptyList()
    }

    // Action: Tycoon Builder upgrades
    fun upgradeMarsModule(module: String) {
        viewModelScope.launch {
            val p = profile.value ?: return@launch
            if (p.coins < 40) return@launch // upgrade costs 40 coins

            // Deduct coins
            repository.saveProfile(p.copy(coins = p.coins - 40))

            // Adjust colony outputs
            val current = marsColony.value
            val updated = when (module) {
                "Greenhouse" -> current.copy(food = current.food + 50, population = current.population + 5)
                "Solar Panel" -> current.copy(energy = current.energy + 60, population = current.population + 2)
                "Water Extractor" -> current.copy(water = current.water + 50, population = current.population + 4)
                else -> current.copy(oxygen = current.oxygen + 50, population = current.population + 8)
            }
            marsColony.value = updated

            // Check Mars tycoon achievement
            if (updated.population >= 30) {
                unlockAchievement("colony_founder")
            }
        }
    }

    // Action: Space Station / Moon Base Builders
    fun addStationModule(module: String) {
        viewModelScope.launch {
            val p = profile.value ?: return@launch
            if (p.coins >= 30 && !stationModules.value.contains(module)) {
                repository.saveProfile(p.copy(coins = p.coins - 30))
                stationModules.value = stationModules.value + module
            }
        }
    }

    fun addMoonBaseModule(module: String) {
        viewModelScope.launch {
            val p = profile.value ?: return@launch
            if (p.coins >= 30 && !moonBaseModules.value.contains(module)) {
                repository.saveProfile(p.copy(coins = p.coins - 30))
                moonBaseModules.value = moonBaseModules.value + module
            }
        }
    }

    // Solar System Quiz actions
    fun submitQuizAnswer(answerIndex: Int) {
        selectedAnswerIndex.value = answerIndex
    }

    fun nextQuizQuestion() {
        val currentQ = quizQuestions[currentQuestionIndex.value]
        if (selectedAnswerIndex.value == currentQ.correctAnswerIndex) {
            quizScore.value = quizScore.value + 1
        }

        if (currentQuestionIndex.value < quizQuestions.size - 1) {
            currentQuestionIndex.value = currentQuestionIndex.value + 1
            selectedAnswerIndex.value = -1
        } else {
            isQuizFinished.value = true
            // If perfect score, reward user and unlock achievement
            if (quizScore.value == 5) {
                viewModelScope.launch {
                    unlockAchievement("quiz_master")
                    profile.value?.let { currentProfile ->
                        repository.saveProfile(currentProfile.copy(coins = currentProfile.coins + 100))
                    }
                }
            }
        }
    }

    fun restartQuiz() {
        currentQuestionIndex.value = 0
        selectedAnswerIndex.value = -1
        quizScore.value = 0
        isQuizFinished.value = false
    }
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

data class SpaceNewsItem(
    val title: String,
    val description: String,
    val source: String,
    val timeAgo: String
)
