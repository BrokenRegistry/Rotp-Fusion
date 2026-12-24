/*
 * Copyright 2015-2020 Ray Fowler
 *
 * Licensed under the GNU General Public License, Version 3 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.gnu.org/licenses/gpl-3.0.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package rotp.model.galaxy.shapes;

import java.awt.Point;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import rotp.Rotp;
import rotp.model.galaxy.Nebula;
import rotp.model.game.IBaseOptsTools;
import rotp.model.game.IGalaxyOptions;
import rotp.model.game.IGalaxyOptions.IShapeOption;
import rotp.model.game.IGalaxyOptions.ListShapeParam;
import rotp.model.game.IGameOptions;
import rotp.util.Base;
import rotp.util.Rand;

// BR: Added symmetric galaxies functionalities
// moved modnar companion worlds here with some more random positioning
// added some comments to help my understanding of this class
public abstract class GalaxyShape implements Base, Serializable {
	private static final long  serialVersionUID   = 1L;
	private static final int   GALAXY_EDGE_BUFFER = 12;
	private static final float maxMinEmpireFactor = 15f;
	private static final float absMinEmpireBuffer = 3.8f;
	private static final int   MaxPreviewSystems  = 5000;

//	private static final String SHAPE_STATE_VALID		= "SHAPE_STATE_VALID";
//	private static final String STEP_INTERRUPTED		= "SHAPE_STEP_INTERRUPTED";
	private static final String STEP_INITIALIZATION		= "SHAPE_STEP_INITIALIZATION";
	private static final String STEP_PLACE_EMPIRE		= "SHAPE_STEP_PLACE_EMPIRE";
	private static final String STEP_PLACE_UNCOLONIZED	= "SHAPE_STEP_PLACE_UNCOLONIZED";
	private static final String STEP_INIT_CONNECTIONS	= "SHAPE_STEP_INIT_CONNECTIONS";
	private static final String STEP_PLACE_CONNECTIONS	= "SHAPE_STEP_PLACE_CONNECTIONS";
	private static final String STEP_CONNECT_ALL_STARS	= "SHAPE_STEP_CONNECT_ALL_STARS";
	private static final String STEP_SEARCH_ROUTES		= "SHAPE_STEP_SEARCH_ROUTES";
	private static final String STEP_PLACE_FILLERS		= "SHAPE_STEP_PLACE_FILLERS";
	private static final String STEP_PLACE_COMPANIONS	= "SHAPE_STEP_PLACE_COMPANIONS";
	private static final String SHAPE_FAILED_ROUTES		= "SHAPE_STATE_FAILED_ROUTES";
	private static final String SHAPE_FAILED_CONNECT	= "SHAPE_STATE_FAILED_CONNECT";

	static final String RANDOM_OPTION	= "SETUP_RANDOM_OPTION";
	static final String UI_KEY			= IBaseOptsTools.BASE_UI;
	static final String ROOT_NAME		= "GALAXY_SHAPE_";
	static final double twoPI			= Math.PI * 2.0; // BR:

	private static boolean generating	= false;
	private static boolean isValid		= false;
	private static boolean proceed		= true;
	private static boolean failedConnect;
	private static boolean failedRoutes;
	private static int genAttempt		= 0;
	private static int maxEmpireTentative = 500;
	private static String currentStep	= STEP_INITIALIZATION;
	private static int remainingClusters;
	private static int remainingRoutes;
	private static int remainingStars;

	public static boolean generating()	{ return generating; }
	public static void stopGenerating()	{ proceed = false; }

	private static float orionBuffer = 10;
	static double cx; // Width galaxy center
	static double cy; // Height galaxy center
	static float empireBuffer = 8;
	static float sysBuffer = 1.9f;

	private final List<StarPt> systems = new ArrayList<>();
	private final List<StarPt> linkingSystems = new ArrayList<>();
	private final List<StarPt> routeSystems = new ArrayList<>();
	private CompanionWorld[] companionWorlds; // BR:
	private int numCompanions;
	private ShapeRegion[][] regions;
	private int regionScale = 16;
	int fullWidth, fullHeight, width, height;
	int maxStars = 0;
	private int fillerStars = 0;
	private int totalStars = 0;
	private int num = 0;
	private int numFiller = 0;
	private int homeStars = 0;
	private boolean usingRegions = false;
	private boolean fullyInit = false;
	List<EmpireSystem> empSystems = new ArrayList<>();
	private StarPt orionXY;
	IGameOptions opts;

	// BR: added for symmetric galaxy
	private float fillerBuffer = sysBuffer;
	private float fillerBufferFactor = 1f;
	private float maxPreviewFactor = 1f;
	private int numEmpires;
	private int numOpponents;
	Rand randRnd= new Rand(rng().nextLong()); // For random option selection purpose
	Rand rand	= new Rand(randRnd.nextLong()); // For other than location purpose
	Rand randX	= new Rand(randRnd.nextLong()); // For X and R
	Rand randY	= new Rand(randRnd.nextLong()); // for Y and Angle
	private long tm0; // for timing computation
	// \BR

	private float dynamicGrowth	= 1f;
	private int currentEmpire	= 0;
	private int loopReserve		= 0;
	private int homeStarNum		= 3;

	int nominalSystemNumber; // BR: Original value, Without the fillers
	int indexWorld;
	String finalOption1, finalOption2, finalOption3, finalOption4;
	int option1, option2, option3, option4;
	boolean[] randomizeShapeOptions;
	private boolean isSymmetric;
	private boolean looseLimits;
	private float maxDistanceToConnectEmpires;
	private boolean connectAllEmpires;
	private boolean connectedOrionToEmpires;
	private boolean connectAllStars;
	private boolean removeExcessLinks;
	private Thread preview;

	abstract String name();
	abstract GalaxyShape get();
	GalaxyShape (IGameOptions options, boolean[] rndOpt) {
		if (options == null)
			return; // BR: used to create empty shape to query shape info
		opts = options;
		if (rndOpt == null)
			randomizeShapeOptions = new boolean[4];
		else
			randomizeShapeOptions = rndOpt;
	}
	void init0() {
		randRnd = new Rand(IGalaxyOptions.galaxyRandSource.get());
		rand	= randRnd;
		randX	= randRnd;
		randY	= randRnd;
		// in case of random, will generate a new value
		// takes into account the number of opponents, and may adjust it
		numOpponents = max(0, opts.selectedNumberOpponents(true));

		float fillerFactor	= opts.fillerSystemsFactor();
		maxPreviewFactor	= 1f + fillerFactor;
		fillerBufferFactor	= (float) (1.0/Math.sqrt(maxPreviewFactor));
		nominalSystemNumber	= opts.numberStarSystems(true);
		// Get the final value
		numOpponents = max(0, opts.selectedNumberOpponents());
		numEmpires	 = numOpponents + 1;

		initFinalOption1();
		initFinalOption2();
		initFinalOption3();
		initFinalOption4();

		isSymmetric = (finalOption1 != null && finalOption1.contains("SYMMETRIC"))
				|| (finalOption2 != null && finalOption2.contains("SYMMETRIC"));
		homeStarNum = opts.secondRingSystemNumber()+1;

		maxDistanceToConnectEmpires	= opts.maxEmpiresConnextionGap() - 0.1f;
		connectAllEmpires			= opts.areEmpiresConnectedToEmpires();
		connectedOrionToEmpires		= opts.areEmpiresConnectedToOrion();
		connectAllStars				= opts.areEmpiresConnectedToAllSystems();
		removeExcessLinks			= opts.removeNonRoutedConnections();

		companionWorlds = null;
		systems.clear();
		linkingSystems.clear();
		routeSystems.clear();
		failedConnect = false;
		failedRoutes = false;
	}
	void initFinalOption1()	{
		finalOption1 = getOption1();
		if (RANDOM_OPTION.equals(finalOption1) || randomizeShapeOptions[0]) {
			List<String> optionList = new ArrayList<>(options1());
			optionList.remove(RANDOM_OPTION);
			finalOption1 = randRnd.random(optionList);
		}
		option1 = max(0, options1().indexOf(finalOption1));
	}
	void initFinalOption2()	{
		finalOption2 = getOption2();
		if (RANDOM_OPTION.equals(finalOption2) || randomizeShapeOptions[1]) {
			List<String> optionList = new ArrayList<>(options2());
			optionList.remove(RANDOM_OPTION);
			finalOption2 = randRnd.random(optionList);
		}
		option2 = max(0, options2().indexOf(finalOption2));
	}
	void initFinalOption3()	{ finalOption3 = getOption3(); }
	void initFinalOption4()	{ finalOption4 = getOption4(); }
	boolean fullyInit()		{ return fullyInit; }
	double starDist(StarPt p0, StarPt p1)	{
		final float dx = p1.x - p0.x;
		final float dy = p1.y - p0.y;
		return Math.sqrt(dx*dx + dy*dy);
	}

	// ========== Methods to query shape info ==========
	public int width()					{ return fullWidth; }
	public int height()					{ return fullHeight; }
	public String getState()	{
		if (generating) {
			switch (currentStep) {
			case STEP_PLACE_EMPIRE:
				return text(STEP_PLACE_EMPIRE, genAttempt, maxEmpireTentative);
			case STEP_PLACE_CONNECTIONS:
				return text(STEP_PLACE_CONNECTIONS, remainingClusters);
			case STEP_CONNECT_ALL_STARS:
				return text(STEP_CONNECT_ALL_STARS, remainingStars);
			case STEP_SEARCH_ROUTES:
				return text(STEP_SEARCH_ROUTES, remainingRoutes);
			}
			return text(currentStep);
		}
		else {
			if (failedConnect)
				return text(SHAPE_FAILED_CONNECT);
			else if (failedRoutes)
				return text(SHAPE_FAILED_ROUTES);
			else
				return "";
		}
	}
	public boolean hasFailed()	{ return failedConnect || failedRoutes; }
	public void registerOptions(Map<String, ListShapeParam> shapesMap)	{
		shapesMap.put(name(), new ListShapeParam(paramList()));
	}
	public int nominalSystemNumber()	{ return nominalSystemNumber; }
	public int neighborhoodsSize()		{ return empSystems.size() * homeStarNum; }
	public int finalSystemNumber()		{ return neighborhoodsSize() + systems.size(); }
	public String numberOfStarSystem()	{
		if (finalSystemNumber() == nominalSystemNumber())
			return str(nominalSystemNumber());
		else
			return nominalSystemNumber() + "(" + finalSystemNumber() + ")";
	}
	public ListShapeParam paramList()	{
		ListShapeParam list = new ListShapeParam();
		// ListShapeParam ignore null entries
		list.add(paramOption1());
		list.add(paramOption2());
		list.add(paramOption3());
		list.add(paramOption4());
		return list;
	}
	public IShapeOption<?> paramOption1()	{ return null; }
	public IShapeOption<?> paramOption2()	{ return null; }
	public IShapeOption<?> paramOption3()	{ return null; }
	public IShapeOption<?> paramOption4()	{ return null; }
	public List<String> options1()	{ return new ArrayList<>(); }
	public List<String> options2()	{ return new ArrayList<>(); }
	public String getOption1()		{
		if (paramOption1() == null || Rotp.noOptions())
			return "";
		return paramOption1().getCfgValue();
	}
	public String getOption2()		{
		if (paramOption2() == null || Rotp.noOptions())
			return "";
		return paramOption2().getCfgValue();
	}
	public String getOption3()		{
		if (paramOption3() == null || Rotp.noOptions())
			return "";
		return paramOption3().getCfgValue();
	}
	public String getOption4()		{
		if (paramOption4() == null || Rotp.noOptions())
			return "";
		return paramOption4().getCfgValue();
	}
	private float maxDistanceToConnectEmpires()	{ return maxDistanceToConnectEmpires; }
	private boolean connectAllEmpires()			{ return connectAllEmpires; }
	private boolean connectedOrionToEmpires()	{ return connectedOrionToEmpires; }
	private boolean isConnectAllStars()			{ return connectAllStars; }
	private boolean removeExcessLinks()			{ return removeExcessLinks; }

	// ========== abstract and overridable methods ==========
	abstract int galaxyWidthLY();
	abstract int galaxyHeightLY();
	abstract float sizeFactor(String size);
	private void getPointFromRandomStarSystem(StarPt pt) {
		final int numSysPerEmpire	 = empSystems.get(0).numSystems();
		int numEmpireSystems = numEmpires * numSysPerEmpire;
		if (guiOptions().neverNebulaHomeworld())
			numEmpireSystems = 0; // Don't even think to start over one!

		int numUnsettledSys	= numberStarSystems();
		int totalSystems	= numEmpireSystems + numUnsettledSys;
		int starId = rand.nextInt(totalSystems);
		if (starId < numEmpireSystems) {
			int empireId = starId/numSysPerEmpire;
			int systemId = starId - empireId*numSysPerEmpire;
			EmpireSystem empSys = empSystems.get(empireId);
			pt.x = empSys.starPts[systemId].x;
			pt.y = empSys.starPts[systemId].y;
		}
		else {
			int systemId = starId - numEmpireSystems;
			StarPt p = coords(systemId);
			pt.x = p.x;
			pt.y = p.y;
		}
	}
	public int numEmpires()	{return numEmpires; }
	void setRandom(StarPt pt)	{
		int edgeBuffer = galaxyEdgeBuffer();
		pt.x = edgeBuffer + (fullWidth  - 2*edgeBuffer) * randX.nextFloat();
		pt.y = edgeBuffer + (fullHeight - 2*edgeBuffer) * randY.nextFloat();
	}
	boolean valid(StarPt p) throws InterruptedException	{
		checkForInterruption();
		if (p == null)
			return false;
		if (p.x < 0 || p.y < 0)	return false;
		if (p.x > fullWidth)	return false;
		if (p.y > fullHeight)	return false;
		return true;
	}
	void clean()	{} // To remove big temporary data;
	float settingsFactor(float shapeFactor)	{
		// shapeFactor is not used yet
		final float adjDensity = densitySizeFactor();
		final float largeGal = 7f + 6f * (float) Math.log10(maxStars);
		final float smallGal = 1.8f * sqrt(maxStars);
		final float selected = max(4f, min(largeGal, smallGal));
		return adjDensity * selected * shapeFactor;
	}
	private float EmpireSpreadSizeFactor()	{
		float empFactor = opts.selectedEmpireSpreadingFactor();
		return max(1, .5f * empFactor);
	}
	float densitySizeFactor()	{ return opts.densitySizeFactor(); }
/*    float densitySizeFactor() {
        float adj = 1.0f;
        switch (opts.selectedStarDensityOption()) {
            case IGameOptions.STAR_DENSITY_LOWEST:  adj = 1.3f; break;
            case IGameOptions.STAR_DENSITY_LOWER:   adj = 1.2f; break;
            case IGameOptions.STAR_DENSITY_LOW:     adj = 1.1f; break;
            case IGameOptions.STAR_DENSITY_HIGH:    adj = 0.9f; break;
            case IGameOptions.STAR_DENSITY_HIGHER:  adj = 0.8f; break;
            case IGameOptions.STAR_DENSITY_HIGHEST: adj = 0.7f; break;
        }
        return adj;
    } */
	// modnar: add possibility for specific placement of homeworld/orion locations
	// indexWorld variable will be used by setSpecific in each Map Shape for locations
	void	setSpecific(StarPt pt)	{ setRandom(pt); }
	float	minEmpireFactor()		{ return 3f; }
	boolean allowExtendedPreview()	{ return true; }
	public boolean isSymmetric()	{ return isSymmetric; }
	boolean isCircularSymmetric()	{ return isSymmetric; }
	boolean isRectangulatSymmetric()		{ return false; }
	CtrPoint getPlayerSymmetricHomeWorld()	{ return null; }
	CtrPoint getValidRandomSymmetric() throws InterruptedException	{ return null; }
	private CtrPoint[] getOtherSymmetricSystems(CtrPoint src)	{
		return null; // if relevant, this method should be overridden... None yet
	}
	// BR: ========== Getter Methods ==========
	//
	public int numCompanionWorld()			{ return numCompanions; }
	public int numberStarSystems()			{ return num; }
	public int numberFillerSystems()		{ return numFiller; }
	// modnar: add option to start game with additional colonies
	// modnar: these colonies are in addition to number of stars chosen in galaxy
	public int totalStarSystems()			{ return num + homeStars + opts.selectedCompanionWorlds()*numEmpires(); }
	public List<EmpireSystem> empireSystems()	{ return empSystems; }
	float adjustedSizeFactor()		{ // BR: to converge more quickly
		final float factor = sizeFactor(opts.selectedGalaxySize());
		final float adjFactor = factor * dynamicGrowth;
		// System.out.println("adjustedSizeFactor: " + adjFactor + " sizeFactor " + factor + " dynamicGrowth " + dynamicGrowth);
		return adjFactor;
	}
	private float systemBuffer()	{ return opts.systemBuffer(opts.selectedStarDensityOption()); }
