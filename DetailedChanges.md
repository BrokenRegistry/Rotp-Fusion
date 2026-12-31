# Remnants of the Precursors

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

26-12-19 (BR)
- Added "Build Limit" in the Fleets panel.

26-12-18 (BR)
- Fixed notification crash when they are not triggered by an incident. (resulting from the addition os yesterday)

26-12-17 (BR)
- Declaration of war notification: hover over the "+" circle in the bottom-left corner to view the *casus belli* for the war. (not always available)
- The "research urgency" at the colony level will henceforth take precedence over the "Reserve from Rich" measure at the empire level.

26-12-15 (BR)
- Fixed a crash in the Shield demo that occurred when launching it from a Setup Panel before any game session had been started. (Originally, this demo was only accessible from within the game.)
- New option to display only colonization ships.
- Fixed an issue where the colony panel would not refresh properly. (Changing certain settings failed to update the display.)

26-12-10 (BR)
- Fixed Scatter Pack VII Missiles wrong description: They are Merculite missiles, not Hyper-X.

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

26-11-28 (BR)
- The maximum number of star systems is now capped at 50,000, because even with sufficient memory, the time required for AI decision-making becomes unbearable in the late game... It is therefore pointless to offer false hope by suggesting even larger galaxies.
- Connect Empires option:
  - The product of the number of star systems and the spread factor is now capped at 50,000.
  - The connection of all star systems, their number is now capped 5,000.
- The galaxy size option does not cycle back to the beginning once the end of the list is reached (and vice versa), because transitioning from the minimum size to the maximum size could result in a significant generation time.

26-11-26 (BR)
- Galaxy setup: Cover over the start button when "Advanced Galaxy Configuration" is open.
  - Clicking "start" without getting any result can be frustrating...

26-11-25 (BR)
- In addition to the "Connect the Empires" option, you can now set the maximum hostility level for the star systems that connect the empires.
  - The random generation of a planet is determined by the parameters set in other options (galaxy age, planet quality, etc.). However, if the result does not meet the requirements of this option, new planets will be generated until a valid one is obtained.
- Fix for a potential error related to concurrent access to the transport list during landing.

26-11-24 (BR)
- New galaxy option to prevent an empire from becoming overly isolated from others due to inadequate fuel cells, one can ensure the existence of a path of colonizable star systems with spacing compatible with the fuel cells easily available. The maximum distance can be defined using the "Maximum connection distance" option.
  - Connect empires only.
  - Connects empires and Orion.
  - Connect all star systems, but asteroids may still limit access to less significant stars.
  - This feature is disabled by default.
- New option to select the maximum distance between two stellar systems that creates a path, allowing two empires to be connected.
- New option to minimize the number of added stars when connecting empires.
  - The connection procedure involves linking the nearest stars until all required connections have been established. Not all of the new stellar systems generated in this process will be used to form the final, required links. You may therefore choose to remove these "unnecessary" additions. (It is generally better to keep them, so that the paths are not too obvious.)
- New option to preview the warranted path in yellow. (In the galaxy preview of the setup panel only)
- Fixed an issue that prevented the generation of the "Bulls Eye - Ring" galaxy when empire spreading exceeded 700%.
- Standardization of the star location  in the GalaxyShape class to allow empire connection.

26-11-18 (BR)
- Friendly transports are now grouped before landing, to give them more chance to pass through enemy orbiting fleets.

26-11-17 (BR)
- Fixed troop being not attacked when landing on a protected abandoned system.
- Fixed AI retreating from an abandoned system. AI will take the system.

26-11-16 (BR)
- Fixed cloaked fleet trespassing Incident: Not displayed on the map = no incident!

26-11-13 (BR)
- Fixed rebellion issue during final war: The final war is triggered, involving only one rebel faction. Their emperor is deposed, and “poof!” the final war ends.
  - When a leader is overthrown during the final war, the empire does not become neutral anymore; instead, it shifts its allegiance.
  - The announcement on GNN will also mention the change of allegiance.

26-11-09 (BR)
- Fixed technologies that cost nothing when restarting.
- Renaming of certain function names that are confusing (Pct -> Ratio)

26-11-06 (Frank Zago)
- Fix stale transport slider hitbox on existing transport.
- Fix infinite scrolling in system history pane and add scrollbar.

26-11-06 (BR)
- Fixed an issue where "filler stars" were "mixed up" and incorrectly identified by the optimization process for the construction of large galaxies.
- Fixed occasional crash in ground battle.
- Fixed mouse click sometime requiring mouse being moved to act. (in council and galaxy setup)

26-11-03 (Frank Zago)
- Optimization of transport duration calculations in the "Mass Transport" window:
 - The duration is calculated once and then stored, which speeds up sorting. This makes a noticeable difference for routes passing through nebulae in giant galaxies.

26-11-03 (BR)
- Added informative text inside BitmapGalaxyExample.zip
- Ship combat prompt: Corrected the French text that was overflowing.

26-11-01 (BR)
- Budget:
  - Funds are now collected by shifting allocations into the "Industry" category. This allows for easier identification of the colonies that contribute to the empire's reserves.
  - The shift in resource allocation, from research to the creation of reserves, begins now, targeting the smallest colonies first, in order to free up the most productive colonies for fleet construction.

26-10-31 (BR)
- Ship combat prompt: keyboard shortcuts will only function when the corresponding buttons are displayed.

26-10-29 (BR)
- New option to force spending all the collected funds. (After the growing colonies have been served)
- New default value for auto-spend Industry capacity limits.
	- 98% for the planets poor and ultra-poor.

26-10-28 (BR)
- New default value for auto-spend Industry capacity limits.
  - 50% is the optimal value for planets without artefacts.
  - 98% for the planets with artefacts.

26-10-27 (BR)
- The spending instruction (The little coin) can now be adjusted when multiple colonies are selected.
  - Ungoverned colonies will be ignored.
  - Only options available to all of the selected governed colonies will be offered.

26-10-26 (BR)
- Addition of information regarding the current level of the miniaturization effect.

26-10-25 (BR)
- Improved automated exploration and colonization functions for scenarios where the number of ships is lower than the number of systems to be visited.
  - Previously, the first ship would select the best target without considering whether another ship might be closer to it.
  - Now, the trajectories of all ships are analyzed to determine the optimal pairing.

26-10-22 (BR)
- Fixed an issue where the wrong city was displayed in the "Scouted Systems" windows (which, incidentally, should not even contain this element).
  - The "Bombardment" window was causing this unprotected panoramic image to be altered.
  - The panoramic image is now protected against any alteration.
  - The colony image (if one exists) is now also displayed in the "Explored Systems" windows.

26-10-21 (BR)
- Fixed "null pointer exception" error occuring when the cost of a non existent fighter design was requested.
   - A new fighter design is build instead of returning "null".
- New option that add "filler" asteroid star systems to makes the galaxy more "realistic"

26-10-20 (BR)
- Fixed an issue where "system discovery", "Colonize", "Combat", or "Bombard" windows would sometimes display the panorama of the previous planet.

26-10-19 (BR)
- Fixed an very old bug in the "next turn" waste computing.
  - Waste is now added at the time of production calculation, before industry can change the robotic level and distort the value calculated later by ecology.
- The governor will check for Rich-Artefact type planest and will not apply conflicting request.

26-10-18 (BR)
- Fixed Random Event Gauntlet Relic: Transports and Rebels will also be impacted.
- Council UI: Fixed the animation of diplomats.
- Empires UI: Fixed the animation of diplomats, which only moved when the mouse was constantly moving...
  - The same species will no longer be synchronized.
  - The selected diplomat will speak with the player.
- Design UI: fixed design boxes display refresh.

26-10-17 (BR)
- Load/save user option button: Right click to open the file chooser.
- File chooser: Fixed button text and color for French speaking players.

26-10-15 (BR)
- Galaxy Map: Disabled the action of the left icons when they should not be used.

26-10-14 (BR)
- Improved player identification text quality. 
  - Anti-cheat: The number of turns since the last reload is now displayed on the left side of the Year (Turn).
  - Diplomacy UI: Fixed the "Continue" doing nothing.
  - All Notification UI: Reduced the effect of bug security blocking player responses, when a problem was identified and the player was not expected to provide responses: The player will still be able to respond and continue their game. (And report the bug if it was real)
- Fixed auto flag not always recognizing asteroids.
- Fixed Pulsar Damage
  - It was wrongly applied the same damage to all groups of ships, while the moO1 rules say that each group has its own random roll, and since the RotP manual doesn't mention any changes to the original rules, each group's damage is now random.

26-10-12 (BR)
- New advisor TTV and ROI content while hovering Production field.
- Fixed Advisor display glitch with colonies in rebellion.
- In Progress: Centralization of the production estimate in the next turn, to calculate it only once for all categories. And offer the possibility to select "Old Way" or "New Way". (In the "Old Way", transport must be scanned only for ecological allocation, while in the "New Way" they must be scanned for each category... But by centralizing, once for all categories is enough!)

26-10-10 (BR)
- Fixed industry vs eco balance when alien factories are refited.

26-10-09 (BR)
- Extended the maximum screen size percentage to attempt to resolve a player's issue.

26-10-09 (Xilmi)
- Faster AI-ships now kite slower ships
- Assign more weight to maneuverability
  - Under Moo1 ruleset maneuverability is quite a bit bigger and AI would often design ships with only 1 combat-speed

26-10-09 (BR)
- Updated Advisor for Ecology allocation and Defense Allocation...

26-10-08 (BR)
- Fixed possible crash on new colony.
- Fixed null pointer exception due to concurrent modification while computing the total production.
- New option to make transport ships awesome again.
- Fixed the Gauntlet event disrupting colony reserve management.
  - The enormous loss of income resulting from this event triggered a reaction from the governor who attempted a readjustment of allocations, intended in principle to keep the colony clean and deliver the promised ship... This readjustment was not planned for events of this origin, nor of such magnitude, nor so early in the progress of the turn...
- Fixed reference point for reporting population growth or loss. It's not normal that after the Gauntlet event, all the arrows are green!
- Partial deactivation of left widgets during turn processing: If the player loses a colony while a widget is interrogating it, this could crash the game...
- Minor improvements to the governor and advisor.

26-10-06 (BR)
- Using the "Transfer" button will now mark the budget as invalid, the budget will then be updated, based on the player's settings.
- Incoming transport will be taken into account for subsidies.
- Improved advisor prevision for ecology spending.

26-10-05 (Legendmaster)
- Multiplayer setup: let the player roster scroll with many empires

26-10-05 (BR)
- Fixed the responsivity of the search field in the option panel...
  - The galaxy map and sprites were still displayed behind the options panel, temporarily stealing focus and eating keystrokes.

26-10-04 (Legendmaster)
- New multiplayer feature (Play by E-Mail).

26-10-03 (BR)
- Fixed Spy Overspend OFF "creating money"
- French translation for Hot-Seat.
- added Rotp colors to the multiplayer button in the galaxy panel.

26-10-03 (DM)
- New multiplayer feature (Hot-seat).

26-10-03 (BR)
- New ships display options:
  - No transports.
  - No ships.
- Transport icon size is now linked to transport size.

26-10-02 (BR)
- Transport synchronization will now be remembered independently for invasions and migrations.
- Added the number of flags setting inside the flag sub-panel.

26-10-01 (BR)
- DNA Workshop: New button on the side of the directory selection button to copy GMO species samples to the selected directory.

26-09-30 (BR)
- Budget:
  - Governor-related buttons will only be displayed when there is at least one colony governed.
  - Expanded advisor content.
- DNA Workshop:
  - Fixed "Save to File" not working after randomization.
  - Fixed a possible crash if a ".race" file was deleted while the workshop was open.
  - Fixed Tech Discovery randomization.
  - Fixed the display not always being refreshed.
  - When creating the "CustomSpecies" directory, example files will be included.
- Galaxy map: reduced the ship selection box.

26-09-26 (BR)
- Fixed "Randomize" issue with "Tech Discovery" and "Tech Research"
- Improved advisor content in defense allocation
- Tech UI: "Alt-Num" will equalize the tech allocation up to the limit of: num * 10% chance of discovery.
  - example: "Alt-6" ==> no more tick will be given once the chance of discovery exceeds 60%.  

26-09-24 (BR)
- Fixed and updated the galaxy size description (Thanks to @Corbeau)
- New content for the advisor: in defense, shipyard and ecology.

26-09-22 (BR)
- Fixed the crossed coin icon not appearing in the colonies columns.
- Improved a bit the coin image quality (Some scaling issues)
- New content for the advisor: the list of events expected in the development of the industry.
- Fixed a shortcut key overlap on the colonies panel.
- Fixed a potential null pointer exception when sending transports.
- Fixed ROI analysis when stolen factories are available, the analysis will now be progressive and use the available ones before switching to population growth when factories become too expensive.
- Improvement of the advisor content, on continuous shipbuilding.

26-09-21 (BR)
- New settings: development limits for each planet type.
- The Advisor has entered the Design panel.
- Fixed some advisor display issues (pop-up remaining too long)

26-09-17 (BR)
- Fixed an issue with "Auto-flag" being set one too many times after the discovery window was displayed, possibly canceling a player's selection.
- You now have the ability to modify the research after selecting a new one, following a technological discovery on an Artifact planet, a technology theft or a technology exchange.

26-09-16 (BR)
- Fixed issue in ShipCombat with repulsors going in never ending loop.
- The "Update Post Contact Spending" setting has been expanded to include all interactions with other empires (first contact, trade treaties, and declaration of war). Then, a revision of allocations will only take place if net revenues are lower than forecast revenues (the latter always being a little conservative).

26-09-15 (BR)
- Fixed excess spending estimate of shipyards when a new ship is selected.

26-09-14 (BR)
- Accrued ship production column:
  - Will display the values before and (after) ship building when they are different.
  - These values will be updated, even if not displayed on the right panel.
- Fixed Governor investing in unbuildable factories.
- The accrued ship production computed by the last time estimation will be memorized and displayed in place of the "Official" Next turn one.
- The governor will be called after selecting a new ship in the colonies panel too.
- New option to restore the cost of weapons from MoO1.

26-09-13 (BR)
- New option to Restore the original MoO1 ship combat maneuver power requirement.
- Fixed the budget algorithm which was going astray due to negative fundraising...
- Fixed help tooltip for maximum production transfer from 50% to 100%.
  - This in all languages, hoping that it won't produce too many grammatical errors...

26-09-12 (BR)
- Fixed a potential concurrent exception.
- Fixed occasional crash issue when selecting a stolen tech.
- The colony development limit will now be based on the colony industry capacity.
- Budget Max Absolute Capital can now be set to a smaller amount.
- The accrued production on the old ship can now bw displayed in the military tab of the colonies panel.
  - "F12" to toggle.
- Tech Panel: Holding "Shift" while equalizing allocations will only equalize unlocked fields that already have an allocation.
- Improved labels files validation tool.

26-09-11 (BR)
- New option to disable Map animations (while keeping high graphic quality)
  - Useful for huge maps.

26-09-10 (BR)
- Budget Transfer Panel:
  - Added "Max Capital" options.
  - Replaced Yellow selection box with yellow text.
  - Fixed the flickering planet.
- Added little marker for the the first 1/6th of each bar that applies a 25% bonus to the conversion from BCs to research points.
- DNA Workshop:
  - Fixed tech settings counted twice in malus too.
  - removed annoying beep.
    - (It was a false positive error detection, when updating the file list; as for a moment the selection was set to "null")
- Tech Panel: Improved display of total research by removing rounding errors.
- Improved display of "Production per factory". (Now, up to two decimal places.)
- Fixed potentially suboptimal industry allocation when terraforming.

26-09-09 (BR)
- Fixed label Key with empty contents.

