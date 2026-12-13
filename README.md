# Through My Eyes — The Way I Remember Us (Android)

An interactive 3D handcrafted felt and chenille memory world built in **Kotlin**, **Jetpack Compose**, and **OpenGL ES 3.0** as a playable first wedding anniversary gift.

## Features Implemented
- **Real-Time 3D Felt & Chenille Diorama (`engine3d/`)**: Procedural 3D terrain, stitched paths, tuition building, wooden bench, shadow wall with lamp, noticeboard, layered wool trees, drifting cotton clouds, and blooming chenille pipe-cleaner flowers with custom GLSL fuzzy rim lighting and wind sway shaders.
- **Articulated 3D Felt-Doll Avatars & Companion AI**: Playable wife (`W`) and companion husband (`H`) with customizable names, hair styles, glasses, and outfit accents; side-by-side walking that spawns chenille flower trails, bench resting, playful chase, Chapter II Memory Observer translucent mode, and finale Korean Finger Heart pose.
- **Complete 21-Scene Narrative Route**: Prologue (*The First Flower*), Chapter I (*School Days*, I-01–I-08), Chapter II (*Waiting*, II-01–II-05 with 3–4 configurable Rare Encounters), Chapter III (*Reunion*, III-01–III-06 with Bloom Wave transformation, *Her Brothers' Engagements*, Photo Booth, and 2–3 Celebration Parties), and Finale (*Memory Hill*).
- **Interactive Mini-Games**:
  - **Red Hands (MG-01)**: Attacker/Defender exchanges over a cloth mat with feints, generous timing windows, role swaps, and assisted mode.
  - **Shadow Art & Korean Finger Heart (MG-02)**: Animated hand shadow poses plus teaching the finger heart via thumb/index alignment controls.
  - **Mathematics Tuition (MG-03)**: Editable notebook equations with gentle hints and margin doodles.
  - **Result Cards & Chase (MG-04)**, **Seasonal Waiting Calendar (MG-05)**, and **Floral Photo Booth (MG-07)** with local Keepsake Polaroid Album and Android Photo Picker integration.
- **Memory Studio & Gift Mode**: Built-in personalization editor for couple profiles, optional scene toggles, marks/symbolic mode, math questions, confession words, brothers' engagements, anniversary letter, live validation, and Gift Build lock.
- **Procedural Audio Motif (`audio/AudioDirector.kt`)**: Cohesive music-box/piano motif arranged across School, Waiting, and Reunion chapters with volume sliders and mute persistence.