/*	public static float systemBuffer(String StarDensityOption) {
		switch (StarDensityOption) {
			case IGameOptions.STAR_DENSITY_LOWEST:  return 2.5f;
			case IGameOptions.STAR_DENSITY_LOWER:   return 2.3f;
			case IGameOptions.STAR_DENSITY_LOW:		return 2.1f;
			case IGameOptions.STAR_DENSITY_HIGH:	return 1.7f;
			case IGameOptions.STAR_DENSITY_HIGHER:  return 1.5f;
			case IGameOptions.STAR_DENSITY_HIGHEST: return 1.3f;
		}
		return 1.9f;
	} */
	public StarPt getCompanion(int empId, int compId)	{ return companionWorlds[empId].cW[compId].get(); }
	public List<CompanionWorld> getCompanions()	{
		if (companionWorlds == null)
			return new ArrayList<>();
		return Arrays.asList(companionWorlds);
	}
	// BR: ========== Very symmetry specific Methods ==========
	//
	private CtrPoint[] getCircularSymmetricSystems(CtrPoint src)	{ return src.rotate(twoPI/numEmpires, numOpponents); }
	private CtrPoint[] getRectangularSymmetricSystems(CtrPoint src)	{ return null; }	// To be implemented later

	private CtrPoint[] getSymmetricSystems(CtrPoint src) {
		if (isCircularSymmetric())
			return getCircularSymmetricSystems(src);
		else if (isRectangulatSymmetric())
			return getRectangularSymmetricSystems(src);
		else
			return getOtherSymmetricSystems(src);
	}
	double galaxyRay()	{ return cx - galaxyEdgeBuffer(); }
	private boolean generateSymmetric(boolean full) throws InterruptedException {
		final int num1 = opts.firstRingSystemNumber();
		final int num2 = opts.secondRingSystemNumber();
		genAttempt    = 0;
		dynamicGrowth = densitySizeFactor();
		loopReserve   = 0;
		// add systems needed for empires
		while (empSystems.size() < numEmpires) { // Empires attempts loop
			// System.out.println("dynamicGrowth: " + dynamicGrowth);
			checkForInterruption();
			if (full)
				fullInit();
			else
				quickInit();
			genAttempt++;
			if (genAttempt >= maxEmpireTentative)
				return false; // Failed

			empSystems.clear();
			homeStars = 0;
			num = 0;
			// ===== First Orion
			// Center of the galaxy is the only reasonable symmetric option
			orionXY = new StarPt(cx, cy);
			addSystem(orionXY);
			indexWorld = 1;
			// ===== Then the home world systems
			CtrPoint ptCtr = getPlayerSymmetricHomeWorld();
			StarPt pt = ptCtr.get();
			if (valid(pt) && !isTooNearExistingSystem(pt, true)) {
				EmpireSystem sys = new EmpireSystem(this, pt);
				empSystems.add(sys);
				homeStars++; // the nearby system will be set later
			}
			else {
				dynamicGrowth *= 1.2f;
				continue; // Fail... Retry
			}
			// ----- now the opponents Homes
			// get the stars
			final CtrPoint[] opp = getSymmetricSystems(ptCtr);
			//  no test needed, they are valid by symmetry.
			for ( CtrPoint p : opp) {
				checkForInterruption();
				EmpireSystem sys = new EmpireSystem(this, p.get());
				empSystems.add(sys);
				homeStars++; // the nearby system will be set later
			}

			// ===== Then the nearby systems
			boolean valid = true;
			final EmpireSystem player = empSystems.get(0);
			final float buffer0 = sysBuffer;
			float radius1 = opts.firstRingRadius();
			float buffer1 = min(buffer0, radius1/sqrt(max(1.4f, num1)));
			float minRel1 = buffer1/radius1;
			minRel1 *= minRel1;
			for (int sysId=1; sysId<=num1; sysId++) { // variable nearby systems
				checkForInterruption();
				// get player nearby system
				if (player.addNearbySystemsSym(this, null, radius1, buffer1, minRel1))
					homeStars++;
				else {
					valid = false;
					break; // Fail... Retry
				}
				// ----- now the opponents
				// get the stars
				final CtrPoint[] pts = getSymmetricSystems(new CtrPoint(player.starPts[sysId]));
				//  no test needed, they are valid by symmetry.
				for (int k=0; k<numOpponents; k++) {
					checkForInterruption();
					empSystems.get(k+1).addNearbySystemsSym(this, pts[k].get(), 0, 0, 0);
					homeStars++;
				}
			}

			final float radius2 = opts.secondRingRadius();
			final float buffer2 = min(buffer1, radius2/sqrt(max(1.4f, num1)));
			float minRel2 = buffer2/radius2;
			minRel2 *= minRel2;
			for (int nbSys=num1+1; nbSys<=num2; nbSys++) { // variable nearby systems
				checkForInterruption();
				// get player nearby system
				if (player.addNearbySystemsSym(this, null, radius2, buffer2, minRel2))
					homeStars++;
				else {
					valid = false;
					break; // Fail... Retry
				}
				// ----- now the opponents
				// get the stars
				final CtrPoint[] pts = getSymmetricSystems(new CtrPoint(player.starPts[nbSys]));
				//  no test needed, they are valid by symmetry.
				for (int k=0; k<numOpponents; k++) {
					checkForInterruption();
					empSystems.get(k+1).addNearbySystemsSym(this, pts[k].get(), 0, 0, 0);
					homeStars++;
				}
			}
			if (!valid)
				continue; // something was wrong!
		} // The empires are set

		// ===== add other systems to fill out galaxy
		int attempts[] = addUncolonizedSystemsSymmetric();
		companionWorlds = new CompanionWorld(empSystems.get(0), numCompanions).symmetric();
		long tm1 = System.currentTimeMillis();
		log("Galaxy generation: "+(tm1-tm0)+"ms  Regions: " + usingRegions+"  Attempts: ", str(attempts[0]), "/", str(attempts[1]), "  stars:", str(num), "/", str(maxStars));
		return true;
	}
	private int[] addUncolonizedSystemsSymmetric() throws InterruptedException {
		final int maxAttempts = maxStars * 10;
		// we've already generated 3(or more) stars for every empire so reduce their
		// total from the count of remaining stars to create ("too many stars" bug)
		int nonEmpireStars = maxStars - (empSystems.size() * homeStarNum);
		// Adjust for compatibility with symmetric galaxy 
		// Remove Orion, modulo number of Empires, then add Orion
		nonEmpireStars = 1 + Math.floorDiv(nonEmpireStars-1, numEmpires) * numEmpires;
		int attempts = 0;
		while ((num < nonEmpireStars) && (attempts++ < maxAttempts)) {
			checkForInterruption();
			// Find a location
			final CtrPoint pt = getValidRandomSymmetric();
			if (!isTooNearExistingSystem(pt.get(), false)) {
				addSystem(pt.get());
				// Then fill the symmetry
				// get the stars
				final CtrPoint[] oppPt = getSymmetricSystems(pt);
				//  no test needed, they are valid by symmetry.
				for (CtrPoint opp : oppPt)
					addSystem(opp.get());
			}
		}

		// add filler systems
		currentStep = STEP_PLACE_FILLERS;
		int fillerAttempts = 0;
		if (fillerStars > 0) {
			numFiller = 0;
			int limitStars = totalStars - (empSystems.size() * homeStarNum);
			limitStars = 1 + Math.floorDiv(limitStars-1, numEmpires) * numEmpires;
			while ((num < limitStars) && (fillerAttempts++ < maxAttempts)) {
				checkForInterruption();
				// Find a location
				CtrPoint pt = getValidRandomSymmetric();
				if (!isTooNearExistingSystem(pt.get(), fillerBuffer)) {
					StarPt sPt = pt.get();
					sPt.setAsAsteroid();
					addSystem(sPt);
					numFiller++;

					// Then fill the symmetry
					// get the stars
					final CtrPoint[] oppPt = getSymmetricSystems(pt);
					//  no test needed, they are valid by symmetry.
					for (CtrPoint opp : oppPt) {
						StarPt oPt = opp.get();
						oPt.setAsAsteroid();
						addSystem(oPt);
						numFiller++;
					}
				}
			}
		}
		return new int[] {attempts, fillerAttempts};
	}
	// \BR
	public float maxScaleAdj()				{ return 1.0f; }
	public StarPt coords(int n)				{ return systems.get(n); }
	public List<StarPt> getSystems()		{ return systems; }
	public List<StarPt> linkingSystems()	{ return linkingSystems; }
	public List<StarPt> routeSystems()		{ return routeSystems; }
	boolean isValid()						{ return isValid; }
	// BR: ========== Initialization Methods ==========
	//
	public float empireBuffer() { // BR: Made this parameter available for GUI
		final float sysBuffer			= systemBuffer();
		final float minMaxEmpireBuffer	= nominalSystemNumber/(max(1, numEmpires())*2);
		final float minEmpireBuffer		= sysBuffer * minEmpireFactor();
		final float maxMinEmpireBuffer	= sysBuffer * maxMinEmpireFactor;
		// the stars/empires ratio for the most "densely" populated galaxy is about 8:1
		// we want to set the minimum distance between empires to half that in ly, with a minimum
		// of 6 ly... this means that it will not increase until there is at least a 12:1
		// ratio. However, the minimum buffer will never exceed the "MAX_MIN", to ensure that
		// massive maps don't always GUARANTEE hundreds of light-years of space to expand uncontested
		final float vanillaBuffer	= min(maxMinEmpireBuffer, max(minEmpireBuffer, minMaxEmpireBuffer));
		final float spreadBuffer	= vanillaBuffer * opts.selectedEmpireSpreadingFactor();
		return max(spreadBuffer, absMinEmpireBuffer);
	}
	void singleInit(boolean full)	{
		if (full)
			maxStars = nominalSystemNumber();
		else
			maxStars = min((int)(MaxPreviewSystems/maxPreviewFactor), nominalSystemNumber);

		// common symmetric and non symmetric initializer for generation
		log("Galaxy shape: "+maxStars+ " stars"+ "  regionScale: "+regionScale+"   emps:"+numEmpires);
		tm0 = System.currentTimeMillis();
		empSystems.clear();

		// systemBuffer() is minimum distance between any 2 stars
		sysBuffer    = systemBuffer();
		fillerBuffer = sysBuffer * fillerBufferFactor;
		empireBuffer = empireBuffer();
		// Orion buffer is 50% greater with minimum of 8 ly.
		orionBuffer  = max(4 * sysBuffer, empireBuffer*3/2); // BR: Restored Vanilla values.
		// BR: Player customization
		orionBuffer  = max(sysBuffer, orionBuffer * opts.orionToEmpireModifier());

		looseLimits = opts.looseNeighborhood();
	}
	private void fullInit() {
		fullyInit = true;
		init(nominalSystemNumber);
	}
	private void quickInit() {
		fullyInit = false;
		init(min((int)(MaxPreviewSystems/maxPreviewFactor), nominalSystemNumber));
	}
	void init(int numStars)	{
		// System.out.println("========== GalaxyShape.init(): genAttempt = " + genAttempt);
		numCompanions = opts.signedCompanionWorlds();
		num = 0;
		numFiller = 0;
		homeStars = 0;
		empSystems.clear();
		maxStars	= numStars;
		totalStars	= (int)(maxStars * maxPreviewFactor);
		fillerStars	= totalStars - maxStars;

		initWidthHeight();
		float minSize = min(fullWidth, fullHeight);
		usingRegions = (minSize > 100) && !isSymmetric();

		// BR: The "No region" is now always built to be able to retrieve the placement sequence
		systems.clear();
		linkingSystems.clear();
		routeSystems.clear();

		// BR: The region are still used to speed up the distance validation
		if (usingRegions) {
			regionScale = min(64, (int) (minSize / 6.0));
			regions = new ShapeRegion[regionScale][regionScale];
			// int regionStars = (int) (2.5*maxStars/regionScale); // BR: reserve no more needed
			int regionStars = (int) (0.25*totalStars/regionScale); // BR: enough for dynamic arrays
			regionStars = max(2, regionStars); // BR: should never be a problem... But!
			for (int i=0;i<regionScale;i++) {
				for (int j=0;j<regionScale;j++)
					regions[i][j] = new ShapeRegion(regionStars);
			}
		}
	}
	void initWidthHeight() {
		width  = galaxyWidthLY();
		height = galaxyHeightLY();
		fullWidth  = width  + (2 * galaxyEdgeBuffer());
		fullHeight = height + (2 * galaxyEdgeBuffer());
		// BR: for symmetric galaxy
		cx = fullWidth  / 2.0f;
		cy = fullHeight / 2.0f;
//		System.out.println( "width: " + width
//				+ " height: " + height
//				+ " fullWidth: " + fullWidth
//				+ " fullHeight: " + fullHeight
//				+ " galaxyEdgeBuffer: " + galaxyEdgeBuffer()
//				);
	}
	private void waitForMyTurn()	{
		stopGenerating();
		int count = 50;
		while (generating && count-- > 0) {
			//System.out.println("setGalaxyShape() Waiting for stop generating");
			sleep(50);
		}
		if (count <=0)
			System.out.println("waitForMyTurn() was temporary blocked");
		proceed = true;
	}
	public void generateFinal()	{
		waitForMyTurn();
		maxEmpireTentative = 500;
		generating = true;
		isValid = false;
		try { isValid = generateValid(true); }
		catch (InterruptedException e)	{ exception(e); }
		clean();
		generating = false;
	}
	public void generatePreview()	{
		waitForMyTurn();
		maxEmpireTentative = 500;
		generating = true;
		isValid = false;
		// boolean full = !(IGalaxyOptions.galaxyRandSource.get() == 0 || !allowExtendedPreview());
		boolean full = true;
		preview = new Thread(generatePreview(full));
		preview.start();
	}
	private boolean checkForInterruption() throws InterruptedException	{
		if (proceed)
			return true;
		else
			throw new InterruptedException();
	}
	private Runnable generatePreview(boolean full)	{
		return () -> {
			try {
				// System.out.println("Runnable generatePreview(boolean full) " + full);
				isValid = generateValid(full);
				clean();
				generating = false;
			}
			catch(Exception e) {
				clean();
				generating = false;
				// System.out.println("Runnable generatePreview catch(Exception e)");
			}
		};
	}