26-09-08 (BR)
- Added another security to try to prevent the crash when a combat end due to max turn limit.
- Restored the minor fix as it was not the problem. (That I can't reproduce)
- Removed a minor fix from 26-08-22 who may crash the game...
- DNA Factory: Added some synchronization protection on save, set as Player, and exit to prevent file saving corruption.
- Added a tools to detect duplicate labels...
- Fixed a few duplicated labels!

26-09-07 (BR)
- Improved help for options "Retreat Destination", "Hyper Comm Retreat", and “Retreat toward enemy”.
- DNA Lab: 
  - Fixed tech settings counted twice.
  - Added avatar to original species
- Fixed label typo
- Refresh budget for ungoverned colonies too.
  - The optimal value and remaining funds will be up to date.
- Scouted System interface: moved the flags a little away from the “Next” button.
- All interfaces with flag:
  - removed the sound while pressing a key modifier.
  - added Auto-Flg function ("home")
- Adjusted some advice bubble location.

26-09-05 (BR)
- Scouted System: Fixed Flag linked to the wrong System.
- Minor Advice location adjustment. 

26-09-04 (BR)
- Extension of the advisor, to be able to call it on demand, this in order to display help on the element under the cursor.
  - On the Galaxy map, including some overlay windows.
  - On the colony panel.
  - Press "F1" to toggle. (Former help panel still available with "Ctrl-F1")
  - Options for Avatar size, text size, and to restore the former help panels.
  - This is a work in progress.
- Upgraded help panels to be able to display HTML text.
- Fixed potential sources of memory leak.
- Fixed potential null pointer exceptions.
- Clicking on the Empire name in the system panel will now take you to the Diplomacy panel and select the related empire. (It was already supposed to do this, but it wasn't fully functional!)

26-09-02 (BR)
- Combat panel: Added a level of security in the final ship retreat display, to prevent crash.
- Fixed fund raising acting on ungoverned colony. (May be an option to allow it will follow)

26-08-26 (BR)
- Fixed Planets Bombardments not always being added on the diplomatic list.

26-08-23 (BR)
- Fixed a display bug in the transport panel, which could display, with a negative time, a transport previously arrived at its destination.

26-08-22 (BR)
- Fixed the issue where the player could not threaten other empires.
  - This was due to the player's diplomat AI selection. In fact, some AI does not bother the player with incessant threats and deactivates this functionality. The new selected AI will not hesitate to offer this option again.
- When a planet with an artifact is discovered, and the technology found is an ongoing research, the new choice become final, as the current allocation is given to it. To avoid this inconvenience, the current search will only be returned if no other tech is available.
- Fixed the attacker not always retreating when the fight reached the maximum number of turns.
- Fixed an incorrect identification of the missiles' source; the AI did not realize they were coming from the planet and was trying to dodge them instead of approaching the planet to bomb it.

26-08-20 (BR)
- Fixed Development limit default and limit value: from 100% & 100% to 50% & 80%
  - Development limit: Maximum development level defining a colony as new.
  - Colonies above this limit will not receive funding as "new Colonies"
  - Colonies below this limit will not be taxed as they could receive funds as “new colonies”. (Which would result in wasted funds as taxation involves 50% losses)

26-08-16 (BR)
- Fixed Budget Tab header English text.
- Fixed some Human dialogue.
- Added the tooltip related to the coin.
- Fixed "my" and "your" being inverted in "Accept join war" offers!
  - These dialogues are decoded by the player empire for the requesting empire.
  - Shared dialogues were already adjusted, but those specific to Klackons were not.

26-08-13 (BR)
- Fixed missile base rounding error.
- Finalization of the budget tools
  - New buttons to clear and redo budgets.
  - New options to enable / disable budget features.
- Minor display glitches fixes.

26-07-31 (BR)
- Fixed a crash due to no more system names available.
  - Upon reaching the final war, with giant galaxies and several dozen united empires, when a new system is discovered, the information will be immediately shared, and each empire will then try to name it, without giving the same name as the other empire to avoid duplication. Before March 27, 2026, this validation was faulty and it regularly happened that two systems had the same name. By correcting this the need for new names has increased to the point where there is a shortage of them...
  - New name extensions have been added to avoid any future issues.
- Some improvements to the French translations.

26-07-24 (BR)
- Fixed the prefix display: the English definition of Billions (10^9) do not apply to other languages (10^12), replaced by the SI prefix G.
- Fixed the missing space between the value and its unit (not everywhere)
- Improved French translation:
  - RP -> PR (Point de Recherche)
  - BC -> CG (Crédit Galactique)

26-07-23 (BR)
- Options for adjusting ship space size are now dynamic, to help AI early in the game. The space never drops below 90% of the original space. Thus, the impact will mainly affect the middle and end of games.
- Fixed Restart with option to Swap with GUI species still keeping the old abilities.

26-07-22 (BR)
- Fixed an issue where the governor spending analysis could be started concurently by a screen refresh and a mouse click... Resulting in colony display glitch.
- Added options to set the limit of fund accumulation. (Absolute and relative)
  - When funds collected exceed funds spent, at what point does the governor stop collecting?.
  -The maximum of the absolute and relative value will be collected.
- Fixed the description of fund limits: it is always the maximum of the absolute and relative value.
  - Then you may choose your favorite method, and set the other to 0...
- Shipyard: If there is a building limit and the amount of BC is already enough to build them (due to new technology), you no longer need to spend a tick to get your ships.

26-07-21 (BR)
- Colony spending sliders: Press Alt to view expenses in BC.

26-07-20 (BR)
- Governor's Funding: New option to prioritize research funding into plague and supernova random events.
- Coin icon: added a separate level of transparency for each species.

26-07-19 (BR)
- In parallel with the permanent fund transfer, it is now possible to establish a budget and modify it. New tasks may be assigned to the governor to collect funds and distribute them.
- New Governor option for ho to allocate subsidies: (Gold coin on the side of the Governor button)
  - Metal color: Follow global instructions.
  - Gold color: Allocate subsidies.
  - Red arc (right click): Can draw from the player's reserve.
  - Uncircled: active until the player deactivates it.
  - Magenta circle: Active while an emergency is activated.
  - Uncircled: active until the player deactivates it.
  - Green circle: Active as long as the colony has not reached the development limit.
  - Blue circle: Active as long as a blue priority is present. (With the exception of research and shipsyard, as they do not deactivate automatically)
- New Budget tab in the Colony panel, to review the governor's choices and refine the budget for yourself.
- Right-clicking the Mandate button will open the Governor's Advanced Panel, providing access to the new funding options:
  - Activation and deactivation of the collection of funds
  - Amounts to be collected (absolute or relative)
  - Reserve for the player (absolute or relative)
  - Development limit of a colony for receiving subsidies.

26-07-11 (BR)
- New fix for unresponsive Linux.
  - Custom species folders won't be scanned deeper than 8 levels. This is to avoid infinite loops due to symbolic links.
  - If custom species folders are set to jar or exe folder, subfolders will not be scanned. This is in case the jar file has not been placed in its own folder.
  - The default for the custom species folder will be set to "CustomSpecies". If another folder has already been selected, the choice will be kept.

26-07-10 (BR)
- Possible Fix for Linux infinite loop.
  - Could be a directory link looping back to itself.
  - Added directory loop detection when parsing the custom species folder.
- New debug tools to track Linux Mint and Arch crash.

26-07-09 (BR)
- New debug tools to track Linux Mint crash.

26-07-05 (BR)
- Removed unused methods from AI governors and consolidated redundant methods.
- New option to prevent governors to send transports to besieged colonies, even if the troops are able to sneak in. As sometime it is preferable to conserve its population to strengthen the defenses of the colonies close to the front.
- Improved some distance sorting by removing the square root.
- Improved some sorting by computing the sorted value only once.
- Empire Status panel:
  - Fixed display of lists not scrolling all the way to the bottom when there were a high number of empires.
  - Fixed the empire names of the top boxes dripping onto those of the bottom boxes when scrolling through the bottom boxes.
- Fixed misplaced scrollbar in the Manage Diplomats subpanel.

26-07-04 (BR)
- Fixed slow display of very large colony lists.

26-07-03 (BR)
- Fixed a typo preventing the correct display of the "Ultra-Rich" option in the selection of colonies to build a stargate.
- Fixed a typo preventing the correct display of the "Ultra-Rich" option in the selection of colonies to build a stargate.
- New governor options:
  - New option to allocate funds to colonies with artifacts. (Added to the original governor interface)
  - New option to select which colonies with artifacts or new colonies receive funds first.
  - New option to define the level of industry necessary for a colony to cease being a new colony.
  - The option "follow colony requests" is renamed to "Manageable Governor".
  - Reorganized the compact options panel related to original Governor options.
  - Reorganized the compact options panel related to advanced governor options.
  - More options, disabled by other options, are shaded when disabled.
- More informative empire reserves display:
  - The amount now includes excess spending, when redirected to the reserve.
  - The sprite to the left of the galaxy also displays the amount that will be added to the reserve.

26-06-27 (BR)
- Double clicking on the war view planet image will now also recenter the map.
- New option to disable the auto war view on F7/F8 activation. (User Interface --> Visual Options)

26-06-26 (BR)
- Fixed a bug occurring when double clicking on the planet image to recenter the map, when done with totally improbable timing.

26-06-25 (BR)
- Fixed Modnar species missing their special abilities. (Removed a forgotten debug line)
- Fixed Missile range English description (some range were wrong)
- Fixed Event messages and UI display, when related to a system unknown to the player.

26-06-18 (frojas)
- Changed the vorbis library to something that is actively supported.

26-06-18 (BR)
- Fixed an issue where the governor did not always comply with the request not to build a shield in the absence of a missile base.
  - This could occur after the construction of the requested number of ships was complete.
- Ship Combat:
  - Reactivation of safe retreat in Xilmi's AIs when threatened to be completely disabled by warp-dissipater.
  - A validation check is now performed after each ship movement to ensure that the turn is properly completed in the event of the ship's destruction.
  - Finalized the fix for the initiative bug.
    - The ships' action sequence is now dynamic as well, so that it corresponds to the initiative levels communicated to the AIs.

26-06-16 (BR)
- Tentative to make mini.jar compatible wit arm64.
- Added some diagnostic logs to try to pinpoint an old crash issue affecting Linux.
- New option to select how the ship repulsors works.
  - As in Moo1: You can access the cells adjacent to the repulsors, which are not highlighted.
  - As in Original RotP: Access to the cells adjacent to the repulsors is prohibited.
  - Intermediate: You can access the cells adjacent to the repulsors, which will be highlighted.

26-06-15 (BR)
- Fixed a bug where the Orion Guardian's ship captain did not check whether their ship had been destroyed during movement, and added a safety measure for all monster ship captains.
- Fixed an issue with the text display for the Meklar rebellion advisor.
- Improvements to space monsters and guardian monsters:
  - They will now be updated in real time when you change their level in the options panel.
  - The choice between MoO1 monsters and RotP monsters has been replaced by a probability value indicating whether it is one or the other. (100% = always MoO1; 0% = always RotP)
  - Guardian pirate levels are half those of space pirates and are based on the level of the nearest Empire.
  - New option to always allow the fleet to retreat when fighting a monster.

26-06-13 (BR)
- Repulsor fix: They now work the same way as in MoO1.
  - Applies only to the player. The AI will continue to avoid repulsor cells.
  - Ships may be repelled multiple times, but not indefinitely. They will stop if they pass through the same spot again.
- Fleet Deployment UI: fixed an issue with arrows clickable area being smaller than hover detection.

26-06-11 (BR)
- Improved the responsiveness of the search field.
- Fixed an issue that prevented the search field from accepting uppercase letters.
- Fixed an issue where the search field was obscuring part of the guide's pop-up window.

26-06-10 (BR)
- A new option now allows you to view all technologies in the technology allocation panel. This means you no longer need to open the user manual to find out the level of an unknown technology.

26-06-09 (BR)
- Two new subpanels have been created. They group together the options for restoring the MoO1 rules.
  - One is located in the galaxy settings panel
  - And the other is in the rules settings panel.
- Removed the Fixe (attempt) of 26-06-03: useless.
- Added constant in SpyConfessionIncident.java to improve readability.

26-06-04 (BR)
- Fixed Crash on Space Monster Attack.

26-06-03 (BR)
- Council panel: You can now vote by clicking on the candidate's picture.
- Fixe (attempt): On some Linux systems, horizontal lines may sometimes appear within the ship range area of the galaxy map.
  - A new option is available in the debug panel to try to fix this.
- Governor Stargate building can now be set to Ultra Rich only.

26-06-01 (BR)
- Fixed an infinite loop that occurred when a destroyed ship continued to attempt to fire (a side effect of the fix implemented in version 05-29)
- Fixed certain cases where ships were deployed outside the permitted range.

26-05-31 (BR)
- Minor improvements to the French translation.
- Fixed a few rare null pointer exceptions that were reported to me.
  - An unexplained missing image key will no longer cause the image manager to crash.
  - An unexplained missing image will no longer cause the ground battle panel to crash.
  - Under highly unlikely circumstances, certain keyboard actions that clear a critical variable will no longer cause the game to crash.
- Fixes related to space combat:
  - Asteroids were sometimes displayed at the wrong position. (The one of the previous battle)
  - Ship initiative is now correctly affected by technology nullifiers and warp dissipators.
  - Missiles already launched are now affected when the ships that launched them are hit by technology nullifiers.
  - Values in ship info bubble are now displayed without the extra decimal place.
- Initiative and maneuverability have been added to ship information bubble.

26-05-29 (BR)
- Fixe: Ships destroyed by reaction fire continued to fire using their special weapons.
- Fixed a potential issue with battles ending when the maximum number of turns is reached: it was incomplete.

26-05-28 (BR)
- Fixes (attempt) to prevent a display offset bug.
- Fix in “MoO1 Asteroids”: Missiles were slowing down above the asteroids (this was a forgotten debugging feature!)

26-05-25 (BR)
- The option to automate space battles, added on May 26, 2023, has been moved to the remnant.cfg file. (You may need to reset your preferences.)
- During a space battle, a ship targeted by missiles will display a missile warning in the information panel, and incoming missiles will be highlighted with an animation.

26-05-23 (BR)
- Fixed a bug that caused retreating ships to leave the victorious faction in certain cases.
  - This occurred when the retreating ships had never engaged in combat and none of the ships that had participated in the battle had retreated.
- Fixed weapon action text that overflows the boxes.
- New option to tell the combat automation to not target a colony that doesn't have missile bases.
  - Later, when selecting the automation, you can change the default value. You can force a “Yes” by pressing the “Shift” key, or force a ‘No’ by pressing the “Control” key.

26-05-21 (Xilmi)
- Fix in retreat logic
  - Ships that still can attack enemies with specials that deal no damage but not anything else will no longer want to stay in combat.
- Bio-bomber-fix
  - Bio-bombers shouldn't retreat if they can inflict damage to colonies with missile-bases.

26-05-19 (BR)
- Fixed prohibited combinations of special devices:
  - Specifically, ion beam projectors and neutron beam projectors.
  - In both User GUI and AI New Ship Template.

26-05-18 (BR)
- New Options: Max Range Tech Gap & Max Warp Tech Gap
  - It's always frustrating when no engine technologies or no fuel technologies are available for research... These options ensure that at least some of these technologies are included in the technology tree.

26-05-15 (BR)
- Fixed an issue with large maps where a star system could be placed too close to Orion.
- Fixed annoying "Null Pointer Exception" in Auto Resolve.
  - They were already trapped by ae "Try - Catch", but this was very annoying when debugging, with a break point on "Null Pointer Exception".

26-05-12 (BR)
- In the mass transport deployment panel, the troop bonus and colony size will be displayed along with the planet's information.

26-05-10 (BR)
- New option to change ship sprites opacity.
- A few French translation improvement.
- As suggested by Warcat, renamed “Relaunch” by Quick “Start”

26-05-04 (BR)
- New Main menu option: “Relaunch a New Game”.
  - When the Ctrl key is held down, “New Game” is replaced by  "Relaunch"
  - Keyboard shortcut = Ctrl-N
- A few improvements have been made to the French translation.

26-04-30 (BR)
- Added a few shortcuts that were missing from the Galaxy Map's shortcut list.

26-04-29 (BR)
- Fixed duplicate option in "Rules for Space Monster" options panel.
- Fixed the fix for stargate redirection bug in a safer way, as the previous one could crash the game.

26-04-28 (BR)
- Replaced "L" to Loop through the swarm of fleets. by "L" to Loop through overlapping fleets. (Thanks williams482)
- Fixed stagate redirection bug:
  - launch a fleet from a colony with a stargate to a colony without stargate.
  - One year later, redirect the fleet to another colony with a stargate.
  - time to arrival was always 1 year! 
- Random number of opponent separator is now ~.
- New players will get the Help popup on their firts play.
- Fixed a restart crash; with Spiral arm galaxy, when randomly selected, when swapping home world.

26-04-19 (BR)
- Fixed Governor "Honor Promise" conflict with "No Relation Bar" AI.

26-04-18 (BR)
- Improved looping through overlapping fleets:
  - The Zoom factor is now taken into account.
  - A more explicit message.

26-04-17 (BR)
- Fixed improbable crash when pressing "H" on the empire panel.
- Mac OS: Tentative to fix display glitch on intelligence panel.

26-04-13 (intothecornfield)
- 60 new scientists' names have been added to the list of names of Psilon systems.

26-04-11 (BR)
- Troops that have not yet been deployed now appear in the “War View”, along with an indication of the turn in which they will arrive.
- Loading an original RotP game will not crash the game any more. (But the game might not be complete)
- Fixed some glitches in Ship auto-design.
- Fixed embedded English text in war view.

26-04-09 (BR)
- When searching for targeted alien colonies, the system also checks whether the player's colonies are currently deploying troops. (F7/F8)

26-04-08 (BR)
- Since the colonies under attack are usually located on the empire's periphery, the current sequence from left to right and top to bottom isn't always ideal. The new sequence revolves around the center of the player's empire.
  - To browse the attacked colonies, use the F8 key to rotate clockwise and the F7 key to rotate counterclockwise.

26-04-07 (BR)
- DNA Workshop: Fixed a display issue where elements overlapped at certain specific resolutions.
- The “War View” panel is now available for all colonies.
- The Shift-F7 and Shift-F8 shortcuts let you scroll through the alien colonies to which you are sending troops.
- The Ctrl-F7 and Ctrl-F8 shortcuts let you browse the war enemy colonies to which you are sending armed ships or troops.
- The Ctrl-Shift-F7 and Ctrl-Shift-F8 shortcuts let you cycle through all the alien colonies to which you are sending armed ships or troops. (This will include all targets of armed scouts.)
- Pressing the F7 or F8 keys will open the “War View” panel.

26-04-05 (BR)
- New option to select MoO1 rules for the miniaturization of the Battle Scanners and the Reserve Fuel Tanks.
- Ship Design UI: The "Size" of ship components is replaced by the space they occupy once powered by the engines; the same applies to their cost.

26-04-03 (BR)
- Ship Combat: Fixed "retreat all" button acting wrong.
- Ship Combat prompt: The “Smart-Resolve” button will once again display only “Smart-Resolve,” but if the action is “immediate withdrawal,” a pop-up window will explain why. If the reason is that the alien is not considered an enemy, pressing ‘W’ will start a war and update the “Smart-Resolve” button's action. (As always, hovering over the flag icon will provide more information about our relations.)

26-04-01 (BR)
- Fixed an issue when more than two empires where fighting for a star system.

26-03-31 (BR)
- From now on, when deciding whether or not to fight, both the player and the AI follow the same relationship penalties rules: the player will no longer incur a relationship penalty when retreating.

26-03-29 (BR)
- Fixed an issue that caused retreating fleets to disappear for no apparent reason.
- Removed obsolete galaxy shape building methods.
- Smart resolve combat can retreat earlier.

26-03-27 (BR)
- Fixed an issue related to duplicate names of guarded star systems (guarded by a monster or another empire).
  - This was caused by the fact that only the names of explored systems were checked, whereas guarded systems are named without having been explored.

26-03-26 (BR)
- Fixed an issue where the Guide pop-up window was slow to load when hovering over a link to a big sub-panel.
- Fixed an issue that sometimes caused an excessive delay before the “Game Over” screen appeared.
- Space monsters can be customized individually using either the MoO1 stats or the RotP stats.
- On the map, the Guardians are slightly smaller than the Wanderers.

26-03-24 (BR)
- Each space monster now has its own level.
- The space monster that prevented you from exploring a system will appear in the star panel.

26-03-23 (Frank Zago)
- French Translation improvement.

26-03-22 (BR)
- New fearsome guardian Monsters: Space Crystal and Space Amoeba can now be selected to guard valuable planets.
- New Picky Roaming Space Monsters.
  - Space Crystals will be drawn to any populated ancient world, ANYWHERE on the map. When they can't find a populated ancient world, they will leave.
  - Space Amoebas will be drawn to populated GAIA planets, ANYWHERE on the map. When they can't find a populated Gaia, they will leave.
  - Space Pirates will be drawn to populated Ultra Rich planets, ANYWHERE on the map. When they can't find a populated ultra-rich, they will argue over the next target and destroy themselves.
  - Note: Monsters will also leave if they reach their attack limit.

26-03-20 (BR)
- New Option for Custom Species:
  - They now have Attack Confidence and Defense confidence.
    - This value will multiply the Confidence of the AI (or the Player) in the rules setting.
  - Prefixes and suffixes are no longer available, as they are redundant under new custom species naming system.

26-03-19 (BR)
- Improved Main setting responsivity by disabling background Game Panel refresh.
- Working Transport Flight Path will be shown even if the display threshold is not null.

26-03-18 (BR)
- Fixed stargate auto-setting!
- Build Limit can't be set higher than 1 in the colony panel too.

26-03-17 (BR)
- Colony Panel: New Stargate column.

26-03-16 (BR)
- Release.yml: Updated deprecated Node.js 20 to Node.js 24
- Stargates:
  - Build Limit can't be set higher than 1.
  - Reset Build Limit once the stargate is completed.
  - Fixed smart max (left-click will not overspend anymore).
- An image of the Stargate will also appear next to the planet in the colonies panel.
- New option that automatically starts fleet battles without asking the player for confirmation.
  - With another option to choose whether to display the battle results.

26-03-15 (BR)
- New options tool feature to call outside method without creating subclasses.
  - Implemented as test to existing options, and relocated them where they are used. (StarSystem and GalaxyMapPanel)
- New option to add a bit of transparency to the flight path.
- New Option to disable flight path to small transports.

26-03-12 (BR)
- Fixed player's invasion transport displayed on the map, but not on the transport panel. This when "Only display warships" was selected.
- Mass transport Panel: Transport paths are now hidden when "Hide all flight path" is selected.
  - On thousands stars galaxies, they were masking almost everything.

26-03-10 (BR)
- The names of the difficulty levels have been changed to be more realistic and less judgmental. The default value for new players is set to 75% (moderate).

26-03-09 (BR)
- Fixed Invasion loss to rebel message (Typo in the Key)
- Updated the JRE in the windows.zip file to 25.0.2-10
- Fixed Star System marked as targeted by Monster to early.

26-03-08 (BR)
- Fixed being unable to redirect fleets to their originating star.
- Tentative to fix a bug that should not happen... No feature change.
- Fixed search tools not working on the Rules panel.

26-03-07 (BR)
- Removed unused files to reduce the .Jar and .Zip files.
- New option: When formatting decimal numbers, use either the local Java setting or the formatting associated with the language selected in the game.
  - Main Panel --> Settings --> User Interface --> Setup UI Preferences --> Change Language Format (Default = No)

26-03-06 (BR)
- Mass transport panel: when the panel popup, stop the back ground animations when the refresh time is greater than 100ms.

26-03-05 (BR)
- Fixed possible Crash on Game Over panel.

26-03-04 (BR)
- Restoration of an original feature: The name of an empire is only randomized starting with the second of the same type.
- Galaxy map: new fixes for mouse responsiveness issues on maps containing thousands of stars.

26-03-03 (BR)
- Galaxy map: new fixes for mouse responsiveness issues on maps containing thousands of stars.

26-03-01 (BR)
- Intelligence Panel: When the mouse hovers over a technology, its description appears in a pop-up window.

26-02-27 (BR)
- Space Monsters: New option to change their speed and the distance to the next world.
  - Minimum distance to the next world. (default = 0, up to 25)
  - Maximum distance to the next world. (default = 8, up to 100)
  - Because of the distance extension, and option to increase their speed has been added. (Up to 3.0 ly/turn)
- The space monsters unleashed by technology will first target the empire that discovered this dangerous technology.

26-02-26 (BR)
- New option to allows for a gradual increase in range, depending on the overall level of propulsion technologies.
  - Formula: Range = Fuel * (1 + Lin * Tech + Quad * Tech²)
    - Fuel = Range related to fuel cell. (Original range)
    - Tech = Overall level of propulsion technologies. (Displayed on the right of the Tech panel)
    - Lin  = Selected linear factor.
    - Quad = Selected quadratic factor.

26-02-25 (BR)
- Galaxy Map: Fixed a recurring issue where the right panel would continue to display the last fleet or system flown over, instead of returning to the selected fleet or system.

26-02-23 (BR)
- Fixed ShipSet displayed text on Species Setting Panel.
- Fixed Winning over rebels not limiting population size to the planet size.

26-02-22 (BR)
- Fixed Star systems displaying wrong Data.
  - When an empire invades a planet, other empires will not be aware of the new data until a spy informs them. The right panel correctly displayed the "???" while on the map, the star system displayed the former data of the invaded empire.

26-02-19 (BR)
- Restored possibility to change AI in Game. (was missing in the new interface)
- Fixed some possible crash in the invasion panel.

26-02-18 (BR)
- Fixed Transport path not being displayed while creating transport, with the option "Flight Path Display" being set to "Hide All"

26-02-17 (BR)
- Added "Display Mode" and "Java Version" to the error report.
- New auto-colonization tuning options:
  - Option to limit the maximum flight time: to prevent a colony from being sent to the other side of the galaxy instead of waiting for a closer planet to become accessible.
  - Option to send a second colony ship that will reach a planet before the one already en route.
  - Option to set a minimum time savings threshold that justifies sending a second colonial ship.
  - Option to adjust the priority of sending a second ship to a valuable planet versus sending it to a untargeted planet.
- A few minor changes to the auto-scout settings to make them similar to the new auto-colonization options.
  - Option to set a minimum time savings threshold that justifies sending a second scout ship.
  - Option to adjust the priority of sending a second scout to a nearby system rather than to a distant, untargeted System.

26-02-15 (BR)
- Fixed a bug in the "Ground Battle" title that sometimes briefly displayed raw tokens.

26-02-13 (BR)
- Increased the minimum limit for the "Ship Size Factor" option to prevent crashes when used in conjunction with OGM species limitations.- Fixed AI not checking the presence of your diplomat before requesting peace.
- Fixed AI constantly asking for peace when you are in their range but they are not in your range so you would not be able to recall the diplomat.
  - You can recall / Reinstate your diplomat from any empire by pressing "R" while hovering their Empire. (In the Race Menu)
  - And also Mute / unmute their Warning by pressing "M" while hovering their Empire.
- Fixed the automatic reinstatement of a recalled diplomat.
  - If you had recalled your diplomat (= gone for more than 2 billion turns), then agreed to join a war against them, the delay will be replaced by the standard delay for such an offense, and a few years later, your diplomat will be quietly reinstated.
    - From now on, a long delay will never be replaced by a shorter delay.

26-02-09 (BR)
- DNA Workshop: fleet animation:
  - They now match the animation speed of the Ship Design UI.
  - Each preferred ship size has is fleet model.

26-02-08 (BR)
- Fixed a possible crash when entering the DNA workshop (with unexpected parameters).
- Fixed visibility issue when fleets overlapped: only those belonging to the player were displayed.
  - When fleets overlap, the number of hidden fleets is now displayed in red in the fleet panel. Press "B" (for "below") to scroll through the fleets.
- New option to modify ship characteristics based on the species' preferred ship size:
  - Cost, space, or hit points can be modified according to the percentage chosen by the player.

26-02-05 (BR)
- Fixed some null pointer exception occurring when ship is deleted concurrently to being displayed.

26-02-04 (BR)
- Fixed a bug randomly preventing the allocation popup to be displayed.

26-02-01 (BR)
- When an error occurs, an error report file is now created.
  - Sometimes the error is so buried in Java calls that no Rotp code lines appear on the screen, making screenshots useless. These lines will appear in the new report file.

26-01-30 (BR)
- Fixed DNA workshop guide location in windows mode.
- New interface for customizing species, and renamed to DNA workshop.
- Fixed asteroids no longer disappeared gradually.
- Updated JRE in the .exe file to Version 25.0.1_8

26-01-23 (BR)
- Changed the default mouse sensitivity to "High" to prevent annoyingly slow UI responsiveness.

26-01-15 (BR)
- Fixed numerous "getGraphics()" calls that did not properly call "dispose()".
  - Many of them were used intensively.
  - This should lighten the load for the garbage collector and, hopefully, prevent "insufficient memory" screens from appearing.

26-01-14 (BR)
- Fixed certain fields displaying the generic name of the species instead of the specific name of the Empire.

26-01-12 (BR)
- Fixed potential "Memory Leak" (added by the last fix)

26-01-10 (BR)
- Improved a security for customized Ship Names.
  - The original names are added as reserve in case the number of custom names is to small.

26-01-09 (BR)
- Added a security filter to remove space only customized text.

26-01-07 (BR)
- Added tooltips in the "Custom Species Naming" interface.
- New custom species option to add ship names.
- Fixed "Same as player" abilities.

26-01-06 (BR)
- New option to customize planet size bonus, their minimum and maximum sizes, as well as the rounding of values.

26-01-05 (BR)
- New option to restore MoO1 combat resolution: Unlike in MoO1, damage inflicted by weapons in RotP is not affected by the difference between attack and defense levels. (Only affects the probability of hitting.) In MoO1, a high differential between attack and defense increases the weapon's minimum damage. This gives kittens a boost.

26-01-04 (BR)
- Custom images can be put in an "images" folder located in the same folder as the jar file.
  - The folder structure inside the images folder must be the same as the original one, and the file type must be the same as specified in the txt files.
- Fixed useless creation of empty race files.
- When there is more than 31 empires, Replay will now list all of tem in smaller font size.
- Fixed some missing French dialog. (By default there was no pacific contact dialog for species that are never pacifist... Except when customized!)
- Fixed custom player dialog display.
- Fixed language change for custom species.
- Custom species are now built from their animation species.
- Fixed certain texts that extended beyond the boxes.

25-12-31 (BR)
- Complete overhaul of species management.
  - The "Race" class now consists of skills and animations.
    - However, the Race factory remains unchanged.
  - Custom species can choose their animations and assign them names, leaders, and home world.
    - This for Multiple civilizations per species.
    - This in multiple languages.
    - A new GUI is now available for this purpose.
  - The distribution of skills, animations, names, and civilizations is managed by a new "Species" class and includes all "Race" methods that were previously in the Empire class.
    - Then the Empire Class now extends the Species class to get back all these methods.
  - A "species factory" is now responsible for assembling species according to player requests.
  - A new option allows empires to be assigned from custom species that have selected an animation with dedicated names.

- Current limitations:
  - The number of civilizations per species is currently limited by the interface, which only allows for one row of tabs.
  - This also limits the number of languages.
25-12-14 (BR)
- Fixed the .pom date edition to be set to the UTC time (it was the PC local time).
  - This fixed the link to the last release (on the Main Panel), as it was wrong when the release was done when the local day was not the same as the UTC day.

25-12-13 (BR)
- Fixed null pointer exception on retreat on arrival when to destinations are available.

25-12-09 (BR)
- Fixed null pointer exception on rallying fleet.

25-12-08 (BR)
- Correction of errors and omissions in the manual: range and speed of missiles and torpedoes.

25-12-05 (BR)
- Added the missing Toxic colonization module to the restricted list
- Random events granting access to technologies will no longer bypass technological prohibitions.

25-12-02 (BR)
- Fixed very rare crash on system panel.

25-11-27 (BR)
- Added the missing Toxic colonization module to the setup panel.

25-11-21 (BR)
- Added new options to disable research on colonizations modules.

25-11-17 (BR)
- Fixed the issue of the shipyard limit being unreadable in Spanish. (Font size is now dynamic.)

25-11-07 (BR)
- Fixed some crash on launch, but may not be stable, uses the previous version if you do not have this issue.

25-10-20 (BR)
- When a player select a custom species, the name of the custom species will replace the name of the selected animation species. But if the custom species has the same name as another species, and close to the maximum number of opponents is selected, this species name will appears twice. To fix this, the default option to keep the MoO1 names will add them to the list instead of replacing the first element. And as the human keep their names, I've added for them a new denomination: Pangaean.

25-10-10 (BR)
- Opponents panel automation:
  - Reducing the number of opponents will no longer remove those who are out of bounds, so they will reappear when the number increases again.
  - If you clear an opponent (with mid-click) while holding down the Ctrl key, all the following opponent will be cleared too.
  - If you click on an opponent while holding down, all the following empty opponents will be set to the first available species.
- The 'Reworked' abilities will now randomly select one of the custom species that has the corresponding "Species for Animation".

25-10-09 (BR)
- Added field in custom Species: Bound AI and Species for animation.
- Fixed Galaxy shape options fields not showing guide before changing the shape at least once.
- Fixed Galaxy Setup Start Button being blank when "Shift" was down.
- Standardization and centralization of aptitudes display methodes in the opponents' control panel.

25-10-06 (BR)
- In the Species Customization pane, you can now select where the species Files are stored.
  - They can be organized in sub-folders, and will be displayed with their sub-folders.
  - The file Name (on the left) is used as key, and will be updated to include the sub-folders. This to avoid two species having the same key.
- An introduction text file can be added to the same directory as the species, with the same file name and the extension ".intro.txt."
  - It will be displayed when you start a new game with this species.

25-10-04 (BR)
- Fixed Guide text for MoO1 retreat option.
- Fixed Compilation failing for not enough memory error.
- Fixed a retreat options conflict that could cause Orion to be wrongly scouted.
- New common param for directory selection.
- Added RotP colors and fonts to files selector that were still OS like.
- Custom Species Editor Fix:
  - When you save a custom species that has already been selected as Player species, both the file and the player species will be updated. (Previously, you had to exit and reenter the panel)

25-10-01 (BR)
- Fixed combat against guardian monster. In case of draw, the empire will now retreat.
- Some sub-options, which depend on other options for their values to be taken into account, are displayed semi-transparently when their values are not taken into account.

25-09-30 (BR)
- Fixed potential crash when undeploying fleets.
- Clarification of the retreat options, naming and guide description.

25-09-29 (BR)
- New pom.xml version management.
- Fixed a bug that allowed a guarded planet to be colonized.
- A victory against the Orion Guardian will now grant you the relationship bonus you are entitled to.
- When you colonize Orion, the AIs will not complain about your expansion. (However, if you colonize other planets during the same turn, they will complain.)
- The number of votes required to win will remain displayed during the council and will turn green if there is a winner.
- Fixed a bug that prevented pirate loot from being collected as announced!
  - This occurred when the "Monsters gives loot" option was set to "No." However, since the original pirates have default loot, it will now be awarded to you.

25-09-27 (BR)
- New option to set a maximal number of turns, with the following possible endings:
  - Council vote: The council will meet and the winner will be elected by a simple majority.
  - Population: The empire with the most population will be declared the winner.
  - Techno-industrial: The empire with the greatest techno-industrial power will be declared the winner. (= product of technological level and total production)
  - Total Power Total Power: The empire with the greatest power will be declared the winner.
- Renamed "Hit Point Factor" to "Hull durability factor" and improved the guide.
- Fixed excessive refresh rate in the Game Over panel causing high CPU usage.
- Minor change to reduce the risk of concurrent error.

25-09-24 (BR)
- New Options tool to reset remote variable and to add images in option panels.
- New Dynamic difficulty customization.
  - Turn at which the dynamic difficulty level is at 50% of its potential.
  - Number of turns required for dynamic difficulty to increase from 50% to 75% of its potential.
  - Dynamic evolution model:
    - Unfair to the Player (default)
      - The player's reinforcement is limited, unlike that of the AIs.
    - Unfair to the AI
      - The AI's reinforcement is limited, unlike that of the player.
    - Fair and limited
      - Player and AI reinforcement is limited. (No correction When the power difference is high)
    - Fair and unlimited
      - Player and AI reinforcement is unlimited.
    - End the game quickly
      - Increase the production gap.
- New parameter to reduce (or increase!?) the Spaces Pirates level.

25-09-20 (BR)
- Fixed space pirates becoming way too powerful!

25-09-18 (BR)
- New search feature in the options panels

25-09-12 (BR)
- Fixed retreat restriction when "Restricted" with turn = 0
  - The player was still able to avoid combat...

25-09-11 (BR)
- Fixed Governor panel minor resizing glitch.

25-09-10 (BR)
- Fixed retreat restriction when "Restricted" with turn = 0
  - The fleet will now be forced to enter combat. (but will be able to retreat immediately)
- New combat option to retreat the same way as MoO1: The enemy will have one turn to fire on the ship as it retreats off the screen.
  - Currently unfair to AI, which does not (yet) know this rule.
- New option to adjust the speed at which asteroids disappear from the battle screen.

25-08-26 (BR)
- Fixed a strange display bug caused by a null pointer exception.
  - To reproduce the bug hover with mouse over the blue enemy fleet on Zibalia and then once the fleet contents are displayed, click on the Feral ship type. --> Crash on Linux OS but not on Windows OS.

25-08-18 (BR)
- Fixed Guide displayed info on the current default set; MoO1 and Fusion were swapped.

25-08-03 (BR)
- Improved the Error message readability
  - Long lines will be split to fit the screen
  - Removed last line, to be able to display instructions.

25-07-30 (BR)
- Partially fixed a crashing bug, when displaying a non-existent "expense adjustment notice".
  - A security has been added to bypass the faulty notice, but the origin of this is still unknown.

25-07-28 (BR)
- Fixed a potential issue during a key or mouse event that occurs when swapping information panels.
- Fixed a possible misselection of the info-panel when the Alt key is activated.

25-07-23 (BR)
- Fixed Transport Flight path between colonies not following the Display settings.
- Flight path to hovered systems are now always shown. (Was only true for selected colonies)
- Transport Display: Empires are now displayed in the selected language.

25-07-22 (BR)
- Fixed Betelguese -> Betelgeuse.

25-07-19 (BR)
- Fixed "Alt"-Key glitch in Galaxy Map panel.
  - Which resulted in the info-panel being locked on a system or fleet.

25-07-13 (BR)
- Fixed Meklar Intro.
- Fixed Torpedoes not displaying successful attack results.

25-06-28 (BR)
- Fixed new ships not always rallying when transit was forwarded.
  - Regrouped and commented Shipyard rally related methods.
- Fixed Rules and setting panel showing (sometime) the wrong button set after reload...
- Fixed local colony option "Forward incoming rallies" being reset to the default value when loading a game.

25-06-26 (BR)
- Fixed crashing bug when opening browser for Reddit page too.

25-06-23 (BR)
- Fixed crashing bug when opening browser in some linux versions.
  - On linux OS without gnome, when trying to reach github download.

25-06-12 (BR)
- Fixed crashing bug in Ship Design UI.
  - Clicking quickly on components fields selection may result in a too high component index.

2025.06.08 (Xilmi)
- Fixed an issue where the AI considered the top-ship of it's stack at full health when calculating whether it should kite missiles or retreat from them.
- Fixed an issue where the AI wouldn't try to kite missiles when this could potentially save their top-stack from losing ships.

25-05-30 (BR)
- Fixed Some AI not expanding when using the Warp Speed Multiplier below 100%.
- Fixed the speed in nebulae not following the Warp Speed Multiplier.
- Fixed the transport speed not being limited by the Warp Speed Multiplier.

25-05-25 (BR)
- Fixed rare occurring "null pointer exception" when the Map, or its side panels, refresh during any kind of ships removal.

25-05-24 (BR)
- "Auto Run" is now compatible with "A few more turns..."
  - After selecting "A few more turns...", "Auto Run" will be set on "pause" before returning to the galaxy map screen.

25-05-23 (BR)
- Auto-Scouts improvement:
  - To avoid damaging our relations with empires we are not at war with, Auto-Scouts will leave their colonies to go to the most strategic location.

25-05-22 (BR)
- Fixed some Error message asking for the wrong file.
- Retreating limitations will not be applied to withdrawed fleets using the retreat tools.

25-05-21 (BR)
- Fixed custom species tech cost bug, where setting cost below 100% made them free.
- Fixed crash when fleets where sent to "Null Destination".
- Added an exception in low graphic level to keep minimalistic animations.

25-05-20 (BR)
- Star system in nearby and Midrange radii are no longer limited by "Star Density" option.
  - Star density will be adjusted to fit the requested number of neighbor systems.
- Improved galaxy generation speed.
- Improved Empire intelligence help texts.
- Fixed random crash when number of nebulae was very high.

25-05-18 (BR)
- Auto-Scouts will leave alien colonies, even if they don't have new star systems to explore. This is to avoid damaging your relationship with that empire.

25-05-16 (BR)
- Fixed rare occurring crash when selecting Galaxy shapes.
- Error Message will display the best save game to be sent.

25-05-14 (BR)
- Text Galaxies will display "?" in case of "unfilled" characters (blank, but not recognized as blank!)

25-05-13 (BR)
- Fixed TopEngineWarpTech initialisation

25-05-10 (BR)
- Added Race Manager
  - Race management is not static anymore.
  - Moved Race management out of the Race class, to a new SpeciesManager class.

25-05-08 (BR)
- Decreased Ship space factor minimum to 10%
  - initial scout and colony ships will keep their hull size, and an extra cost will be added to these ship.
- Fixed Antaran offset and Antaran multiplier being just decoration.

25-05-07 (BR)
- New warp speed factor.
  - Global speed multiplier, applicable for all progressions.
- Fixed deploy sub fleet having a max speed of 9, even with alternate progression speed.
- Decreased Ship space factor minimum to 80%

25-05-06 (BR)
- Improved ShipFleet responsivity to new Retreat Options Rules:
  - Last requested destination is memorized.
  - ShipFleet take full ownership of its parameters (Private, and only publicly accessed through methods)
  - Duplicate methods are merged.
  
25-05-05 (BR)
- New Fleet Retreat Options:
  - Application of the new rules to Xilmi AI is now complete.
  - Fixed some bugs for the new rules when no retreat to the enemy was selected.

25-05-04 (BR)
- Fixed crash when displaying ship info of cloacked ships. 
- Fixed mass deployment bug, when fleets deployed (in 0 turns) to the planet they are already on.
- New Fleet Retreat Options:
  - To select the allowed destinations:
    - The nearest retreating empire's colony.
    - The nearest colony, belonging either to the retreating empire, or to one of its allies.
    - Any colony of the retreating empire or one of its allies is acceptable. (Default)
    - Any star system within range.
  - Does having hyperspace communication allow an empire to retreat anywhere?
  - Can retreat destination have an enemy fleet orbiting, or be an enemy colony?

25-05-03 (BR)
- Fixed Auto design Bomber  null pointer exception crash.
  - Was added by the Bombard estimation fixes.

25-05-02 (BR)
- Species Setup Panel: The leader's name no longer changes when returning from the Galaxy Setup Panel.
- Game Diplomacy: The leader's name can now be changed. (Click on "Leader")

25-05-01 (BR)
- Combat result: Fixed possible crash when double-clicking Exit.
- Design UI: Fixed "Keep Ship Design Name" not alway keeping.
  - Made this option selectable in the "Ship Design Option" panel.

25-04-30 (BR)
- The Empire class takes over full ownership of the "race" and "datarace" calls.
  - This is to prepare it for creating a "Species" class that will manage race, datarace, customrace, random race and abilities

25-04-28 (BR)
- Fixed galaxies with a single option field not following the value selected for that option.
- Custom Species can now have their own intro:
  - Create a folder "CustomSpecies"
  - add a file named 'speciesname'.intro.txt
  - The fist line will also be used as title
  - Inspiration can be taken from the intro files in the directory: rotp/lang/en/races

25-04-27 (BR)
- Added "Symbiosis" to the "Warmongering" level list. This allows you to form an alliance on first contact. (Quite bland... Will be improved)
- Moved two hard-coded texts to the label files to make them available for translation.
- Fixed the number of alien factories being hidden under the sent population.
- In colony multi-selection, "G" no longer toggles governors individually; they are now all synchronized to the displayed value.
- Fixed the issue where the opponent's AI guide was not displaying relevant information.
- Fixed Random generator throwing error when asked for a number between 0 and 0; will return 0 instead.
- Fixed a comodification error in ship combat.

2025.04.25 (BR)
- New option to automatically label a design with colonization capabilities as "Auto Colonize".
- New option to automatically label a small or medium hull design with extended range capabilities as "Auto Scout".

2025.04.24 (BR)
- New option to set the wariness level.
  - Normal.
  - No war are allowed.
  - AI can't declare war. (The player can)
  - AI can declare war on an AI but not on the player. (The player can)
  - Permanent war. (No peace allowed)
  - Skirmishes can be allowed or not.
  - Expansions warnings can be disabled.

2025.04.21 (BR)
- Fixed "Concurrent Modification Exception" in Ship combat Manager.
- Added distinct Messages for when rebels repel invasion, or are eliminated.
- Fixed retaking abandoned system with surrendering transports.
  - Surrendering transports size were set to -1, and were not always checked for surrendering.
    - While joining an abandoned colony, its size was negative.
    - While joining non surrendering transport, their size were reduced by one.
  - Surrendering transports size is now set to 0, and a surrendering flag is set.
  - Abandoned colony will only accept non empty transport.

2025.04.20 (BR)
- Added an option for a random number of opponents, with customizable Min and Max.
  - The final number of opponents may still be lower than the minimum requested value if the galaxy size is too small.
- The opponent control panel now progressively displays from 3x3 to 7x7 icons.

2025.04.19 (BR)
- Fixed random galaxy size not always remembering the right number of stars on reload.
- Fixed a possible crash on random symmetric galaxies generation.
- The Galaxy size can now be set to Random, with customizable min and Max.

2025.04.18 (BR)
- Galaxy Shape options don't share the same variable anymore.
  - So don't need to be a String from a list.
  - They are now owned by the shape class itself, and memorized independently.
  - Galaxy Shape option will be individually memorized.
- Random Galaxy are no more managed by UI nor Galaxy Factory.
  - It's a regular galaxy classe that calls the other shape.
- Options panel can now refresh the param list.
- many class final
- Reworked sequence of IGameOption instances creation...
  - Grouped their call to RulesSetManager instead of RotPUI.
- Moved initialisation of the independant class from RotPUI in Rotp.
  - This to make the full initialisation sequence easier to debug.
- Partial initialisation of RotPUI is now done in Rotp.
  - This to get an instance of RotPUI before it's final initialilsation.
  - This to have access to the already initialised panel.
- Debug's options that are saved in remant.cfg are now static (they where default).
  - So they can be read before an option set is created.
- Fixes:
  - Removed some useless Galaxy generation in setup panels.
  - Fixed calls to the wrong options.
  - Removed old unused methods that would crash the game if called.
  - Removed unused redundant methods that were confusing.

2025.04.14 (BR)
- Added Version identification in game files. 

2025.04.13 (Xilmi)
- Update AIGeneral.java
  - Fusion-AI: When considering whom to attack next, AI-empires that were eligible for the last council-vote will now consider who voted for them. The more votes an empire contributed compared to their own votes, the stronger the effect. The score is affected by: 1 / (1 + theirVotes / myVotes).
  - For example: An empire contributing their 30 votes to an empire who has 50 votes will see their "victim-score" multiplied by: 0.625.

2025.04.12 (Frank Zago)
- French translation fixes and improvement.

2025.04.12 (BR)
- Fixed fleets retreating after the player was threatened.
  - They were not allowed to change destination.
  - They can now be redirected to another of the player's colonies.
  - Rallied fleets will only try to rally on player's colonies.

2025.04.12 (Xilmi)
- Using stasis-field now only plays the animation once instead of 4 times.
- AI smarter about Blackhole-generator and Stasis-field-usage
  - When a defending fleet has black-hole-generators or stasis-field-generators they will now no longer try to concede the first-hit to cloaked attackers. That is because black-hole-generator success-chance isn't reduced by cloaking-device and stasis-field has 100% chance to succeed.
  - AI-ships equipped with stasis-field-generator will now select targets as if they could kill them in order to make it more likely to freeze the most dangerous stack.
- Update AIGeneral.java
  - When choosing whom to attack next the AI now puts less emphasis on a power-advantage compared to distance and potential gains.
  - Previously AIs would all dog-pile on whoever is weakest, even if this meant a lot of inefficienct flying back and forth. Now they are more likely to take on someone who they can quickly make huge territorial gains against.

2025.04.06 (BR)
- Fixed the governor who sometimes mistakenly abandoned poor colonies.
- Updated some deprecated methods.
- Disabling the council meeting mid-game will also hide the "Next Council" date from being displayed.

2025.04.05 (BR)
- Added some installation instructions.
- Fixed spending display glitch when gross income is negative.
- Galaxy size text is now loaded from language labels.
- Windows title is set according to the selected language.
  - Fixed child GUI rot recognizing renamed frame.
- Fixed rare non-crashing null pointer exception when building fleet plan. (All AI)
- Added additional info on audio error messages.
- Restored Tune Galaxy Panel not masking the Galaxy preview.

2025.04.03 (BR)
- Fixed the random event "The Gauntlet of the precursors" generating asteroid systems resource rich or with artefact.
- New ship combat option to set MoO1 rules on Shields (Rounded down when halved).

2025.04.01 (BR)
- Moved Governor spies mangement in GovernorAI SpyMaster
- New option to delay spy training when in contact with an empire. This is to avoid any changes to spending allocations.
- New governor option to update spendings after spy allocation is increased.
  - This may disrupt the player's spending fine-tuning.

2025.04.01 (Xilmi)
- The bombardment-prediction now takes into consideration how many bombard-attacks were performed during tactical-combat and reduces the predicted amount accordingly.

2025.03.31 (BR)
- Humanised fire power estimation and made it ready fo an option to comply with MoO1 rules.

2025.03.31 (Xilmi)
- Improved accuracy of beam weapon fire power estimation.
- The AI will no longer interrupt building a colonizer to squeeze out repellant-fighters. Those are nice to have but not crucial enough to delay a colony-ship.

2025.03.30 (BR)
- Added an option for armed auto-colonizer to guard or not their colonies. (If tagged as Attack, they will always guard.)

2025.03.30 (Xilmi)
- Deliberately keeping fleets at uncolonized systems had too much of an opportunity-cost. So it was reverted.

2025.03.29 (BR)
- Fixed a rare "Concurrent Modification Exception" crash when starting a combat.

2025.03.26 (Xilmi)
- Bugfixes in retreat-logic
  - Fixed a bug where the AI counted the damage of their own missiles towards the damage they would receive when it came to whether they should retreat from incoming missiles. This caused them to flee from fights they were winning.
  - Range- and speed-advantages no longer arbitrarily impact the combat-outcome calculations of the retreat-logic. This caused faster ships to sometimes not retreat when they should in order to prevent from being killed.
- Value colonizable planets in wars.
  - AI fleets without colony-ships would previously completely ignore all systems without colonies on them.
  - This caused several problems during wars:
    - Uninvolved parties could take over a lot of planets bombed out during a war.
    - Great staging-points for causing further havoc deep in the enemies' empire were given up because they weren't colonized yet.
  - The AI now values uncolonized systems with 1/10th the score of colonized ones for fleets without colony-ship. This will make them stay at such systems and wait for a colony-ship instead of travelling very long distances to another front. The AI will also leave some ships behind on these systems to cover up a colonization while advancing further.
- Avoid premature peace-treaties
  - The Xilmi-AIs will no longer automatically make peace once it's ships can no longer reach colonies of their enemies.
  - Instead the AI will check whether they are currently hovering colonizable systems with their fleets and only consider war when there are none.

2025.03.26 (BR)
- Restored Altair to the Mrrshan list of systems. It will only be removed if Altairi are on the map.

2025.03.25 (BR)
- Removed Altair from the Mrrshan list of systems.

2025.03.20 (BR)
- Github presentation reorganisation.
- "Check for Updates" will provide direct links to download files.

2025.03.19 (BR)
- Ufo Tracker: Loop thru all the colonies to get the closest one to the path (instead of stopping to the first being close enough.
- Galaxy Setup UI: Split paintComponents, for better readability.

2025.03.18 (BR)
- List Dialogue for options panels is now unique (reused).
  - more reactive.
  - less prone to memory leak.
- Options JPanels are now reused. Because they are built over BasePanel, wich was not though to be easyly disposed. It's then safer to follow the original way.

2025.03.17 (Xilmi)
- More colony-ships for everyone
  - The AI will no longer be as conservative about building colony-ships once they have the techs needed for going to war.
  - This was meant for them to not overbuild early on but they limited themselves too much later on so someone who would just stay out of conflicts while having a lo of colony-ships could more easily take over everything for themselves.

2025.03.17 (BR)
- Fixed Ufo tracker showing the wrong destination when retreating.
- Ufo Tracker has now its own class.
- Ufo tracker will be disabled once Scanner showing ETA are discovered.
- Ufo tracker is called only once a turn, as it was intended.
- Cleaned the empire class from the moved method.
- Player AI is now the new Governor AI, which is a copy of the Xilmi AI, except for some specific Governor features.
  - Player dedicated functions should not bloat the Empire class... They will be progressively moved to the player dedicated AI.
- Ufo tracker: Fixed crash on vertical or horizontal travels.
- Ufo tracker: Fixed transport not identifying destinations.
- Improved Governor Contextual help for Auto-Scout Auto-Colonize and Auto-Attack.
- Fixed a potential memory leak with options screens.
  - Some JPanel share their instance to get Mouse and keyboard action, without removing them. The Garbage collector may not removed them from memory, as the mouse and keyboard drivers still have a link on them.
  - The options panels have now a "Terminate" method to remove these links.

2025.03.15 (BR)
- The Dark galaxy apply to AI too.
- Fixed Dark Galaxy sabotage preselecting a dark system. 
- Grouped Sabotage target lists in a class.
- Sabotage target lists will be updated if called after a reload.
  - If the player asked for "Stop spying" AI would be given empty target list for their response analysis.

2025.03.14 (BR)
- Added Methods in EmpireView to avoid direct call to the unflitered Empire class
- UIs and AI will now use these new methods.
- Renamed empire() to empireUncut() to avoid confusion.
- Renamed tech() to techUncut() to avoid confusion.
- Error Messages and Warning Messages will now display the OS.

2025.03.12 (BR)
- Moved Dark galaxy option to "Galaxy Rules"

2025.03.11 (Xilmi)
- Expansion-phase-research-tweeks
  - AI will no longer commit to getting improved environment-techs for systems that are outside of their range.
  - AI will now favor range-techs over engine-techs if they are in the expansion-phase and the range tech is the only way for them to obtain more planets.
- Expansionsts more expansionistic for Character-AI:
  - AIs with the "Expansionist" personality-trait will assume they can get all the uncolonized planets they know about instead of making assumptions about opponents getting some of them too. So they rather risk overbuilding on colonizers instead of putting their resources elsewhere.
- Scout repelling (Xilmi)
  - Fixed an issue causing the AI not having built Fighters to repel enemy scouts anymore in the early-game for the last 9 months.

2025.03.10 (BR)
- Moved "French" selection to second position, as English and French are the only fully supported language of RotP-Fusion.
- New option "Less zealous scouts" to prevent our auto sent scouts from constantly crossing our space from one end to the other, scouts already deployed will have a more limited range of action. Later, if a scout is closer to a star already targeted, it will also be directed towards this star in order to discover it as quickly as possible. (This last feature can be disabled independently)

2025.03.08 (Xilmi)
- When an attacking fleet can not deal damage to a colony and also won't lose any ships, it will now still retreat as it would have to do so at the turn-limit anyways.

2025.03.08 (BR)
- Fixed a crash when the transport button was drawn for a non existing colony.
- Restored former look of tech bubble.
- Fixed armed auto scout protecting planet instead of scouting.
- New auto-attack option to select relation level of target empires.
- Design UI: changed some text by icons:
  - Auto-scout = Eye
  - Auto-Attack = Target
  - Auto-Colonize = Specie's city
  - Alt-Scroll on auto buttons to change the governor common auto-count value.
- New auto-scout option to tell armed scout to guard uncolonized planet.
- Finer Auto-Scout Eye rendering.
- Completed help for new Alt-Scroll in Design UI

2025.03.06 (BR)
- added Help for new auto fleet sending features.
- Fixed smooth Min/Max being confused by both terraforming and soil improvement when capturing a colony.

2025.03.05 (BR)
- Fixed WarpSpeed not showing the fastest option.
- Added help on Right-Click-Rally.

2025.03.04 (Frank Zago)
- French translation fixes and improvement.

2025.03.04 (BR)
- New option for auto-scout, auto-colonize and auto-Attack:
  - Each design can be given its own number of ships to be sent.
    - Scroll over the button to change the value.
    - Middle click to assign the governor common value.
    - Right click to toggle the governor automation.
  - The "auto" states are displayed on the design slots.
  - Option to select the number of design to send at once.

2025.03.03 (BR)
- Fixed "Restricted Environment" Guide description.
- Tech Bubble - show progress:
  - in tech panel too.
  - filled when % is shown.

2025.03.02 (BR)
- Moved to java 17

2025.03.01 (BR)
- Fixed Bitmap Galaxy "Guide" text, that was too wide to be displayed.

2025.02.28 (BR)
- Minor improvement to the appearance of Tech bubbles.

2025.02.27 (BR)
- Improved the appearance of Tech bubbles.

2025.02.25 (BR)
- The "fine tuning" options are now available from the "original" governor panel.
- Improved "Obedient Governor" response to "Develop colonies as quickly as possible".
  - For planets and species with reduced growth, there is an option to boost natural growth to match normal growth.
  - New option to set a minimal growth, as the natural growth can be very low once the planet is almost full.
  - New option to force "Develop colonies as quickly as possible" until the colony has reached a minimum industrial level. (This way you can predefine the production when colonizing a rich planet... and production will not be started too early)
  - Similarly, new option to define when missile bases should be built. By default, they are only built after all factories are built... But in case of war, or a neighbor who is a bit too nosy, it may be interesting to build them earlier.
- "Float" option will no more have cumulative rounding errors.

2025.02.21 (BR)
- Extended "Default Design" feature: New default will be applied to shipyards if "Shift" is down.
- Fixed crash when loading a game without default design.
- "Colonies Building:" values will be updated after a new "Default Design" is asked to swap shipyard production.

2025.02.20 (BR)
- Added default design icon in Empire Military panel.
- Fixed a rare crash occurring when a flight path is changed while it is displayed.
  - The path list was changed during a for loop.
- Fixed some shifted ship range area.

2025.02.19 (BR)
- Added default design icon in Colonies panel.
- Fixed Rally not always rallying.

2025.02.18 (BR)
- Fixed some dialogue error.
- Fixed the "Skip Tech Report" button size and text.
- Added a unification notice after accepting or rejecting the vote, as sharing knowledge across empires can take a long time for very large galaxies.
  - Added more progressive notice.
- Fixed Auto Ship Design not loading user request.
- Fixed Obedient Governor building stargates too early.
- Fixed Ship Design Size, Power and cost values sometime overlapping with Huge hulls.
  - Values greater than 1000 will not display decimals.
- Removed unused classes
  - And changing the file serialization will break backward compatibility anyway.

2025.02.16 (BR)
- Fixed issue with multi-shot beam weapons. They will now follow MoO1 rules and fire all their shots on the same stack.

2025.02.14 (BR)
- NewShipTemplate: New abstract class to unify them all.
  - Config file related constants are now unique.
  - Auto Design method calls are now common.
  - Enum DesignType has been extended for UI needs.
- DesignUI new features:
  - Unified auto Ship design methods.
  - More auto Ship design.
  - Call for a new auto Ship design Options Panel.
    - Alt-A : Auto build.
    - Alt-B : Auto build Bomber ship.
    - Alt-E : Auto build Scout ship (Explorer).
    - Alt-F : Auto build Fighter ship.
    - Alt-G : Auto build Beam ship (Gun).
    - Alt-H : Auto build Hybrid ship (Bomb + Beam + Missile).
    - Alt-I : Auto build Iterceptor ship (Best manoeuver Hybrid with minimal bomb).
    - Alt-M : Auto build Missile ship.
    - Alt-P : Auto build Colony (Pioneer).
    - Shift-Alt "" : to also select the best design size.
  - Shift-Auto will also select the best design size.
  - Updated Help pop-up.

2025.02.07 (BR)
- Fixed rounding error preventing refit when big colonies were auto sending small troops.  (Governor and smart tools)

2025.02.01 (BR)
- Fleet Deployment Panel: Key press to select ships based on their speed.
  - Only ships with a warp speed >= of the Pressed Key will be selected.

2025.02.01 (Xilmi)
- Fixed several issues that lead to Sakkra- and Bulrathi-AI not Transport-rushing other empires in the early-game when they should
  - Population currently flying around in transports is now considered when evaluating the aggressiveness of Bulrathi- or Sakkra-like empires.
  - Invasions are now considered for all enemy-empires and not only the ones that we are already at war with.
  - For the calculation of an empires' power-level the population that is currently flying around in transports is now taken into consideration too.
- Fixed player AI controlled not sending troops without Governor on.

2025.01.30 (BR)
- Updated Option to swap player on load.
  - No more stored in "remnant.cfg".
  - Stored in game, swapped player will then reload swapped.
  - Ironman mode will not be able to swap.
  - Can be swapped from inside the game.
    - In Debug Panel (All empire available).
    - In Empire panel "Ctrl-Shift-Right Click" on the color circle.
  - Game that had the player swapped are tagged. (Mandatory info when debugging)
    - The tag is displayed on the console on load (the current player id too, if not 0)
  - Governor Button Icon will be updated.

2025.01.29 (BR)
- Option to swap player on load.
  - Fixed crash when selecting extinct empires.
  - Empires will be listed on the console.
  - Empires will be listed on the Guide.
  - Also swap on "Continue"
- Fixed wrong call to fleet design.
  - Made the AI and events use the dedicated call: fleet.design(i)
- Fixed Restart not using the turn 1 System values when available.
- Start and restart will reinitialise Empire.PLAYER_ID modified by the swap player options.

2025.01.28 (Xilmi)
- Fixed an issue that could cause the combat-AI to just run away from enemy ships instead of attacking them.

2025.01.28 (BR)
- Changed "Bare Hand" to "Assault Riffle"
- Fixed Obedient Governor not following the "build stargates" options
  - Default design can be set by the player, and will be selected after the stargates are built.
- New ALPHA OPTION to swap player on load.

2025.01.27 (BR)
- Changed "Leather Suits" to "Suits"
- Fixed Restart with companion worlds misplacement bug.

2025.01.25 (BR)
- Fixed Rallied fleets not always being forwarded.
- Research bubbles have more contrasted colors.
- New debug tools to track star systems by name.
- Outgoing transport are now displayed in the System view panel.

2025.01.22 (BR)
- Added a warning in the colonisation popup when the planet is still plagued (Just destroyed), suggesting to wait one year before colonising.
  - Will Force the popup even in auto-colonisation mode.

2025.01.21 (BR)
- Max Bases don't loop anymore.
  - Right-click will set the max to the current value.
- Updated the fix of null pointer exception in allocate spending notification. The value should not be null anymore.
- Fixed duplicate in Rules panel.
- Load file panel date column will display files years when the display is extended.
- Fixed text clipping in options panel.
- Technology bubble now display both current and expected state of research.

2025.01.20 (Frank Zago)
- French translation fixes and improvement.

2025.01.20 (BR)
- Fixed null pointer exception in allocate spending notification.
  - It's still unclear why the pointer is null... I added a test to prevent the crash.

2025.01.19 (BR)
- New options to customize what is displayed on the galaxy preview.
  - Orion On/Off
  - Player On/Off
  - Empires On/Off

2025.01.18 (BR)
- Galaxy Text shaped: New multi-line option with custom line spacing.
- All selection popup are slightly shifted to the left to not mask the galaxy preview.

2025.01.15 (BR)
-  New option: The ship design slot will memorize the last ship design name instead of getting a new one from the species ship name list, also keep the name of a copied design.

2025.01.14 (BR)
- Fixed some Galaxy text getting out of the field.
- Removed some excess click sound on "Replay last turn".
- Fixed "Recent" in backup folder crashing on load.
- Removed duplicates "Hostile Terraforming" and "Colonizing" from Rules options panel.
- "victim" is no more mandatory in label species tag redirection.

2025.01.10 (BR)
- New governor "advanced options":
  - to disable the "Pop/Factory ROI limit" after the empire has grown pas a limit. (Sending transport is then more efficient.)
  - to display production in green when "Pop/Factory ROI limit" has been reached.
  - to set auto-colonization planet distance vs value weighting.

2025.01.09 (BR)
- Fixed potential double instance of governor panel. (made static)
- Governor buttons are now available on Colony panel - Multiple selection.

2025.01.08 (BR)
- The default value of "Ship build limit 'Take' percentage", for new colonies, can be set in Settings -> Governor Mandate -> Fine Tuning.

2025.01.07 (BR)
- Colony panel: Spending priority can be set on multi selection.

2025.01.07 (Frank Zago)
- French translation fixes.

2025.01.06 (BR)
- Improved mouse Alt key management.
- Colony panel: Ship build limit "Take" percentage can be adjusted on multi selection.

2025.01.05 (Xilmi)
- Fixed missiles hitting retreated targets
  - Fixed a bug which caused missiles still hitting targets that have already retreated in auto- or smart-resolve.
- Speed-requirement for missiles in ship-designs reduced
  - When considering whether to use missiles for their ship-designs the AI now has a lower speed-requirement for the missiles based on the enemie's designs speeds.
  - The distance-advantage of repulsors is split above the two turns the missile will travel instead being considered twice.
  - It is also taken into consideration that the missile only needs to get into 0.7 range instead of having to catch up to the target's center.

2025.01.05 (BR)
- Fixed JRE number in the window.xml assembly file
- New Governor option to tell the rich colonies to build up their reserve.

2025.01.04 (BR)
- Fixed the bug of negative ship value in fleet.
  - The origin of the bug is still unknown, but the num array is now private and the access methods check the validity of the values.
- Fixed exploit that can be used to boost research with poor/ultra-poor colonies.

2025.01.03 (BR)
- Fixed invisible ship in combat bug.
  - When the fleet has a design with negative value, partial retreat could trigger this bug.

2025.01.03 (Xilmi)
- Fixed an issue that caused the AI not to attack with player-designed ships when handing control over to AI in an ongoing playthrough.
  - The scoring for what colonies to attack no longer takes the value-ratio of population to missile-bases into account. This change means you can no longer simply build a missile-base to force the AI to ignore the closest colonies.

2025.01.02 (BR)
- Transport path from system to system will now be displayed for Governor sent troops.

2025.01.01 (BR)
- Fixed initial tech tree alignment when free tech are shown.
- Fixed Design UI possible text overlap in foreign languages.
- Production per Worker (Factory) is displayed when Shift is down (instead of Production - Net (Gross))
- Help Update.
- Fixed possible "Error saving: recent.rotp" Bug.
- Fixed potential issue in future update (missing serialVersionUID)
- Added "serialVersionUID" to all serialisable class, even if not saved, as some may be include in a save game later... That was the case for the random generator
- French translation improvement.

2024.12.30 (BR)
- Governor new advanced options to set when terraforming should be started.
- Governor new advanced options to set what to do with funding.
- Governor new advanced options to set when to grow vs when to build factories.
- Fixed Comet event not being set as the last aggressor.

2024.12.22 (BR)
- Fixed obedient governor not always activated by requests.

2024.12.21 (BR)
- Obedient governor finalisation and documentation.
- Updated to Java 11.
- Updated Zip files to JRE23.
- Improved key state management to get the real Alt key state with mouse events.
- Splitted InputEventUtil from Base.
- When Alt is down, population display is replaced by workers display.
- Changed Governor tooltip dismiss delay to 10 seconds

2024.12.18 (BR)
- Updated Help for "block governor from sending transport".
- Groundwork for more governor customisation
- Updated Zip files to JRE21

2024.12.16 (BR)
- Eco growth is now displayed with one decimal.
- Obedient Governor improvement:
  - Will follow the request "Develop colonies as quickly as possible".
  - Eco growth is no more rounded, for a more precise adjustment.
  - Mandatory growth while bellow 50% filled.
  - Keep a minimal growth of 2pop/years.
  - New prioritization sequence:
    - Defense if more than minimal base, and defense is tagged.
    - Ship if build ship limit is given.
    - Terraform, grow and update the colony factories.
    - Tagged fields.
    - Defenses and research.
- New option to block governor from sending transport from a colony.
  - Ctrl-Click on "Send Transports" Button.
- Added Missing Tundra tech Flag
- New Square grid available with alt-W

2024.12.12 (BR)
- French translation improvement.
- Added new sub panels for galaxy setup.
- Governor actions will update the technology icons on the left side.
- Wider central space on two column option panels.
- Improved automatic connection of lines on help panels.

2024.12.09 (BR)
- Fixed Rallied fleet not always being sent.

2024.12.08 (BR)
- Added missing headers in the Options Panels.
- Added new sub panels for galaxy setup.
- New Options Panels are now the standard panels.

2024.12.07 (BR)
- By default, Rallied Fleet will now join the combat. And the option is saved in "Remnant.cfg"
- New Governor option: "Follow Colony Request"... This will put in place sort of an obedient junior governor. He'll first respond to your request, then do his best to minimize micromanagement, like his big brother... If a "Ship Build Limit" is set, it will be built first. If you lock ship allocations: He won't change them. He'll also follow the priority indicated in blue (Ctrl-Click on the text on the left).
- Fixed occasional null destination Id after fight with transit rally alone.
- Resize long text in compact menu.
- The option Rally combat loss is now saved in "Remnant.cfg"
- Fixed rally possibly being forwarded to a lost colony after a battle.

2024.12.06 (Xilmi)
- Colony Ships in wars
  - Reverted a previous change that prevented the AI from building colony-ships when it had fewer military than their enemies.
  - Rationale: While those colony ships seem like a waste of resources, the wars are not so much about direct fights anyways. What is important is being able to reach the enemies' colonies. So a small but constant flow of colonizers can be necessary to get access deeper into the enemies' territory.

2024.12.05 (BR)
- Fixed Governor auto-Transport inverted.
- Left smart-click on ship without "Build Limit" will now allocate max available BC. 

2024.12.04 (BR)
- Added Headers in new sub-panel.
- Fixed Galaxy "Loose limit" on galaxy with void, and Fractal galaxy.

2024.12.04 (Frank Zago)
- French translation fixes.

2024.12.03 (BR)
- Added Window size percentage when hovering Shrink/Expand
- New Configuration panels alignment option.
- Distinct icons when sub panels have additional paramenters.
- French language translation fixes.
- The Guide will now list the content of a sub-panel.

2024.12.01 (BR)
- Moved AI options text to the label file.
- New game will ignore previous state of "Visible Ships" and will always start with all ships visible.
- Fixed masked yellow borders on left icon bar display bubbles.

2024.11.30 (BR)
- Fixed "half" selected fleets Bug. This could result in a fleet being unintentionally sent to the planet you clicked on.
  - Selecting an orbiting fleet, followed by selecting its star system will show an unselected fleet, but the fleet management (the fleet panel on the right) will still identify it as selected.
  - Then, when hovering over another orbiting fleet, the buttons on the fleet panel will be incorrect.
  - Then, hovering over the planet will incorrectly activate the fleet sending information.
  - And finally clicking on the star system will send the last selected fleet to it.

2024.11.29 (Frank Zago)
- French translations and fixes.

2024.11.29 (BR)
- Completed the French translation of labels.txt and techs.txt
- Fixed wrongly given Orion Tech (from previous release).
- Fixed null pointer exception in rally.
- Fixed the combat result diplay factories number when a colony is bio destroyed.
  - Fixed the fix!
- Systems are scouted before the player is asked to bombard them. (Fixed)
- Fixed a rare bug where an empire could be placed outside the bounds given by galaxy shapes.

2024.11.28 (BR)
- New French translations
- Fixed crash when sending troops to an abandoned colonies.
- Systems are scouted before the player is asked to bombard them.

2024.11.27 (BR)
- New French translations

2024.11.26 (BR)
- More info on galaxy side icons
- New French translations

2024.11.25 (BR)
- New french translation.
- Invasion troop limitation can now be unbalanced AI vs Player.
- Fixed Crystal attack bug crashing the game.

2024.11.24 (BR)
- Transport troop equipment is now displayed on the right side panel.
- Empire Diplomacy panel: Asterisk is added when "A new trade" is available in the audience menu. (Trade*)
- New option to limit the size of invasion troops that can land.
  - Fixed size or proportional to the planet size.
- The Options panel has been split into a Rules panel and a Settings panel.
  - Two new icons to call them are added to the galaxy map.
  - Former Option panel still available inside the Rules panel
  - Former Option panel still respond to "O"

2024.11.23 (BR)
- Unclean Colony Icon gives more choice.
- Fixed Smart spending not building enough factories.
- The mouse event is now propagated up to the sprites.

2024.11.23 (Xilmi)
- Make AI aware of amount of capturable techs.
  - This should prevent the AI from going insane with invasions trying to capture techs when tech-capturing is disabled.

2024.11.22 (BR)
- New icon to inform about the presence of unclean colonies, and provide a way to clean them all.

2024.11.21 (BR)
- New option for the Smart spending tools to maintain a balance between industry and ecology to maximize efficiency, this by matching the number of factories to the number of workers. When a robotic upgrade is available, the growth/factory balance will continue until the colony is fully populated, at which point the factories will be upgraded.
  - When selected, the Governor will also use it.
  - Smart Spending "Refit" version will also take into account the incoming population.

2024.11.20 (BR)
- Groundwork to split "InGameOption" to "Game Rules" and "User Preferences".
- Mass Transport:
  - Population amount can now be adjusted if you select again the same target.
  - Other GUI will no more be affected by wild change in this panel.

2024.11.19 (Frank Zago)
- French translations and fixes.

2024.11.19 (BR)
- Precursor Relic event will be logged in the improved star system.
- Restart: Fixed possible bug when neighborhood size has been changed.

2024.11.18 (BR)
- Custom Species:
  - New buttons to get/push Random parameters from / to Setup Alien Randomisation.
  - Tuned the Grow value.
- Groundwork to split "InGameOption" to "Game Rules" and "User Preferences".
- Fixed potential crash on "New Game".
- Fixed mismatch between Flags and system right panel view.

2024.11.17 (BR)
- Groundwork to split "InGameOption" to "Game Rules" and "User Preferences".
- Chain Rally: Ctrl-Click will forward rally instead of redirect.
- Custom Species: Added Help text to the random settings and lowered default Max/Min.

2024.11.16 (BR)
- New option for in transit rallied fleet to join a battle.
- New option to split the loss between planetary guard and in transit rallied fleet.
- Governor will wait for an empire to be in economical range before setting spy allocations.
- Some guide text fix. 

2024.11.14 (BR)
- Planetary spending
  - Restored the old redistribution on the "smooth max"
  - Added a new redistribution that balance Industry and Ecology (Shift-Ctrl-Click)

2024.11.13 (BR)
- Ship set selection will uses the translated names.
- Fixed Shipset selection not updating.
- Fixed wrong invalid input sound when using the 1/2/3/4/5 keys to adjust planetary spending.

2024.11.12 (BR)
- Ship set selection:
  - Fixed Custom Species prefered shipset pop up clearing the fields.
  - "Displayed species" & "Original" are no more hard coded"
  - Changing Custom Species checkbox will update the shipset.
  - Changed "Original" to "Default"

2024.11.11 (BR)
- The Galaxy Map tech bar now updates more regularly.
- Empire status values refresh when entering the panel.
- New Empire status help on buttons.
- Fixed Design UI "Space available" color.
- Fixed "A Few More Turns" not always resetting.
  - Once enabled, a red dot will appear above the spy icon.
    - Hovering over it will show the win/loss status.
    - Clicking on it will deactivate it and the "Game Over" panel will be displayed on the next turn.

2024.11.10 (BR)
- Fixed Bad custom species initialisation that could generate an empty "RACE_HUMAN.race" file.
- Added Empire Status View mode to the list of saved parameters.

2024.11.09 (Frank Zago)
- French translations and fixes.

2024.11.09 (BR)
- Research can also be prioritised. (Ctrl click on "Tech" left label of spending pane)
- Fixed Ship Target Requirement returning max value when no target has been given.
- Restored current ship spending to be equivalent as ship prioritization.

2024.11.08 (BR)
- Groundwork to split "InGameOption" to "Game Rules" and "User Preferences"
- Fixed a rare issue where the map boundary would shift after new scouted stars popup.
- Fixed stars scouted during colonisation not always showing up immediately.

2024.11.07 (Frank Zago)
- French translations and fixes.

2024.11.06 (BR)
- Options panels dynamic size.
  - Will follow the option requested size.
  - Header spacer are 50% of line size.
  - New line spacer, 25% of line size.

2024.11.05 (BR)
- Options panel reorganisation.
  - Options lists are separated from options declarations.
  - Options lists have a central management.
- Set max value for Bombing Limit to 300.
- Swapped "Ship Refund" and "Refund factor" position.

2024.11.05 (Frank Zago)
- French translations and fixes.

2024.11.03 (BR)
- Fixed Planet Invasion title not updating at the end of the fight.
- Added "Alt-L" language refresh feature to most little panel without access to "Help".

2024.11.02 (BR)
- Fixed "!!! To Replay Last Turn !!!.rotp" file being saved too often.
- Fixed [player_xxx] being translated to [alien_xxx] in label.txt
- Fixed wrong warning from the previous fix "!!! To Replay Last Turn !!!.rotp"
- New Icon to identify links to sub panels.

2024.11.01 (Xilmi)
- Confidence-bonus is now applied during path-finding so that ships that are confident enough to retreat but are too afraid of moving anywhere near their enemies will no longer just hide in a corner.
  - Confidence-bonus is no longer applied for the check whether the whole stack will be oneshot.

2024.11.01 (BR)
- New Max Techs capture option when invading a colony, which is independent of the tech stealing option.
  - If technology theft was previously prohibited, then maximum number of technologies captured = 0.
- Loop thru Idle fleets: "Shift-" = Auto but still idle.
- Help pop-up: Line spacing will follow the font size.
- DesignUI font size optimisation.

2024.10.31 (BR)
- Fixed some compilation warnings.
- Replaced the Dialogue font set in languages ​​that required a more complete font set.
- Removed the "are you sure" popup when you scrap an unused ship design.

2024.10.31 (Frank Zago)
- French translations and fixes.

2024.10.30 (BR)
- Fixed all Combat result panels appearing before Combat animations end.
- Restore the ambassador In case of accepting alliance after accepting a war!? (On the same turn...)
- The Guide now display the Min and Max values.

2024.10.28 (BR)
- Added tools for Multi Language on the Governor Panel.
- New option to boost the Ship space.
- Governor Panel Translated to French.

2024.10.27 (Frank Zago)
- French translations and fixes.

2024.10.27 (BR)
- Fixed colony view not refreshed when using F5~F8 + mouse hover.

2024.10.26 (BR)
- New option to check for updates and get a link to a newer version.
- Renamed auto transport method to be less confusing.
- Improved auto transport Help text.
- The guide formatting texts can now be translated. (added in label.txt)

2024.10.25 (BR)
- Fixed Governor Auto-Transport: "Population automatically transported from colonies at max production capacity" and "Let AI handle population transportation" functionalities were swapped!

2024.10.23 (BR)
- French translations fixes.
- Added some documentation in label.txt file.

2024.10.22 (Frank Zago)
- French translations and fixes.

2024.10.22 (BR)
- New option to increase the with of load/save panel (for those who use long file names)
- Made boolean options more compatible with language translation.

2024.10.21 (BR)
- Fixed missing governor refresh after transferring funds.
- "Tax only fully developed colonies":
  - The "fully developed colonies" definition has an option to allow some missing population (Governor small transport), and some missing factories (spy actions).
  - Made the option available in the Colonies panel.

2024.10.20 (Frank Zago)
- French translations fixes.

2024.10.20 (BR)
- Captured Alien Factory Display
  - have now their dedicated label.
  - are displayed on multi-lines.
- Dynamic Governor buttons resising.
  - The font size are uniformized.
  - Updated Colony panel colors.
- Colony Panel multiple selection, changing the common flag (The one under the planet):
  - All the selected colony will have the flag selected (with Shift/Ctrl) set to the color displayed on the common flag.

2024.10.19 (Frank Zago)
- Plenty of French translations (New and fixes)

2024.10.19 (BR)
- "Governor Toggle" button and its "Option" button now match the interface standard.
- Fixed combat results displaying "RETREATED" instead of "DESTROYED" when 0 ships were remaining.
- Fixed big Symmetric Galaxies... Not being Symmetric.
- In case of Greek characters, dialog Font will be replaced by "plainFont" instead of "narrowFont".
- The dialog font has been replaced, for the French language, by a font that includes accented letters.
- The Governor Button Icon now updates when starting a new game.

2024.10.18 (BR)
- Fixed some crashes occurring when interrupting massive ground attacks.
- "Governor Toggle" and "Governor Options" are now true buttons
- Adjusted some help bubbles location, and improved some french translations.
- Fixed Governor being toggled while clicking outside of the button.
- Replaced Governor button color by icons.

2024.10.17 (BR)
- Fixed a potential crash in ground combat animation.
  - The Transport descending or opening frame were missing!?... The missing animation will be skipped instead of a game crash!

2024.10.16 (BR)
- Empire Panel: Removed tab limitation for "A", "D" , and "S" key actions.
- Fixed some Help bubble size and content.
  - Fixed some French help translations.
- Fixed Greek characters not being displayed in GNN announces. (French only)
  - Changed the dialogue font, as the original one don't includes Greek set.
  - !This was not a bug, just a no-feature, as no system includes Greek character!
  --> Restored Original font. It will only be replaced when the original GNN font will not be able to display the system name.

2024.10.15 (BR)
- Fixed Governor not upgrading planet for Silicoids.
- Ship building can now be prioritized. (For Governor).
- Improved Empire Hotkey description.
- "Free" of tech panel is now translatable.

2024.10.14 (Frank Zago)
- More French translations (New and fixes)

2024.10.14 (BR)
- More French translations.
- Fixed Governor not upgrading planet for Silicoids.

2024.10.13 (BR)
- Shortened some of the French translations + minor fixes.
- Auto conversion of dialogue keywords for untranslated texts.
  - All Languages
- Secured Base.drawBackgroundStars after a crash report. One star was outside the allowed window!? It was probably due to a processor glitch as this method is constantly called... But better safe than sorry.

2024.10.13 (Frank Zago)
- More French translations (New and fixes)

2024.10.12 (BR)
- Fixed Research bubble not always being up to date.
- Fixed Advisor Messages not always fitting inside the box. 

2024.10.11 (BR)
- Fixed All race name being the same when "Base Species Nominal Names" option was set.

2024.10.10 (BR)
- More French translations (New and fixes)
- Added option for Custom base species nominal in French too.
- Added Warning for "Continue on defeat": Reloading a game with a dead player will crash the game. 

2024.10.09 (Frank Zago)
- More French translations (New and fixes)

2024.10.09 (BR)
- Fixed some "Debug mode" Null pointer exception bugs
- More French translations (New and fixes)
- Attempting to fix mysterious warning in debug mode
- Custom base species nominal name option is now reserved for English language use only.
  - As other languages may use different or more keywords.

2024.10.08 (BR & Frank Zago)
- More French translations (New and fixes)

2024.10.07 (BR)
- Many UI text size fix for foreign language (now dynamic text size)
- Language specific text position adjustment.
- Global text size shrink for some languages.

2024.10.06  (Frank Zago)
- More French translations and fixes.

2024.10.06 (BR)
- Fixed some text spreading outside buttons. (dynamic size)
- Ship design: fixed bad looking french text.
- Fixed some bad french translations.

2024.10.05  (Frank Zago)
- More French translations and fixes.

2024.10.05 (BR)
- Randomized Message: Fixed dual language messages.
- French translation of some mod text to avoid empty boxes...
- Fine tuned Species setup menu for some french text display.
- Fixed some french text to fit inside their button...
- Forced some neighboor buttons to have the same text size. 

2024.10.04
- Fixed several dialog files containing orphaned keywords and orphaned definitions because they were accidentally split across multiple lines. (BR)
- Update French language (Frank Zago)
- Plenty of language text files fixes (Frank Zago)

2024.10.02 (BR)
- Fixed plenty of keywords that should not have been translated into foreign languages.

2024.10.01
- Update French language (Frank Zago)
- Tech Panel: New complementary tech info available. (BR)

2024.09.30 (BR)
- Custom Council percentage: The anounce and conclusion messages will now follow the requirement.

2024.09.29 (Frank Zago)
- Fixed incorrect variable names in language files.

2024.09.24 (BR)
- Fixed a color setting bug. Sometimes when trying to change the color of an empire, the player's empire color would be changed instead! This could happen after an empire was eliminated.

2024.09.23 (BR)
- New option to mute diplomats from spying warnings.
- Tech panel: About half the new complementary tech info is now available.

2024.09.20 (BR)
- Added 3 missing dialogues to the six additional species.

2024.09.17 (BR)
- Fixed auto-design of ships allowing both "Auto-Repair" and "Advanced Damage Control". This is useless, as only the best repair percentage is used.
- Tech Panel: Show/Hide free tech. Press "A" for All, or "F" for Free.
- Tech Panel: New complementary tech info available. Right click on tech, or press "I" for Info, "H" for Hints, or "G" for Guide. In progress.

2024.09.10 (BR)
- Added a Dark Green flag to differentiate Fertile planets from Gaia planets, and Jungle planets from Terran planets.

2024.09.09 (BR)
- New Auto-Flag option for stars in nebula.
- Purple flags are now more distinct from blue ones.

2024.09.07 (BR)
- Fixed Rich asteroid occurrence.
- Fixed MoO1 Orion Guardian not giving Death Ray.

2024.09.06 (BR)
- Fixed Monster events deletion not alway removing the warning on the targeted planet.
- Fixed some monster leveling.
- Fixed erroneous Game Over title.

2024.09.04 (BR)
- Fixed non-unique monsters not resetting their announcements.

2024.09.02 (BR)
- AIs have been changed to evaluate monster power from their design, this using standard fleet power evaluation tools.
- The default ship designs may not appeal to experienced players. To avoid the hassle of deleting them, you can now choose to disable their initialization. Only scout ships and colony ships will be enabled.

2024.08.31 (BR)
- Fixed Symmetric galaxy generation.
- Fixed some Memory "leak".
  - Several older session objects could be kept "prisoner" in some GUI variables, this until these variable were reused by the current session.
  - Some Empire references are replaced by their ID
  - Some object are set o "null" when leaving and entering a game.

2024.08.30 (BR)
- Selected default value are now displayed in the Guide and in the description box.
- Fixed Main Setting UI background.

2024.08.28 (BR)
- Fixed some monster path glitches.

2024.08.26 (BR)
- After first council, the last vote will be shown in the Empire-Diplomacy panel.
- When hovered over, Space Monsters are displayed on the right panel.
  - Pressing "H" will then display their specs.
- Space Monsters can be replaced by their MoO1 equivalent.
- All Space monsters now have a design, and extends ShipFleet.
  - Their combat stack extends CombatStackShip.
  - New "Fake" tech to describe their special abilities.
    - They are still fully controlled by their AI-Captain and their combat stack.
  - More than 3 special weapons can be given to the Space Monsters (5 for the Amoeba)

2024.08.10 (BR)
- Fixed missing beam Animations

2024.08.10 (Xilmi)
- Instead of a static 100% score-bonus for being able to kill at least one ship in an enemy-stack, the score is now divided by the hitpoints of the first ship of the stack if not at least one ship can be killed.
This shall help prevent the AI from shooting at big tanky ships that will just retreat once their health drops too far instead of attempting to secure kills on smaller ships.

2024.08.05 (BR)
- Galaxy Map, fleet relocation: press "Alt" to get info on the hovered star or ship.

2024.08.04 (BR)
- Ship Combat Pop-Up: press "H" to get more fleet Info
- Galaxy Map: Press "H" to get more Info on selected/hovered fleet.

2024.08.03 (BR)
- Ship Combat Pop-Up: more info.
- Ship Combat Pop-Up: display incoming monster icon.
- Planet Info: Fixed event text for concurent monsters options.

2024.08.02 (BR)
- Replaced ship combat War war button by Empire Flags.

2024.08.01 (BR)
- Added Help to History View.
- New button to declare war before ship combat.

2024.07.31 (BR)
- Added help to the colony view.
- Added all options related to Ship combat in the combat option panel.
- New option to define the "Low" and "High" asteroid density, and the probability for a planet to get them.

2024.07.30 (BR)
- For trackpad user: Music and soud level can now be adjusted with right-click / Shift-right-click.
- Fixed disabling untested new feature.
- Ship Combat:
  - New option to set MoO1 like astrroids distribution.
  - New option to prevent asteroids from disapearing.
  - New option to place Ships and planet in their MoO1 location.
  - New option for asteroids to impact on weapons. (As in MoO1)

2024.07.29 (BR)
- Added Gaia homeworld option.
- Fixed sound and music toggling bug.
- Fixed Orion Guardian new missile graphic bug.
- Smart/Smooth Min/Max optimization.
  - Freed up BC will now be smartly redistributed, priorizing colony orders. (The ones you can gives after a Technology update, displayed in blue)

2024.07.28 (BR)
- The option to continue after winning a game is renamed "A few more turns...", and will no more be propagated to the next game.

2024.07.27 (BR)
- Diversification of galaxy size denominations, following Xilmi's suggested list.

2024.07.26 (BR)
- Planet View replaced stargate image by one found in RotP image
- Missile shipset picks the best ship design of each species.

2024.07.24 (BR)
- Planet View:
  - added stargate.
  - added ships
- Missiles: New option to have their graphics based on shipset.

2024.07.22 (BR)
- Planet View:
  - Improved People an missiles icons.
  - Press "Z" toggle landscape view only.

2024.07.20 (BR)
- Fixed home worlds the Orion Artifacts giving Orion council bonus.
- MoO1 "default option" will memorize random generator seed.
- Right-Click on planet (above spending panel), will bring the planet view. (Still under construction)

2024.07.17 (BR)
- Governor panel: More tooltips, and they follow the color theme.

2024.07.15 (BR)
- Governor panel Numeric fields: Arrows are now visible.

2024.07.14 (BR)
- Added "Boost Planet Early" option to governor panel.
- Spell Check labels.txt + improvements

2024.07.09 (BR)
- Added possibilities to "Tech Trade Limitation" to also limit technology aid.

2024.07.08 (Cybersol)
- Display refit+needed/over in industry spending slider plus swap to maxRobotControls

2024.07.04 (BR)
- Fixed a small bug preventing you from selecting your first opponent.
- New Governor option to promote atmosphere and soil enrichment, as well as planet terraforming.
  - Could be used before a council, to boost your vote power.
  - Currently only available in the compact sub panel.

2024.07.03 (BR)
- Spending Panel: added "Refresh" activated by "Ctrl-Click" using the "Next-Turn" logic.
- "Shift-Ctrl-Click" will smart set all unlocked spending.
- Improved the help description.
- New help tools.

2024.07.02 (BR)
- Fixed factory estimation error.
- Factory estimation will show refit requirement.
- Added min factory requirement for next turn growth.
- Added help for "smart-max".
- HelpUI:
  - Added option 0 lines to auto set their number.
  - added option negative y to set the bottom of the box.
- Added Help for Colony order Toggle.
- Both soft and hard smart-Min/Max are now available. Hard-smart respond to the Shift key.

2024.07.01 (BR)
- Safer, quicker and less memory consuming list for option management.

2024.06.30 (BR)
- Added Shape selection on "Tune Galaxy" panel
- Soil enrichment and atmospheric terraforming show their impact on planet size (+)

2024.06.29 (BR)
- The guide now follow the color theme.
- updated Hotkey help

2024.06.28 (BR)
- Galaxy setup Panel:
  - Removed the 6 buttons option, as their contents was no longer updated...
  - Added the Tune Galaxy button, which opens a new settings panel on the side of the galaxy map, allowing you to see the effects of changes.

2024.06.26 (BR)
- Following a suggestion from Roland Johansoen: Renamed "Pregame" to "Setup" and "In-Game" to "Options" and updated guide and help texts consequently.
- Switched the default random generator to a better one. (Java has two)
- Fixed Star density list not always following as dependencies.

2024.06.25 (BR)
- Fixed possible crash when loading an old game.

2024.06.24 (BR)
- New option to select the default values:
  - RotP-Fusion
  - RotP-Original
  - MoO1
- Created option link for
  - Neighboor circles size
  - Minimum Number of star per circle
  - Minimum Number of habitable planet per circle
  - Star density
  - Number of star per empire
  - Galaxy size
- Option to allow nearby stars to be out of the galaxy limits.

2024.06.20 (BR)
- New dynamic limits tools for linked options.
- Adapted the option to set the number of nearby and midrange stars to the new tools.

2024.06.19 (BR)
- Fixed "cold war" Colony ship being afraid of its own weapons...

2024.06.18 (BR)
- New option to set the number of nearby and midrange stars.
  - How many must have habitable planet.
  - The nearby and midrange circle radius.
- The number of star per empire can now be lowered to 1.

2024.06.15 (BR)
- Reduced and stabilized memory consumption.
  - Replaced some "on the fly" method Override by more conventional classes declarations, this because it may confuse Java memory management...
- Little fix for expansionist AI.
- Replaced all "on the fly" method Override.

2024.06.14 (Xilmi)
- Combat-AI now checks the safety of a path towards enemy ships and will avoid moving through the attack-range of enemies that would destroy them.
- Fixed an issue that made the AI consider their own missile-boats as worthless due to a recent change about not being afraid from enemy-missile-boats when they haven't attacked yet.

2024.06.13 (BR)
- Fixed growth expectations display when terraforming and too many incoming transports in few days.

2024.06.11 (Xilmi)
- Building scouts now has a higher priority than building colony-ships.
- Modified frequency and limited amount of scout-production to be more feasible even with a huge amount of unscouted systems around.
- Removed a restriction that prevented the AI from bolstering the population of their fresh colonies during a war.
- AI will stop spamming colony-ships when it sees more enemy combat-ships flying around than it has own combat-ships even when there's huge amounts of uncolonized systems.

2024.06.10 (BR)
- EmpireView: added some allowed direct calls through empires() to avoid this mainly forbidden call.
- Fixed growth expectations display when there are too many incoming transports.
- The display of alien factories is now more explicit.

2024.06.09 (BR)
- VIP Console:
  - Fixed lower / upper case issue.
  - The ship name may contain spaces, upper and lower case letters.
- Military view tab in the colonies screen: "Shield" column display as "Nebula" when the planet is in a nebula.

2024.06.09 (Xilmi)
- Missiles are no longer taken into consideration in the facingOverwhelmingForce-check of the retreat-logic. This prevents stacks from retreating when their opponents would run out of missiles due to firing them at other stacks.

2024.06.08 (BR)
- VIP Console:
  - Added Council management.
  - Graphics mode will be set to low when the VIP console is active.
  - Fixed missing initialization when main window stay hidden.
  - Temporary fix to capitalization issue.
  - Fixed crash when trying to send non player fleet.
  - Fixed crash when trying to include to many designs.

2024.06.08 (Xilmi)
- Fixed an issue where the AI didn't consider that missile-bases stop dealing damage when all population of a planet is killed. This lead to the AI not daring to attack planets with missile-bases when they only had biological weapons.
- When tech-stealing is disabled, the AI will no longer consider using a security-tax.
- Removed the "smart" logic that handles pop-transportation differently based on richness. Tests showed that treating each planet the same in this regard leads to an overall faster empire-growth of 25% for a rich-homeworld-start.

2024.06.07 (Xilmi)
- Implemented AI-confidence-feature.

2024.06.07 (BR)
- New option for "Tax only fully developed colonies", that define what should be completed to be identified as developed!
- VIP Console:
  - Game Over management.
  - Ship construction pop-up interception.
- Added AI confidense options tooling.

2024.06.06 (BR)
- VIP Console: added Sabotage mission management.
- Fixed some spelling errors.
- Fixed factory prediction when transports are sent or incoming.
- Fixed confusing max/average tech status display.

2024.06.04 (BR)
- Renamed Console VIPConsole to avoid confusion with other console. (VIP for Visually Impaired Person)
- VIP Console:
  - Espionage mission management. (Mission, report and framing)
- Fixed old bug where your spy are good enough to frame but have no one to frame... You framed your-self!


2024.06.02 (BR)
- Fixed smartmax when reserve are greater than ship cost. Will be set to 1 tick to release the ship.
- VIP Console: Implemented Ship Design

2024.06.01 (BR)
- Fixed wrong factory estimation.
- Ship Design UI: Added Help for Governor buttons.
- Display warning in IDE console when not a Fusion save.

2024.05.29 (BR)
- Ship design: New control key for auto build selection
  - Alt-A : Auto Build best design (Same as the button)
  - Alt-B : Auto Build Bomber
  - Alt-F : Auto Build Fighter
  - Alt-P : Auto Build Colony (Pioneer)
  - Alt-E : Auto Build Scout (Explorer)

2024.05.28 (BR)
- Console tech panel: new option to show only unknown technologies.

2024.05.27 (BR)
- Console:
  - Tech panel management.
  - Select tech pop-up interception.
  - Announce tech pop-up interception.

2024.05.20 (BR)
- Empty string are read and set from remnant.cfg.
- Settings can now force refresh their GUI Panel.
- Settings have a function to tell if the value is valid (mainly for strings), display wrong in red.
- New Option panel to set default Nominal Species Names.

2024.05.16 (BR)
- Load and Save Options Now available on the main Menu with the "CTRL" key modifier.

2024.05.16 (BR)
- Fixed trade report display on Empire events.
- Added Option to auto delete backup files... (Not final; sent to recycle bin)
- Console reorganization...
- Added Help screen on the Main Menu.

2024.05.15 (BR)
- Fixed Spending panel unused factories wrong value when refitting.
- Fixed Spending panel unused factories wrong value when partial pop and partial refit.
- Fixed possible misalignment of notes.
- Added access to explorer window from Main Menu, with "HOME" key (For old computers in full screen mode, alt-Tab don't work if no other windows are opened)

2024.05.14 (BR)
- Empire Intelligence Panel
  - Added Latest reported spy bonuses for related missions.
  - Based on the latest reported technology and security levels.
  - Added distinction between (Likelihood / Impact)
- Console:
  - Intercepted Bombard pop-up.

2024.05.13 (BR)
- Nebulae are shown in preview panel.
- Nebulae follow the wysiwyg rule.
- Empire status bar graph shows Max Tech when absolute value is selected, average otherwise. (As before)
- Empire status line graph shows both max tech and average tech values.
- Spending Panel shows when there is unused factories, and how many are missing.

2024.05.12 (BR)
- Added Last spy report age in contact panel.
- Fixed nebula type wrongly saved globally. Now saved in game file.

2024.05.11 (BR)
- New option for nebulae placement:
  - The location of the nebula now begins by being centered on a random star system.
    - For a more even distribution among galaxy shapes.
    - Galaxies with void will reject nebulae due to an invalid starting point.
    - Nebulae won't be rejected due to not containing stars.
  - Added an option to retry placement of rejected nebulae.
  - Added an option to allow nebulae to extend a little beyond the galaxy.
    - Galaxies with fine shapes will no longer reject all nebulae.
- New option to never let a nebula be too close to an empire's neighborhood.
- New option for improving the planet in the center of the nebulae:
  - None, Less, Normal, More, Always.

2024.05.09 (BR)
- Console:
  - Temporary no council is allowed!
  - Intercepted Ship Combat pop-up

2024.05.08 (BR)
- Console: Empire commands
  - Security taxes
  - Spy spending and orders
  - Audiences with alien empires
- Console: Systems: Transfer funds to colony

2024.05.06 (BR)
- Console: Empire short report
  - preparation for verbose or non verbose mode

2024.05.04 (BR)
- Console: Empire report
  - Military tab: Player and AI
  - Status tab: Player and AI
- Fixed Military panel not properly initialised when reloading a game.

2024.05.03 (BR)
- Console: Empire report
  - Diplomacy tab: Player and AI
  - Intelligence tab: Player and AI

2024.05.02 (BR)
- Console: more empire reports
- Fixed Rally right click:
  - Right clicking the origin system will now correctly cancel the rally.
- Fixed War View showing invisible ship:
  - Fleet with both visible and invisible ship will only show the visible one.

2024.04.29 (BR)
- Updated customized peace treaties names and diplomatic panels.

2024.04.28 (BR)
- Fixed aliens offering Trade treaties while at war.
- New Option to customise peace treaties.
  - Peace: as before.
  - Stop War: Peace Treaty duration = 0 years.
  - Truce: No colonisation when non allied alien fleets are orbiting.

2024.04.26 (BR)
- Console:
  - Error messages will be the last ones to be displayed.
  - Interception of Incoming Diplomatic Messages.
- Developer tool on main panel:
  - Press "R" to Replay last Turn.
  - "Ctrl" will replace "Continue" with "Replay Last Turn"
  - May be useful for non developer too...

2024.04.25 (BR)
- Console catches errors to avoid focus jump.

2024.04.24 (BR)
- IDE only: "ALT-L" in option menu will reload labels.
- Improved some option help text.
- Removed redundant superinterface declaration not well managed by Eclipse IDE help tools.
- Restored Original vanilla "fast speed" as Fastest.

2024.04.23 (BR)
- New option to select the fleet speed to use when building a chain rally through stargate.
 - Fleet: Based on the speed of the ship under construction or the slowest ship in the selected fleet.
 - Min: Based on the speed of the slowest active ship design.
 - Top: Based on the top speed allowed by currently known technologies.
- Fix: Right click on star will look at the selected speed.

2024.04.22 (BR)
- New Option: Chain Rally that choose the quickest way to go to destination.
  - Disabled by default, but can be set in "In Game Option" panel.
  - Can be temporary changed in the "Set Rally Point" panel.
  - Works with the right click on star (Inverted if Shift key is down)
  - Can be used in Mass Rally Panel too.

2024.04.20 (BR)
- Added Preview when hovering "Rally to nearest stargate" buttons
- Distinct Help for Rally panel.

2024.04.19 (BR)
- Added Rally to nearest stargate button in the right panel. (When available)
- Added Rally to nearest stargate button in mass rally panel.

2024.04.18 (BR)
- Fixed war view mode crash when hitting "Tab" Key.

2024.04.17 (BR)
- New "war view" mode:
  - Toggled with "W" Key (Good companion of "F7"/"F8")
  - Auto off when selected planet is not in danger.
  - War view mode show only the fleets targeting the planet in danger.
  - Incoming Fleets are listed in the Right Panel (Scrollable).
- Removed the need need to move the mouse to activate/deactivate "war view" mode!

2024.04.16 (BR)
- New Option: Default Forward Rally.
  - To set the default action when setting up a fleet rally.

2024.04.15 (BR)
- Console improvement:
  - Direct access to governor menu with M2
  - added Planet abandon, send transport and cancel transport

2024.04.14 (BR)
- Added Scrolling in System History pane.
  - Left / Right Click to scroll up / down
  - Mid Click to restore view.
  - scroll to scroll...

2024.04.13 (BR)
- Console improvement:
  - Intercept Scout Report.
  - Intercept Build Colony.
  - Intercept Allocation change popup.
- Fixed Ship Combat when player ship turn may be skipped! this when following another ship destruction!

2024.04.12 (BR)
- Console improvement:
  - added player spending View.
  - added player spending control.
  - minor fleet fixes.
  - added Help text to Fleet and Planet.

2024.04.11 (BR)
- Console Fleet: added deploy (Send) and undeploy (U).

2024.04.09 (BR)
- Fixed Typo: GAME_OVER_DIPLOMATIC_MINOR_WIN -> GAME_OVER_DIPLO_MINOR_WIN
- Restored Choice pop up after Realms Beyond Council, with the only choice to accept the ruling!
- New option to contine after gameover panel!
  - Only if the player is still alive.
  - Not tested extensively... Consider this an alpha feature.
- Fixed "Cannot redirect rallying ship"

2024.04.08 (BR)
- New Option: Max combat turns from 10 to 1000

2024.04.07 (BR)
- Spending Pane ship building:
  - Fixed time estimation not using reserves.
  - Fixed wrong estimation if previous spending was 0.
  - Fixed wrong estimation if previous ECO was too low.
- Transport Panel:
  - Auto-refill can be toggled at the same time as setting a value.
  - Completed Help panel with info about default auto-refill state.
- Fixed Redirect Ship Path Fix: wrongly always allowing redirection.

2024.04.06 (BR)
- Bombard notification: Moved the lock after the skip condition
- Fixed Redirect Ship Path Glitch
- Renamed "GUI at Startup" to "Launch Settings" and added it to Debug Menu

2024.04.06 (Ray)
- Spanish Translation now available.

2024.04.06 (Xilmi)
- Fixed an issue that caused the AI to ignore missiles that were fired by a space-monster.
- Fixed an issue where the AI would not use ships with many bombs but still decent fighting-power to a battle against the orion-guardian.
- Improved the algorithm for the AI to estimate the strength of fleets. Firepower is now considered as much more important than health.

2024.04.05 (BR)
- Fixed Bombard notification not showing when occuring at the same time of a war declaration.
- Hotkey: Alt 1~5 smartmax spendings works on Multi selection too.
- Hotkey: Alt S/D/W/E/R smartmax spendings on Multi selection.

2024.04.05 (Xilmi)
- The AI will no longer retreat stacks that aren't threatened from losing at least one ship.
- Fixed completly wrong estimate for stream-projector-damage used in AI-calculations.
- Fixed stream-projectors not working against space-monsters.
- Added a necessary method for the AI to be able to estimate the damage-output of the orion-guardian.
- Update AIShipCaptain.java: Added further treatment for monsters in AI-combat-outcome-estimates.
- Fleet-commander-improvements
  - For the estimate how many losses will be endured by enemy missile-bases the AI now calculates the amount of turns to move to the planet plus the amount of turns it takes to take the missile-bases out instead of always using a fixed amount of ten turns.
  - Estimating a high amount of losses can reduce the willingness to split the fleet in several smaller ones.
  - The AI will no longer just send a scouting-fleet to a system that has a space-monster but instead a fleet that is believed to beat the monster.

2024.04.04 (BR)
- Fixed Save Notification Text.
- New Hotkey: Alt 1~5 to smartmax spendings.

2024.04.04 (Xilmi)
- Fixed an issue where the AI used two very different stats for the comparison of fleet-strength when calculating the confidence for a successful invasion.
  - It usually would vastly underestimate the enemie's chances to repel the invasion and thus very often invaded when this was too risky of an endeavour.

2024.04.03 (BR)
- Fixed possible crash with random Galaxies.
- New option to set the minimal distance Between Orion and Empires

2024.04.01 (BR)
- New sub panel to customize Artifact and resources probabilities.

2024.03.28 (BR)
- Spending Pane: Fixed wrong ship building time estimation when interrupting stargate build.

2024.03.25 (BR)
- Added a new option in the council setting: Realms Beyond.
  - No second chances, no half win... ==> No Alliance victory (Neither Council nor Military) & No rebellion! (Including player)
- Added a new option in the council setting: No Alliances.
  - No half win... ==> No Alliance victory (Neither Council nor Military)

2024.03.24 (BR)
- Renamed some remaining Nazloks, Fiershan, Ssslauran, and Cryslonoids.

2024.03.21 (BR)
- Added Spanish folder (src/rotp/lang/es) with english content, ready for translation.
- Added Spanish language selection at the bottom of the list.

2024.03.20 (BR)
- Completed Game Over Panel new titles.
- Fixed too strong No Auto-Save.

2024.03.16 (BR)
- New option to choose if the autorun should continue after the player lost!
- New option to select the Game Over Panel title set!

2024.03.15 (BR)
- Fixed crash due to monster checking to colonize planet!

2024.03.14 (BR)
- Game Over Title even more diversified.
- Fixed relocating ship pathSprite bug.

2024.03.13 (BR)
- Fixed remaining Mentaran name.
- Game Over Title Improved and diversified:
  - Replaced Military Win by Extermination Win
  - Split Diplomatic win title to Conquest / Domination / Diplomatic
  - Better readability on light background.

2024.03.12 (BR)
- Fixed some null pointer exception in for loops when list content may not be up to date.
- Added list clearing in goExtinct to help memory collection

2024.03.11 (BR)
- Auto-Run Benchmark: Fixed a potential diplomatic win bug, where the winner may not be the most powerful empire, thus will not be logged as winner!
- Fixed an old bug when loosing as non leader ally will pop up the lost as rebel screen! Will be military loss instead!
- Removed autoBombard and autocolonize from "Main Menu -> Settings", as they are no more stored in Remnant.cfg, and it could be confusing!
- Moved "Show all AI" in Remnant.cfg
  - Added it to "Main Menu -> Settings"
  - Added it to Pre Game Options (above autoplay setting)
- Little reorganisation in "In-Game Options" Panel for more clarity... I hope!

2024.03.10 (BR)
- Added null test in loop list of Empire class.
- Fixed a bug where AI:Rookie was listed twice in AI:Random

2024.03.09 (BR)
- New Debug Option to disable Auto save
- Auto-Run Benchmark.
  - Show the all galaxy content when Benchmarking. (Off | On Loss | Alway)
  - New limit for max turns to play.
  - New limit for max turns to play after player lost.

2024.03.08 (BR)
- Fixed some null pointer exception in for loops when list content may not be up to date.
- Fine tuned Auto-Run Benchmark.
- Auto-Run:
  - Added Benchmark "Continue" option to Stop the current game, log results, then Continue the tests.
  - Notice will be shown at the bottom of the screen.
  - Added option to max zoom out galaxy when Benchmarking.

2024.03.07 (BR)
- Factory Refit: Linear value
  - 1 => 15, 2 => 30, 3 => 45, 4 => 60
- Galaxy setup panel: Player custom species name correctly displayed.
- Auto-Run works with council.
- New Auto-Run Benchmark.
- Fixed shift b adding 5 bases instead of removing one!

2024.03.06 (BR)
- Factory Refit: Quadratic value
  - 1 => 12.5, 2 => 30, 3 => 52.5, 4 => 80
- Added malus value in Species customization panel.

2024.03.05 (BR)
- Auto Help for first user will only be set if remnant.cfg is missing.
  - Will be Shown only once (Auto set to off).
  - Added Option to always display them to match Original RotP choice.
- The Info about remnant.cfg missing is memorized in rotp.hadCfgFile (for future use...)
- Improved some Species options descriptions.
- Fixed Guide visual glitch when starting a new game.
- Adjusted some Custom Species options values
  - Factory Refit: 40 (was 20)
  - Worker Production: 200% = 80 (was 60)

2024.03.04 (BR)
- Ship Classes and extended:
  - Commented unused method.
    - there was a lot of unused methods that disrupt readability, and may be not fully debugged!
    - commented them as a warning to not be used trustfully!
  - Renamed the travelTime dependent methods, adding "Adjusted" when accurate to improve readabilty!
- Ship Display position will be rounded in fraction of total travel time.

2024.03.03 (BR)
- Changed how the memory is monitored.
  - Now based on Garbage collection.
  - Based on min of 10 poll if GC does not work.
  - Changed Low Memory tracker!
- The state of the guide is now remembered from session to session. Default = Enabled.
- The advisor has been restored... Easy to switch off in In-Game Options.
- The Auto help at start has been restored... Easy to switch off in In-Game Options.

2024.03.01 (BR)
- Replaced the Governor "Spare Xenophobes" with a more general option: "Respect promises"
  - Once framed by an alien empire, the Governor will follow the player's choice for the time necessary for the empire to calm down.
  - Players who had checked "Spare Xenophobes" will now have to also give the right answers when warned!
  - Players who had not checked "Spare Xenophobes" will not be impacted!
  - Defaut value will be "On"
- The last promise will be shown in the Empire Intelligence panel during the entire sensitive time.
  - Named "Governor instructions", this value can be toggled by clicking on it.
- Reduced font size in "Memory low messages"
- Increased Governor Max Bases value to 1000.
- Added option to remove the colony notification messages requesting new allocations.

2024.03.01 (Xilmi)
- The espionage-AI now takes into consideration that it can explore systems via sabotage and will choose targets accordingly.

2024.02.29 (Xilmi)
- Successfull execution of a sabotage-mission will now also provide a full scan of the target-system and thus allow the system to be invaded.

2024.02.24 (BR)
- New option for the player to vote first or Last.
- Command Console: Fixed wrong list number display on Guide pop-up.
- Fixed Silicoid + Cloning = Never + Atmospheric Terraforming = Never leading to Crash!

2024.02.23 (BR)
- Fixed Orion Guardian auto-repair not working.

2024.02.22 (Xilmi)
- Fixed an issue that prevented the AI from attacking systems guarded by monsters such as the Orion-guardian when they had previously explored the system with scanners.

2024.02.21 (BR)
- New Ironman option:
 - In the Empire Diplomacy panel, allows or prohibits calling for more detailed species information.

2024.02.21 (BR)
- Missile base settings: Improved controls
  - Shift = +/- 5;
  - Control = +/- 20;
  - Shift Control = +/- 100;
  - Max value = 9999; (default max still limited to 999)
  - Loop at Max and Min

2024.02.17 (BR)
- Right click on spending result will maximise the spending (even if not needed).
- Command Console: more commands available.

2024.02.11 (Xilmi)
- The AI will now try to get a spy-network up and running as quickly as possible with empires that it never had infiltrated before. This also applies to the governor, when "Let AI handle spies" is enabled.

2024.02.10 (BR)
- Fixed Fullscreen crash on startup

2024.02.03 (BR)
- Command Console:
  - Will hide the main frame.
  - Will activate debug log.
  - Removed direct acces to game menu.

2024.01.31 (BR)
- Command Console:
  - Crash fix when listing stars of an old save.
  - Fixed Typo!: "GO" will now start the game!
  - Removed the key listener to the result pane.
  - Fixed double Index.
  - Removed useless key modifiers.
  - Starting the console set the Graphic mode to "Low".
  - Smoothly ask for focus at the end of each command.
- DEBUG: added Rotp.isIDE() for debug purpose.

2024.01.30 (BR)
- Command Console:
  - Split the class.
  - Added star systems selection.
- Moved Research Moo1 option to Ironman Panel.
- Added Persistent Random Generator option to to Ironman Panel.
- Fixed some display options not being saved!

2024.01.25 (BR)
- New option: Research Moo1 style vs vanilla RotP
  - YES: Reload won't change research probability (Moo1 style)
  - NO: You may try to reload to get a new dice roll! (RotP default)

2024.01.24 (BR)
- Command Console: added view star systems

2024.01.20 (BR)
- Fix: "Continue" on startup will suggest a name based on the loaded game.
- Command Console: added Save.

2024.01.19 (BR)
- Command Console: added Start, continue and load.

2024.01.16 (BR)
- Command Console: added all setup options

2024.01.14 (BR)
- Command Console: new structure to accept sub panels.
  - Single command line compatible.
  - Partial setup only yet.

2024.01.09 (BR)
- Command Console: added Player Species selection.
- Command Console: Linked the labels and added "= VALUE".

2024.01.08 (BR)
- New Command Console. (On test)
  - Main Panel: Page_Up to open
  - Main Panel: Page_Down to close

2024.01.07 (BR)
- Fixed multiple star systems sharing the same name.

2024.01.05 (BR)
- Added Base Mod Options SubMenu. (now Empty)
- Restored vanilla galaxy setup panel advanced options.
- Fixed wrong button display after Ctrl-option Pop-up panel.

2024.01.04 (BR)
- Fixed untested null list loop crash!
- Fixed crash when sending transport to planet without colony!?
- Fixed crash of lost transport (from dead empire to dead colony)!?
- Improved galaxy randomization.
- Restored Original Settings.

2024.01.03 (BR)
- Fixed Tech Monsters triggering on reload!
- Fixed occasional crash when fighting Monster.

2024.01.02 (BR)
- Completed custom species description.
  - Added the reddit description to the new Practical-Incarnation options.
- Fixed multiple star systems sharing the same name.
- Added a little transparency to the cuttlefish to reduce its brightness.
- Restart will now gives the same research tech list.

2024.01.01 (Practical-Incarnation)
- New Ignore eco limited for custom species.
  - Barren, Tundra, and Dead can immediately be colonized.
- New option: Reduced population growth.

2023.12.30 (BR)
- Most galaxy type can now have their options set to "Random".
- New Random Galaxy type options. Simples and All.

2023.12.29 (BR)
- Fix: "Continue" will now initialise empty game name.

2023.12.28 (BR)
- New nebulae from real photography option.
- Nebulae shape: Can be different than rectangular.

2023.12.24 (BR)
- No Spying protection is now disabled for council alliance calls.

2023.12.22 (BR)
- Added new Guardian Monster Space Sepiidae.
  - Special Weapon = Squid Ink.
  - Effects based on black hole: 10% to 30% chance of destroying ship.
- Renamed Space Jellyfish to Space Cyaneidae.

2023.12.21 (Xilmi)
- Fixed rally from alien planets.

2023.12.21 (BR)
- Fixed species stat being sometime hidden under the scroll bar.
- Fixed language font generating errors.
- Fixed modnar races text files missing in most languages


2023.12.20 (BR)
- New tools to help the identification of the new monsters.
  - Added to Base AIs.
- Added abstract GuardianMonster class for all future Space monsters.
  - Compatible with methods requesting full designs array.
    - This will also allow Monster packs!
  - Added SpaceJellyfish as GuardianMonster. (The same as GuardianJellyfish.)
  - GuardianJellyfish is kept for backward compatibility. (Even if GuardianMonster extends SpaceMonster, the game load fail!)

2023.12.18 (BR)
- ShipBattleUI: Added drawSpaceMonsterButtonOverlay, similar to SpacePirates.
- GalaxyMapPanel: added debugShowAll: to display the full map!
- Added Guardian Monsters to orbiting ship list => Works with all AI.
- Reduced the default Guardian monster level.

2023.12.17 (BR)
- Added common Monster Guardian class.
- Fixed last known guardian issues.

2023.12.12 (BR)
- Fixed Submenu hover color becoming permanent.
- Fixed ShowSpecies AI button text not being updated.
- Fixed hover color remaining on some Galaxy setting Buttons
- Good planets can now have a Guardian (Space Monster)
  - Added Giant Space Jellyfish Monster Guardian

2023.12.11 (BR)
- New Mass Transport Auto-refill Set independently for each colony.
  - Replace the previous global system.
  - Option to initialize at the panel opening to "On", "Off", or No changes.
  - Auto-refill colony are set by Ctrl-Click on the slider.
  - Auto-refill colony sliders are shown in a different color.
- Cleaned TODO comments

2023.12.10 (BR)
- Fixed reset to Default in Galaxy setting panel badly initialyzing the player homeworld.
- Fixed crash starting a new game after playing vanilla savegame.

2023.12.10 (Xilmi)
- Fixed an issue that caused the fleet-commander of the AI to underestimate the damage-output of missile-bases equipped with scatter-packs.

2023.12.09 (BR)
- Fixed Colony Landing crash.

2023.12.07 (BR)
- Num (/) * - 9 + : Loop thru systems with Flags ("SHIFT-" Reverse)("CTRL-" Same Flag Color)
- New options: Hide minor GNN reports.

2023.12.06 (BR)
- Cleaned retina changes.
- Num / * 9 8 : Loop thru systems with Flags ("CTRL-" Same Flag Color)

2023.12.05 (BR)
- Added Apple Retina Screen compatibility.
- Improved retina Species setting panel Ship Quality.

2023.12.01 (BR)
- SmartMax new compromise:
  - Optimise the selected spending.
  - Ensure a minimal cleaning.
  - Clear research (if not locked and not the selected spending)
  - Reassign research.
- Fixed some cfg options not being saved.
- Fix: Check for artifact before enriching central nebula planet.
  - As compensation: Random event "Precursor Relic" add small probability (2%) of super Rich + Artifact planet.
- Beam Hold Frames can be set negative to lower the duration of weapons with long holding time.

2023.11.30 (BR)
- Fixed Governor panel glitching when a value is over 127.
- Governor panel colors will follow settings panels colors.
- Empire statistic Panel:
  - Add second statistic option: (on the side of lin / log): Display statistic as:
    - "% Tot": Precentage relative to known total (!= Galaxy Total)
    - "% Player": Percentage relative to player value.
    - "Value": The real value
  - When not up to date, add age of data on each race into the bar graphs

2023.11.29 (BR)
- "Reset options to default" calls are now explicit:
  - Should Remnant.cfg options be excluded?
  - Should dependent sub menu be excluded?
- Fixed Buttons moving up!
- Enabled alternate color set for settings panels.

2023.11.28 (BR)
- Classic Menus: bigger and better centered selection box
- Fixed some CFG settings being reset to default. (Due to adding them to sub menus)

2023.11.27 (BR)
- Removed previous (2023.11.19) bad tech exchange fix.
- Updated "Advanced Game Option" Menu with sub menu.
- Classic Menus: option is now selected by the mouse being inside the box.
- SubMenus knows their parents and are able to exit to them... Allowing multiple submenus levels.

2023.11.24 (BR)
- New buttons on the Ship-selection screen to select or deselect all ships.
  - If you have 5 stacks or so and want to send a single ship you had to click 5 different |< buttons

2023.11.24 (Xilmi)
- Missile-boats controlled by the AI no longer retreat when their missiles are still flying and are about to kill at least one enemy-unit.

2023.11.23 (BR)
- Master Of Orion Strategy Guide says differently!
  - Stream projector damages are repaired again.

2023.11.22 (BR)
- Stream projector damages are not restored by automated repair system, and only 10% of them by advanced damage control.

2023.11.21 (Xilmi)
- Fusion AI once again is about being selfish and opportunistic rather than trying to prevent someone else from winning.

2023.11.21 (BR)
- Memory Low warning message: Better aligment.
- New Debug Option to display more memory info on console.

2023.11.20 (BR)
- Fixed: Update Planet Background when degraded or improved.
- Spy: New option to stop spending the budget once the team is complete.
- Memory Low Warning: clear Static and final lists of sessions and UI.
- Added more info on the Memory Low warning message.

2023.11.19 (BR)
- Tentative Fix Memory Low Warning.
- Fix rare crash in Ship Combat when clicking on auto-resolve.
- Fix proposed tech exchange not shown in Intelligence panel.

2023.11.19 (Xilmi)
- When fighting against repulsor-ships ships that cannot attack the repulsor-ship are no longer considered when it comes to the health-pool that the repulsor ship must kill. This shall prevent situations where the AI fights with a mixed fleet of ships that can and that can't attack a ship with repulsor and thinks it would win because it would outlast the repulsor ship, when in reality the repulsor ship would win as soon as it beats the ships that can counter it. This isn't fully tested yet as I still need a save where it is relevant as I had only seen it an a Let's Play.

2023.11.18 (BR)
- New Options:
  - Ungoverned colony will have their Eco sliders set to "Growth" after Transports are sent.
  - Spending categories having pending orders (Given after Technologies update) are highlighted in blue.
- Fix: Clicking on the Spending "Results" will no more "scramble" the other spending...

2023.11.17 (BR)
- Random Event Monsters:
  - Constant monster size.
  - little tuning and comments cleaning!

2023.11.16 (BR)
- Fixed crash due to concurrent monsters.

2023.11.15 (BR)
- Random Event Monsters: Random wandering path to monsters.
- Loots adjusted to research speed and monster level.

2023.11.14 (BR)
- Random Event Monsters: Fixed last backward compatibility issues.

2023.11.13 (BR)
- New Option for multiple concurrent monsters.
- Ready for monster extensions.
- New Option for easier monsters.

2023.11.12 (BR)
- Removed Monsters redundancies.
- Fixed backward compatibility by reseting the monster to 3 turns to the target.

2023.11.10 (BR)
- Monsters and Guardian are visible.

2023.11.08 (BR)
- Random Event Monsters: new option to make them give loots.
  - Complete some current researh. And BC.
- F7/F8 will loop thru planet with incoming monsters too.
- Fixed Shields not showing on monsters.
- Guide on "Difficulty"-option has same content as "Help"

2023.11.07 (BR)
- Galaxy Map: Holding "Ctrl" gives prirority on star system selection over fleet selection.
- Tech triggered Monsters:
  - Don't follow of other start turn limitations.
  - Follow the repeatability settings.
  - Follow the max stars system settings.
- Trade Treaties give spy view into in ranges Empires systems.
  - Traders are always good at spotting planets ready to trade, and report basic information!
  - This to prevent friendly neighbors from constantly sending armed scouts and colony!

2023.11.06 (BR)
- New Event Monster options: Triggered by tech discovery.
  - Tech Monsters: All events + Tech triggered Monsters.
  - Only Monsters: Only Tech triggered Monsters.

2023.11.05 (BR)
- Fixed occasionally missing options in menu panels.
  - Fixed interfaces directly accessing static class parameters!
  - Direct accesses are replaced by static method calls, making initialization sequences more predictable.
  - Or static constants are moved to the interface.
  - Added static initialization call in Rotp.main to force a static initialization sequence.

2023.11.04 (BR)
- Improved classic Menu reactivity.
- Classic menu: sub-menu have a lighter border color.
- Dark mode: Fixed nebulae showing in turn-transition.

2023.11.02 (BR)
- Improved compact Menu reactivity.
- The options opening the sub-menus are more obvious.

2023.11.01 (BR)
- All trade tech notification have the skip Button
- Dark Galaxy: Fixed sabotage mission showing to much.

2023.10.31 (BR)
- Dark Galaxy:
  - Names are not clipped anymore
  - Fixed Hidden stars responding to clicking and hovering.
  - Stars around Out of range ships are shown correctly.
- Mass Transport Dialog: Set Default to Synchronized.

2023.10.30 (BR)
- Dark Galaxy:
  - Fixed ship display on borders.
  - Fixed ship scanner range (Scale was missing).
- Vanilla games can now be loaded by Rotp-Fusion.
- No shield shown in nebulae.

2023.10.29 (BR)
- Fixed PrecursorRelic, GauntletRelic, AncientDerelic that were deleting tech from the library.
- Updated Final Messages with New Species Names.
  -  Some customized species names will also be displayed.

2023.10.28 (BR)
- Custom Species Menu: Fixed intermitent 3/4 line hight Yellow higlight!
- Fixed Symmetric Galaxies freezing the setup panel.
  - Fixed adaptive growth!

2023.10.27 (BR)
- Dark Galaxy: Default values not linked to last value.
- Dark Galaxy: Removed old clugging test code.
- Custom Species Menu: Improved reactivity.

2023.10.26 (BR)
- Dark Galaxy: Found New cleaner way to hide all out of range elements.
  - Stars background and nebuleas are no more visible.
  - "Shrink" replaced by "Dark"
  - "Limited spying" replaced by "Names": Dark, but you remember the names of out of range Empires.

2023.10.25 (BR)
- Fixed some animations blocked by the temporisation of Result panel.
- Dark Galaxy: Only the final replay will show the full galaxy!
- Shields animations tuning:
  - Added a new 3D shield animations that should be compatible with mac OS.
  - Added the fire under the ship animation.
    - Was shown on the demo but not in combat.
  - Replaced the meaningless Animations delay by Animation Fps.
    - The real delay was dependent on the computing time.
- Fixed Comet Event not resetting its timer!

2023.10.24 (BR)
- Add access to former 2D shields animations, as 3D glitches with mac OS.
- Dark Galaxy Mode new options:
  - Spies also gives approximate location and info of contacted empires.
  - Spies are unable to give info on out of range Star systems.
  - If your empire shrink, out of range scouted planet are hidden.

2023.10.23 (BR)
- Extended ship building turns estimation Fix to full reserve consumption.
- Fixed guide appearance on compact option panel
- Fixed Pom.xml giving errors on eclipse IDE.
- New option: Dark Galaxy Mode.

2023.10.22 (BR)
- Fixed sound echo default values.
- Fixed ship building turns estimation when ship reserve is used.

2023.10.21 (BR)
- Made pom.xml and release.yml able to manage all configurations.
  - Repository name and owner are automatically identified.
  - Selected branch will be relased. (Selected under the button "Run workflow")
  - Added releaseAsDraft.yml to add the "Draft"-Tag to the release, and partially hide it.
  - Removed old pom and actions.

2023.10.20 (BR)
- New 3D Shield animations.
- New sound echo for when player is the target.
- Sound on Hit (not fire) when player is the target.
- Result panel will wait for the end of animation before poping up.

2023.10.08 (BR)
- Fixed and re-enabled governor animations.
- Added new options to allow/disallow Technologies research:
  - Atmospheric Terraforming,
  - Cloning,
  - Advanced Soil Enrichment.

2023.10.07 (BR)
- Tools for new 3d combat shield animations.

2023.10.06 (Peyre)
- Fixes typos in tech file.

2023.10.01 (Xilmi)
- Fixed an issue where the AI-ship-captain would shoot beam-weapons at the planet instead of ships even when the planet couldn't be damaged by them.

2023.09.29 (BR)
- Fixed some display options not always being saved.

2023.09.27 (BR)
- Fixed Manual about production formula

2023.09.20 (BR)
- Cleaned useless console log.
- Fixed disconnected "Deterministic Artifact"-option.

2023.09.18 (BR)
- Moved Options Setup Panels backImage control to BaseModPanel.
- Custom Species Menu Buttons display optimization...
  - Still a lot of text optimization to-do

2023.09.17 (BR)
- Moved background paint to BaseModPanel.
- Compact Menu options Optimizations.
  - Buttons display back Image.
- Original Menu options Optimizations.
  - Buttons display back Image.

2023.09.16 (BR)
- Moved button background managment to BaseModPanel.
- SetupGalaxyUI optimization:
  - Buttons display back Image.
  - Opponents Mugs back Images:
  - 4K, 49 opponents, Global AI and abilities: <10 ms
  - 4K, 49 opponents, Custom AI and abilities: ~30 ms; Text display :-(
  - 4K, 5 opponents, Global AI and abilities: ~3 ms
  - 4K, 5 opponents, Custom AI and abilities: ~3 ms;

2023.09.15 (Xilmi)
- Fixed a recently introduced bug that could prevent the AI from attacking with more than one weapon-bank.

2023.09.14 (BR)
- Moved "No Fog on Icon to Main Options Settings"
  - Removed CheckBox from SetupRaceUI.
  - SetupRaceUI Toggle FOG KEY = "F"
  - SetupGalaxyUI Follow No Fog on Icon choice.
  - SetupGalaxyUI Toggle FOG KEY = "F"

2023.09.13 (BR)
- Character setting panel:
  - Improved Big image display: Refresh time < 5 ms !!!
  - Maximized rendering quality: Refresh time < 10 ms !!!
  - Can be set to display only original species.
    - Still available, but hidden.
    - Added option setting in the main setting panel.
- Cleaned the code from debug lines

2023.09.12 (BR)
- Character setting panel: 4K Refresh = 150 ms
  - Improved Ship drawing efficiency: Time improvement: 16 ms (~10%)
  - Improved Buttons drawing efficiency: Time improvement: 45 ms (~30%)

2023.09.11 (BR)
- Fixed shied effects showing when no shield.
- Fixed mysterious systemView out of bound error.
- Tuned Shield opacity.

2023.09.10 (Xilmi)
- The AI can now target different stacks with different missile-racks to split their damage between them and avoid overkill.
- The AI will now shoot missiles at planets as soon as possible, missiles at ships as soon as possible when it has more than 2 remaining volleys and otherwise first come close enough to guarantee missiles will hit even if the opponent tries to dodge them.
- The reduction in score for choosing a target that already has incoming missiles will only occur if the incoming missiles will destroy at least one unit in the stack. Otherwise the aforementioned splitting by missile-rack can lead to distributing damage to several stacks but killing nothing.
- The calculation of the flight-path is skipped if only targets in range are considered.
- Player-ships in auto-combat should no longer automatically retreat when they ran out of ammunition but there's still missiles flying towards enemy-targets.
- Instead of having a weird inconsistent handling for missile-ships with still flying missiles, the incoming missiles are now taken into consideration directly in the method that determines which side is expected to win. So AI decsion-making about when to retreat should now be a lot smarter in situations that involve active missile-stacks.

2023.09.09 (BR)
- Added shielding animation.
- Added Monster Shield color.

2023.09.08 (BR)
- Added shielding animation.

2023.09.04 (BR)
- Added new weapon sounds.

2023.09.03 (BR)
- Ready for distinct weapon sounds.

2023.09.02 (BR)
- added Guide info (No relationship bar, no alliances) to Fusion, Fun, and Character.

2023.09.01 (BR)
- Galaxy Map: "ALT -" = Full view of the galaxy.
- Replay History Panel:
  - New option to start the final replay with a Full view of the galaxy.
  - New option to start the empire replay with a Full view of the galaxy.
  - New option to set the turn pace.
    - Orignal (and default) pace: 100 ms per turn.
    - Can be set up to 10 s per turn.
    - In History panel press "1" to "0" to set 1 x 100 ms to 10 x 100 ms.
    - In History panel press "SHIFT+1" to "SHIFT+0" to set 1 s to 10 s.

2023.08.31 (BR)
- Minor cleaning.
- Release description.

2023.08.29 (BR)
- Made selection pop-up bigger to accommodate smaller screen resolutions.
- Changed "err("Unable to deploy.." to "log("Unable to deploy.."
- Set default value of "Track ships across turns" to "disabled".

2023.08.28 (BR)
- Auto-Run new option do disable console log output.
- Auto-Run can be paused (Esc or click)
- Auto-Run ask for AI.
- Auto-Run available from in game option panel.

2023.08.26 (BR)
- No galaxy map shading when auto-run.
- More Lock info on next turn button.
- Update done with Ironman default values (=None)
- Minor Auto-run display tuning.
- Safer Ramdom event changes.
- Removed useless files.

2023.08.24 (BR)
- added Warning for Auto-Run.
- added Ironman locked load.
- added Ironman Artifact same on reload.
- added Ironman subpanel.
- cleaned random events classes and methods.

2023.08.23 (BR)
- Fixed bug in "Fixed random events": Event selection is more repeatable.
  - A different event could have been chosen if a previous Monster event was lasting too long.

2023.08.22 (BR)
- New Random Event Sub Panel.
- All Random Events are now customizable.
- Random Events can be set to not favor the weak.
- New Random Events Pacing adjustment.
- Fixed bug in "Fixed random events": Pending events are now saved!
- Moved autoplay to pregame option; Was confusing! in game, it should be changed from "Empire panel".

2023.08.13 (BR)
- Rearranged the research slow names: don't affect previous settings
- Removed the inaccurate "Race"-word from menus and common dialogues.

2023.08.13 (BR)
- Added 2 new very slow research rate (renamed the former "Slowest")
- Commented "warpDisturbances" not ready for GNN background.

2023.08.10 (BR)
- Moved some debug log tools to Base.
- Cleaned TODO list
- No forbidden Tech plundering.
- No Tech stealing = no Tech plundering.

2023.08.09 (BR)
- Homeworlds can be rich and have artefacts
  - Added to Custom Race.
- Homeworlds artefact can be Orion Ruin like.
  - Added to Custom Race.
- Updated auto-flag to resources and ruins combo.
- Updated planet view to resources and ruins combo.

2023.08.08 (BR)
- Add new max security tax option.
  - Security steps: 1%, shift = 5%, ctrl = 20%
- Fixed ironman inverted logic.

2023.08.07 (BR)
- ironmanMode (Once set, options can't be changed)
- Optimization:
  - Distance to empire are no more recomputed after each colony gain/loss, but once after all these events.
- Fixed "Total Power"-status saturation.
- Added logarithmic scale for race status.

2023.08.06 (BR)
- Random Event: When set off in game, immediately stop events advancement.
  - They will continue if set on later.
- Fixed Events Mode
  - Updated random events to follow Fixed Events Rules
    - Same Events on Reload.
    - Same time Same event same target on diferent play.
    - If event still actif, put on waiting list.
    - If target is dead, Monsters are direct to their former home world.

2023.08.05 (BR)
- Auto Run log:
  - Fixed Time separation.
  - Fixed first contact double log.
  - Added turn duration.
  - Added num empire left.
  - Added num system colonized.
  - Removed 500ms double click security
  - Reset log files on first turn.
- ironmanMode preparation
- fixedEventsMode preparation
- refreshViews - recalcDistances optimization.

2023.08.04 (BR)
- Debug autoPlay to autoRun:
  - Renamed debug autoPlay to autoRun for less confusion.
  - Added first contact notification.
  - Added to Log: Num colonies and Num contacts.

2023.08.02 (BR)
- Fixed Readme year.
- Added Debug options sub-menu.
- Moved Memory monitoring to Debug options sub-menu.
- Added Memory monitoring options. (console and file)
- Sub-menu return id is now the parent GUI_ID.
- Added fractional turn to logfiles.
- Fixed .cfg sub-UI load/save.
- Added Debug AutoPlay: Don't stop at end of turns
  - Stop for council.
  - Don't stop if player lost! Run till one Empire only!

2023.08.01 (BR)
- Forbidden tech can not be stolen anymore.
- Cleaned pom files
- Removed obsolete tools
- New option to disable tech stealing.

2023.07.31 (BR)
- Show Memory options:
  - More descriptive names.
  - Added Max allocated.
  - Also written down to console when activated.
- Fixed and "normalized" random event delay.
- Normalized council requirement.
- Fixed "reduced range"-option.

2023.07.24 (BR)
- Fixed Old save game compatibility with "Track ships across turns" (Uninitialized parameter)

2023.07.24 (dHannasch)
- Fixed Retreating ship bug.

2023.07.21 (BR)
- Added category " ~~~ NEW OPTIONS (BETA) ~~~"

2023.07.21 (Xilmi)
- When invading, AI's of the Xilmi-Family will now keep at least one third of the source-planet's maximum population back at home in order to stay in the window of decent natural population-growth and not to ruin their economy.

2023.07.16 (BR)
- Fixed Mrrshan victory text: (Thanks to Keilah Martin)
  - Before: And when this galaxy has given to you all that has,
  - After: And when this galaxy has given to you all that it has,

2023.07.16 (dHannasch)
- "Track ships across turns"
  - Building block for next generation.
  - Improved display, no need to select the ship to see the probable destination.

2023.07.16 (Xilmi)
- For all AIs of the Xilmi-family: A technologically superior AI that currently has no enemies will no longer try to get further ahead in tech and instead focus on increasing fleet-size. This change was inspired by Keilah Martin's Let's play.

2023.07.15 (BR)
- Improved the "Reworked"-Abilities description.
- Improved the "Randomize AI" description.
- Fixed "Randomize AI"-abilities not working.

2023.07.14 (BR)
- Updated release notes.

2023.07.12 (BR)
- Remaining years to next council will be shown on the yellow alert sprite too.
- Fixed council percentage not being saved.
- Added option to skip after council tech sharing notifications.
- Removed "Governor full refresh on load"-Option.
  - Useless since the governor panel is closed when leaving the game panel.


2023.07.10 (BR)
- Added Option to remove the fog hiding the race icons.

2023.07.09 (BR)
- Added HotKey list to compact and classic options Panels.

2023.07.08 (BR)
- Fixed "Track ships across turns" crash over ship design duplicate.
- Reactivated "Track ships across turns".
- HotKey Uniformization.
- Added HotKey list to Race and Galaxy Setup Menu.

2023.07.05 (BR)
- Track ships across turns:
  - Added a test to better disable the background...
  - Temporary disabled the option.

2023.07.02 (BR)
- Made "Rudimentary Scanner" Optional.
- Labels allows now cross referencing with key between →←
  - Updated pom files to include Apache commons-lang3
  - Updated Xilmi pom file to last settings

2023.07.01 (dHannasch)
- Added "Rudimentary Scanner".

2023.06.29 (BR)
- Set "Empires Spreading" limits  to 10% ~ 1000%.
- Linearized empire spreading.
- Changed "Alt Animation" to "Alt Diplomat".
- Added Galaxy size on the preview.
- Multiple Bombard: Get the focus without small mouse move.

2023.06.28 (BR)
- Changed the Fixed value of "Minimum Empires Spacing" to a relative one "Empires Spreading" between 20% and 1000%. 100% being the vanilla value.
  - Absolute minimum distance = 3.8 ly.
  - Allowed for all galaxies.
- Restored Modnar empire spreading to Modnar galaxies.
- Improved the galaxies' Empire positioning time.
- Show info on offered Tech trade (Press "T")

2023.06.27 (Xilmi)
- A fleet that exclusively consists of designs that are flagged as automated for either scouting, colonizing or attacking will no longer be considered as idle in the context of cycling through idle fleets via space-bar or page-up/down.

2023.06.26 (BR)
- Colony Panel:
  - added "B" Hotkey to change "Max Bases".
  - added Arrows Right/Left for Next/Previous Colony.
  - added Move selector by clicking on the rail.
- Added Hotkey list to Ship Design Panel.
- Minor changes to Map panel Help.

2023.06.25 (dHannasch)
- Added functions to track ships.

2023.06.25 (BR)
- Added button in galaxy map to access the "In-game Options" Panel.
- Updated the galaxy map help.
- Fixed secondary galaxy shape option being ignored!
- Updated some "e.getModifiersEx() == xx" to more readable code.
- Changed option call to "O" to be more consistent with other panel call.
- Added Hotkey list in Galaxy Map Help (second panel).
  - Available alone by right-clicking the Help button.
  - Available alone with SHIFT+F1.
- Added Hotkey list in System Panel.
- Added Hotkey list in Race Panel.
- Added Hotkey list in Colony Panel.
- Added Hotkey list in Fleet Panel.
- Added Hotkey list in Tech Panel.

2023.06.24 (dHannasch)
- Extract functions from ShipFleet and Transport to Ship.
- Don't send transports that will be shot down.

2023.06.24 (BR)
- Added distance between empires on the map.
- Fixed wrong Integer to Integer equal test.
- Restored the missing race backstory.

2023.06.23 (Xilmi)
- Restored Moo1 Race names.

2023.06.23 (BR)
- Added a 10 ly grid to the galaxy preview.
- Added a guide to the galaxy preview.
- Added "Empire Spacing" to easily customise the distance between home world.
  - Default value = "Auto"
  - Scrolling on the galaxy preview will change it's value.
  - Middle Click on the galaxy preview will reset it's value to "Auto"
- Removed "Max Spacing Multiplier" and "Maximize Spacing".
  - Too complex, and replaced by "Empire Spacing".
- Made galaxy hovering borders more discreet.
- Restored Vanilla Human diplomat.
  - Added option to select the younger one (default value).

2023.06.22 (BR)
- Fixed defaultAI not correctly set everywhere.
- Fixed occasional wrong player icon on Setup Galaxy panel.
- Restored former Galaxy factory.
- Added missing options to "compact"-Options menu.
- Updated "Rand" to be more tuneable.
- Split randX and randY for all Galaxy.
- Removed Overrider methods identical to overriden! (For better readability).
- Restored vanilla parameters for vanilla galaxies.

2023.06.22 (Xilmi)
- The move-rate of missiles is now being taken into consideration when it comes to the AI determining whether they should be able to outrun missiles or not. So the decision of whether to kite a missile or retreat immediately shall be more accurate.

2023.06.21 (BR)
- Fixed  "Max Spacing Multiplier" not working.
  - Improved guide for "Max Spacing Multiplier"
- Fixed eco reallocation when all other slides are locked.
- Fixed Governor initialisation issue on new options & new game.
- Fixed Circle ranges default value.

2023.06.19 (BR)
- Fixed crash hovering uncolonized planets.

2023.06.19 (dHannasch)
- New alien's factories (to be refurbished) display.
- Colony growth methods restructuration.

2023.06.18 (dHannasch)
- Fixed ungoverned colony sending transport without following "transport Max Turn"
- Fixed inaccuracies of expected colony growth.

2023.06.18 (BR)
- Sending transport helper will work even if a transport is already set.

2023.06.17 (BR)
- Setup options will now follow the current game options.
  - Any changes in the game panels will be ported to the setup options.
  - But the current game options won't follow the changes made in the setup panels!
- Fixed bad option copy.

2023.06.16 (BR)
- Single colony sending transport panel: Dynamic change of transport destination.
- Fixed Random Event Fertile to not target hostile planets, because enrichSoil() has no effect on them.
- Updated Help with New transport features.
- Fixed Screen selection: maxScreen() will return the max index instead of the number of screen.
  - And renamed it to  maxScreenIndex() for better code lisibility.
  - Screen selection values are now looping.
- Fixed Fullscreen setting: The selected screen will be tested for fullscreen ability before forcing this setting.
  - Boderless will be used if fullscreen is not available.

2023.06.15 (BR)
- Planet Map now display incoming enemy transports.
- Planet Map now display incoming player invasion transports.
- Fixed Transport panel missing reinitialization when reopening!
- All new colonies will be set with the current default governor option.
- Single colony sending transport panel:
  - Middle click on slider = "Stable"-value selection.
  - Right click on slider = "Fill"-value selection.
- Fixed enemy transport count: only if their destination is known! (was shown)
- Planet Map now display incoming transports as:
  - Pop(num) for Population.
  - Troop(num) for invasion troops.
  - Green for Player transports.
  - Red for opponent transports.

2023.06.14 (BR)
- Planet Map now display incoming transports.
- Restored light-years display when grid is on.
- Fixed some "Remnant.cfg"-options not fully initialized.
- Changed default AI to Roleplay.
- Fixed too short label name when loading Some options.
- Swapped "Ctrl"-selection on Game, Last loading button.
  - Last Game" is on the top!

2023.06.13 (BR)
- Send transport panel has 2 new columns:
  - Stable = Max population to send to keep a stable population on Max ECO.
  - Fill = Max Population to send to have the planet filled on Max ECO.
  - Left click on slider = normal % selection.
  - Middle click on slider = "Stable"-value selection.
  - Right click on slider = "Fill"-value selection.
  - It's up to the player or the governor to set the ECO to max.
- Probably fixed shifted Range Area!

2023.06.12 (BR)
- Made Governor options available through Base Interface.
- Captured planet governor is now set to the Governor default value.

2023.06.11 (BR)
- Governor panel mixed fixes.
- Secured Governor a little more.
- Removed both folder paths from the file save.

2023.06.10 (BR)
- New option to allow full refresh on governor panel when loading a new game.
  - "Off" by default to avoid glitches.
- Missile size Modifiers split for Bases and Ship weapons.
- Fixed buttons not showing race display panel first call.
- Added another security in Governor panel.

2023.06.09 (BR)
- Converted some Remnant.cfg settings to options:
  - displayYear, showAlliancesGNN, showNextCouncil, showLimitedWarnings, techExchangeAutoRefuse, autoColonize_, autoBombard_, divertExcessToResearch, defaultMaxBases,
- Moved all other Remnant.cfg settings in the setting panel from the main menu.
- "Menu Options" received new options from in-game Galaxy Map panel, and allow saving them in User's prefered options.
  - A guide has been writen for these options too.
- Partial refresh of governor panel when loading a game.
  - A full refresh may generate display glicth on some computers.
  - The full refresh will be done when the focus is given to the panel.
  - Partial refresh = only update values
  - Full refresh = update panel display format (position, size, color) and update values.
- Allow Missile size modifier to go up to 200% (Reddit request)

2023.06.08 (BR)
- Fixed crash on opponent AI selection with guide on and selecting "AI:Selectable"
	- The guide is now availble for this selection
	- No more crach for a missing guide!

2023.06.07 (BR)
- New Main Settings UI with Guide and all options' tool features.

2023.06.06 (BR)
- Fixed AI-Guide not immediately updated when changing "Show all AIs"
- Fixed button missing description.
- Fix tentative: Governor panel won't update it's components if the windows is not focused.

2023.06.05 (Xilmi)
- Showing which ship is currently being built on each colony on the main-map right below the colony.
- Techs which you could steal but are obsolete to your empire are now displayed in grey on the intelligence-tab in the races-screen.
- When you select your own empire on the intelligence-tab in the races-screen the techs you are lacking now also are color-coded in grey, yellow or orange depending on whether they are obsolete, stealable or not stealable.

2023.06.05 (BR)
- Fixed Manual.pdf Table 10.5: Heavy Fusion Beam & Heavy Phasor.
- "Graviton Beam" description: rendering -> rending
- Fixed Two "Kekule" in Psilon star name list!
  - Added Fresnel and Lemaître (Published 2 years before Hubble... But in French in a little Belgium paper!)
- Galaxy Map Display Parameters are now memorized!
- Fixed Limited Bombard missing labels.


2023.06.04 (BR)
- On launch; Continue will now load the last saved game.

2023.06.03 (BR)
- Fixed Governor double production with stargates.
- Fixed minor Glitches.

2023.06.02 (BR)
- Lowered Governor useless refresh.
- Terraforming events will update autoflag.

2023.06.01 (BR)
- Custom Race Panel: "Save" button is now on top of "load" Button.

2023.05.31 (BR)
- Options Tools: Better names and uniformization.
- Fixed the planet view not updated on terraforming

2023.05.30 (BR)
- Remade Main settings panel, now Guide compatible.
  - Not yet activated.
- Fixed Buttons appearing before the panels.
- Completed the Main settings panel Guide.
- Removed useless parameters.

2023.05.29 (BR)
- Player initial race will be randomized (as it was on vanilla Rotp)
  - If the race was a custom race, id wont'be randomized.
  - If you always want to play with the same race: Standard races can be selected in custom race menu.
  - "R" in Race setup panel will randomize your race.

2023.05.28 (BR)
- Cleaned Governor from obsolete methods.
- All Governor off will now also disable:
  - Transport from ungoverned colony.
  - Auto-Spy.
  - Auto-Infiltrate.

2023.05.26 (BR)
- Greater integration of Governor in option tools.
- Renamed options interface for easier code reading.

2023.05.25 (BR)
- Cleaned Option tools initialisation.
  - Cleaned options call and initialisation.
  - Renamed some method more meaningfully.
- Removed some newly useless method parameters.
- Fixed Mac Crash on Governor new spinners Fix (Blocking useless constraint)

2023.05.24 (BR)
- Mac Crash on Governor new spinners Fix (Smooth Tentative)

2023.05.23 (BR)
- "param" Mod option tools auto update options.
- Cleaned Advanced options duplicate "Override".
- Fixed potential null pointer bug.

-2023.05.22 (BR)
- Removed "global" from sub-menus.
- Removed some buttons label redundancies.

2023.05.21 (BR)
- Converted more "static" methods from MOO1GameOptions.
- Validated the right option is given to the GUI panel.
- New buttons names: "pregame" and "in-game".

2023.05.20 (BR)
- Fixed Governor panel having wrong parameters when starting a new game.
- Setup options are now only loaded once at startup...
  - No more updated when going through the main menu.
  - The player decide when setup options needs to be reloaded.
- Loaded games will always load their own options. (no mix with current setup option)
  - The player decide if when to change some options.
- Removed "static" from MOO1GameOptions method that should be called through "options()".
- GUI are initialized with the option they have to works with.

2023.05.19 (BR)
- Moved games options from UserPreferences to IGameOptions to be available through options() call.
  - The dynamic options were wrongly located in UserPreferences, a guess had to be done about which option was calling! With a little change in the interface these options can now be called by standard option interface.
  - They are distributed on several files for a better lisibility. (No need to flood IGameOptions)
- Added "noOptions" in Rotp to validate the end of options initialisation... Early call to options are fatal!
- Fixed Missiles not reaching planet.
  - It was a bug that has probably always been there! The distance to unlock the fire button was calculated according to ship movement rules (Diagonal movement = 1). But missiles follow another rule! (Diagonal movement = sqrt(2)). When ships are on the side of the screen, their distance to the planet is 6, but for missiles, this distance is ~7.2. Since the merculite missile range is 6 (+0.7 attack range)... You were allowed to fire, but the missiles run out of fuel before reaching the target and are destroyed!
  - The fix only unlocks the button when the missiles are really in range.
- Commented the main options' change to allow a release of the fix.
  - The options are managed like before, but through the options() call.

2023.05.16 (BR)
- Governor panel:Tuned button colors.
- AI:Base and AI:Modnar are now optional.
- Centralized the AI options control.
- Moved Custom Spinner out of Governor to remove excessive "Static" param.
- Moved and grouped all new AI definitions to IGameOptions.

2023.05.14 (BR)
- Governor panel: local variable for display settings.

2023.05.13 (BR)
- Mac OS: Fixed Governor Buttons?
- New Spinner Rotp Style

2023.05.12 (BR)
- Fixed base setting auto colonize and auto bombard not being saved.
- Governor panel: Fixed ugly html text on Mac.
- If no flags, only show one black flag.
- Set AI:Hybrid as default AI.

2023.05.11 (BR)
- Fixed the Spying Labels.
- Fixed auto-transport.

2023.05.11 (BR)
- Improved Governor options continuity
- Unlocked Screen Size up to 200%
- Fixed the JSpinner Size.
- Fixed Reserve limits.
- New option to select the screen on which you will play.

2023.05.10 (BR)
- Fixed Bombing auto firing the turn following a "Fire all weapon"
- Governor new options Initialized withRemnant.cfg
- Different color for Gaia and Fertile text.
- Governor Position Memorized.

2023.05.09 (BR)
- Governor Panel update:
  - Options are now saved to the game file.
  - New compact panel available from setup Menu.
  - minor fixes.
  - If Fullscreen and OS Allows "Always on top": Governor panel will be "Always on top".

2023.05.08 (BR)
- Governor Panel update:
  - Option to choose between the old and new design.
  - Option to adjust the size.
  - Option to adjust the brightness.
  - Methods reorganization, cleaning and documenting.
  - Added Animation to Image.
  - Fixed possible crash when swicthing view while animated.
  - Fixed image size on original view.


2023.05.06 (BR)
- Governor Panel:
  - New Colors.
  - New race image.
  - New CheckBox and RadioButtons.
  - Replaced "Auto Apply" by check box.
    - The Toggle button color is to problematic!

2023.05.04 (BR)
- Cleanup and preparation for governor panel colorization.
- Governor new fonts and colors.

2023.05.02 (BR)
- Made a specific ParamFlagColor class parameter.
- More guide content.
- Restored vanilla Planet Quality options
  - Modnar options are still available.
  - Added Hell and Heaven quality.
- ECO bar:
  - Right Click on the text on the right = Enough to terraform, no growing.
  - Middle Click on the text on the right = Enough to Clean.
- New option: Terraform End; The terraformation will stop either:
  - When fully populated.
  - When fully terraformed. (Don't bother populating)
  - When fully cleaned. (Don't bother terraforming)

2023.05.01 (BR)
- Ships Scrapping refund:
  - Option to change the refund percentage.
  - Option to limit the ships location for the refund.
- Renamed "recentStart.rotp" to "!!! To Replay Last Turn !!!".
  - This should clarify its purpose and keep it on the top of the list.
- Governor Spare Xenophobes: The spying will be stopped only when framed.
- Fixed Governor not updating options when reloading a file.

2023.04.30 (BR)
- Custom Race Menu:
  - AI Box has Guide.
  - Moved the buttons below the description box and removed the "showTooltips"-option.
- PopUp selection list Fix: "Cancel" will work again!

2023.04.29 (BR)
- Custom Race Menu:
  - Some Guide addition.
  - Removed most redundancies.
- Guide: short list are now diplayed with all their options.

2023.04.28 (BR)
- Fixed Flag not showing correctly.

2023.04.27 (BR)
- Fixed Classic option menu hovering color not showing (Since Guide introduction)
- Optimized the hover loop for most setting menus.
- Updated Dynamic option guide content.
- Custom Race Menu Tuning.

2023.04.24 (BR)
- Fixed guide messing with option menu selection box display.
- Made a better use of Enum for button guide.
- Moved buttons param to their right place.
- Made BaseModPanel ready for custom Race Panel full integration.
- Optimized the mouse events management in compact option menus.
- Removed redundancies and useless code in compact option menus.
- Fixed little guide glitch in Classic option menus.

2023.04.22 (BR)
- Completed the Guide for Static Options.
- Guide switchable by the key "G".
- Minor changes to the Guide appearance.
- Custom Race Menu:
  - Activated the guide.
  - Fixed the priority conflict with the Guide.
  - Auto load the parameters to the Guide.

2023.04.21 (BR)
- Fixed Fractal Galaxy option2 guide... The only one being dependent on option1.
- Completed Modnar Grid Galaxy, "Some Clusters" are no more "All Clusters".
- Cleaned and clarified some abilities conflict.
- Almost completed the Guide for Static Options.

2023.04.20 (BR)
- Completed the Guides for the options in the Setup Galaxy Panel.

2023.04.19 (BR)
- Removed the starting beep on missing configuration files.
- Removed the empty abilities in the selection list.

2023.04.18 (BR)
- Fixed middle click not working on opponents abilities.
- Guide available on select Opponent.
- Guide Abailable on select specific abilities.
- Guide Abailable on select global abilities.


2023.04.17 (BR)
- Fixed the arrows not working...
- Added some guide descrition in galaxy panel.
- Fixed the boolean option guide display.
- Improved code readability. (Naming and location)
- More guide descriptions in label.txt.

2023.04.16 (BR)
- Updated guide and help to Html.

2023.04.14 (BR)
- Guide and Contextual help use Html in JEditorPane.

2023.04.12 (BR)
- Integrated Auto Contextual Help in Merged Options Panel.
- Formated the Guide display.
- Integrated Auto Contextual Help in Standard Options Panel.

2023.04.11 (BR)
- Finished Auto Contextual help tools for:
  - Galaxy Panel. ("GUIDE" button)
  - Race Panel. ("GUIDE" button)
  - List selection pop-up. ("?" button)

2023.04.10 (BR)
- Long range ship scans, long range planetary scans, and allies sharing scans will now also update "Auto-Flag".
- Removed the lag in the first list selection pop-up.
- List selection pop-up updates Galaxy preview.
- Contextual help is now removed when moving out of the option.
- Fixed Individual opponent race; ai and ability box overlap.

2023.04.09 (BR)
- Improved  pop-up list help.
- Added AI selection Help.

2023.04.08 (BR)
- Moved contextual help tools to HelpUI.
- Improved contextual help auto location.
- Added Help in pop-up list selection.
- pop-up list selection isn't static anymore.

2023.04.07 (BR)
- Added contextual help to the race and galaxy menu. "F1" will show the help for the option under the cursor. If no specific help is available, the global help will be shown.
- New Limited Annoying Warnings for Expansion, Genocide, and use of Bio weapons.
  - You can set a maximum number of empires warning you.
- Fixed Tooltip box not scaling well.

2023.04.05 (BR)
- Fixed Tech Never, Auto, Always labels.
- Fixed AI and Race selection Arrows bringing up the selection list.
- Added option to force new lines in multi-lines text, using "\n"
  - Used in help and descriptions.
- Preparation for contextual Help.

2023.04.04 (BR)
- Ctrl + Shift on scrolling = Ctrl Increment * Shift Increment / Base Increment.
- Removed useless initialization, Removed old Rand class which has now its file.
- New WYSIWYG option: The final galaxy will be the preview one. With controlled randomness.
  - Change the source number to change the galaxy.
  - 0 => random. (as before)
  - Applied WYSIWYG to Rectangular Galaxy.
  - Improved big source number randomness.
  - Applied WYSIWYG to Ellipse and spiral Galaxies.
  - Applied WYSIWYG to all other Galaxies.
  - the new random function extends now the Random class.


2023.04.03 (BR)
- Some code cleaning. (Ghost, imports, comments)
  - Removed some ghost of profiles.
  - Removed some old commented test.
  - Cleaned import list.
  - Made private some public methods.
  - Added new random function for galaxy factory.
  - Fixed little bug in pop-up lists.

2023.04.02 (BR)
- Right click on alert to center the map on the system.
- Totally removed Profiles Manager (Was no more maintained -> Danger)

2023.04.01 (BR)
- Cleaned the GUI pop-up call:
  - The parameters don't need to memorize the frame anymore.
- Renamed "Target Bombing" to "Limited Bombing" and adjusted the GUI texts.
  - in Option GUI and on the buttons: "Drop All" "Spare x pop" "No".
- Governor: Added an option to not infiltrate nor spy the xenophobic races.

2023.03.31 (BR)
- Custom Races:
  - Added Preferred Chip Set.
  - Added Preferred Chip Size.
  - Added pop up list managment.

2023.03.30 (BR)
- Added Auto-Flag option: Clear Flag Color.
- Fixed Rotp not starting in an empty folder!

2023.03.29 (BR)
- Partially Disabled Profiles Manager:
  - It was no more updated and may already be broken!
  - Almost everything is now available from the GUI.
- Up to 4 flags are now available!

2023.03.28 (BR)
- Auto-Flag:
  - Added option for colony ship Technologies.
  - Fixed multiple initialisation.
  - Fixed mose mouvement required to activate main menu on return.
  - Adjusted the panel width.
  - "Home" to set the selected planet flag following auto-flag rules.
  - "Alt"+"Home" to set all planets flag following auto-flag rules.

2023.03.27 (BR)
- Added auto-Flag on system when scouted.
- Fixed Red and white flags being swapped! (in 2023.03.25 changes)
- Fixed text on buttons no more always following the modifier keys.
- Fixed some Header errors.
- Auto-Flag: Fixed Artifact planets not setting the right flag.
- Auto-Flag: Resources and Environment normal or none = no flag by default.

2023.03.25 (BR)
- Fixed second Map Flag showing black instead of not showing.
- Made Flag list ready for more colors.

2023.03.24 (BR)
- "Precursor Relic" event:
  - Fixed SystemView.planetType() not always being up to date.
  - AIs and Player have now the same view of the new created planets.
  - Player is always notified of the planet creation.

2023.03.23 (BR)
  - Fixed crash due to unknown new options with some very old saves.

2023.03.21 (BR)
  - Fixed crash due to unknown new options with some old save.

2023.03.20 (BR)
  - Added Option for Dual Flag on planets.
  - Changed Mouse control on flags

2023.03.19 (BR)
  - Galaxy Setup Menu.
    - Fixed "Menu Options" sometime opening "Compact Static Options"
    - Added Help button.
    - "F1" = Help too.
  - Completed Galaxy Setup Menu Help.


2023.03.18 (BR)
  - Split Menu to Static and Dynamic Option.
    - Only Dynamic options are shown in Game.
  - Split standard looking menu, they were full.
  - Added Options to Space Pirates (Same as other Monster).
  - Added duplicate setting in Compact Dynamic Menu:
    - Setting Auto Colony.
    - Setting Auto Bombard.
  - Simplified the Standard menu declaration:
    - Add "null" in the list as column separator.
    - rows array is no more required.
  - Added MOD info on Galaxy map Help screen.
  - Completed Race Setup Menu Help.

2023.03.17 (Xilmi)
  - Integrate Terget Bombing to AI.

2023.03.17 (BR)
  - Option to Stop Bombing:
    - Added option to toggle this function.
    - This option will be available for AI.
  - Race Setup Menu.
    - Added Help button.
    - "F1" = Help too.

2023.03.15 (BR)
  - Add option to Stop Bombing when reaching a population target.

2023.03.15 (BR)
  - Add display of Turn and Year on the save panel.
  - Save Turn Start on it's Own File
  - Add option to auto refuse tech exchange

2023.03.14 (BR)
  - Fixed some AI not proposing tech deals.

2023.03.11 (BR)
  - Fixed System Scouted popup when AutoPlay.
  - Add option to avoid GNN Aliances info.

2023.03.09 (BR)
  - Fixed GUI malfunction after game played.
  - Added Colors to Compact Merged Advanced Options.

2023.03.07 (BR)
  - Added option to show Compact Merged Advanced Options only.
  - Space Monsters will be cancelled if you turn of the option.
  - Crystal and Amoeba Monster:
    - Added selectable delay after standard random events.
    - Added selectable Number of visited systems before the monster vanish.
    - Added option for reoccuring Monster.
  - Polish language fix.

2023.02.06 (Xilmi)
  - AI now identifies scouts in the ship-sending-method by exclusion rather than the isScout-flag.
This prevents an issue that after toggling on autoplay in an ongoing match ships designed by the player would falsely be identified as scouts and thus not be moved like other fleets.

2023.02.04 (Xilmi)
  - AI no longer counting already en-route transports towards what is needed to overwhelm a defending fleet. Doing so has lead to an issue where the AI would keep trickling in transports that would all be shot down.

2023.02.04 (BR)
  - Galaxy setup Panel: Fixed bug on Individual AI selection acting on the wrong opponent.

2023.01.02 (BR)
  - Added Map zooming Factor to merged options.

2023.01.01 (BR)
  - Split dynamic stars per empire from preferred Stars per empire.

2022.12.31 (BR)
  - Merged Advanced options and mod options in a single compact GUI.
  - Made the merged GUI available with "Shift-Click"-Advanced options.
  - Made the merged GUI available while playing a game, with "Ctrl"-o on galaxy map.

2022.12.27 (BR)
  - Fixed some new GUI interface issues.

2022.12.26 (BR)
  - Advanced option updated to new GUI interface.

2022.12.24 (BR)
  - BitmapGalaxy filename Box:
    - Increased width.
    - Uses scalable font to fit.
  - Fixed Fusion Font size being wrong sometime.
  - Generalized Base Options duplicate in Abstract Param.
  - Galaxy menu:
    - Number of opponents: added Full Control.
    - Selection Panel for AI selection

2022.12.23 (BR)
  - Option List Selection Panel: Fixed Bug with redundant values (Galaxy size).
  - BitmapGalaxy not selected: Fixed FileName box not totally hidden.
  - Option List Selection Panel Activation with "Ctrl-Click"
    - On galaxy shape options selection.

2022.12.22 (BR)
  - Option List Selection Panel Activation with "Ctrl-Click"
    - On mod menu options list.
    - On Ship set selection.
    - On galaxy shape selection.
    - On Galaxy size selection.
    - On Difficulty selection.

2022.12.21 (BR)
  - BitmapGalaxy: The last valid image folder is now saved and will be used if the current choice is not valid.
  - Show User AI: Fixed the missng "AI: Off".

2022.12.21 (Xilmi)
  - When using the "Use AI to handle transports"-governor-option the "Don't send from rich/artifact planets"-option will now be considered.
  - Fixed an issue where colonies would reduce eco-spending to clean after having manually set it to something higher with governor disabled.
  - Right-clicking the text right of the eco-slider with governor disabled will now only put the maximum amount required to it instead of building reserve.

2022.12.20 (BR)
  - GalaxyShape: "usingRegion"
    - Fixed overflow with some odd "textGalaxy" and some "BitmapGalaxy".
    - The regions' array are now dynamic.
    - Reduced the security reserve by a factor 10.
  - Fixed galaxyEdgeBuffer not set for Dynamic sizes.

2022.12.19 (BR)
  - Galaxy Bitmap: Fix and improvements.
  - Fixed Orion misplacement on big map (was always Top left!).
  - Galaxy Preview:
    - Added new "Mod Global Option" for Orion and Empires in color with bigger size.

2022.12.16 (BR)
  - Added Galaxy Bitmap Advanced.

2022.12.15 (BR)
  - Added Galaxy Bitmap grey level.
  - Added Galaxy Bitmap inverted grey level.
  - Added Galaxy Bitmap color.

2022.12.09 (BR)
  - Fixed "Change AI" setting the wrong Player AI.
  - Loading File with new options: Fixed "Autoplay"-option.
  - Fixed Player "Use New Race" Random selection being inverted

2022.12.08 (BR)
  - Fixed "Change AI" setting the wrong Opponent AI.
  - Replaced AI list duplicate by a dynamic one.

2022.12.07 (BR)
  - Fixed Restart compatibility issues.
  - Improved general compatibility with old game files.

2022.12.05 (BR)
  - Fixed loaded Game not saving Games.options correctly. (mixed with Gui parameters)

2022.12.04 (BR)
  - Fixed Local User settings not saving correctly.
  - Forced the creation of newGameSettings before loading a game.
  - Fixed some "initialOptions"-issues.

2022.12.03 (BR)
  - Text Shaped Galaxy: Fixed text not being saved.
  - Text Shaped Galaxy: Added Preview for popup selection window
  - Loading Game: Added Option Selection

2022.12.01 (BR)
  - Map Expand Panel: Purple crosses are visible on planetless stars wathever the year's configuration.
  - Map Expand Panel: Player's colonized planets won't have a green cross anymore.

2022.11.30 (BR)
  - Added option to avoid Artifact planets being too close to Home Worlds.

2022.11.29 (BR)
  - Added option to change AI in game, On the "species'abilities"-panel.

2022.11.28 (BR)
  - Fixed Fusion Font not loading outside the IDE.
  - Improved the Text Shaped Galaxy preview generation speed.
  - Removed "Beta" tag.

2022.11.27 (BR)
  - Fixed international font problems.
  - Added option to choose percentage needed to win council vote.
  - Added option to Display years left until next council.

2022.11.22 (BR)
  - Text shaped Galaxy: Added selection from file Galaxy.txt

2022.11.15 (BR)
  - Fixed possible crash while changing the number of companion world.
  - Added base galaxy size for Dynamic Galaxy with a general formula, valid for all galaxy size.
  - Text shaped Galaxy: Added option for "Fusion" font.

2022.11.14 (BR)
  - Linked the cost of Research revenue and cost multiplier.
  - Adjusted the combined cost formula of Research cost multiplier.
  - Adjusted the combined cost formula of Research discovery probability.

2022.11.13 (BR)
  - Replaced tech discovery probability product by sum.
  - Linked global and individual discovery probability.
  - Added cost management to tech discovery probability.

2022.11.12 (BR)
  - Fixed custom race edit / show panel display Glitch.
  - Restored the responsivity of race selection Panel.
  - Restored the shipset display.
  - Added Individual tech discovery probability.

2022.11.11 (BR)
  - Added Prefix and suffix option to custom race name, leader names and worlds name.
  - Selection popup available for global ability selection.
  - Fixed Missing Worlds suffix

2022.11.10 (BR)
  - Fixed game options not always being saved.
  - Fixed overlapping text in race ability selection.
  - Set Minimum Tech Discovery to 0.

2022.11.09 (BR)
  - Fixed some responsivity issues.
  - Fixed "Reworked" not being reloaded correctly.

2022.11.08 (BR)
  - Made Race customization panel descriptions more responsive.
  - Made Race customization panel Buttons more responsive to key modifiers.
  - Made Galaxy startup Panel Buttons more responsive to key modifiers.
  - Made Races startup Panel Buttons more responsive to key modifiers.
  - Made Mod startup Panel Buttons more responsive to key modifiers.

2022.11.07 (BR)
  - Added ability files to the opponents ability list.
  - Added PopUp to select opponent ability.

2022.11.06 (BR)
  - Fixed Missing initialization in "vanilla"-options.
  - Ctrl+Click on "selectable" will reset the abilities to default.
  - Fixed offset in opponent Abilities.
  - Fixed opponent list being deleted.

2022.11.05 (BR)
  - Added individual opponent Ability selection.
  - Added "reworked" to set the ability to "raceKey.race"

2022.11.03 (BR)
  - Fixed custom Race file list refresh.
  - Reduced selectable AI font size to fit the box.
  - Added custom race selection to opponent selection panel. (Not yet functionnal)
  - Fixed Crashing bug due to null pointer! (in Empire.Java)

2022.11.02 (BR)
  - Added options to make race player only.
  - Added Personality and objectives.
  - Removed Base Data Race.
  - Added some descriptions.
  - Moved Standard races on the right panel.

2022.10.30 (BR)
  - Added options to randomly load custom race file(MOD Option B - Custom Aliens: Yes, From Files)

2022.10.26 (BR)
  - Added options to shuriken galaxies, some time better looking.

2022.10.24 (BR)
  - Fixed lonely Orion in Galaxy preview. (When opponents are maxed out)
  - Added Companions worlds in Galaxy preview.
  - Added original moo small galaxy size: named it Micro = 24 stars.
  - Added Dynamic Galaxy size, proportional to number of opponents and preferred number of stars per empire.
  - Mixed Restart button with start button (ctrl+Start).
  - Ship set: Fixed race keeping the last player preferred chip set.
  - Fixed overlaping Leader text in Race diplomacy panel. (Adaptive font)
  - Updated max number of star with different formula for >4GB as java seems to loose efficiency!
  - All the settings are now saved in the game files, and are also saved as individual files:
    - Last.options for the last GUI settings. Saved when you exit a setup panel.
    - Game.options for the last played game settings. Saved when a game is started or loaded.
    - User.options for your preffered settings. Saved Panel-by-panel on-demand.
  - On the Main menu, Control-key will give access to load all options from a file.
  - Global Mod options are also accessible thru Control-key. There you can configure how options are loaded at launch and after a game was played: By default it's set as "Vanilla" and you won't see any changes.
    - Vanilla Launch = Race, Galaxy, and Advanced options Panels are set to "Defaults" and mods panels are set to "Last".
    - Vanilla After game =  Race, Galaxy, and Advanced options Panels are set to "Game" and mods panels are set to "last".
      - Choosing "Last", "Game", or "User" will set all panels to "Last", "Game", or "User".
  - Custom races can now be saved and reloaded. You can give them a name and description which will be displayed on the races panel when "Custom Races" is enabled.
  - The Available race files are displayed on the right and can be loaded by clicking on them. The one on the top of the list is the last race selected.
  - Selecting a race on the left list no longer loads them, it selects it as the base race, defining their relationship. To load them use, Ctrl-Click.
  - On the race diplomatic panel, the show race abilities will also display the AI that controls them (Top right)
  - Restart has been redone to manage new races and new options saving. While restarting, you can:
    - Swap the races of the swapped empires,
    - Keep the races of the swapped empires,
    - Use the GUI race for the player and swap the alien race.
    - Use the GUI race for the player and keep the alien race.
    - Change the player AI to the new selected one.
    - Change the aliens AI to the new selected ones.
    - Use the other GUI settings, without changing galaxy nor aliens.

2022.10.19 (BR)
  - Fixed Randomized alien races not reaching target values.

2022.10.14 (Xilmi)
  - Fixed an issue where the report of how many transports were destroyed it would show the number of transports that the defending fleet potentially could have destroyed instead of the actual number.
  - Fixed an issue whith Autoplay being enacted at the start of the game before the views were updated which led to not taking distances into consideration.
  - When sending a colony-ship to unexplored systems the AI will now double the value of yellow stars and multiply the value of orange and red stars by 1.5.
  - AI will no longer send scouts to systems it has already send a colony-ship to.
  - AI will be more efficient with its scouts by giving a higher priority to targets closer to existing scouts.
  - When loading a save-game there's now a validity check for fleets that eliminates fleets with negative amounts of ships. This is a work-around for an issue reported by /u/Thor1noak. Unfortunately the cause of of the underlying bug could not be determined from the save-game.

2022.10.08 (Xilmi)
  - Fixed a bug that caused scatter-pack-missiles doing way less damage than expected during orbital-bombardment. Preview was correct already but actual execution wasn't!
  - Fixed a crash that could occur when autoresolving combats that included missile-bases.
  - During combat AI stacks will now avoid triggering automatic reactive fire of enemy stacks with higher initiative when they can outrange them.
  - During combat target selection of AI will now double the preference of attacking an enemy stack, when it should be able to kill at least one ship in the stack.

2022.10.06 (Xilmi)
  - Fixed an issue that prevented you from switching off ship-building when the governor was enabled on planets that were captured while building ships. Thanks again to /u/Mjoelnir77 for reporting.

2022.10.04 (Xilmi)
  - Halfed the numner of systems for the biggest possible map-size. I wanted to do more trial&error to see what the biggest is that I could go but I couldn't be bothered to sit another several minutes through galaxy-creation-time.
  - Fixed polish translation of Deuterium Fuel Cells to be the same as the translation of Iridium Fuel Cells.
  - Colonies now always produce at least 0.1 income in order to prevent weird effects resulting from zero or negative income. This fixes an exploit reported by /u/Mjoelnir77

2022.10.03 (Xilmi)
  - Reduced the amount of animation-frames for shooting weapons and displaying weapon-effects when using auto-combat to speed it up significantly.
  - Reduced the amount of animation-frames for bio-weapons to the same number as for regular bombs.
  - The expansion-tab on the systems-screen now also provides information on fertility, mineral-richness and artifacts.
  - The exploit-tab on the systems-screen now also provides information on planet-type and size.
  - In autoplay-mode the personality and objective of your AI's leader is now visible in the diplomacy-tab of the races-screen.
  - Fixed that "Hybrid" was missing from the autoplay-options.
  - The order of "Fun" and "Character" in the menu have been swapped to indicate that "Character" is likely the easier of both options.
  - "Character" is the new default-AI-mode for now as I want to gather more feedback on it's changes and I think this increases the chance of people using that mode.
  - Fusion-AI will now ask others if they would start a joint war on their preferred target even if they are not already at war with their preferred target.
  - Fusion-AI will now agree to starting a joint war, if someone asks them to attack their preferred target together even if they wouldn't have done so on their own.
  - The AI-Mode "Character" has been reworked tremendously. The personality and objective of each leader should now have significant impact on how they behave.
    This impacts tech-slider-allocation-preferences, the choice who, if anyone is preferred as war target and how likely a war-declaration on their target is.
    Each objective type prefers a certain tech-category in the way, that they act as if all techs in that category cost only half of the regular price.
    Technologist => Computers, Industrialist => Construction, Diplomat => Force-Fields, Ecologist => Planetology, Expansionist => Propulsion, Militarist => Weapons
    Choice of favorite war-target now works as follows:
    Militarist => Their military-industrial-complex needs to justify itself and infuences the decisions of their leader. And the best justification is to have a strong enemy. They will always pick the opponent with the strongest military.
    Industrialist => Protecting their existing industry takes precedent over anything else. They will pick whoever is the owner of the colony that is closest to their core-worlds.
    Ecologist => Their main-interest is to keep the ecology of the galaxy as balanced as possible. They want to regulate species that have grown out of control and will always target whoever has the highest population. If that is themselves, they see no reason for war and will not attack anyone as war is not particularly great for the eco-systems of the planets either.
    Technologist => They want the techs. All of them. If you have techs, that they don't have you move onto their target-list. The higher the levels of these techs the higher you move up on their "to take techs from by force"-list. If they have everything everyone else has, they are completely content and won't attack anyone.
    Expansionist => They want more planets. Regardless of how many they already have. They want them quick and they don't want to make this goal hard for themselves. They attack in a similar pattern as the Industrialist. Except they look at what planet is closest to their core-fleet and they also take into account how much resistance they expect from their target.
    Diplomat => They are the most cunning of the bunch. They use a complex algorithm that takes a lot of things into account. In particular what the relationship of other races with each other looks like. They are very likely to pick on the ones who are already struggling.
    Personality impacts whether and when wars are declared and whether and when peace is considered. They impact the behavior as follows:
    Important note: None of the following is true, when there's only 2 factions left. In this case, all of them will always immediately attack.
    Ruthless => They will definitely attack their preferred target and chase it down until there's nothing left to attack. They don't care about their own losses and will only ever agree to peace when they are very close to extinction.
    Aggressive => They will attack even if they are at somewhat of a disadvantage. But they are not suicidal. They will make peace if things are looking badly or when they are eying another target.
    Xenophobic => They are cautious and opportunistic. They only attack when they see themselves at an advantage. They will make peace if things are looking badly or when they are eying another target.
    Erratic => On average they are just like the Xenophobes... But sometimes they are as aggressive as an aggressive one... other times they are quite timid and skittish. But the average is of little help, when they still declare war eventually. They will make peace if things are looking badly or when they are eying another target.
    Pacifist => They are actually real pacifists and don't want to have anyhting to do with war. They never start wars on their own. They will want to make peace as soon as the situation has changes. Regardless in what direction. Even if they are winning. Except when they still have transports en-route, that is!
    Honorable => They won't start a war unless someone asks them too. If they are asked to attack the target they are eyeing, they will declare war. They won't do surprise-attacks and always warn their target in advance. However, once they have commited to a war, they will not back down from it. There is no honour in backing down!
    Note, that the competitive strength of these personalities varies dramatically as I deliberately chose not to care about balancing them at all. All that was important to me for this AI-type is to make them play their roles in an immersive way!
    So while a Xenophobic Diplomat will naturally make smart decisions suitable for winning, whereas a Honorable Militarist might let themselves be dragged into a war with an opponent that will eventually just kill them.

2022.09.30 (Xilmi)
  - Shooting beam-weapons should now look much more like how it looked in Master of Orion.

2022.09.28 (Xilmi)
  - Fixed a bug reported by /u/Thor1Noak where the robotics-control-bonus of the Meklonar was not being taken into consideration for calculating how many alien factories could be converted within one turn and thus lead to neither building nor converting any factories at all.

2022.09.27 (Xilmi)
  - AI follows a more adaptive research-strategy in the expansion phase.
  - Fixed an issue where in certain cases the AI accidentally knew whether a system was colonized or not when it shouldn't be able to know it.
  - Fixed an issue where the governor wouldn't realize that planets became colonizable after the event that turns uncolonizable planets into colonizable ones.
  - Reworked diplomatic decision-making of Fusion-AI. It should be a lot more aggressive and also try to stop empires that are getting too strong.

2022.09.21 (Xilmi)
  - Fixed a crash reportet by /u/Thor1Noak that could occur when the AI wanted to check the range of their current colonizer during diplomatic negotiations, while only having a huge colonizer-design but now no longer wanting a huge design for colonizers but hasn't had the chance to design a new non-huge colony-ship yet because diplomacy is processed before ship-designing!
  - Changed e-mail-address for the bug-report-prompt to my own.

2022.09.20 (Xilmi)
  - Fixed a rare issue that could cause the governor to forget it was supposed to be building ships.
  - Fixed that the bombardment-preview would display too high of a kill-count when the attack-level exceeded 10.
  - AI no longer tries to reinvade rebelling colonies when they are under siege by their enemies.
  - AI now uses actual travel-turns for the scoring of where to send their ships. Previously this was extrapolated by distance:speed with a modifier for nebulae. This change likely will increase AI-processing-time on big maps but should help the AI to make better decisions when nebulae are involved.

2022.09.18 (Xilmi)
  - Removed AI: Unfair and added two new AI's instead: AI: Fun and AI: Character. The diplomatic behaviour of AI: Fusion has also been reworked.
  - AI: Fusion: While the race still has some impact on aggression-level, it is now significantly less aggressive for all races and more about playing safe.
  - AI: Character is roughly similar to how Fusion-AI used to work a while back and takes leader-personality into account for how aggressive it should be. Pick this option for getting the experience clostest to how it played before this update.
  - AI: Fun is meant to provide a fun challenge with comparable difficulty across different playthroughs rather than having extreme variance from one game to another. I don't want to spoil yet how exactly it works as I want some unbiased feedback. But I promise that it neither cheats nor is aware of the player to do so. This is now also the default for new games.
  - Random-options for AI have been changed accordingly. Instead of "Random" and "Random+" there now are:
  - AI: Random - Chooses a random AI out of all other AIs.
  - AI: R.Basic - Randomly chooses one of Base, Modnar or Rookie.
  - AI: R.Xilmi - Randomly chooses one of Roleplay, Hybrid, Fun, Character or Fusion.
  - AI: R.no relat - Randomly chooses on of the AIs that don't use relationship for decision-making, which are: Fun, Character and Fusion.
  - The impact of tech-level to both the power-graph and AI's consideration of other's power is now linked to how miniaturization works. This means getting new techs in early-game will have a much lower impact on the power-graph.
  - Fixed an issue that didn't take how far the mouse's scrolling wheel was spun into consideration of how far to scroll in load-game-screen. This issue exists at many places throughout the game that all need fixing. But fixing it for loading-screen was most important due to how much of a nuisance it was to scroll down to a turn-1 save if you have a lot of auto-saves.
  - Fixed that altering build-limit would only call governor when altered from colonies-screen.
  - Fixed governor overspending in ecology under certain circumstances.
  - AI now takes initiative into account when considering whether a speed-disadvantge will lead to dealing less damage.
  - Fixed an issue that prevented AI from attacking the Orion-guardian.

2022.09.13 (Xilmi)
  - Changed that after finishing a predefined amount of ships or a stargate the allocations weren't changed back automatically from ships to something else.
  - When you change the build-limit the governor is called and will immediately start building the ordered ships given it doesn't need all of it's allocation to build something else.
  - Having a build-limit set now will also tell the governor that it's colony is supposed to be building ships. In this case it doesn't need a tick in ship-allocation to remember that.
  - Governor will now spend the exact amount of money required into building the ships requested via build-limit instead of keeping the bar at a maximum.
  - Fixed an issue with tech-tree-generation when "Always" was chosen in "MOD Options B" for certain techs that could cause the available techs to be empty for certain tiers and thus made the category unresearchable.
  - When the opponent has a warp-dissipator, AI will not try to retreat their last ship at the last moment anymore and instead at the first moment it thinks it'll lose.
  - AI now will want to upgrade trade-treaties when the trade-volume is more than 1.5 than that of the last treaty or the treaty is maxed out instead of requiring both of these conditions to be met.

2022.09.12 (Xilmi)
  - Fixed issue introduced in last version that prevented the governor from building defensive structures.

2022.09.11 (Xilmi)
  - The player is now informed when a stargate is finished even if it was built using governor.
  - When the governor is active and the player is informed about being able to change allocations the part that readjused allocations on it's own differently from how the governor would have behaved is no longer executed.
  - The "Equalize Allocations"-button in the Tech-screen now uses a more equal algorithm for it's equalization.
  - Instead of using a cost-based fleet-power analysis the AI now uses one based on firepower and defensive stats. This should lead to more accurate assumptions about whether a fleet will be able to deal with their enemies. This will help the Fiershan and Altairi in particular as their bonuses are now correctly taken into consideration during this analyis.
  - Ship-design-screen and Military-tab in the race-screen now include racial-bonuses for attack and defense for the displayed ship-design-stats.
  - Fixed many bugs in AI-fleet behavior. Most of those caused by the revamp of using a fleet-power-based analysis but certainly also some that existed before. Keep an eye open for remaining unintentional behaviors, though!
  - Fixed issue causing AI not attacking space-monsters like the Guardian in space-combat.
  - Fixed issue where finishing a research-category would not automatically redistribute the allocation-points that were freed up by this.
  - Fixed issue that prevent you from using the governor to build ships in the same turn a stargate got finished.
  - Fixed a nested call of the governor that could lead to weird, unintentional slider-allocations.
  - Fixed an issue in the governor that could lead to not putting remaining allocation into either ships or research.
  - Fixed an issue in the governor that caused it to put an additional click into ship-building instead of only when it was meant to memorize that it was building ships before. This sometimes could lead to pollution.
  - Fixed an issue in the governor that could lead it to put more allocation into ecology, industry or ship than was needed to finish the current project.
  - Fixed an issue in the governor that could lead to allocating more production than it actually had available when building a stargate.
  - Fixed that you could change the allocation of the eco-slider when it was locked by using the max-slider-button.
  - Fixed that after maxing the eco-slider the function that makes sure that it's clean was called as that could lead to the slider not actually being maxed.
  - Fixed that when using the max-slider-buttons from inside of the Colonies-screen the sliders wouldn't properly update.

2022.09.09 (BR)
  - Moved restart button to the left side, to be visible in windowed mode too.

2022.09.09 (Xilmi)
  - The bombardment-prompt now includes an estimate of how many factories will be destroyed.
  - AI no longer assumes that producing population to man all already existing factories is always worth it. Instead the return of investment of workers working factories is compared to the savings of letting population grow naturally.
  - AI cost-benefit-analysis for invasions now takes lost-productivity into account on the cost-side and how many factories will likely be destroyed until the invasion arrives on the benefit-side.

2022.09.08 (BR)
  - Fixed restart issue for late game when an empire as lost his home world.

2022.09.06 (BR)
  - Added tools to load and save options.
  - Added some load/save buttons.
  - Regrouped "selectedxxx" and added new settings

2022.09.05 (BR)
  - Profile Manager: Fixed Number of opponents being limited by previous smaller galaxies.
  - Renamed Mod View menu To Mod Global
  - Added menuStartup and MenuLoadGame to Mod Global Menu
  - Cleaned Unused Class and methods

2022.09.05 (Xilmi)
  - Fixed width-issue in races-screen and replaced short text describing racial abilities with a more prominent hint to click the text to get full information about a species' abilities.
  - Autodesign as well as AI now try to fill up the design better when there's still some space left.
  - Some refactoring considering the Roleplay-AI. Roleplay-AI now uses the same AI-General as Fusion-AI. This shall bring some lacking aspects of it's play to Fusion-AI's level. All important distinctions are in it's AI-Diplomat.

2022.09.04 (Xilmi)
  - Introduced new AI-type: Hybrid. Hybrid-AI is based on Fusion-AI but uses the same Diplomacy- and Espionage-logic as Rookie-AI.
  - Planets initially spawned as fertile were lacking the associated size-increase. This is fixed now.
  - Fixed that confirming a design after using Auto would change the icon of the design.
  - Fixed that Incidents meant exclusively for the Roleplay-AI were also taken into consideration by other AI-types.
  - Fusion-AI will now retreat from enemy colonies it can't do damage to even if their fleet would survive aswell. This is to prevent useless losses if one stack has auto-repair but the colony would target another other.

2022.09.03 (BR)
  - Restart: Fixed nearby system order; Not important to the player, but the AI was fooled.
  - Restart: Fixed Swapped opponent randomly generated.

2022.09.02 (BR)
  - Restart: You can now choose the empire.
  - Custom Races Menu: Fixed ground attack cost.
  - Custom Races Menu: Swapped colors.
  - Fixed some Aliens races badly set.
  - Fixed The value in the Restart menu.

2022.09.01 (BR)
  - Addition of the Xilmi help file in pdf format, on each release, alongside the jar files.
  - Fixed Show abilities.

2022.09.01 (Xilmi)
  - Both trade-partners now gain faster trade-route-growth if one of them has a diplomacy-bonus.
  - Auto-ship-design now recognizes the role of the previous design in that slot and will create a design fulfilling that same role.
  - Fixed an issue that caused AI being able to research Future-Tech before it had all other techs in the respective category.
  - Fusion-AI less willing to resort to designs with almost no bombs when fighting multi-frontier-wars.
  - Removed a condition that could lead to Fusion-AI not to build colony-ships.
  - A bunch of improvements of how Fusion-AI reacts to their opponents building many missile-bases.

2022.08.31 (BR)
  - Diplomacy panel: Added show all abilities by clicking on "Ability".
  - Removed the values of the planet type.

2022.08.30 (BR)
  - Added Target Range for race customization.
  - Alien Races can be set to copy the player race.
  - Fixed Ocean and Jungle not being set.
  - Ranamed CustomRace to CustomRaceFactory to match the naming philosophy.

2022.08.28 (Xilmi)
  - The growth-speed of trade routes has been normalized and is no longer affected by how much one empire likes the other.
  - The racial diplomacy-bonus now impacts trade-route-growth-speed.
  - Removed an unintentional way of Fusion-AI rejecting peace-treaties.
  - Fixed an issue where the AI considered bio-weapons to always do no damage when there was at least one missile base on the strategical map. This makes them way stronger in mid-game-bio-weapon-elimination-wars.
  - Fixed an issue where the AI would always try and sometimes fail to find an alternative target for a fleet too small take on an enemy siege-fleet. This issue was especially problematic when they were outranged. And this fix should make the AI much better at defending.
  - During war AI will only use their own colonies as gatherpoints.

2022.08.27 (Xilmi)
  - Fixed an issue causing Modnar- and Rookie-AI to be replaced by Roleplay-AI.
  - The starting ship-designs for Fighter, Bomber and Destroyer are now procedurally generated to make sure they work correctly with Neo-Humans and custom-races that change the space on their ships.
  - There now is an Auto-button on the ship-design-screen that will automatically generate a design for the selected size.
  - Fixed an issue that could cause missile-boats to be designed with sizes that weren't intended for missile-boats.
  - Further improved invasion-logic of Fusion-AI.
  - Fusion-AI will now adapt the usage of shields depending on how many of the systems they can reach are in nebulae.
  - Fusion-AI now uses a more optimistic logic to determine whether its fleets should be able to handle enemy missile-bases during decision-making where to send their fleets.
  - Fusion-AI will no longer retreat defending ships when they are the last stack other than their planet and the missile-bases would beat the opponent all alone.
  - Fusion-AI will no longer consider personality to determine how aggressive it should be. However, there is now a bigger variance in how the race impacts aggressivness. This also means the extremes of extremely aggressive and extremely passive have been removed and everyone is within a range of 67-150% of the default. Note that for now all custom-races played by the AI will use default-aggressivenes instead of something appropriate to their modifiers.

2022.08.27 (BR)
  - Adjusted Race Customization setting cost.
  - Changed the randomizetion limits with Min, Max and Smooth Edges
  - Added "boolean Empire.isCustomRace()"
  - Added to Empire methods for every modnar feature.
  - Replaced the direct call to dataRace by the Empires ones.
  - Set description4 for the customized races.
  - Changed the font size for Modnar Races with too long description.
  - Fixed list randomization in custom Race.
  - Cleaned UserPreferences from removed parameters.
  - Fixed Hostile, Poor and UltraPoor not bein set.
  - Balanced the cost according to Xilmi's recommendations.
  - Preselected opponent won't be set as customized race.

2022.08.26 (BR)
  - Added Player Race Customization.
  - Added Alien Race Randomization.

2022.08.24 (BR)
  - Fixed an old bug where "race" and "dataRace" were mixed, affecting the "randomized race abilities"-option.
  - Better integration of Modnar races abilities thru Race and RaceFactory classes (will be needed later).
  - Corrected Misnamed folders starting with a capital letter.
  - Corrected a syntax error in a property name.
  - Some more "race" to "dataRace" correction.
  - Added personal github building tools allowing easier release Notes.

2022.08.23 (Xilmi)
  - Fixed a bug that would break tech-trees when using the "Always" option for techs in the "MOD Options B"-menu.

2022.08.21 (Xilmi)
  - Fixed an issue that could cause AI to bomb when it shouldn't and not bomb when it should.
  - The amount of ships that cover for an incoming invasion of an enemy planet will be reduced in some cases.
  - You can now create rally-points by right-clicking a system while having another system selected. This will also shift all rallies going towards the selected system to the right-clicked system. This is a fast and convenient way to quickly reorganize rally-points.

2022.08.17 (Xilmi)
  - The scout-fix from yesterdays version could cause AI to spam lots of colony-ships. This has been fixed.

2022.08.16 (Xilmi)
  - You can now review each races' ability in the diplomacy-tab in the races-screen
  - AI will now continue to use already existing scout-designs when it doesn't want scouts anymore rather than having them idle until they are scrapped (primarily impacts NeoHumans)
  - When the AI designs ships where the primary weapon is 2-shot-missiles it will not use shields or defensive specials at the same time in favor of more fire-power

2022.08.15 (Xilmi)
  - Fixed an issue where AI would consider potential enemy missile-bases as more dangerous than they actually are during invasion-calculations

2022.08.14 (Xilmi)
  - Fixed an issue where AI would continue to build huge colony-ships when it shouldn't
  - Improved selection of systems where Fusion-AI builds colony-ships to allow faster expansion
  - Fusion-AI will now avoid attacking undefended planets in tactical-combat when it would destroy a colony it still wants to invade
  - Fixed issue where Fusion-AI would sometimes bombard planets it shouldn't bombard
  - Fusion-AI invasion-logic is now completely driven by cost-benefit analysis including the troops expected to be shot down
  - Fusion-AI no longer refitting factories when there's an urgent threat like an invasion or a siege

2022.08.09 (BR)
  - Technology Always/Never: Never affect Artifacts Planets Too.
  - Technology Always/Never: Removed Terraform120 as it's already Always, and selecting Never crash the game!

2022.08.09 (BR)
  - Restart: Debuged the random placement of alien races.
  - Restart: If opponents were set to random, the initial realization will be taken. For race, AI, personality and objective
  - Removed old "Race change"-option
  - Added Restart options to Remnants.cfg
  - Added "Random Events Starting Turn" to "MOD Options B". This setting was already available in Profiles.cfg

2022.08.09 (Xilmi)
  - Healthbar of currently selected stack now matches border-color to make it easier to tell which stack is currently selected

2022.08.08 (Xilmi)
  - Hostily from Advanced Options now impacts Fusion-AI
  - Added "Smart-Resolve" (like Auto-Resolve but allowed to retreat) to the ship-combat-prompt-options

2022.08.07 (Xilmi)
  - Fixed issues with AI tech-selection
  - AI will not focus on computer techs before it has the techs it needs for a rush
  - Fixed an issue present in both governor and AI that would send more people from rich and fewer people from poor systems than intended
  - Fixed an issue where AI started building too many military-ships too early in the game

2022.08.07 (BR)
  - Removed every calls to Java 9 and Java 11. Now only Java 8.
  - Initial Profiles.cfg generation: removed call to the updated "Always Stargates"

2022.08.06 (BR)
  - Removed the useless double call to options() and newOptions().
  - Rewrote "Restart with a new race". It's now a "Start" allowing to load an old save and copy galaxy and opponents.

2022.08.04 (BR)
  - Made tools to simplify setting addition to user preferences: Only two lines are needed.
  - Made tools to simplify setting addition to MOD Options GUI: Only two lines are needed (Using above tools). Compatible with traditionnal settings.
  - On these new settings the middle button will now reset the setting to its default value.
  - The GUI auto resize up to 4 columns and 6 rows.
  - Added two GUI: MOD Options B and Display Options.
  - Display option GUI: Added all the galaxy Map zooming settings already added to Remnant.cfg.
  - MOD Options B GUI: Added the galaxy spacing options
  - Maximum Spacing Limit is now under your control.
  - MOD Options B GUI: Added 8 key Technology control with Always/Never/Auto options; For Player or AI.
  - Technologies: Irradiated Cloaking Stargate Hyperspace Industry2 Thorium Transport Terraforming120.
  - MOD Options A GUI: Added option to give Artifact, Fertile, Rich or Ultra-Rich Home World to Player/AI.
  - Added all these new things to Profiles Manager.

2022.07.25 (Xilmi)
  - Changed version-string from to "Rotp-C-M-X-BR" to "Fusion-Mod"
  - Renamed AI's Legacy => Fusion, Advanced => Roleplay
  - Restored default- and maximum empire-count from Fusion-Mod
  - Improved AIs ability to deal with starting with a rich or artifact-homeworld
  - AI with superior technology more likely to build bigger fleets
  - Fusion AI considers backstab-potential of other races before declaring war
  - Fusion AI now uses an aggressiveness model to determine whether to go to war. Aggressiveness also depends on leader-personality.
  - Fusion AI war-weariness no longer depends on aggressiveness in order to reduce hit&run-exploits against less aggressive races

2022.07.24 (BR)
  - Replaced Modnar Ships colors settings with last Ray's settings.

2022.07.24 (BR)
  - Restored default language management.

2022.07.24 (BR)
  - Added GridCircularDisplay to Remnant.cfg.

2022.07.24 (BR)
  - Added full mouse control to Galaxy Options GUI.
  - Added new races on/off on Galaxy Options GUI.

2022.07.23 (BR)
  - Added easy control to switch ON/OFF the new races.
  - Xilmi improvement for the new races with Ultra-Rich Home World.

2022.07.22 (BR)
  - Retreat Restriction Current value now displayed as text instead of integer.
  - The other languages are available again.

2022.07.22 (BR)
  - Minor bugs correction.
  - Auto generated Profiles.cfg: Removed the "surprise"-action from "MyRandom" for a better feeling in initial random testing!

2022.07.21 (BR)
  - Made Rookie AI independent of Base and Modnar AI.
  - Restored original Base and Modnar AI.
  - Added Low fuel range. (to compensate companion bonus!)
  - Allow Fuel Range edition.
  - Allow Warp Speed edition.
  - Allow Terraforming Hostile edition.
  - Allow AI Hostility edition.
  - Allow Research Rate edition.
  - Debug Random Events edition.
  - Added Random Events Starting Year.
  - Added Option to always have the Control Irradiated in Tech tree
  - Added Always Irradiated to Modnar GUI

2022.07.15 (BR)
  - Changing Player Race: Fixed Technology tree re-generation.
  - Minor bugs Fix
  - Added total mouse control to Modnar and Advanced GUI

2022.07.13 (BR)
  - Restored Fuel Range.
  - Added randomness in the distribution of companion worlds.
    - Up to 6 companions worlds are now available.
    - Negative value of companion worlds for the original distribution.
  - Added tools for symmetric Galaxies generation.
    - Added symmetric option to Elliptical Galaxies.
    - Added symmetric option to Spiral Galaxies.
    - Added symmetric option to Spiral Arms Galaxies.
      - Added Straigth and Very Loose options to Spiral Arms Galaxies.
  - Updated to Xilmi Fusion 2022-07-13.

2022.07.05 (BR)
  - Added AI filters for individual filling option.
  - Added secondary options for Galaxy shapes.
  - Added possibility to hide parameters in Profiles.cfg

2022.07.01 (BR)
  - Junit test integration to github
  - Pom file normalization
  - Minor bugs solved
  - Updated to ROTP Fusion-MOD v2022.06.29

2022.06.29 (BR)
  - Copy of Fusion-MOD v2022.06.25
  - Merged with 1.02a_modnar_MOD39_newRaces
  - Merged with Profiles Manager
  - Added some on the side feature...
