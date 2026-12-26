 Remnants of the Precursors

Remnants of the Precursors is a Java-based modernization of the original Master of Orion game from 1993. <br/>

### Fusion version
### Mixt of of Xilmi Fusion with Modnar new races
### With BrokenRegistry Options Manager. <br/>
... and some more features

Summary of the differences of Fusion-Mod to the base-game:
        [https://www.reddit.com/r/rotp/comments/x2ia8x/differences_between_fusionmod_and_vanillarotp/](https://www.reddit.com/r/rotp/comments/x2ia8x/differences_between_fusionmod_and_vanillarotp/) <br/>

Description of the different AI-options in Fusion-Mod:
        [https://www.reddit.com/r/rotp/comments/xhsjdr/some_more_details_about_the_different_aioptions/](https://www.reddit.com/r/rotp/comments/xhsjdr/some_more_details_about_the_different_aioptions/) <br/>

The decription of the additions/changes by Modnar can be found there: <br/>
	[https://github.com/modnar-hajile/rotp/releases](https://github.com/modnar-hajile/rotp/releases) <br/>


### To build and run locally:

On Debian / Ubuntu:

```
sudo apt install vorbis-tools
sudo apt install webp
mvn clean package -Dmaven.javadoc.skip=true
java -jar target/rotp-<timestamp>-mini.jar
```

On Fedora:

```
sudo dnf install libwebp-tools vorbis-tools
mvn clean package -Dmaven.javadoc.skip=true
java -jar target/rotp-<timestamp>-mini.jar
```

# Other Links
[Official website](https://www.remnantsoftheprecursors.org/) <br/>
[Community subreddit](https://www.reddit.com/r/rotp/) <br/>
[Download build](https://rayfowler.itch.io/remnants-of-the-precursors)


## What's New

26-12-26 (BR)
- Fixed an issue on the map that occurred when displaying new star systems. A shipyard in the background could display incorrect information immediately after completing the construction of the required number of ships or a stargate.
- Transport Panel: destination incoming fleet will be updated live.
- Fixed backward compatibility issue:
  - In Diplomatic message screen... Some message from the past could crash the game.
  - In the star info panel, transport in preparation were not correctly displayed.

26-12-24 (BR)
- New setup option to randomize the number of star systems per empire for dynamic size.
- Optimization of incoming transports to avoid the need for constant scanning of all transports across the galaxy, as well as all colonies for transports currently being prepared.
- Initiation of the harmonization of the nomenclature for colonies "incoming" values.

26-12-23 (BR)
- Fixed Symmetric galaxy filler stars being too invasive...

26-12-22 (BR)
- Checking for updates now takes place in a separate process; it will therefore no longer cause the panel to freeze when GitHub is slow to respond.
- Added the initiative level to the ship design screen, as well as to the top-right of the ship icons in the empire’s military view.

26-12-21 (BR)
- Optimized the display of configuration screens for aspect ratios other than 1.6.
  - To test this, I implemented a way to select the aspect ratio while in windowed mode. This feature is now integrated into the game: press "Ctrl" to toggle between adjusting the window size and adjusting the aspect ratio.
  - The minimum height is now set at 768. Below this value, some screens become unreadable anyway.
- When a restart is required, the "Exit" option is now also available.


### [Features Historic](FeaturesChanges.md)

### [Reverse Chronological Historic](DetailedChanges.md)


## [To-Do list](TodoList.md)

[How To](doc/HowTo.md)


