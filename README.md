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

26-12-31 (BR)
- Troops Transports:
  - The combat bonus will now also be displayed for rebelled colonies.
  - The kill ratio now complements the information regarding the combat bonus.
- Fix for the over-correction from Dec 26th regarding the incorrect shipyard background... which sometimes prevented the ship currently under construction from appearing on the map.

26-12-30 (BR)
- Fix for Spy report tabs getting out of screen when to many empires are knowns.
- Fix for map view on the initial saved game.
- Fix for random range area shift (Introduced but the new saved view)
- fix tentative for shifted range area on spy missions. (Old bug)

26-12-29 (BR)
- The map view is now saved with the game.
- Fix for population estimation when a transport is sent while another is approaching.
- Fix for occasional wrong population estimate.

26-12-28 (BR)
- Fixed possible crash on "Concurrent Modification Exception" during ship combat (Sound clip issue)
- “Ctrl -” will display the entire map. (Whether by pressing the key or clicking the icon on the left with the mouse)
- “Ctrl +” will zoom to default size. (Whether by pressing the key or clicking the icon on the left with the mouse)

26-12-27 (BR)
- Fix for a very old bug related to transport, which became more apparent following the recent addition of a new call to this function.
- Deployment of mass transport: fixed the cumulative value displayed in the planet view.
  - Certain new transport units were not being taken into account.

26-12-26 (BR)
- Fixed an issue on the map that occurred when displaying new star systems. A shipyard in the background could display incorrect information immediately after completing the construction of the required number of ships or a stargate.
- Transport Panel: destination incoming fleet will be updated live.
- Fixed backward compatibility issue:
  - In Diplomatic message screen... Some message from the past could crash the game.
  - In the star info panel, transport in preparation were not correctly displayed.


### [Features Historic](FeaturesChanges.md)

### [Reverse Chronological Historic](DetailedChanges.md)


## [To-Do list](TodoList.md)

[How To](doc/HowTo.md)