/*	private void displayDebug() {
		int nbSys = opts.numberStarSystems();
		String size = opts.selectedGalaxySize();
		float dynFactor  = settingsFactor(1);
		float baseFactor = sizeFactor(size);
		System.out.format("Nb Stars = %6d; Spreading = %3d; factorRatio = %4.2f; genAttempt = %5d; corrFactor = %4.2f",
				nbSys,
				opts.selectedEmpireSpreadingPct(),
				dynFactor/baseFactor,
				genAttempt,
				dynamicGrowth
				);
		System.out.println("  Shape = " + opts.selectedGalaxyShape());
	} */
	private float growthFactor() {
		if (currentEmpire == 0)
			return 2f;
		final float missingEmpire  = max(1f, numEmpires-empSystems.size()+loopReserve);
		final float targetExponent = missingEmpire/5 	* numEmpires/currentEmpire;
		final float targetFactor   = (float) Math.pow(1.05, targetExponent);
		final float growthFactor   = max(min(targetFactor, 2f), 1.05f);
//		System.out.println("Break at:" + empSystems.size() +
//				"  growthFactor = " + growthFactor +
//				"  dynamicGrowth = " + dynamicGrowth
//				);
		return growthFactor;
	}
	private boolean generateValid(boolean full) throws InterruptedException {
		init0();
		if (generate(full)) {
			// System.out.println("generateValid(" + full + ") " + genAttempt + " attempts");
			return true;
		}
		// Some issues... Switch to an easy shape
		System.err.println("Failed generateValid(" + full + ") " + genAttempt + " attempts");
		clean();
//		IGalaxyOptions.shapeSelection.setFromDefault(false, false);
//		init0();
//		if (generate(full)) {
//			System.out.println("default generateValid(" + full + ") " + genAttempt + " attempts");
//			return true;
//		}
//		// more issues...
//		System.err.println("Failed default generateValid(" + full + ") " + genAttempt + " attempts");
//		clean();
		return false;
	}
	private boolean generate(boolean full) throws InterruptedException {
		singleInit(full);
		if (isSymmetric())
			return generateSymmetric(full);

		genAttempt = 0;
		dynamicGrowth = densitySizeFactor() * EmpireSpreadSizeFactor();
		// add systems needed for empires
		while (empSystems.size() < numEmpires) {
			checkForInterruption();
			// System.out.println("dynamicGrowth: " + dynamicGrowth); // TO DO BR: REMOVE
			if (full)
				fullInit();
			else
				quickInit();
			genAttempt++;
			if (genAttempt >= maxEmpireTentative)
				return false; // Failed
			empSystems.clear();
			homeStars = 0;
			num = 0;
			orionXY = addOrion();
			indexWorld = 1; // modnar: after specific orion placement, set indexWorld=1 for homeworlds
			loopReserve = 1 + numEmpires/10;
			int fail = 0;
			for (currentEmpire=0;
					currentEmpire<numEmpires+loopReserve && numEmpires != empSystems.size();
					currentEmpire++) {
				checkForInterruption();
				EmpireSystem sys = new EmpireSystem(this);
				if (sys.valid) {
					empSystems.add(sys);
					homeStars += sys.numSystems();
				}
				else {
					fail++;
					if (fail >= loopReserve) {
						dynamicGrowth *= growthFactor();
						break;
					}
				}
			}
		}

		// add other systems to fill out galaxy
		int attempts[] = addUncolonizedSystems();
		// add other systems to fill out galaxy
		addCompanionsWorld();
		long tm1 = System.currentTimeMillis();
		log("Galaxy generation: "+(tm1-tm0)+"ms  Regions: " + usingRegions+"  Attempts: ", str(attempts[0]), "/", str(attempts[1]), "  stars:", str(num), "/", str(maxStars));
		return true;
	}
	int galaxyEdgeBuffer() {
		final int minEdge =  opts.looseNeighborhood()? (int) opts.secondRingRadius() : 1;
		switch(opts.selectedGalaxySize()) {
			case IGameOptions.SIZE_MICRO:	  return max(minEdge, 1);
			case IGameOptions.SIZE_TINY:	  return max(minEdge, 1);
			case IGameOptions.SIZE_SMALL:	  return max(minEdge, 1);
			case IGameOptions.SIZE_SMALL2:	  return max(minEdge, 1);
			case IGameOptions.SIZE_MEDIUM:	  return max(minEdge, 2);
			case IGameOptions.SIZE_MEDIUM2:   return max(minEdge, 2);
			case IGameOptions.SIZE_LARGE:	  return max(minEdge, 2);
			case IGameOptions.SIZE_LARGE2:	  return max(minEdge, 2);
			case IGameOptions.SIZE_HUGE:	  return max(minEdge, 3);
			case IGameOptions.SIZE_HUGE2:	  return max(minEdge, 3);
			case IGameOptions.SIZE_MASSIVE:   return max(minEdge, 3);
			case IGameOptions.SIZE_MASSIVE2:  return max(minEdge, 3);
			case IGameOptions.SIZE_MASSIVE3:  return max(minEdge, 3);
			case IGameOptions.SIZE_MASSIVE4:  return max(minEdge, 4);
			case IGameOptions.SIZE_MASSIVE5:  return max(minEdge, 4);
			case IGameOptions.SIZE_INSANE:    return max(minEdge, 5);
			case IGameOptions.SIZE_LUDICROUS: return max(minEdge, 8);
			case IGameOptions.SIZE_RAND_DYN:
			case IGameOptions.SIZE_DYNAMIC:
				return max(minEdge, (int) (Math.log10(maxStars)));
		}
		return GALAXY_EDGE_BUFFER;
	}
	private StarPt addOrion() throws InterruptedException {
		indexWorld = 0; // modnar: explicitly set indexWorld=0 for orion
		StarPt pt = findSpecificValidLocation(); // modnar: specific placement for orion location
		if (pt == null)
			pt = new StarPt(cx, cy);
		pt.setAsOrion();
		addSystem(pt);
		return pt;
	}
	private void addCompanionsWorld() {
		currentStep = STEP_PLACE_COMPANIONS;
		companionWorlds = new CompanionWorld[numEmpires];
		for (int i=0; i<numEmpires; i++) {
			companionWorlds[i] = new CompanionWorld(empSystems.get(i), numCompanions);
		}
	}
	private int[] addUncolonizedSystems() throws InterruptedException {
		currentStep = STEP_PLACE_UNCOLONIZED;
		final int maxAttempts = maxStars * 10;

		// we've already generated 3(or more) stars for every empire so reduce their
		// total from the count of remaining stars to create ("too many stars" bug)
		final int nonEmpireStars = maxStars - (empSystems.size() * homeStarNum);
		int attempts = 0;
		while ((num < nonEmpireStars) && (attempts++ < maxAttempts)) {
			checkForInterruption();
			final StarPt pt = findAnyValidLocation();
			if (!isTooNearExistingSystem(pt, false))
				addSystem(pt);
		}

		if (connectAllEmpires())
			new ConnectEmpire(maxDistanceToConnectEmpires()).connectEmpire();

		currentStep = STEP_PLACE_FILLERS;
		// add filler systems
		int fillerAttempts = 0;
		if (fillerStars > 0) {
			numFiller = 0;
			final int limitStars = totalStars - (empSystems.size() * homeStarNum);
			while ((num < limitStars) && (fillerAttempts++ < maxAttempts)) {
				checkForInterruption();
				final StarPt pt = findAnyValidLocation();
				if (!isTooNearExistingSystem(pt, fillerBuffer)) {
					pt.setAsAsteroid();
					addSystem(pt);
					numFiller++;
				}
			}
		}
		// System.out.println("addUncolonizedSystems(): attempts/maxStars = "
		//                    + (float)attempts/maxStars);
		return new int[] {attempts, fillerAttempts};
	}
	private StarPt findAnyValidLocation() throws InterruptedException {
		final StarPt p = new StarPt();
		setRandom(p);
		while (!valid(p))
			setRandom(p);
		return p;
	}
	// modnar: add specific placement of orion/homeworld locations
	private StarPt findSpecificValidLocation() throws InterruptedException {
		final StarPt p = new StarPt();
		boolean valid = false;
		//indexWorld++; // modnar: increment indexWorld for subsequent homeworld locations
		while (!valid && indexWorld<2000) {
			checkForInterruption();
			setSpecific(p);
			valid = valid(p);
			// modnar: incrementing indexWorld here to prevent accidental infinite loop of bad locations,
			// but need setSpecific to have some form of repeating modulo cut-off
			indexWorld++;
		}
		if (!valid) { // to avoid infinite loop
			p.x = (float) cx;
			p.y = (float) cy;
			//System.err.println("Center point generated: num = " + num);
			return null;
		}
		return p;
	}
	private void addSystem(final StarPt pt)	{
		if (num == 0) { // Orion: already stored in orionXY!
			systems.add(pt);
			num++;
			return;
		}
		// BR: The region are still used to speed up the distance validation
		if (usingRegions) {
			final int xRgn = bounds(0, (int)(regionScale * pt.x / fullWidth), regionScale-1);
			final int yRgn = bounds(0, (int) (regionScale * pt.y / fullHeight), regionScale-1);
			regions[xRgn][yRgn].addSystem(pt);
		}
		// BR: The "No region" is now always built to be able to retrieve the placement sequence
		systems.add(pt);
		num++;
		if (num != systems.size())
			System.out.println("num != systems.size() " + num + " vs " + systems.size());
	}
	private boolean isTooNearExistingSystem(final StarPt pt, final boolean isHomeworld) throws InterruptedException	{
		if (isHomeworld) {
			if (starDist(pt, orionXY) <= orionBuffer)
				return true;
			for (EmpireSystem emp: empSystems ) {
				checkForInterruption();
				if (starDist(pt, emp.colony()) <= empireBuffer)
					return true;
			}
		}
		// float buffer = systemBuffer(); // BR: made global
		// not too close to other systems in galaxy
		return isTooNearExistingSystem(pt, sysBuffer);
	}
	private boolean isTooNearExistingSystem(final StarPt pt, final float buffer) throws InterruptedException	{
		if (usingRegions) {
			if (isTooNearSystemsInNeighboringRegions(pt, buffer))
				return true;
		}
		else {
			if (isTooNearSystemsInEntireGalaxy(pt, buffer)) // BR: global
				return true;
		}
		// not too close to other systems in any empire system
		for (EmpireSystem emp: empSystems)
			for (int i=0; i<emp.num; i++) {
				checkForInterruption();
				if (starDist(pt, emp.nearby(i)) <= buffer) // BR: global
					return true;
			}
		return false;
	}
	private boolean isTooNearSystemsInNeighboringRegions(final StarPt pt, final float buffer) throws InterruptedException	{
		final int xRgn = (int)(pt.x * regionScale / fullWidth);
		final int yRgn = (int)(pt.y * regionScale / fullHeight);
		final int yMin = max(0, yRgn-1);
		final int yMax = min(regionScale-1, yRgn+1);
		final int xMin = max(0, xRgn-1);
		final int xMax = min(regionScale-1, xRgn+1);

		for (int x1=xMin; x1<=xMax; x1++)
			for (int y1=yMin; y1<=yMax; y1++) {
				checkForInterruption();
				if (regions[x1][y1].isTooNearSystems(pt, buffer))
					return true;
			}

		return starDist(pt, orionXY) <= buffer;
	}
	private boolean isTooNearSystemsInEntireGalaxy(StarPt pt, float buffer) throws InterruptedException	{
		for (StarPt sys : systems) {
			checkForInterruption();
			if (starDist(pt, sys) <= buffer)
				return true;
		}
		return false;
	}
	// ##### Nebulae Management
	// BR: Moved here from galaxy, for preview purpose
	public void createNebulas(List<Nebula> nebulas) {
		int numNebula = opts.numberNebula();
		float nebSize = opts.nebulaSizeMult();
		Nebula.reinit(rand.nextLong());
		// add the nebulae
		// for each nebula, try to create it at the options size
		// in unsuccessful, decrease option size until it is
		// less than 1 or less than half of the option size
		for (int i=0; i<numNebula; i++) {
			float size = nebSize;
			boolean added = false;
			while(!added) {
				try {
					added = addNebula(size, nebulas);
				} catch (InterruptedException e) {}
				if (!added) {
					size--;
					added = size < 1;
				}
			}
		}
	}
	// BR: may be used later for a preview
	private boolean addNebula(float nebSize, List<Nebula> nebulas) throws InterruptedException {
		int numTentatives = opts.nebulaCallsBeforeShrink();
		for (int i=0; i<numTentatives; i++) {
			Nebula neb = tryAddNebula(nebSize, nebulas);
			if ( neb != null) {
				nebulas.add(neb);
				return true;
			}
		}
		return false;
	}
	boolean nebulaValid(StarPt p) throws InterruptedException	{ return valid(p); }
	private Nebula tryAddNebula(float nebSize, List<Nebula> nebulas) throws InterruptedException {
        // each nebula creates a buffered image for display
        // after we have created 5 nebulae, start cloning
        // existing nebulae (add their images) when making
        // new nebulae
        int MAX_UNIQUE_NEBULAS = 16;
        boolean looseNebula = guiOptions().looseNebula();
        StarPt pt = new StarPt();
        getPointFromRandomStarSystem(pt); // Safer, the point will be modified

        Nebula neb;
        if (nebulas.size() < MAX_UNIQUE_NEBULAS)
            neb = new Nebula(nebSize, true);
        else
            neb = random(nebulas).copy();

        float w = neb.adjWidth();
        float h = neb.adjHeight();
        // BR: Needed by Bitmap Galaxies
        // Center the nebula on the star
		pt.x -= w/2;
		pt.y -= h/2;
		if (!looseNebula && !nebulaValid(pt))
			return neb.cancel();

		neb.setXY(pt.x, pt.y);
		if (!looseNebula) {
			if (!nebulaValid(new StarPt(pt.x+w, pt.y)))
				return neb.cancel();
			if (!nebulaValid(new StarPt(pt.x+w, pt.y+h)))
				return neb.cancel();
			if (!nebulaValid(new StarPt(pt.x, pt.y+h)))
				return neb.cancel();
		}
        if (guiOptions().neverNebulaHomeworld())
	        for (EmpireSystem sys : empSystems)
	            if (sys.inNebula(neb))
	            	return neb.cancel();

        if (guiOptions().selectedRealNebula()) {
            // don't add nebulae to close to an existing nebula
            for (Nebula existingNeb: nebulas)
                if (existingNeb.isToClose(neb))
                	return neb.cancel();
        }
        else {
            // don't add classic nebulae whose center point is in an existing nebula
            for (Nebula existingNeb: nebulas)
                if (existingNeb.contains(neb.centerX(), neb.centerY()))
                	return neb.cancel();
        }
        return neb;
    }

	// ========================================================================
	// Nested Classes
	//
	private final class ConnectEmpire	{
		private final List<Star> stars;
		private final List<CentralStar> centralStars;
		private final List<CentralStar> routeCentralStars; // for empire and orion only
		private final StarSet linkStars;
		private final float maxDist, maxSquareDist;
		private int id, firstLinkId;
		private int minMissingEmpire;
		private RouteFinder routeFinder;
		private long startTime, lastTime;
		private boolean showTime = false;
		private final Map<Star, List<Star>> waitingPath = new HashMap<>();

		private void showTime(String msg)	{
			if (showTime) {
				if (startTime == 0) {
					startTime = System.currentTimeMillis();
					lastTime = startTime;
					System.out.println("	###### " + msg);
				}
				else {
					long currentTime = System.currentTimeMillis();
					System.out.println("Total = " + fmt((currentTime - startTime)/1000, 1) + "s  Step = " + (currentTime-lastTime) + "ms  ###### " + msg);
					lastTime = currentTime;
				}
			}
		}

		private ConnectEmpire(final float maxDistance) throws InterruptedException	{
			currentStep = STEP_INIT_CONNECTIONS;
			stars = new ArrayList<>();
			linkStars = new StarSet();
			centralStars = new ArrayList<>();
			routeCentralStars = new ArrayList<>();
			maxDist = maxDistance;
			maxSquareDist = maxDist * maxDist;
			init();
		}
		private void init() throws InterruptedException	{ // Build Star List
			showTime("Start Connect Empires Init");
			id = 0;
			minMissingEmpire = numEmpires;
			// Empire Systems
			for (EmpireSystem empSys: empireSystems()) {
				checkForInterruption();
				CentralStar star = new CentralStar(empSys.colony(), id++);
				centralStars.add(star);
				routeCentralStars.add(star);
				stars.add(star);
				for (int i=1; i<empSys.num && checkForInterruption(); i++)
					stars.add(new Star(empSys.nearby(i), id++));
			}

			// Companions' worlds
			if (companionWorlds != null)
				for (int i=0; i<numEmpires; i++)
					for (int j=0; j<numCompanions && checkForInterruption(); j++)
						stars.add(new Star(getCompanion(i, j), id++));

			// Other systems
			if (connectedOrionToEmpires()) {
				CentralStar star = new CentralStar(systems.get(0), id++);
				centralStars.add(0, star);
				routeCentralStars.add(0, star);
				stars.add(0, star);
				for (int i=1; i<systems.size() && checkForInterruption(); i++)
					stars.add(new Star(systems.get(i), id++));
			}
			else
				for (StarPt sys : systems)
					stars.add(new Star(sys, id++));

			firstLinkId = id;
			showTime("End Connect Empires Init");
		}
		private void connectEmpire() throws InterruptedException {
			final double maxStep = maxDist;
			final double minStep = sysBuffer;
			final StarSet otherStars = new StarSet(stars);
			failedConnect = false;
			failedRoutes = false;
			linkStars.clear();
			linkingSystems().clear();
			routeSystems.clear();
			connectInrangeStars(stars);
			initCentralStars(centralStars, otherStars);

			boolean allStars = isConnectAllStars() || removeExcessLinks();
			if (allStars)
				connectAllStars(centralStars, otherStars, minStep, maxStep);

			if (buildAllGroups(centralStars, minStep, maxStep)) {
				if (!allStars) {
					connectInrangeStars(stars);
					buildAllGroups(centralStars, minStep, maxStep);
				}
				try { findRoutes(routeCentralStars); }
				catch (Exception e)	{
					failedRoutes = true;
					log("Failed to Find Routes");
					System.out.println("Failed to Find Routes");
				}
			}
			else {
				connectInrangeStars(stars);
				if (buildAllGroups(centralStars, minStep, maxStep)) {
					try { findRoutes(routeCentralStars); }
					catch (Exception e)	{
						failedRoutes = true;
						log("Failed to Find Routes");
						System.out.println("Failed to Find Routes");
					}
				}
				else {
					failedConnect = true;
					log("Failed to connect Empires: linking Systems size = " + linkingSystems().size());
					System.out.println("Failed to connect Empires: linking Systems size = " + linkingSystems().size());
				}
			}
			log("Connect Empires: linking Systems size = " + linkingSystems().size());
			log("Connect Empires: route Systems size = " + routeSystems().size());
			// System.out.println("linking Systems size = " + linkingSystems().size());
			// System.out.println("route Systems size = " + routeSystems().size());

			if (removeExcessLinks() && !isConnectAllStars()) {
				for (Iterator<StarPt> iPt = systems.iterator(); iPt.hasNext();) {
					checkForInterruption();
					StarPt pt = iPt.next();
					if (pt.isConnection() && !pt.isRoute())
						iPt.remove();
				}
				num = systems.size();
				for (Iterator<StarPt> iPt = linkingSystems.iterator(); iPt.hasNext();) {
					checkForInterruption();
					StarPt pt = iPt.next();
					if (pt.isConnection() && !pt.isRoute())
						iPt.remove();
				}
				log("Remove Links: linking Systems size = " + linkingSystems().size());
				log("Remove Link: route Systems size = " + routeSystems().size());
				// System.out.println("linking Systems size = " + linkingSystems().size());
				// System.out.println("route Systems size = " + routeSystems().size());
			}
		}
		private final class CSPair {
			private CentralStar from, to;
			private float squareDist;

			private CSPair(CentralStar from, CSList otherStars) throws InterruptedException	{
				this.from = from;
				squareDist = Float.MAX_VALUE;
				for (CentralStar cs : otherStars) {
					checkForInterruption();
					final float dx = cs.pt.x - from.pt.x;
					final float dy = cs.pt.y - from.pt.y;
					final float sqDist = dx*dx + dy*dy;
					if (sqDist < squareDist) {
						squareDist = sqDist;
						to = cs;
					}
				}
			}
		}
		private CSPair getNextPair(CSList routed, CSList toRoute) throws InterruptedException	{
			// Get the closest to the last connected
			CentralStar last = routed.get(0);
			CentralStar nextStar = (CentralStar) new CSPair(last, toRoute).to;
			// Get the closest to all the connected
			CSPair pair = new CSPair(nextStar, routed);
			routed.add(nextStar);
			toRoute.remove(nextStar);
			return pair;
		}
		private void findRoutes(final List<CentralStar> centralStarList) throws InterruptedException	{
			showTime("Start Find Routes");
			currentStep = STEP_SEARCH_ROUTES;
			routeSystems.clear();
			StarSet nodes = centralStarList.get(0).cluster;
			Map<String, Set<String>> connections = new HashMap<>();
			for (Star node : nodes) {
				checkForInterruption();
				connections.put(node.getId(), node.getIdSet());
			}

			Graph graph = new Graph(nodes, connections);
			NextNodeScorer nextNodeScorer = new NextNodeScorer();
			TargetScorer targetScorer = new TargetScorer();
			routeFinder = new RouteFinder(graph, nextNodeScorer, targetScorer);

			CSList toRoute = new CSList(centralStarList);
			CSList routed = new CSList();
			routed.add(toRoute.remove(0));

			while (!toRoute.isEmpty()) {
				checkForInterruption();
				CSPair pair = getNextPair(routed, toRoute);
				remainingRoutes = toRoute.size()+1;
				List<Star> path = routeFinder.findRoute(pair.from, pair.to);

				// System.out.println("Path.lenght = " + path.size());
				for (Star star : path) {
					checkForInterruption();
					star.pt.setAsRoute();
					routeSystems.add(star.pt);
				}
				if (!waitingPath.isEmpty()) {
					//System.out.println(waitingPath.size() + " Waiting paths");
					for ( Entry<Star, List<Star>> entry : waitingPath.entrySet()) {
						CentralStar cs = (CentralStar)entry.getKey();
						if (toRoute.contains(cs)) {
							for (Star star : entry.getValue()) {
								checkForInterruption();
								star.pt.setAsRoute();
								routeSystems.add(star.pt);
							}
							routed.add(cs);
							toRoute.remove(cs);
						}
						else
							System.out.println("Redundant path");
					}
					waitingPath.clear();
				}
			}
			showTime("End Find Routes");
		}
		private boolean connectAllEmpires(List<CentralStar> clusterList, double minStep, double maxStep) throws InterruptedException	{
			showTime("Start Connect All Empires");
			currentStep = STEP_PLACE_CONNECTIONS;
			remainingClusters = clusterList.size();
			StarSet addedStars = new StarSet();
			StarSet prevStars = new StarSet();
			int count = max(2000, num);

			while (remainingClusters > 1 && count-- > 0) {
				addedStars.removeAll(prevStars);
				prevStars = addedStars;
				for (Iterator<CentralStar> iCS = clusterList.iterator(); iCS.hasNext();) {
					checkForInterruption();
					CentralStar cs = iCS.next();
					if (cs.connectOneStars(addedStars, minStep, maxStep))
						iCS.remove();
				}
				remainingClusters = clusterList.size();
			}
			// System.out.println("remaining Clusters: " + remainingClusters);
			// System.out.println("remaining count: " + count);
			showTime("End Connect All Empires");
			return clusterList.size() == 1;
		}
		private void connectAllStars(List<CentralStar> centralStars, StarSet otherStars, double minStep, double maxStep) throws InterruptedException	{
			showTime("Start Connect All Stars");
			float toFar = 3 * empireBuffer * empireBuffer;
			currentStep = STEP_CONNECT_ALL_STARS;
			StarSet cluster = new StarSet();

			// add all the already connecting stars
			cluster.add(stars.get(0));
			cluster.addAll(stars.get(0).inRangeStars);

			otherStars.removeAll(cluster);
			remainingStars = otherStars.size();

			// Create the initial queue
			PriorityQueue<StarPair> pq = new PriorityQueue<>(sqDistComp);
			for (Star cs : cluster)
				pq.offer(new StarPair(cs, otherStars));

			int toFarCount = 100;
			while (!pq.isEmpty() && !otherStars.isEmpty() ) {
				checkForInterruption();
				StarPair p = pq.poll();
				if (!otherStars.contains(p.to)) {	// was connected earlier
					cluster.add(p.to);
					cluster.addAll(p.to.inRangeStars);
					otherStars.removeAll(p.to.inRangeStars);
					for (Star cs : p.to.inRangeStars)
						pq.offer(new StarPair(cs, otherStars));
					continue;
				}
				if (p.squareDist > toFar) {	// Should not happen any more... Reset!
					if (toFarCount-- < 0) {
						// System.out.println("To Far " + (int)sqrt(p.squareDist) + "ly ("+ (int)sqrt(toFar) + ") other.size() = " + otherStars.size());
						break;
					}
					pq.clear();
					for (Star cs : cluster)
						pq.offer(new StarPair(cs, otherStars));
					continue;
				}
				otherStars.remove(p.to);
				if (p.squareDist < maxSquareDist) {	// the star was already in range!
					cluster.add(p.to);
					cluster.addAll(p.to.inRangeStars);
					otherStars.removeAll(p.to.inRangeStars);
					for (Star cs : p.to.inRangeStars)
						pq.offer(new StarPair(cs, otherStars));
					p.setInRange();
				}
				else {
					// Create connection points
					StarSet pts = getLinkingStarPoints(p, cluster, minStep, maxStep);
					otherStars.removeAll(pts);
					linkStars.addAll(pts);
					// Add the new stars to the queue
					for (Star s : pts)
						pq.offer(new StarPair(s, otherStars));
				}
				remainingStars = otherStars.size();
			}
			showTime("End Connect All Stars");
		}
		private boolean buildAllGroups(final List<CentralStar> centralStarList, double minStep, double maxStep) throws InterruptedException	{
			showTime("Start Build All Groups");
			currentStep = STEP_PLACE_CONNECTIONS;
			// Build and check that all central systems are connected
			// System.out.println();
			// System.out.println("validateDistances()");

			remainingClusters = centralStarList.size()-1;
			// Initialize and Check if they are already connected
			for (CentralStar centralStar : centralStarList) {
				checkForInterruption();
				centralStar.buildGroup();
				centralStar.initQueue();
				if (centralStar.validateCentrals(centralStarList)) {
					checkForInterruption();
					showTime("End Build All Groups");
					return true; // Connected to all required stars
				}
			}
			return connectAllEmpires(centralStarList, minStep, maxStep);
		}
		private void initCentralStars(final List<CentralStar> centralStarList, StarSet otherStars) throws InterruptedException {
			showTime("Start Init Central Stars");
			currentStep = STEP_INIT_CONNECTIONS;
			for (CentralStar homeStar : centralStarList) {
				checkForInterruption();
				homeStar.buildGroup();
			}
			showTime("End Init Central Stars");
		}
		private void connectInrangeStars(final List<Star> starList) throws InterruptedException	{
			showTime("Start Compute All Distances");
			currentStep = STEP_INIT_CONNECTIONS;
			final int size = starList.size();
			for (int i=0; i<size; i++) {
				final Star star = starList.get(i);
				for (int j=i+1; j<size && checkForInterruption(); j++)
					star.validateDistance(starList.get(j), maxSquareDist);
			}
			showTime("End Compute All Distances");
		}
		private final class StarPair {
			long id;
			int code;
			Star from, to;
			float squareDist;

			StarPair(Star s1, StarSet otherStars) throws InterruptedException	{
				from = s1;
				setNearsetStar(otherStars);
			}

			private void setNearsetStar(StarSet otherStars) throws InterruptedException	{
				squareDist = Float.MAX_VALUE;
				for (Star s : otherStars) {
					checkForInterruption();
					final float dx = s.pt.x - from.pt.x;
					final float dy = s.pt.y - from.pt.y;
					final float sqDist = dx*dx + dy*dy;
					if (sqDist < squareDist) {
						squareDist = sqDist;
						to = s;
					}
				}
				setId();
			}
			private void setInRange() throws InterruptedException	{
				from.inRangeStars.add(to);
				to.inRangeStars.add(from);
			}
			private void setId() throws InterruptedException	{
				if (from == null || to==null) {
					id = 0;
					code = 0;
					return;
				}
				if (from.id < to.id) {
					id = from.id + ((long)to.id) << 24;
					code = from.id + to.id << 16;
				}
				else {
					id = to.id + ((long)from.id) << 24;
					code = to.id + from.id << 16;
				}
			}
			@Override public boolean equals(Object o)	{ return this == o || o instanceof StarPair &&  id == ((StarPair)o).id; }
			@Override public int hashCode()				{ return code; }
		}
		private Comparator<StarPair> sqDistComp = (StarPair s1, StarPair s2) -> Float.compare(s1.squareDist, s2.squareDist);
		private void tryNextStep(StarPt ps, StarPt pe, StarPt pt, double minStep, double maxStep)	{
			final double maxDev = 2;
			final double phi = Math.atan2(pe.y - ps.y, pe.x - ps.x) + maxDev * (randY.nextDouble()-0.5);
			final double step = randY.nextDouble(minStep, maxStep);
			pt.x = (float) (ps.x + step * Math.cos(phi));
			pt.y = (float) (ps.y + step * Math.sin(phi));
		}
		private double getValidNextStep(StarPt ps, StarPt pe, StarPt pt, double minStep, double maxStep) throws InterruptedException	{
			tryNextStep(ps, pe, pt, minStep, maxStep);
			double dist = pt.distanceTo(pe);
			int maxTry = 100;
			while (dist < minStep || isTooNearExistingSystem(pt, false)) {
				checkForInterruption();
				tryNextStep(ps, pe, pt, minStep, maxStep);
				dist = pt.distanceTo(pe);
				if (--maxTry < 0)
					return -1;
			}
			return dist;
		}
		private StarSet getLinkingStarPoints(StarPair p, double minStep, double maxStep) throws InterruptedException	{
			final StarSet newStars = new StarSet();
			Star star = p.from;
			double dist = Double.MAX_VALUE;
			while (dist > maxStep) {
				checkForInterruption();
				StarPt pt = new StarPt();
				dist = getValidNextStep(star.pt, p.to.pt, pt, minStep, maxStep);
				if (dist < 0)
					return newStars;
				pt.setAsConnect();
				addSystem(pt);
				linkingSystems.add(pt);
				Star link = new Star(pt, id++);
				newStars.add(link);
				link.inRangeStars.add(star);
				star.inRangeStars.add(link);
				stars.add(star);
				star = link;
			}
			p.to.inRangeStars.add(star);
			star.inRangeStars.add(p.to);
			return newStars;
		}
		private StarSet getLinkingStarPoints(StarPair p, StarSet cluster, double minStep, double maxStep) throws InterruptedException	{
			final StarSet newStars = new StarSet();
			Star star = p.from;
			double dist = Double.MAX_VALUE;
			while (dist > maxStep) {
				checkForInterruption();
				StarPt pt = new StarPt();
				dist = getValidNextStep(star.pt, p.to.pt, pt, minStep, maxStep);
				if (dist < 0)
					return newStars;
				pt.setAsConnect();
				addSystem(pt);
				linkingSystems.add(pt);
				Star link = new Star(pt, id++);
				newStars.add(link);
				link.inRangeStars.add(star);
				star.inRangeStars.add(link);
				stars.add(star);
				cluster.add(link);
				cluster.addAll(link.inRangeStars);
				star = link;
			}
			p.to.inRangeStars.add(star);
			star.inRangeStars.add(p.to);
			return newStars;
		}
		private class CSList extends ArrayList<CentralStar>	{
			private static final long serialVersionUID = 1L;
			private CSList()	{}
			private CSList(List<CentralStar> src)	{ addAll(src); }
		}
		private final class CentralStar extends Star {
			final StarSet cluster = new StarSet();
			final Set<CentralStar> missingCentral = new HashSet<>();
			final PriorityQueue<StarPair> pq = new PriorityQueue<>(sqDistComp);
			private final StarSet otherStars = new StarSet();

			private CentralStar(StarPt pt, int id)	{
				super(pt, id);
				cluster.add(this);
			}
			private void initQueue() throws InterruptedException	{
				otherStars.addAll(stars);
				otherStars.removeAll(cluster);
				for (Star cs : cluster)
					pq.offer(new StarPair(cs, otherStars));
			}
			private StarSet addCandidates(StarSet candidates) throws InterruptedException	{
				checkForInterruption();
				candidates = buildGroup(candidates);
				candidates.removeAll(cluster);
				otherStars.removeAll(candidates);
				cluster.addAll(candidates);
				for (Star s : candidates)
					pq.offer(new StarPair(s, otherStars));
				return candidates;
			}
			private void connect(StarSet newStars, StarSet addedStars, StarPair pair) throws InterruptedException	{
				linkStars.addAll(newStars);
				newStars.add(pair.to);
				newStars = addCandidates(newStars);
				cluster.addAll(newStars);
				addedStars.addAll(newStars);
				pair.setInRange();
				otherStars.removeAll(newStars);
				for (Star s : newStars)
					pq.offer(new StarPair(s, otherStars));
			}
			private boolean connectOneStars(StarSet addedStars, double minStep, double maxStep) throws InterruptedException	{
				// System.out.println("Connect One Star " + id);
				// Search for connections
				if (!addedStars.isEmpty()) {
					StarSet candidates = new StarSet(addedStars);
					candidates.retainAll(cluster);
					// Check for clusters Connection
					if (!candidates.isEmpty()) {
						// Another empire reached us
						pq.clear();
						otherStars.clear();
						// System.out.println("One empire was connected: id = " + id);
						return true;
					}
				}
				// Link the best pair
				while(!pq.isEmpty()) {
					checkForInterruption();
					StarPair pair = pq.poll();
					if (cluster.contains(pair.to))
						continue;
					else if (pair.squareDist < maxSquareDist) {
						// the star was already in range! No link is required
						connect(new StarSet(), addedStars, pair);
						return false;
					}
					else if (otherStars.contains(pair.to)) {
						StarSet newStars = getLinkingStarPoints(pair, minStep, maxStep);
						connect(newStars, addedStars, pair);
						return false;
					}
				}
				return false;
			}
			private StarSet buildGroup(StarSet src) throws InterruptedException	{
				StarSet group = new StarSet(src);
				StarSet prevGroup = new StarSet();
				StarSet addedStars = new StarSet(group);

				while (!addedStars.isEmpty()) {
					checkForInterruption();
					prevGroup.addAll(addedStars);
					for (Star star : addedStars) {
						checkForInterruption();
						group.addAll(star.inRangeStars);
					}
					addedStars.addAll(group);
					addedStars.removeAll(prevGroup);
				}
				return group;
			}
			private StarSet buildGroup() throws InterruptedException	{
				showTime("Start Build Empire Group id = " + id);
				cluster.clear();
				cluster.add(this);
				cluster.addAll(buildGroup(cluster));
				showTime("End Build Empire Group size = " + cluster.size());
				return cluster;
			}
			private boolean validateCentrals(List<CentralStar> centralStars)	{
				showTime("Start validate Centrals");
				missingCentral.clear();
				missingCentral.addAll(centralStars);
				missingCentral.removeAll(cluster);
				if (minMissingEmpire > missingCentral.size())
					minMissingEmpire = missingCentral.size();
				showTime("End validate Centrals");
				return missingCentral.isEmpty();
			}
			@Override void validateDistance(Star star, final float maxSquareDist)	{
				final float dx = pt.x - star.pt.x;
				final float dy = pt.y - star.pt.y;
				if (maxSquareDist > (dx*dx + dy*dy)) {
					inRangeStars.add(star);
					star.inRangeStars.add(this);
					cluster.add(star);
				}
			}
			@Override boolean isEndRoute(Star from)	{ return this != from; }
			@Override boolean isRealEnd(Star to)		{ return isRoute() || this == to; }
		}
		private final class StarSet extends HashSet<Star> {
			// to simplify the use of list of set
			private static final long serialVersionUID = 1L;
			private StarSet()	{}
			private StarSet(List<Star> src)	{ addAll(src); } // The int is to differentiate similar constructors
			private StarSet(StarSet src)	{ addAll(src); }
			private StarSet(Star src)		{ add(src); }
			private StarSet(Set<CentralStar> src)	{ addAll(src); }
			private StarSet(List<CentralStar> src, boolean s)	{ addAll(src); }
		}
		private class Star {
			final int id;
			final String strId;
			final StarPt pt;
			final StarSet inRangeStars = new StarSet();

			Star(StarPt pt, int id)	{
				this.pt = pt;
				this.id = id;
				strId = Integer.toString(id);
			}
			private Set<String> getIdSet()	{
				Set<String> idSet = new HashSet<>();
				for (Star star: inRangeStars)
					idSet.add(star.getId());
				return idSet;
			}
			private boolean isLink()	{ return id >= firstLinkId; }
			void validateDistance(Star star, final float maxSquareDist)	{
				final float dx = pt.x - star.pt.x;
				final float dy = pt.y - star.pt.y;
				if (maxSquareDist > (dx*dx + dy*dy)) {
					inRangeStars.add(star);
					star.inRangeStars.add(this);
				}
			}
			boolean isRealEnd(Star to)	{ return true; }
			boolean isEndRoute(Star s)	{ return pt.isRoute(); }
			final boolean isRoute()			{ return pt.isRoute(); }
			private String getId()				{ return strId; }
			@Override public int hashCode()		{ return id; }
			@Override public boolean equals(Object o)	{ return this == o || o instanceof Star &&  id == ((Star)o).id; }
		}

		// A* Path finding based on Baeldung course
		// https://www.baeldung.com/java-a-star-pathfinding
		private class TargetScorer	{
			private double computeCost(Star from, Star to)	{
				double dx = to.pt.x - from.pt.x;
				double dy = to.pt.y - from.pt.y;
				return Math.sqrt(dx*dx + dy*dy);
			}
		}
		private class NextNodeScorer	{
			private double computeCost(Star from, Star to)	{
				if (to.isRoute() || to instanceof CentralStar)
					return 0;
				else if (to.isLink())
					return 10;
				else
					return 20;
			}
		}
		private final class Graph	{
			private final Set<Star> nodes;
			private final Map<String, Set<String>> connections;

			private Graph(Set<Star> nodes, Map<String, Set<String>> connections)	{
				this.nodes = nodes;
				this.connections = connections;
			}

			private Star getNode(String id) {
				return nodes.stream()
						.filter(node -> node.getId().equals(id))
						.findFirst()
						.orElseThrow(() -> new IllegalArgumentException("No node found with ID"));
			}

			private Set<Star> getConnections(Star node)	{
				Set<String> set = connections.get(node.getId());
				if (set != null)
					return set.stream()
							.map(this::getNode)
							.collect(Collectors.toSet());
				else
					return new HashSet<>();
			}
		}
		private final class RouteNode implements Comparable<RouteNode> {
			private final Star current;
			private Star previous;
			private double routeScore;
			private double estimatedScore;

			private RouteNode(Star current)	{
				this(current, null, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
			}
			private RouteNode(Star current, Star previous, double routeScore, double estimatedScore)	{
				this.current = current;
				this.previous = previous;
				this.routeScore = routeScore;
				this.estimatedScore = estimatedScore;
			}
			@Override public int compareTo(RouteNode other)	{
				if (this.estimatedScore > other.estimatedScore)
					return 1;
				else if (this.estimatedScore < other.estimatedScore)
					return -1;
				else
					return 0;
			}
		}
		private final class RouteFinder {
			private final Graph graph;
			private final NextNodeScorer nextNodeScorer;
			private final TargetScorer targetScorer;

			private RouteFinder(Graph graph, NextNodeScorer nextNodeScorer, TargetScorer targetScorer)	{
				this.graph = graph;
				this.nextNodeScorer = nextNodeScorer;
				this.targetScorer = targetScorer;
			}
			private List<Star> findRoute(Star from, Star to) throws InterruptedException {
				Queue<RouteNode> openSet = new PriorityQueue<>();
				Map<Star, RouteNode> allNodes = new HashMap<>();

				RouteNode start = new RouteNode(from, null, 0d, targetScorer.computeCost(from, to));
				openSet.add(start);
				allNodes.put(from, start);

				while (!openSet.isEmpty()) {
					checkForInterruption();
					RouteNode next = openSet.poll();
					if (next.current.isEndRoute(from)) {
						List<Star> route = new ArrayList<>();
						RouteNode current = next;
						do {
							checkForInterruption();
							route.add(0, current.current);
							current = allNodes.get(current.previous);
						}
						while (current != null);

						if (next.current.isRealEnd(to))
							return route;
						else if (route.size() > 1) { // An unconnected Central -> Memorize the path
							waitingPath.put(next.current, route);
							// System.out.println("A new path is pending: " + route.size());
						}
					}
					graph.getConnections(next.current).forEach(connection -> { 
						RouteNode nextNode = allNodes.getOrDefault(connection, new RouteNode(connection));
						allNodes.put(connection, nextNode);

						double newScore = next.routeScore + nextNodeScorer.computeCost(next.current, connection);
						if (newScore < nextNode.routeScore) {
							nextNode.previous = next.current;
							nextNode.routeScore = newScore;
							nextNode.estimatedScore = newScore + targetScorer.computeCost(connection, to);
							openSet.add(nextNode);
						}
					});
				}
				throw new IllegalStateException("No route found");
			}
		}
	}
	private final class ShapeRegion {
		private int num = 0;
		private int size;
		private StarPt[] pts;
		private ShapeRegion(final int maxStars) {
			size = maxStars;
			pts = new StarPt[maxStars];
		}
		private boolean isTooNearSystems(StarPt pt, float buffer) throws InterruptedException {
			for (int i=0; i<num; i++) {
				checkForInterruption();
				if (starDist(pt, pts[i]) <= buffer)
					return true;
			}
			return false;
		}
		private void addSystem(StarPt pt) {
			if (num == size)
				extendArray ();
			pts[num] = pt;
			num++;
		}
		private void extendArray () { // BR: To resolve overflow!
			size *= 2;
			// System.out.println("extendArray () size change: " + num + " ==> " + size);
			pts = Arrays.copyOf(pts, size);
		}
	}
	public final class EmpireSystem {
		private final StarPt[] starPts = new StarPt[homeStarNum];
		private int num = 0;
		private boolean valid = false;

		private EmpireSystem(GalaxyShape sp) throws InterruptedException {
			// empire is valid if it can create a valid home system
			// and variable valid nearby stars
			valid = addNewHomeSystem(sp);

			float buffer = sysBuffer;

			int num2 = opts.secondRingSystemNumber();
			int num1 = opts.firstRingSystemNumber();
			float radius1  = opts.firstRingRadius();
			float buffer1 = min(buffer, radius1/sqrt(max(1.4f, num1)));
			float minRel1 = buffer1/radius1;
			minRel1 *= minRel1;
			for (int nbSys=0; nbSys<num1; nbSys++) {
				checkForInterruption();
				if (looseLimits)
					valid = valid && addNearbySystem(sp, colony(), radius1, buffer1, minRel1);
				else
					valid = valid && addNearbySystem(sp, colony(), radius1, buffer1);
			}

			float radius2 = opts.secondRingRadius();
			float buffer2 = min(buffer, radius2/sqrt(max(1.4f, num2)));
			float minRel2 = buffer2/radius2;
			minRel2 *= minRel2;
			for (int nbSys=num1; nbSys<num2; nbSys++) {
				checkForInterruption();
				if (looseLimits)
					valid = valid && addNearbySystem(sp, colony(), radius2, buffer2, minRel2);
				else
					valid = valid && addNearbySystem(sp, colony(), radius2, buffer2);
			}
		}
		// BR: for symmetric galaxy
		private EmpireSystem(GalaxyShape sp, StarPt homePt) {
			// create first a valid home system (pt is already validated)
			// then from a second call two valid nearby stars
			addSystem(homePt);
		 	valid = true;
		}
		// BR: for symmetric galaxy
		private boolean addNearbySystemsSym(GalaxyShape sp, StarPt pt, float maxDistance, float buffer, float minRel) throws InterruptedException {
			// if pt = null then search for a nearby system
			// else the system is already validated... add it
			boolean valid = false;
			if (pt == null) { // player world, search for one
				if (looseLimits)
					valid = addNearbySystem(sp, colony(), maxDistance, buffer, minRel);
				else
					valid = addNearbySystem(sp, colony(), maxDistance, buffer);
				return valid;
			}
			addSystem(pt); // Other empires
			valid = true;
			return valid;
		}
		public int numSystems()		{ return num; }
		public StarPt nearby(int i)	{ return starPts[i]; }
		public StarPt colony()		{ return starPts[0]; }
		private boolean inNebula(Nebula neb)	{
			for (int i=0; i<num; i++)
				if (neb.contains(starPts[i]))
					return true;
			return false;
		}
		private boolean addNewHomeSystem(GalaxyShape sh) throws InterruptedException {
			int attempts = 0;
			while (attempts++ < 100) {
				checkForInterruption();
				StarPt homePt = findSpecificValidLocation(); // modnar: add specific placement of homeworld locations
				if (homePt == null)
					return false;
				if (!sh.isTooNearExistingSystem(homePt, true)) {
					homePt.setAsHomeworld();
					addSystem(homePt);
					return true;
				}
			}
			return false;
		}
		private boolean addNearbySystem(GalaxyShape sh, StarPt homePt, float maxDistance, float buffer) throws InterruptedException {
			float x1 = homePt.x - maxDistance;
			float x2 = homePt.x + maxDistance;
			float y1 = homePt.y - maxDistance;
			float y2 = homePt.y + maxDistance;
			int attempts = 0;
			StarPt ptNearby = new StarPt();
			while (attempts < 100) {
				checkForInterruption();
				attempts++;
				ptNearby.x = randX.nextFloat(x1, x2);
				ptNearby.y = randY.nextFloat(y1, y2);
				if (sh.valid(ptNearby)) {
					boolean tooCloseToAny = isTooNearExistingSystem(sh, ptNearby, buffer);
					boolean tooFarFromRef = starDist(homePt, ptNearby) >= maxDistance;
					if (!tooCloseToAny && !tooFarFromRef) {
						addSystem(ptNearby);
						return true;
					}
				}
			}
			return false;
		}
		private boolean addNearbySystem(GalaxyShape sh, StarPt homePt, float maxDistance, float buffer, float minRel) throws InterruptedException {
			int attempts = 0;
			while (attempts < 100) {
				checkForInterruption();
				attempts++;
				double r = maxDistance * Math.sqrt(randX.nextDouble(minRel, 1));
				double a = randX.nextDouble() * twoPI;
				StarPt ptNearby = new StarPt(homePt.x + r * Math.cos(a), homePt.y + r * Math.sin(a));
				boolean tooCloseToAny = isTooNearExistingSystem(sh, ptNearby, buffer);
				if (!tooCloseToAny) {
					addSystem(ptNearby);
					return true;
				}
			}
			return false;
		}
		private boolean isTooNearExistingSystem(GalaxyShape sh, StarPt pt, float buffer) throws InterruptedException {
			for (int i=0;i<num;i++) {
				checkForInterruption();
				if (starDist(pt, starPts[i]) <= buffer)
					return true;
			}
			return sh.isTooNearExistingSystem(pt, buffer);
		}
		private void addSystem(StarPt pt)	{
			starPts[num] = pt;
			num++;
		}
	}

	/**
	 *  integrated the modnar companions world here
	 *  to avoid to spread symmetry management everywhere
	 *  Added some diversity in their angular placement
	 */
	public final class CompanionWorld { // BR:

		private final double minRandom = twoPI / 6.0;
		public CtrPoint[] cW;

		// ========== constructors ==========
		//
		private CompanionWorld(int numComp)		{ cW = new CtrPoint[abs(numComp)];	 }
		private CompanionWorld(EmpireSystem empire, int numComp) {
			this(numComp);
			CtrPoint home = new CtrPoint(empire.colony());
			if (numComp == 0) { return; }
			if (numComp > 0) {
				double ctr   = twoPI / numComp;
				double width = twoPI / numComp - minRandom;
				double orientation = randY.nextDouble(twoPI); // Global orientation
				for (int i=0; i<numComp; i++) {
					cW[i] = home.shift(unit(orientation + randX.sym(i * ctr, width)));
				}
			}
			else { // old way
				numComp = -numComp;
				double ctr = twoPI / 4;
				double orientation = twoPI / 8 ; // Global orientation
				for (int i=0; i<numComp; i++)
					cW[i] = home.shift(unit(orientation - i * ctr));
			}
		}
		// ========== Getters ==========
		//
		private CompanionWorld[] symmetric() {
			CompanionWorld[] cw = new CompanionWorld[numEmpires];
			double angle = twoPI / numEmpires;
			cw[0] = this;
			for (int i=1; i<numEmpires; i++) {
				cw[i] = rotate(i * angle);
			}
			return cw;
		}
		private CompanionWorld rotate(double angle) {
			CompanionWorld cw = new CompanionWorld(cW.length);
			for (int i=0; i<cW.length; i++) {
				cw.cW[i] = cW[i].rotate(angle);
			}
			return cw;
		}
		private CtrPoint unit(double angle) {
			return new CtrPoint(1.0, 0.0).rotate(angle);
		}
	}
	/**
	 * Quite similar to Point.Float for center referenced point
	 * Not an extended Point class to prevent confusion
	 */
	public final class CtrPoint implements Cloneable { // BR:

		// double as all Math operation are performed in double!
		// And this allow to differentiate centered points (double)
		// vs non centered points (float)
		private double x = 0f;
		private double y = 0f;

		// ========== constructors ==========
		//
		CtrPoint() {}
		/**
		 * @param x referenced to center; y=0
		 */
		CtrPoint(double x)	{ this.x = x; }
		/**
		 * @param xc referenced to center
		 * @param yc referenced to center
		 */
		private CtrPoint(double xc, double yc)	{ x = xc; y = yc; }
		/**
		 * @param xe referenced to the edge
		 * @param ye referenced to the edge
		 */
		// private CtrPoint(float xe, float ye)	{ x = xe - cx; y = ye - cy; }
		/**
		 * @param ptE referenced to the edge
		 */
		private CtrPoint(StarPt ptE)	{ x = ptE.x - cx; y = ptE.y - cy; }
		/**
		 * @param pt referenced to center
		 */
		private CtrPoint(CtrPoint pt)	{ x = pt.x; y = pt.y; }

		// ========== Getters ==========
		//
		public StarPt get()	{ return new StarPt((float)x + cx, (float)y + cy); }
		// float getX()	{ return (float) x + cx; }
		// float getY()	{ return (float) y + cy; }
		CtrPoint rotate(double angle) {
			return new CtrPoint(Math.cos(angle) * x + Math.sin(angle) * y,
								Math.cos(angle) * y - Math.sin(angle) * x);
		}
		CtrPoint shift(CtrPoint shift) {
			return new CtrPoint(x + shift.x, y + shift.y);
		}
		@Override protected CtrPoint clone()	{ return new CtrPoint(this); }
		// ========== Other Methods ==========
		//
		private CtrPoint[] rotate(double angle, int n) {
			CtrPoint[] result = new CtrPoint[n];
			CtrPoint pt = this;
			for (int i=0; i<n; i++) {
				pt = pt.rotate(angle);
				result[i] = pt;
			}
			return result;
		}
	}
	public class StarPt extends Point.Float	{
		private static final long serialVersionUID = 1L;
		private static final int ORION		= 1;
		private static final int HOMEWORLD	= ORION << 1;
		private static final int CONNECTION	= HOMEWORLD << 1;
		private static final int ROUTE		= CONNECTION << 1;
		private static final int ASTEROID	= ROUTE << 1;

		private int category;

		private StarPt ()	{}
		StarPt (float x, float y)	{ super(x, y); }
		private StarPt (double x, double y)	{ super((float)x, (float)y); }

		private StarPt setAsConnect()	{ category |= CONNECTION;	return this;}
		private StarPt setAsRoute()		{ category |= ROUTE;		return this;}
		private StarPt setAsAsteroid()	{ category |= ASTEROID;		return this;}
		private StarPt setAsHomeworld()	{ category |= HOMEWORLD;	return this;}
		private StarPt setAsOrion()		{ category |= ORION;		return this;}

		private boolean isConnection()	{ return CONNECTION == (CONNECTION & category); }
		public boolean isRoute()		{ return ROUTE == (ROUTE & category); }
		public boolean isAsteroid()		{ return ASTEROID == (ASTEROID & category); }
		// public boolean isHomeworld()	{ return HOMEWORLD == (HOMEWORLD & category); }
		// public boolean isOrion()		{ return ORION == (ORION & category); }

		double distanceTo(Point.Float pt)	{
			final float dx = pt.x - x;
			final float dy = pt.y - y;
			return Math.sqrt(dx*dx + dy*dy);
		}
	}
}
