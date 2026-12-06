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

26-12-06 (BR)
- Fixed an issue where changing the transport destination did not set the correct travel duration when Stargates were involved.

26-12-05 (BR)
- Fixed an issue where the "Bulleyes" shape did not always contain all the requested stars.
- Improved the Bullseyes shapes generation time.

26-12-04 (BR)
- Moved Galaxy shapes to their own package for better isolation.
- The shape preview is now stopped using "throw Interrupt" instead of "throw Error"

26-12-03 (BR)
- Fixed a bug that prevented the Governor from sending a colonization ship, quipped with the appropriate module, to a system where another colonization ship was already in orbit but unable to colonize it due to an insufficient level.

26-12-02 (BR)
- Galaxy generation now takes place in a dedicated thread; this allows you to observe the creation process in real time and adjust parameters if the process proves too lengthy.
- Optimized the empire connection process, including the addition of stars and pathfinding.
- Removed previous limitations regarding empire connections; the process can now be interrupted.
- Fixed an issue where symmetric spiral galaxies were sometimes too expansive.
- Fixed an issue that could occasionally (though rarely) prevent the generation of symmetric galaxies.
- Fixed an issue that could occasionally (though rarely) prevent the generation of random galaxies.


### [Features Historic](FeaturesChanges.md)

### [Reverse Chronological Historic](DetailedChanges.md)


## [To-Do list](TodoList.md)

[How To](doc/HowTo.md)


