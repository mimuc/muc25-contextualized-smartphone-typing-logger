# Contextualized Smartphone Language Logger

This is a project of a demo app, that demonstrate how we assessed smartphone language in context of the user's input intention (i.e. input prompt texts) in our paper "Contextualizing Smartphone-Typed Language With User Input
Intention". While the app itself is just a bare demo app without UI and functionality, it includes the Android modules that implement the language and UI logging for reuse. It is meant to inspire your own implement, e.g., you can copy classes, code snippets,or modules that are helpful for you into your project.

## Module Structure

### phonestudy-logging-keyboard



### researchime_[base|contentabstraction|contentextraction]

## How To Use

In order to receive keykoard input events, the module's Accessibility service must be registered. After installing the app, the user can activate it in the phone settings _Accessibility_ -> _PhoneStudy Textverarbeitung_ -> Then turn the toggle button on. In a real study, you should either guide the user to this screen through an intent, or supervise the configuration.

![screenshot of the Android Accessibility settings menu](docs/Screenshot_20250916_141612.png)
![screenshot of the Android Accessibility settings menu](docs/Screenshot_20250916_141521.png)

A log statement will confirm the service activation.

![screenshot of service connected log](docs/Screenshot%202025-09-16%20164032.png)

Afterwards the system will record all key inputs, alongside the input text fields meta data. You can again observe the process in the console log.

![Android screen of a user typing into the Google search](docs/Screenshot_20250916_141739.png)
![screenshot of logs that indicate the keyboard data logging](docs/Screenshot%202025-09-16%20141730.png)

A deeper inspection of the information that becomes available through our tool is possible in the app's local database, which can be accessed for example via Android Studio's App Inspection tab.

![Android Studio app inspection: the resulting data in the database](docs/Screenshot%202025-09-16%20141310.png)

## Citation

TODO citation quote goes here



essential TODOs:
- cleanup, i.e. ensure that no copyrighted code is in there
- basic documentation
- new repository

add on TODOs:
- provide more explanation + basic demo dictionary for word abstraction