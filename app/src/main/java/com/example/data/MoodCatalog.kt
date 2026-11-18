package com.example.data

import com.example.model.Mood
import com.example.model.ResonancePreference

data class CuratedTrackSeed(
    val query: String,
    val moodNote: String
)

object MoodCatalog {

    fun seedsFor(mood: Mood, preference: ResonancePreference): List<CuratedTrackSeed> {
        return when (mood) {
            Mood.CALM -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Ludovico Einaudi Nuvole Bianche", "Soft piano cascades that preserve your calm"),
                    CuratedTrackSeed("Marconi Union Weightless", "Slow harmonic drift tuned to quiet breathing"),
                    CuratedTrackSeed("Max Richter On the Nature of Daylight", "Warm strings suspended in unhurried stillness"),
                    CuratedTrackSeed("Aphex Twin Avril 14th", "Delicate music-box phrasing for serene focus"),
                    CuratedTrackSeed("Olafur Arnalds Near Light", "Minimalist piano and glass-like ambient air"),
                    CuratedTrackSeed("Nils Frahm Says", "Gentle pulsing arpeggios that shimmer softly")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("M83 Midnight City", "Neon synth rush to spark instant momentum"),
                    CuratedTrackSeed("Daft Punk Harder Better Faster Stronger", "Crisp robotic groove that wakes the pulse"),
                    CuratedTrackSeed("Justice Genesis", "Bold electro surge to break out of stillness"),
                    CuratedTrackSeed("The Weeknd Blinding Lights", "Driving 80s tempo to ignite forward motion"),
                    CuratedTrackSeed("Avicii Levels", "Euphoric festival lift from zero to kinetic"),
                    CuratedTrackSeed("Dua Lipa Physical", "High-energy synth beat to flip calm into charge")
                )
            }

