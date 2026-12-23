# Invitations Cards

<p align="center">
  <img src="logo.png" alt="Invitations Cards logo" width="160">
</p>

Invitations Cards is an Android app with 30 ready to send invitation layouts. Pick a design, change the names, date, time and venue, then share the finished card as an image.

## Features

- 30 ready layouts: 10 Wedding, 6 Birthday, 5 Celebration, 4 Family and 5 Events
- Wedding, Nikah, Walima, Mehndi, Haldi, Engagement, Anniversary, Baby Shower, Aqiqah, Housewarming, Eid, Ramadan Iftar, Graduation and more
- 17 layout styles: floral arch, floral corners, wreath, mihrab arch, black gold, red hearts, balloons, peacock, lantern, rainbow and more
- Names render in script, split around the ampersand, like printed invitation cards
- Dates render as weekday, big day number and time, with month and year above
- Live preview while editing. Top line, title, names, message, date, time, venue and RSVP are all editable
- Edits are saved per design on the phone
- Share the card as a 1080 x 1350 PNG image, save it to the gallery, or copy the invitation text
- Clean professional UI with category filters
- Modern beige logo: a card with a heart coming out of an envelope

## Privacy

- No internet permission. Cards are made fully on the phone
- No account, no login, no tracking
- The app declares zero permissions

## How it works

- Native Android app written in Java, built without Gradle
- `Templates.java` holds the 30 designs with their colour combinations
- `CardView.java` draws every card with the Android Canvas, so the preview and the shared image match
- `MainActivity.java` holds the design grid, category filters and the editor
- `CardFileProvider.java` shares the finished card image with other apps

## Build from source

`build.sh` builds the APK without Gradle. It expects a local JDK and Android SDK in a `tools/` folder, which is not included in this repo:

- `tools/jdk` (JDK 17)
- `tools/android-sdk/platforms/android-34/android.jar`
- `tools/android-sdk/build-tools/34.0.0` (aapt2, d8, zipalign, apksigner)

Signing uses your own keystore, which is never committed. Set these before running the script:

```bash
export KEYSTORE_PATH=/path/to/your.keystore
export KEYSTORE_PASS=your-store-password
export KEY_PASS=your-key-password
export KEY_ALIAS=your-key-alias
./build.sh
```

## Tech

- Java, Android Canvas, min SDK 26, target SDK 34
- Package: `com.ahmed.invitationcards`
- Version 2.6

## License

Personal project by Ahmed Raza Qureshi. All rights reserved.
