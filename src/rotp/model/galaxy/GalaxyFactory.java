/*
 * Copyright 2015-2020 Ray Fowler
 * 
 * Licensed under the GNU General Public License, Version 3 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *	 https://www.gnu.org/licenses/gpl-3.0.html
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package rotp.model.galaxy;

import static rotp.model.game.IBaseOptsTools.GAME_OPTIONS_FILE;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import rotp.model.empires.Empire;
import rotp.model.empires.Empire.EmpireBaseData;
import rotp.model.empires.Leader;
import rotp.model.empires.species.Species;
import rotp.model.empires.species.SpeciesFactory;
import rotp.model.galaxy.Galaxy.GalaxyBaseData;
import rotp.model.galaxy.StarSystem.SystemBaseData;
import rotp.model.galaxy.shapes.GalaxyShape;
import rotp.model.galaxy.shapes.GalaxyShape.EmpireSystem;
import rotp.model.galaxy.shapes.GalaxyShape.StarPt;
import rotp.model.game.GameSession;
import rotp.model.game.IGameOptions;
import rotp.model.planet.Planet;
import rotp.model.tech.Tech; // modnar: add game mode to start all Empires with 2 random techs
import rotp.model.tech.TechTree; // modnar: add game mode to start all Empires with 2 random techs
import rotp.ui.util.planets.PlanetImager;
import rotp.util.Base;

public final class GalaxyFactory implements Base {
	private static GalaxyFactory instance = new GalaxyFactory();
	public  static GalaxyFactory current() { return instance; }
	/**
	 * Companion world Greek letter prefix
	 */
	public static final String[] compSysName = new String[]{"α", "β", "γ", "δ", "ε", "ζ"};// BR : added two possibilities
	private static final boolean showEmp = false; // BR: for debug
	private static final boolean showAI	 = false; // BR: for debug

	private float selectedMinDistArtifactPlanet;
	private int worstRouteHostility;

	public Galaxy newGalaxy(GalaxyCopy src) {
		GalaxyBaseData gc = src.galSrc;
		Species.loadAllList();
		IGameOptions opts = GameSession.instance().options();
		selectedMinDistArtifactPlanet = opts.selectedMinDistArtifactPlanet();

		opts.selectedRestartChangesPlayerRace(src.selectedRestartChangesPlayerRace());
		if (!opts.selectedRestartAppliesSettings())
			opts = src.options();

		Galaxy g = new Galaxy(gc);
		g.restartedGame = true;
		g.swappedPositions = src.swappedPositions();
		GameSession.instance().galaxy(g);
		log("Creating copy of Galaxy size: ", fmt(g.width(),2), "@", fmt(g.height(),2));
		addNebulas(g, src);

		SpeciesFactory sf = new SpeciesFactory(opts, src, 0);
		Species playerSpecies = sf.getPlayerSpecies();
		List<Species> aliens  = sf.getAlienSpecies();
		List<String> systemNames = playerSpecies.systemNames();
		shuffle(systemNames);

		addPlayerSystemForGalaxy(g, playerSpecies, 0, null, src);
		addAlienRaceSystemsForGalaxy(g, 1, null, src, aliens);
		addUnsettledSystemsForGalaxy(g, gc);		
		init(g, System.currentTimeMillis());
		opts.saveOptionsToFile(GAME_OPTIONS_FILE);
		return g;
	}
	public Galaxy newGalaxy() {
		Species.loadAllList();
		IGameOptions opts = GameSession.instance().options();
		worstRouteHostility = opts.worstRouteHostility();
		selectedMinDistArtifactPlanet = opts.selectedMinDistArtifactPlanet();

		GalaxyShape sh = opts.galaxyShape();
		sh.generateFinal();

		Galaxy g = new Galaxy(sh);
		GameSession.instance().galaxy(g);
		log("Creating Galaxy size: ", fmt(g.width(),2), "@", fmt(g.height(),2));
		long tm0 = System.currentTimeMillis();

		createNebulas(g, sh);
		long tm1 = System.currentTimeMillis();
		log(str(g.nebulas().size()) + " Nebulas: "+(tm1-tm0)+"ms");

		SpeciesFactory sf = new SpeciesFactory(opts, null, 0);
		Species playerSpecies = sf.getPlayerSpecies();
		List<Species> aliens  = sf.getAlienSpecies();
		long tm2 = System.currentTimeMillis();
		log(str(aliens.size()+1) + " Species: "+(tm2-tm1)+"ms");

		List<String> systemNames = playerSpecies.systemNames();
		shuffle(systemNames);
		List<EmpireSystem> empires = sh.empireSystems();

		addPlayerSystemForGalaxy(g, playerSpecies, 0, empires);
		empires.remove(empires.get(0));
		addAlienRaceSystemsForGalaxy(g, 1, empires, aliens);
		addUnsettledSystemsForGalaxy(g, sh);

		// remove empty nebula
		List<Nebula> allNebula = new ArrayList<>(g.nebulas());
		for (Nebula neb: allNebula) {
			if (neb.noStars()) {
				g.nebulas().remove(neb);
				System.err.println("g.nebulas().remove(neb);");
			}
		}

		// for larger nebula (>= 3 contained stars), enrich the center-most system
		// typical need larger maps (>200 stars) for this to happen
		for (Nebula n: g.nebulas())
			n.enrichCentralSystem();

		long tm3 = System.currentTimeMillis();
		log(str(g.numStarSystems()) ," Systems, ",str(Planet.COUNT)," Planets: "+(tm3-tm2)+"ms");
		init(g, tm3);
		opts.saveOptionsToFile(GAME_OPTIONS_FILE);
		return g;
	}
	private void showAI(Galaxy g) {
		System.out.println("========================================================");
		for (Empire emp : g.empires()) {
			int id = emp.homeSysId();
			int ai = emp.selectedAI;
			String name	  = emp.raceName();
			String home	  = g.system(id).name();
			String aiName = emp.getAiName(); 
			System.out.println(
					String.format("%-4sName = ",     id)
					+ String.format("%-16sHome = ",  name)
					+ String.format("%-12sAI id = ", home)
					+ String.format("%-4sAI Name =", ai)
					+ aiName
					);
		}
		System.out.println();
	}
	private void showEmp(Galaxy g) {
		System.out.println("GalaxyFactory.showEmp = true ===========================================");
		System.out.println();
		for (Empire emp : g.empires()) {
			int id = emp.homeSysId();
			StarSystem sys = g.system(id);
			Leader boss = emp.leader();
			System.out.println(
					String.format("%-16s", emp.civilizationName())
					+ String.format("%-12s", sys.name())
					+ String.format("%-16s", emp.speciesSkillsName())
					+ String.format("%-12s", boss.personality())
					+ String.format("%-15s", boss.objective())
					+ String.format("%-22s", emp.diplomatAI())
//					+ String.format("ID=" + "%-4s", id)
//					+ String.format("x=" + "%-11s", sys.x())
//					+ String.format("y=" + "%-11s", sys.y())
					+ String.format("AI=" + "%-4s", emp.selectedAI)
					+ emp.getAiName()
					);
		}
		System.out.println();
	}
	@SuppressWarnings("unused")
	private boolean checkIdentique(Galaxy g) {
		System.out.println("num Star Systems = " + g.systemCount + "num Empire = " + g.empires().length);
		for (int i=0; i<g.systemCount; i++) {
			System.out.println("Systems " + i
					+ "	x = " + g.system(i).x()
					+ "	y = " + g.system(i).y()
					+ "	name = " + g.system(i).name()
					);
		}
		boolean identique = false;
		int lim = g.systemCount-1;
		for (int i=0; i<lim; i++) {
			float x1 = g.starSystems()[i].x();
			float y1 = g.starSystems()[i].y();
			for (int k=i+1; k<=lim; k++) {
				float x2 = g.starSystems()[k].x();
				float y2 = g.starSystems()[k].y();
				double distSq = Math.pow(x2-x1, 2.0) + Math.pow(y2-y1, 2.0);
				if (distSq < 0.5) {
					System.out.println("========== i = " + i + "  k = " + k + "  distSq = " + distSq);
					identique = true;
				}
			}
		}
		lim = g.empires().length-1;
		for (int i=0; i<lim; i++) {
			Empire e = g.empires()[i];
			if (e == null) 
				return identique;
			int h1 = e.homeSysId();
			for (int k=i+1; k<=lim; k++) {
				e = g.empires()[k];
				if (e == null) 
					return identique;
				int h2 = e.homeSysId();
				if (h1 == h2) {
					System.out.println("========== i = " + i + "  k = " + k + "  Home World ID = " + h1);
					identique = true;
				}
			}
		}
		return identique;
	}
	// BR: Common part of "Restart" standard "Start"
	private void init(Galaxy g, long tm2) {
		IGameOptions opts = options();
		g.ironmanLockedOptions = !opts.isGameOptionsAllowed();
		// after systems created, add system views for each empire
		for (Empire e: g.empires()) {
			e.loadStartingTechs();
			// modnar: add game mode to start all Empires with 2 random techs
			if (opts.selectedRandomTechStart()) {
				// randomUnknownTech, somewhat awkward to use in succession
				//e.tech().learnTech(e.tech().randomUnknownTech(1,4).id());
				//e.tech().learnTech(e.tech().randomUnknownTech(1,4).id());

				// generate full tech tree
				TechTree eTech = e.tech();
				List<String> firstTierTechs = new ArrayList<>();
				List<String> allTechs = new ArrayList<>();
				allTechs.addAll(eTech.computer().allTechs());
				allTechs.addAll(eTech.construction().allTechs());
				allTechs.addAll(eTech.forceField().allTechs());
				allTechs.addAll(eTech.planetology().allTechs());
				allTechs.addAll(eTech.propulsion().allTechs());
				allTechs.addAll(eTech.weapon().allTechs());
				for (String id: allTechs) {
					Tech t = tech(id);
					// pick only from first tier/quintile
					if ((t.level() >= 2) && (t.level() <= 5))
						firstTierTechs.add(id);
				}
				// shuffle for randomness
				shuffle(firstTierTechs);
				eTech.learnTech(firstTierTechs.get(0));
				eTech.learnTech(firstTierTechs.get(1));
			}
		}
		long tm3 = System.currentTimeMillis();
		log("load starting techs: "+(tm3-tm2)+"ms");

		for (Empire e: g.empires()) {
			e.loadStartingShipDesigns();
		}
		long tm3b = System.currentTimeMillis();
		log("load ship designs: "+(tm3b-tm3)+"ms");

		int companionWorlds = opts.selectedCompanionWorlds();
		for (Empire e: g.empires()) {
			e.colonizeHomeworld();
			// modnar: add option to start game with additional colonies
			// modnar: colonize these 0 to 4 additional colonies
			for (int i=0; i<companionWorlds; i++) {
				e.colonizeCompanionWorld(e.compSysId(i));
			}
		}
		long tm3c = System.currentTimeMillis();
		log("colonize homeworld: "+(tm3c-tm3b)+"ms");

		// after all is done, set playerCiv
		g.player(g.empire(0));
		for (Empire e : g.empires()) {
			if (e.isHumanEmpire())
				e.setBeginningColonyAllocations();
		}

		for (Empire e : g.empires())
			e.ai().scientist().setDefaultTechTreeAllocations();

		for (Empire e1 : g.empires()) {
			for (Empire e2 : g.empires())
				e1.addViewFor(e2);
		}

		// this takes the longest time
		for (Empire e: g.empires()) {
			e.sv.refreshFullScan(e.homeSysId());
			e.setVisibleShips(e.homeSysId());
		}

		g.council().init();

		long tm4 = System.currentTimeMillis();
		log("Other inits: "+(tm4-tm3c)+"ms");

		for (Empire e : g.empires()) {
			if (e.isHumanEmpire()) {
				e.refreshViews(false);
				e.makeNextTurnDecisions();
			}
		}
		long tm5 = System.currentTimeMillis();
		log("Next Turn Decision: "+(tm5-tm4)+"ms");

		PlanetImager.current().finished();

		opts.resetShipDisplay();
		opts.dynOpts().setObject(Galaxy.EMPIRES_KEY, g.empires());
		// Save initial state
		g.backupStarSystem();

		if (showEmp) showEmp(g);
		if (showAI)  showAI(g);
	}
	// -#-
	private void addPlayerSystemForGalaxy(Galaxy g, Species playerSpecies, int id, List<EmpireSystem> empSystems) {
		StarSystemFactory sysFactory = StarSystemFactory.current();
		// creates a star system for player, using selected options
		IGameOptions opts = GameSession.instance().options();

		// create home system for player
		EmpireSystem empSystem = empSystems.get(id);
		StarSystem sys = sysFactory.newSystemForPlayer(playerSpecies , g);
		sys.setXY(empSystem.colony());
		sys.name(playerSpecies.getHomeWorldName());
		g.addStarSystem(sys);

		// modnar: add option to start game with additional colonies
		// between 0 to 6 additional colonies, set in UserPreferences
		int numCompWorlds;
		int[] compSysId;
		numCompWorlds = options().selectedCompanionWorlds();
		compSysId = new int[numCompWorlds];
		if (numCompWorlds > 0) {
			GalaxyShape sh = opts.galaxyShape();
			for (int i=0; i<numCompWorlds; i++) { // BR: Symmetry management
				StarSystem sysComp = sysFactory.newCompanionSystemForRace(g, 0);
				sysComp.setXY(sh.getCompanion(0, i));
				sysComp.name(compSysName[i]+" "+sys.name()); // companion world greek letter prefix
				g.addStarSystem(sysComp);
				compSysId[i] = sysComp.id;
			}
		}
		// add Empire to galaxy
		// modnar: add option to start game with additional colonies
		// modnar: compSysId is the System ID array for these additional colonies
		Empire emp = new Empire(g, id, playerSpecies, sys, compSysId, null);
		g.addEmpire(emp);

		//log("Adding star system: ", sys.name(), " - ", playerRace.id, " : ", fmt(sys.x(),2), "@", fmt(sys.y(),2));

		// add other systems in this EmpireSystem
		// ensure 1st nearby system is colonizable
		boolean needHabitable;
		int num1 = opts.firstRingSystemNumber();
		int num2 = opts.secondRingSystemNumber();
		int need1 = opts.firstRingHabitable();
		int need2 = opts.secondRingHabitable();

		for (int i=1;i<empSystem.numSystems();i++) {
			StarPt pt = empSystem.nearby(i);
			boolean needHabitable1 = (need1>0) && (need1==num1);
			boolean needHabitable2 = (need2>0) && (need2==num2);
			needHabitable = needHabitable1 || needHabitable2;
			StarSystem sys0 = sysFactory.newSystem(g);
			if (pt.isRoute())
				sys0 = getValidRouteStarSystem(g, sys0);
			if (needHabitable)
				sys0 = getHabitableStarSystem(g, sys0);
//				while ((sys0 == null) || !sys0.planet().isEnvironmentFriendly())
//					sys0 = sysFactory.newSystem(g);
			sys0.setXY(pt);
			validateArtefactDistance(sys);
			g.addStarSystem(sys0);
			num1--;
			num2--;
			if (sys0.planet().isEnvironmentFriendly()) {
				need1--;
				need2--;
			}
		}
//		System.out.println("End Player checkIdentique = " + checkIdentique(g));
	}
	private void addPlayerSystemForGalaxy(Galaxy g, Species playerSpecies, int id, List<EmpireSystem> empSystems, GalaxyCopy src) {
		StarSystemFactory sysFactory = StarSystemFactory.current();
		// creates a star system for player, using selected options
		GalaxyBaseData galSrc = src.galSrc;
		EmpireBaseData empSrc = galSrc.empires[id];

		// create home system for player
		StarSystem sys = sysFactory.newSystemForPlayer(playerSpecies , g);

		SystemBaseData ref = empSrc.homeSys;
		sys.setXY(ref.x, ref.y);
		sys.name(playerSpecies.getHomeWorldName());
		g.addStarSystem(sys);

		// modnar: add option to start game with additional colonies
		// between 0 to 6 additional colonies, set in UserPreferences
		int numCompWorlds;
		int[] compSysId;
		numCompWorlds = galSrc.numCompWorlds;
		compSysId = new int[numCompWorlds];
		if (numCompWorlds > 0) {
			for (int i=0; i<numCompWorlds; i++) {
				ref = empSrc.companions[i];
				StarSystem sysComp = sysFactory.copySystem(g, ref);
				sysComp.setXY(ref.x, ref.y);
				sysComp.name(compSysName[i]+" "+sys.name()); // companion world greek letter prefix
				g.addStarSystem(sysComp);
				compSysId[i] = sysComp.id;
			}
		}
		// add Empire to galaxy
		// modnar: add option to start game with additional colonies
		// modnar: compSysId is the System ID array for these additional colonies
		Empire emp = new Empire(g, id, playerSpecies, sys, compSysId, empSrc);
		g.addEmpire(emp);

		//log("Adding star system: ", sys.name(), " - ", playerRace.id, " : ", fmt(sys.x(),2), "@", fmt(sys.y(),2));

		// add other systems in this EmpireSystem
		// ensure 1st nearby system is colonizable
		int nearbyNum = src.numNearBySystem();
		for (int i=1; i<=nearbyNum; i++) {
			ref = galSrc.starSystems[g.numStarSystems()];
			StarSystem sys0	= sysFactory.copySystem(g, ref);
			sys0.setXY(ref.x, ref.y);
			g.addStarSystem(sys0);
		}
//		System.out.println("End Player checkIdentique = " + checkIdentique(g));
	}
	private void addAlienRaceSystemsForGalaxy(Galaxy g, int startId, List<EmpireSystem> empSystems, List<Species> aliens) {
		StarSystemFactory sysFactory = StarSystemFactory.current();
		IGameOptions opts = GameSession.instance().options();
		// creates a star system for each race, and then additional star
		// systems based on the galaxy size selected at startup
		// possible the galaxy shape could not fit in all of the races
		GalaxyShape sh = opts.galaxyShape();
		int empId = startId;
		int maxRaces = min(aliens.size(), empSystems.size());

		for (int h=0; h<maxRaces; h++) {
			StarSystem sys;
			Species species = aliens.get(h);

			EmpireSystem empSystem = null;
			sys = sysFactory.newSystemForRace(species, g);
			empSystem = empSystems.get(h);
			sys.setXY(empSystem.colony());
			sys.name(species.getHomeWorldName());
			g.addStarSystem(sys);

			// modnar: add option to start game with additional colonies
			// between 0 to 6 additional colonies, set in UserPreferences
			int numCompWorlds = options().selectedCompanionWorlds();
			int[] compSysId = new int[numCompWorlds];
			if (numCompWorlds > 0) {
				for (int i=0; i<numCompWorlds; i++) { // BR: Symmetry management
					StarSystem sysComp = sysFactory.newCompanionSystemForRace(g, i+1);
					sysComp.setXY(sh.getCompanion(h+1, i));
					sysComp.name(compSysName[i]+" "+sys.name()); // companion world greek letter prefix
					g.addStarSystem(sysComp);
					compSysId[i] = sysComp.id;
				}
			}
			Empire emp = new Empire(g, empId, species, sys, compSysId, null);
			g.addEmpire(emp);
			empId++;

			// create nearby systems (normally required to be at least 1 habitable)
			int num1 = opts.firstRingSystemNumber();
			int num2 = opts.secondRingSystemNumber();
			int need1 = opts.firstRingHabitable();
			int need2 = opts.secondRingHabitable();

			for (int i=1;i<empSystem.numSystems();i++) {
				StarPt pt = empSystem.nearby(i);
				boolean needHabitable1 = (need1>0) && (need1==num1);
				boolean needHabitable2 = (need2>0) && (need2==num2);
				boolean needHabitable = needHabitable1 || needHabitable2;

				StarSystem sys0 = sysFactory.newSystem(g);
				if (sh.isSymmetric()) { // BR: Symmetry management
					// BR: Symmetric Galaxy: copy Player nearby systems
					StarSystem refStar = g.starSystems()[numCompWorlds + i];
					sys0 = sysFactory.copySystem(g, refStar);
				}
				else {
					if (pt.isRoute())
						sys0 = getValidRouteStarSystem(g, sys0);
					if (needHabitable)
						sys0 = getHabitableStarSystem(g, sys0);
//						while ((sys0 == null) || !sys0.planet().isEnvironmentFriendly())
//							sys0 = sysFactory.newSystem(g);
				}
				sys0.setXY(pt);
				validateArtefactDistance(sys);
				g.addStarSystem(sys0);
				num1--;
				num2--;
				if (sys0.planet().isEnvironmentFriendly()) {
					need1--;
					need2--;
				}
			}
//			System.out.println("End alien " + h + "  checkIdentique = " + checkIdentique(g));
		}
	}
	private void addAlienRaceSystemsForGalaxy(Galaxy g, int startId, List<EmpireSystem> empSystems, GalaxyCopy src, List<Species> aliens) {
		StarSystemFactory sysFactory = StarSystemFactory.current();
		// creates a star system for each race, and then additional star
		// systems based on the galaxy size selected at startup
		// possible the galaxy shape could not fit in all of the races
		GalaxyBaseData galSrc	= src.galSrc;
		EmpireBaseData empSrc[]	= galSrc.empires;
		int empId = startId;
		int maxRaces = empSrc.length-1;

		for (int h=0; h<maxRaces; h++) {
			StarSystem sys;
			Species species = aliens.get(h);

			sys = sysFactory.newSystemForRace(species, g);
			SystemBaseData ref = empSrc[empId].homeSys;
			sys.setXY(ref.x, ref.y);
			sys.name(species.getHomeWorldName());
			g.addStarSystem(sys);

			// modnar: add option to start game with additional colonies
			// between 0 to 6 additional colonies, set in UserPreferences
			int numCompWorlds;
			int[] compSysId;
			numCompWorlds = galSrc.numCompWorlds;
			compSysId = new int[numCompWorlds];
			if (numCompWorlds > 0) {
				for (int i=0; i<numCompWorlds; i++) {
					ref = empSrc[empId].companions[i];
					StarSystem sysComp = sysFactory.copySystem(g, ref);
					sysComp.setXY(ref.x, ref.y);
					sysComp.name(compSysName[i]+" "+sys.name()); // companion world greek letter prefix
					g.addStarSystem(sysComp);
					compSysId[i] = sysComp.id;
				}
			}
			Empire emp = new Empire(g, empId, species, sys, compSysId, empSrc[empId]);
			g.addEmpire(emp);
			empId++;

			// create nearby systems (normally required to be at least 1 habitable)
			int nearbyNum = src.numNearBySystem();
			for (int i=1; i<=nearbyNum; i++) {
				ref = galSrc.starSystems[g.numStarSystems()];
				StarSystem sys0 = sysFactory.copySystem(g, ref);
				sys0.setXY(ref.x, ref.y);
				g.addStarSystem(sys0);
			}
//			System.out.println("End alien " + h + "  checkIdentique = " + checkIdentique(g));
		}
	}
	private void addUnsettledSystemsForGalaxy(Galaxy g, GalaxyBaseData galSrc) { // Restart
		StarSystemFactory sysFactory = StarSystemFactory.current();
		// add Orion
		SystemBaseData ref = galSrc.starSystems[g.numStarSystems()];
		StarSystem orion = sysFactory.newOrionSystem(g, null, null);
		orion.setXY(ref.x, ref.y);
		orion.name(text("PLANET_ORION"));
		g.setOrionId(g.numStarSystems());
		g.addStarSystem(orion);

		// add all other systems
		int lim = galSrc.numStarSystems;
		for (int i=g.numStarSystems(); i<lim; i++) {
			ref = galSrc.starSystems[i];
			StarSystem sys0 = sysFactory.copySystem(g, ref);
			sys0.setXY(ref.x, ref.y);
			g.addStarSystem(sys0);
		}
		log("total systems created: ", str(g.numStarSystems()));
	}
	private void addUnsettledSystemsForGalaxy(Galaxy g, GalaxyShape sh) { // Start
		StarSystemFactory sysFactory = StarSystemFactory.current();
		// add Orion, index =0;
		StarSystem orion = sysFactory.newOrionSystem(g, null, null);
		orion.setXY(sh.coords(0));
		orion.name(text("PLANET_ORION"));
		g.addStarSystem(orion);

		// add all other systems, starting at index 1
		if (sh.isSymmetric()) { // BR: Symmetry management
			final int numFillerSystems  = sh.numberFillerSystems();
			final int numSystemsTotal   = sh.numberStarSystems();
			final int numRegularSystems = numSystemsTotal - numFillerSystems;
			final int numEmpires = sh.numEmpires();
			int i;
			for (i=1; i<numRegularSystems; i+=numEmpires) {
				// first symmetry system
				StarSystem refSys = sysFactory.newSystem(g);
				refSys.setXY(sh.coords(i));
				validateArtefactDistance(refSys);
				refSys.addMonster();
				g.addStarSystem(refSys);
				// other symmetry systems
				for (int k=i+1; k<i+sh.numEmpires(); k++) {
					StarSystem sys = sysFactory.copySystem(g, refSys);
					sys.setXY(sh.coords(k));
					g.addStarSystem(sys);
				}
			}
			g.systemCountNoFillers(i);
			for (; i<numSystemsTotal; i+=numEmpires) {
				// first symmetry system
				StarSystem refSys = sysFactory.newFillerAsteroidSystem(g);
				refSys.setXY(sh.coords(i));
				g.addStarSystem(refSys);
				// other symmetry systems
				for (int k=i+1; k<i+sh.numEmpires(); k++) {
					StarSystem sys = sysFactory.copySystem(g, refSys);
					sys.setXY(sh.coords(k));
					g.addStarSystem(sys);
				}
			}
		}
		else { // Normal, not symmetric
			List<StarPt> coords = new ArrayList<>(sh.getSystems());
			coords.remove(0); // remove Orion
			g.systemCountNoFillers(sh.nominalSystemNumber());
			for (StarPt pt : coords) {
				if (pt.isAsteroid()) { // Asteroid filler
					StarSystem sys = sysFactory.newFillerAsteroidSystem(g);
					sys.setXY(pt);
					g.addStarSystem(sys);
				}
				else if (pt.isRoute()) { // No asteroid, no monster
					StarSystem sys = getValidRouteStarSystem(g, null);
//					StarSystem sys = sysFactory.newSystem(g);
//					while ((sys == null) || !sys.planet().isEnvironmentFriendly())
//						sys = sysFactory.newSystem(g);
					validateArtefactDistance(sys);
					sys.setXY(pt);
					g.addStarSystem(sys);
				}
				else { // Normal system
					StarSystem sys = sysFactory.newSystem(g);
					validateArtefactDistance(sys);
					sys.addMonster();
					sys.setXY(pt);
					g.addStarSystem(sys);
				}
			}
		}
		log("total systems created: ", str(g.numStarSystems()));
	}
	private StarSystem getHabitableStarSystem(Galaxy g, StarSystem sys)	{
		while (sys == null || !sys.planet().isEnvironmentFriendly())
			sys = StarSystemFactory.current().newSystem(g);
		return sys;
	}
	private StarSystem getValidRouteStarSystem(Galaxy g, StarSystem sys)	{
		while (sys == null || worstRouteHostility < sys.planet().type().hostility())
			sys = StarSystemFactory.current().newSystem(g);
		return sys;
	}
	private void validateArtefactDistance(StarSystem sys)	{
		if (sys.planet().isArtifact() && selectedMinDistArtifactPlanet > 0.0f
				&& galaxy().tooCloseToHomeWorld(sys, selectedMinDistArtifactPlanet))
			sys.planet().removeArtifact();
	}
	private void addNebulas(Galaxy g, GalaxyCopy src) { // BR: For Restart with new options
		int numNebula = src.galSrc.nebulas.size();
		float nebSize = src.nebulaSizeMult;
		g.initNebulas(numNebula);
		for (Nebula nebula : src.galSrc.nebulas) {
			g.addNebula(nebula, nebSize);
		}
	}
	private void createNebulas(Galaxy g, GalaxyShape shape) {
		IGameOptions opts = GameSession.instance().options();
		int numNebula= opts.numberNebula();
		g.initNebulas(numNebula); // empty array creation
		shape.createNebulas(g.nebulas());
	}
	public static class GalaxyCopy {
		private IGameOptions newOptions;
		private IGameOptions oldOptions;
		public GalaxyBaseData galSrc;
		private float nebulaSizeMult;
		private LinkedList<String> alienRaces;
		private int nearbyStarSystemNumber;
		private boolean swappedPositions = false;
		private String selectedRestartChangesPlayerRace;

		public GalaxyCopy (IGameOptions newOpts) { newOptions = newOpts; }
		public void copy (GameSession oldS) { // Copy from the old session
			galSrc			= new GalaxyBaseData(oldS.galaxy());
			oldOptions		= oldS.options();
			nebulaSizeMult	= oldOptions.nebulaSizeMult();
			String label	= oldOptions.getSecondRingSystemNumberLabel();
			nearbyStarSystemNumber = oldS.dynOptions().getInteger(label, 2);
			newOptions.copyForRestart(oldOptions); // Copy galaxy settings from old options
		}
		public void selectEmpire(int index) {
			swappedPositions = index>0;
			galSrc.swapPlayer(index);
			IGameOptions opts = GameSession.instance().options();
			selectedRestartChangesPlayerRace = opts.selectedRestartChangesPlayerRace();

			// Change player if required and
			// Set the Options
			if (!opts.selectedRestartAppliesSettings()) { // Keeps old Settings
				String oldRace = empires(0).raceKey;
				// Old options replace new options
				// Copy what's needed from new options
				switch (selectedRestartChangesPlayerRace) {
					case "GuiLast":
					case "GuiSwap":
						// set Gui Player
						oldOptions.selectedPlayer().race(newOptions.selectedPlayerRace());
						oldOptions.selectedHomeWorldName(newOptions.selectedHomeWorldName());
						oldOptions.selectedLeaderName	(newOptions.selectedLeaderName());
						empires(0).raceKey = newOptions.selectedPlayerRace();
						break;
					default: // Swap Race
						oldOptions.selectedPlayer().race(empires(0).raceKey);
						oldOptions.selectedHomeWorldName(empires(0).homeSys.starName);
						oldOptions.selectedLeaderName	(empires(0).leaderName);
				}
				if (opts.selectedRestartChangesAliensAI()) {
					newOptions.copyAliensAISettings(oldOptions);
				} 
				if (opts.selectedRestartChangesPlayerAI()) {
					oldOptions.selectedAutoplayOption(newOptions.selectedAutoplayOption());
				} 
				newOptions = oldOptions;
				alienRaces = new LinkedList<>();
				for (EmpireBaseData e : empires())
					alienRaces.add(e.raceKey);

				// check for too many of new player race!
				String rSearch = alienRaces.getFirst();
				int occurrences = Collections.frequency(alienRaces, rSearch);
				if (occurrences > IGameOptions.MAX_OPPONENT_TYPE) {
					// Too many of new player race!
					// Change the next one to old race
					for (int i=1; i<alienRaces.size(); i++) {
						String race = alienRaces.get(i);
						if (race != null && race.equalsIgnoreCase(rSearch)) {
							alienRaces.add(i, oldRace);
							break;
						}
					}
				}
			}
		}
		public	IGameOptions options()			{ return newOptions; }
		private	int numNearBySystem()			{ return nearbyStarSystemNumber; }
		private	boolean swappedPositions()		{ return swappedPositions; }
		public	EmpireBaseData[] empires()		{ return galSrc.empires; }
		private	EmpireBaseData empires(int id)	{ return galSrc.empires[id]; }
		private	String selectedRestartChangesPlayerRace()	{ return selectedRestartChangesPlayerRace; }
	}
}
