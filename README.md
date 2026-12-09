# BALDYREX CARDVISION 0.1.0

Android app (Java, no root, no external libraries) for manually tracking known cards in Durak and estimating the probability that an opponent holds at least one card of a given suit/rank.

## Current build
- Deck presets: 24 / 36 / 52 cards
- Tap a card to mark/unmark it as known
- Set the opponent hand size
- Calculates exact hypergeometric probability under a random-deal assumption
- Works offline

## Important limitation
This app does not reveal hidden opponent cards and does not inspect Playvision's servers or private game state. It only calculates probabilities from cards the player has marked as known. Automatic screen recognition and a floating overlay are not included in this first version.

## Build
Requires Android Studio or another Android Gradle environment, JDK 17+, Android SDK 35, and Gradle 8.9+.
Open this folder as a Gradle project and build `:app:assembleDebug`.