            Mood.MELANCHOLIC -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Lord Huron The Night We Met", "Bittersweet reverb for quiet late reflection"),
                    CuratedTrackSeed("Bon Iver Holocene", "Vast acoustic shimmer for heavy-hearted days"),
                    CuratedTrackSeed("Phoebe Bridgers Motion Sickness", "Honest indie ache wrapped in soft guitars"),
                    CuratedTrackSeed("Radiohead Exit Music For a Film", "Slow-burning atmospheric release in minor key"),
                    CuratedTrackSeed("Cigarettes After Sex Apocalypse", "Hazy velvet melancholy under dim streetlights"),
                    CuratedTrackSeed("Sufjan Stevens Mystery of Love", "Tender fingerpicked stillness for quiet moments")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("Electric Light Orchestra Mr. Blue Sky", "Unapologetic sunshine to cut through gray"),
                    CuratedTrackSeed("MGMT Electric Feel", "Warm psychedelic bounce that resets the room"),
                    CuratedTrackSeed("Empire of the Sun Walking On a Dream", "Bright horizon synths that lift the weight"),
                    CuratedTrackSeed("Earth Wind and Fire September", "Radiant brass groove impossible to frown through"),
                    CuratedTrackSeed("Pharrell Williams Happy", "Upbeat clap-driven bounce to shift perspective"),
                    CuratedTrackSeed("Tame Impala The Less I Know the Better", "Crisp disco bassline that turns gloom into groove")
                )
            }

            Mood.ANXIOUS -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Muse Hysteria", "Urgent bassline that mirrors racing adrenaline"),
                    CuratedTrackSeed("Twenty One Pilots Heavydirtysoul", "Fast-paced kinetic release for restless minds"),
                    CuratedTrackSeed("Radiohead Everything In Its Right Place", "Hypnotic fractured synth matching mental static"),
                    CuratedTrackSeed("Linkin Park Faint", "Sharp driving tempo to channel tension outward"),
                    CuratedTrackSeed("Massive Attack Angel", "Deep brooding build that holds heavy tension"),
                    CuratedTrackSeed("FOALS My Number", "Tight jagged guitar pulse with brisk momentum")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("Khruangbin White Gloves", "Warm unhurried bass and dreamy guitar breath"),
                    CuratedTrackSeed("Brian Eno An Ending Ascent", "Weightless horizon pads to slow a racing mind"),
                    CuratedTrackSeed("Norah Jones Come Away With Me", "Grounding acoustic warmth for steady breathing"),
                    CuratedTrackSeed("Tycho Awake", "Sun-washed ambient guitar with gentle forward ease"),
                    CuratedTrackSeed("Debussy Clair de Lune", "Fluid classical phrasing to soften sharp edges"),
                    CuratedTrackSeed("Nujabes Feather", "Soft jazzy lo-fi cadence that settles static")
                )
            }

            Mood.ENERGIZED -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Kavinsky Nightcall", "Sleek midnight drive synced to high pulse"),
                    CuratedTrackSeed("Calvin Harris Feel So Close", "Soaring electro drops built for peak motion"),
                    CuratedTrackSeed("Disclosure Latch", "Crisp rhythmic bounce with radiant vocal lift"),
                    CuratedTrackSeed("Daft Punk One More Time", "Relentless celebration pulse that keeps moving"),
                    CuratedTrackSeed("Kaytranada 10%", "Locked-in pocket groove with bright energy"),
                    CuratedTrackSeed("Fred again Delilah", "Euphoric club cadence built for full stride")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("Zero 7 In the Waiting Line", "Velvet downtempo exhale to slow your tempo"),
                    CuratedTrackSeed("Air La Femme d'Argent", "Floating analog bassline for a gentle cooldown"),
                    CuratedTrackSeed("Rhye Open", "Whisper-soft soul groove that eases overdrive"),
                    CuratedTrackSeed("Men I Trust Show Me How", "Dreamy slow-sway bass to unwind momentum"),
                    CuratedTrackSeed("Ryuichi Sakamoto Merry Christmas Mr. Lawrence", "Reflective crystalline piano to quiet the rush"),
                    CuratedTrackSeed("Beach House Space Song", "Drifting celestial organ that suspends motion")
                )
            }

            Mood.EUPHORIC -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Porter Robinson Language", "Radiant melodic lift made for open skies"),
                    CuratedTrackSeed("ODESZA A Moment Apart", "Cinematic shimmering swells at peak altitude"),
                    CuratedTrackSeed("RUFUS DU SOL Innerbloom", "Expansive hypnotic euphoria stretching outward"),
                    CuratedTrackSeed("Florence + The Machine Dog Days Are Over", "Explosive joyful release with soaring chorus"),
                    CuratedTrackSeed("Passion Pit Sleepyhead", "Sparkling kaleidoscopic synth burst"),
                    CuratedTrackSeed("M83 Outro", "Vast luminous crescendo full of wonder")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("Portishead Glory Box", "Smoky trip-hop shadow to ground the altitude"),
                    CuratedTrackSeed("Bill Evans Peace Piece", "Introspective quiet jazz chords in dim light"),
                    CuratedTrackSeed("James Blake Limit to Your Love", "Sparse sub-bass stillness that pulls inward"),
                    CuratedTrackSeed("Mazzy Star Fade Into You", "Hazy twilight calm after the peak"),
                    CuratedTrackSeed("FKA twigs Cellophane", "Fragile minimal space to bring things close"),
                    CuratedTrackSeed("Nick Drake Pink Moon", "Intimate acoustic earthiness under dark skies")
                )
            }

            Mood.LATE_NIGHT -> when (preference) {
                ResonancePreference.MATCH -> listOf(
                    CuratedTrackSeed("Frank Ocean Nights", "Nocturnal beat switch built for midnight drives"),
                    CuratedTrackSeed("The Weeknd After Hours", "Neon-lit synth shadow for 2 AM stillness"),
                    CuratedTrackSeed("SZA Snooze", "Warm velvet R&B glow under low lights"),
                    CuratedTrackSeed("The xx Intro", "Minimalist echoing guitar for empty streets"),
                    CuratedTrackSeed("Joji Slow Dancing in the Dark", "Lush midnight longing in purple haze"),
                    CuratedTrackSeed("Flume Never Be Like You", "Glassy late-night electronic shimmer")
                )
                ResonancePreference.COUNTER -> listOf(
                    CuratedTrackSeed("The Beatles Here Comes the Sun", "Warm golden acoustic dawn to reset night fog"),
                    CuratedTrackSeed("Bill Withers Lovely Day", "Bright soulful warmth for an instant sunrise"),
                    CuratedTrackSeed("Vampire Weekend Cape Cod Kwassa Kwassa", "Crisp daytime bounce full of coastal clarity"),
                    CuratedTrackSeed("Fleetwood Mac Dreams", "Breezy open-road clarity to clear midnight haze"),
                    CuratedTrackSeed("Leon Bridges Beyond", "Sunlit warm soul to usher in morning light"),
                    CuratedTrackSeed("Phoenix 1901", "Sharp daylight indie rush to wake the skyline")
                )
            }
        }
    }

    fun fallbackSearchTerm(mood: Mood, preference: ResonancePreference): String {
        return when (mood) {
            Mood.CALM -> if (preference == ResonancePreference.MATCH) "ambient piano calm" else "upbeat electronic dance"
            Mood.MELANCHOLIC -> if (preference == ResonancePreference.MATCH) "sad indie acoustic" else "happy feel good pop"
            Mood.ANXIOUS -> if (preference == ResonancePreference.MATCH) "intense alternative rock" else "relaxing ambient chill"
            Mood.ENERGIZED -> if (preference == ResonancePreference.MATCH) "energetic synthwave dance" else "downtempo chillout"
            Mood.EUPHORIC -> if (preference == ResonancePreference.MATCH) "euphoric melodic electronic" else "mellow dark jazz"
            Mood.LATE_NIGHT -> if (preference == ResonancePreference.MATCH) "late night r&b chill" else "sunny morning acoustic"
        }
    }
}
