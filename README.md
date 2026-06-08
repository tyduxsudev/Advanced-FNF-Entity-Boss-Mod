# Advanced FNF Entity Boss Mod (Minecraft 1.20.1 Forge)

Welcome to the official repository of my **VERY FIRST Minecraft mod**! This project brings the iconic Friday Night Funkin' (FNF) Entity crew — **AGOTI, Aldryx, Solazar, and Nikusa** — into Minecraft 1.20.1 Forge as full-fledged, highly dynamic boss fights with advanced custom AI goals, event listeners, and unique combat mechanics.

The most unique aspect of this project? As a complete beginner with zero prior programming experience, I built this entire mod through pure **vibe-coding in close collaboration with Gemini AI**. 

---

## 🛠️ The Vibe-Coding Journey (Behind the Scenes)

Developing this mod wasn't just about generating code; it was a wild 3-day battle against strict compiler constraints and environment bugs. We fought through several critical roadblocks:

* **The Dreaded Exit Value 1:** In the early stages, the mod compiled perfectly but crashed the Minecraft engine instantly on startup. Thanks to debugging `latest.log`, we discovered that Oracle's standard JDK setup was conflicting with Forge. We resolved this by force-switching the environment to a stable **Eclipse Temurin 17 JDK** and cleaning Gradle caches.
* **Thread Safety Sins:** My initial attack phase code tried to modify world blocks inside an asynchronous Java thread. The game immediately crashed due to unsafe asynchronous block modifications. Gemini taught me how to utilize Minecraft's native tick timers to safely modify world data inside the main server thread loop.
* **Strict Type-Variable Constraints:** We spent hours fighting Forge's strict rendering registration. Java kept throwing `incompatible types: inference variable T has incompatible bounds` because we tried to force a custom `PathfinderMob` class into a predefined `ZombieRenderer`. We resolved this by refactoring our entity structures and implementing a universal renderer approach during development.
* **The mods.toml Trap:** At one point, an `InvalidVersionSpecificationException` crashed the game before the window could even initialize. It turned out that Forge 1.20.1 strictly forbids identical boundaries in version ranges (like ``). Fixing it to open-ended boundaries (`[1.20.1, 1.21)`) instantly brought the game to life.

---

## ⚔️ Boss Profiles and Custom Mechanics

The mod is mechanically 100% complete and stable. To ensure zero runtime crashes while custom 3D models from Blockbench are being finalized, the characters currently utilize optimized base engine hitboxes. 

*Note for playtesters: Because custom textures are not applied yet, the bosses are invisible by default. Please press **F3 + B** in-game to enable vanilla hitbox outlines to see and fight them properly!*

### 🔴 AGOTI - The Ultimate Heavy Hitter
* **Idle Visuals:** Cloaked in ambient black smoke particles.
* **Stomp Attack:** Slams the ground, dynamically spawning a 3-block-tall vertical pillar of Deepslate right under the player's feet, launching them into the air (pillars automatically turn back into air after 30 ticks / 1.5 seconds).
* **PHASE 2 (The Rage):** Under 50% HP, he executes a Totem of Undying visual effect, triggers a combination of an Ender Dragon roar and Wither spawn sound, and screams a bold warning in global chat: **"YOU CAME JUST FOR INSULT ME?!"**
* **Enraged Attributes:** His max health scales up to an immense **300 HP**, movement speed increases by 1.5x, melee damage doubles, and his Stomp cooldown cuts down to just 1 second. Drops the *Otherside* music disc upon death.

### 🪨 Aldryx - The Pyro Juggernaut
* **Idle Visuals:** Surrounded by crackling red lava splash particles. 
* **Immunities:** Hardcoded with absolute fire, lava, and magma block immunity (nether-entity properties).
* **Ranged Attack:** Fires fast projectiles that inflict **Blindness** for 4 seconds upon impact.
* **Explosive Finale:** Upon death, he triggers a massive Creeper-style explosion and spills a pool of real lava underneath his body to punish greedy players. Drops Red Dyes.

### 🔷 Solazar - The Boundless Energy
* **Idle Visuals:** Cloaked in a magnificent Soul Fire flame aura.
* **Deflection Shield:** Features a passive barrier that completely blocks and deflects all incoming arrows, loyalty tridents, and projectiles, playing a shield-block sound. You must fight him in close melee combat!
* **Flame Strike:** Every 15 seconds, he smites the ground, summoning literal blocks of Soul Fire directly underneath the player to disrupt movement. Drops Amethyst Shards.

### 🌸 Nikusa - The Cherry Blossom Guardian
* **Idle Visuals:** Surrounded by a serene shower of pink Cherry Leaves.
* **Taming:** Tamed via a single **Apple**. Once tamed, she gains a glowing pink nametag and follows only her owner.
* **Ultimate Support:** When the owner is hurt, she triggers a heart particle fountain, instantly restoring the owner's health, granting **10 extra golden Absorption hearts for 5 minutes (Absorption X)**, and a Regeneration III buff.
* **Petal Shield:** Once a minute, she wraps the owner in a dense vortex of swirling pink leaves, granting a 15-second Damage Resistance II buff.
* **The Heartbreak:** If you hit her, she will meow sadly (using native cat ambient sounds), instantly strip all your Absorption/Resistance buffs, lose trust, and flee in panic forever. Vanilla monsters actively target her.

---

## ⌨️ In-game Summon Commands (Cheats Enabled)

Since the mod is currently focused purely on behavior and combat mechanics, you can easily spawn the characters using standard in-game chat commands:

* **Spawn AGOTI:** `/summon entitymod:agoti`
* **Spawn Aldryx:** `/summon entitymod:aldryx`
* **Spawn Solazar:** `/summon entitymod:solazar`
* **Spawn Nikusa:** `/summon entitymod:nikusa`

---

## 🤝 Feedback and Contribution

Since this is my first mod, vibe-coding it with Gemini was a mind-blowing experience. Pushing through strict compiler constraints without formal coding knowledge showed me how powerful LLMs are when you treat them as an active co-pilot.

I'd love to hear your feedback on the prompts, code structure, or mechanics! What other complex behavioral patterns should I try to vibe-code next? Feel free to open an Issue or pull request!
