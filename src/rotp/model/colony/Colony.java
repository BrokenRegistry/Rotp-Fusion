/*
 * Copyright 2015-2020 Ray Fowler
 * 
 * Licensed under the GNU GeneraFl Public License, Version 3 (the "License");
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
package rotp.model.colony;

import static rotp.model.colony.ColonySpendingCategory.MAX_TICKS;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;

import javax.swing.SwingUtilities;

import rotp.model.empires.DiplomaticTreaty;
import rotp.model.empires.Empire;
import rotp.model.empires.EmpireView;
import rotp.model.empires.species.Species;
import rotp.model.events.SystemAbandonedEvent;
import rotp.model.events.SystemCapturedEvent;
import rotp.model.events.SystemDestroyedEvent;
import rotp.model.events.SystemRandomEvent;
import rotp.model.galaxy.IMappedObject;
import rotp.model.galaxy.ShipFleet;
import rotp.model.galaxy.StarSystem;
import rotp.model.galaxy.StarSystem.UpcomingData;
import rotp.model.galaxy.Transport;
import rotp.model.game.GameSession;
import rotp.model.game.GovernorOptions;
import rotp.model.game.IGameOptions;
import rotp.model.incidents.ColonyCapturedIncident;
import rotp.model.incidents.ColonyInvadedIncident;
import rotp.model.planet.Planet;
import rotp.model.ships.Design;
import rotp.model.ships.ShipDesign;
import rotp.model.ships.ShipDesignLab;
import rotp.model.tech.Tech;
import rotp.model.tech.TechMissileWeapon;
import rotp.model.tech.TechTree;
import rotp.ui.RotPUI;
import rotp.ui.ScaledInteger;
import rotp.ui.game.IAdvisor;
import rotp.ui.main.SystemPanel;
import rotp.ui.notifications.GNNNotification;
import rotp.ui.notifications.InvadersKilledAlert;
import rotp.ui.notifications.TransportsKilledAlert;
import rotp.util.Base;
import rotp.util.FontManager;
import rotp.util.Palette;

public final class Colony implements Base, IMappedObject, Serializable {
    private static final long serialVersionUID = 1L;
    private static final String[] categoryNames = { "MAIN_COLONY_SHIP", "MAIN_COLONY_DEFENSE", "MAIN_COLONY_INDUSTRY",
                    "MAIN_COLONY_ECOLOGY", "MAIN_COLONY_TECHNOLOGY" };

    public static String categoryName(int i) {
        return categoryNames[i];
    }

    // if these values are changed, the spendingSeq array needs to be changed
    public static final int NUM_CATS = 5;
    public static final int SHIP = 0;
    public static final int DEFENSE = 1;
    public static final int INDUSTRY = 2;
    public static final int ECOLOGY = 3;
    public static final int RESEARCH = 4;

    public static final int DIRTY_TYPES_NUM		= 4;
    public static final int UNLOCKED_DIRTY		= 0;
    public static final int LOCKED_DIRTY		= 1;
    public static final int GOV_LOCKED_DIRTY	= 2;
    public static final int GOV_UNLOCKED_DIRTY	= 3;

    // BR: Linked the sequence to the previous definitions
    private static final int[] validationSeq = {ECOLOGY, INDUSTRY, SHIP, DEFENSE, RESEARCH};
    private static final int[] spendingSeq   = {RESEARCH, SHIP, DEFENSE, INDUSTRY, ECOLOGY};
    private static final int[] refreshSeq    = {INDUSTRY, ECOLOGY, SHIP, DEFENSE, RESEARCH};
    private static final int[] govTagSeq     = {ECOLOGY, DEFENSE, SHIP, RESEARCH};
    private static final int[] govFinalSeq   = {DEFENSE, RESEARCH};
    static final int[] govBuildSeq   = {INDUSTRY, ECOLOGY}; // To promote balance
    static final int[] govBuildSeqW  = {ECOLOGY, INDUSTRY}; // To promote workers

    private static final float TECH_PLUNDER_PCT = 0.02f;
    private static final int TARGETED_DAMAGE_FOR_POPLOSS = 400;
    private static final int TARGETED_DAMAGE_FOR_FACTLOSS = 100;
    private static final int UNTARGETED_DAMAGE_FOR_POPLOSS = 200;
    private static final int UNTARGETED_DAMAGE_FOR_FACTLOSS = 50;
	private static boolean debug = false; // TO DO BR: Set to false;

    public enum Orders {
        NONE(""),
        SHIELD("TECH_ALLOCATE_SHIELD"),
        BASES("TECH_ALLOCATE_MISSILE_BASES"),
        FACTORIES("TECH_ALLOCATE_FACTORIES"),
        SOIL("TECH_ALLOCATE_ENRICH_SOIL"),
        ATMOSPHERE("TECH_ALLOCATE_ATMOSPHERE"),
        TERRAFORM("TECH_ALLOCATE_TERRAFORM"),
        POPULATION("TECH_ALLOCATE_POPULATION");

    	private final String label;
        Orders(String s)	{ label = s; }
        @Override public String toString()	{ return label; }
    }

    private Empire empire;
	public final Planet planet;	// BR: final... So can be public
    private Transport transport;

    private float population = 0;
    private float previousPopulation = 0;
    private int rebels = 0;
    private float captives = 0;
    private float reserveIncomeBC	= 0;
    private boolean rebellion = false;
    private boolean quarantined = false;
    private int fortressNum = 0;
    private final int[] allocation = new int[NUM_CATS];
    private final boolean[] locked = new boolean[NUM_CATS];
    private final EnumMap<Colony.Orders, Float> orders = new EnumMap<>(Orders.class);
    public ColonySpendingCategory[] spending;
    private ColonyBudget budget;	// player only

    private boolean underSiege = false;
    public  boolean keepEcoLockedToClean;
    private boolean transportAutoEco	= false;
    private boolean noGovAutoTransport	= false;
    private boolean govUrgeShield		= false;
    private boolean govUrgeBases		= false;
    private boolean govUrgePop			= false;
    private boolean govUrgeFactories	= false;
    private boolean govUrgeShips		= false;
    private boolean govUrgeBuildUp		= false;
    private boolean govUrgeResearch		= false;
    private boolean prioritizeShips		= false;
    private boolean prioritizeResearch	= false;
    private boolean governor = govOptions().isGovernorOnByDefault();
    private GovAutoFundTag govAutoFundTag;
    private boolean autoShips	= govOptions().isAutoShipsByDefault(); // Not yet implemented
    int govShipBuildSparePct	= 100 - govOptions().defaultShipTakePct();

    private boolean hasNewOrders = false;
    private transient int cleanupAllocation = 0;
    // Pending model work must survive a save before colony production runs.
    private boolean recalcSpendingForNewTaxRate;
    // Pending spending work crosses the production/assessment checkpoint boundary.
    public boolean reallocationRequired = false;
//	private transient PopulationData currentPopulation, upcomingPopulation;
	private transient ColonyPopulations colPopulations;
	private transient boolean isUpcomingPopulations;
	private ColonyPopulations colPopulations()	{
		if (colPopulations == null)
			colPopulations = new ColonyPopulations();
		return colPopulations;
	}
	PopData currentPopulations()	{ return colPopulations().current(); }
	PopData upcomingPopulations()	{ return colPopulations().upcoming(); }
	PopData getPopulations()		{ return colPopulations().getPopulation(isUpcomingPopulations); }
	void useDoTurnPopulations()		{ isUpcomingPopulations = false; }
	void useUpcomingPopulations()	{ isUpcomingPopulations = true; }

	public ProductionReport getProductionReport(boolean upcoming) {
		if (upcoming)
			return new UpcomingProductionReport(this);
		else
			return new CurrentProductionReport(this);
	}
	public ColonyBudget budget()	{	// player only
		if (budget == null)
			budget = new ColonyBudget();
		return budget;
	}
	public int     govShipBuildSparePct()		{ return govShipBuildSparePct; }
	public void    govShipBuildSparePct(int i)	{ govShipBuildSparePct = i; }
	public void    resetShipBuildSparePct()		{ govShipBuildSparePct = 100 - govOptions().defaultShipTakePct(); }
	public int     incrShipBuildSparePct(int i)	{
		govShipBuildSparePct += i;
		if (govShipBuildSparePct > 90)
			govShipBuildSparePct = 0;
		else if (govShipBuildSparePct < 0)
			govShipBuildSparePct = 90;
		return govShipBuildSparePct;
	}
    public boolean govUrgeShield()				{ return govUrgeShield; }
    public void    govUrgeShield(boolean b)		{ govUrgeShield = b; }
    public boolean govUrgeBases()				{ return govUrgeBases; }
    public void    govUrgeBases(boolean b)		{ govUrgeBases = b; }
    public boolean govUrgePop()					{ return govUrgePop; }
    public void    govUrgePop(boolean b)		{ govUrgePop = b; }
    public boolean govUrgeFactories()			{ return govUrgeFactories; }
    public void    govUrgeFactories(boolean b)	{ govUrgeFactories = b; }
    private void   govUrgeShips(boolean b)		{ govUrgeShips = b; }
    public boolean govUrgeBuildUp()				{ return govUrgeBuildUp; }
    public void    govUrgeBuildUp(boolean b)	{ govUrgeBuildUp = b; }
    private boolean govUrgeResearch()			{ return govUrgeResearch; }
    private void    govUrgeResearch(boolean b)	{ govUrgeResearch = b; }
    private GovAutoFundTag govAutoFundTag()		{
		if (govAutoFundTag == null)
			govAutoFundTag = new GovAutoFundTag();
		return govAutoFundTag;
	}
	public boolean govFundCanUseReserve()		{ return govAutoFundTag().canUseReserve; }
	public boolean govFundColony()				{ return govAutoFundTag().isFunded(); }
	public boolean hasFundColonyTag()			{ return isGovernor() && govAutoFundTag().isTagged(); }
	private boolean govFundColonyUpdated()		{ return govAutoFundTag().updateAndGetIsFunded(); }
	public boolean getFundFromReserve()			{ return govAutoFundTag().useReserve() && isGovernor(); }
	public int getFundingMandate()				{ return govAutoFundTag().fundingMandate(); }
	public boolean setFundingMandate(int i)		{ return govAutoFundTag().setFundingMandate(i); }
	public BufferedImage getCoinImage(int w)	{ return govAutoFundTag().getCoinImage(w); }
	public void govFundColony(MouseEvent e)		{ govAutoFundTag().toggle(e); }
	public List<Integer> allowedMandates()		{ return govAutoFundTag().allowedMandates(); }
	public int toggleMandate(List<Integer> allowedMandates)	{ return govAutoFundTag().toggleMandate(allowedMandates); }

    private boolean governorGotPlayerRequest()	{ return govOptions().isManageableGovernor(); }
    public boolean isObedientGovernor()			{ return govOptions().isManageableGovernor(); }
    public boolean noGovAutoTransport()			{ return noGovAutoTransport && governor; }
    public void    toggleGovAutoTransport()		{ noGovAutoTransport = !noGovAutoTransport; }
    public boolean transportAutoEco()			{ return transportAutoEco && !governor; }
    public void    transportAutoEco(boolean b)	{ transportAutoEco = b; }
    public boolean toggleTransportAutoEco()		{
    	transportAutoEco(!transportAutoEco());
    	return !governor;
    }
    public void    toggleRecalcSpending()		{ recalcSpendingForNewTaxRate = true; }
	public boolean underSiege()					{ return underSiege; }		// Enemy fleet in orbit
	public float rawReserveIncome()				{ return reserveIncomeBC; }
	public float reserveIncome()				{
		if (empire.isAIControlled())
			return reserveIncomeBC;
		return reserveIncomeBC + budget().budgetSubsidiesBC();
	}
	private void clearReserveIncome()			{	// abandoned, captured, destroyed
		reserveIncomeBC = 0;
		budget = null;
	}
	public void adjustReserveIncome(float bc)	{ reserveIncomeBC += bc; }	// (+) Make next turn decision / (-) next Turn.
    public boolean quarantined()               { return quarantined; }
    public void becomeQuarantined()            { quarantined = true; }
    public void clearQuarantine()              { quarantined = false; }
    public int fortressNum()                   { return fortressNum; }
	public String allocations()					{ return Arrays.toString(allocation); }
    public int allocation(int i)               { return allocation[i]; }
    public void allocation(int i, int val)     { allocation[i] = val; }
    public void addAllocation(int i, int val)  { allocation[i]+= val; }
    public int setAllocation(int i, int val) {
        // attempt to set allocation for category[i] to val
        // do not add more than allocationRemaining()
        // do not reduce current allocation
        int addMax = allocationRemaining();
        int addAmt = max(0, val-allocation(i));
        addAllocation(i,min(addMax, addAmt));
        if(i == ECOLOGY){
            keepEcoLockedToClean = false;
        }
        return addAmt;
    }
    public boolean locked(int i)               { return locked[i]; }
    public void locked(int i, boolean b)       { locked[i] = b; }
    public void toggleLock(int i)              { locked[i] = !locked[i]; }
    public boolean hasNewOrders()              { return hasNewOrders; }
    public void hasNewOrders(boolean b)        { hasNewOrders = b; }
    public float pct(int i)                    { return (float)allocation[i]/MAX_TICKS; }
    public void pct(int i, float d)            { allocation[i]=(int)Math.ceil(d*MAX_TICKS); }
    public void addPct(int i, float d)         { pct(i, pct(i)+d); }

    public boolean warning(int i)              { return category(i).warning(); }
    public boolean canAdjust(int i) {
        if (inRebellion() || locked(i))
            return false;
        else
            return true;
    }
    public float untargetedHitPoints()         { return UNTARGETED_DAMAGE_FOR_POPLOSS * population(); }
    public void clearAllRebellion() {
        rebels = 0;
        rebellion = false;
    }
    public float currentProductionCapacity() {
        // modnar: use direct production capacity formula
        // formula below is not accurate
        return production()/maxProduction();
        /*
        // returns a pct (0 to 1) representing the colony's current
        // production vs its maximum possible formula
        float pop = population();
        float maxPop = planet().maxSizeAfterSoilAtmoTform();
        float maxFactories = maxPop * industry().maxRobotControls();
        float factories = min(maxFactories, industry().factories(), industry().maxUseableFactories());

        float workerProd = empire.workerProductivity();
        float maxProd = maxFactories + (maxPop * workerProd);
        float currProd = factories + (pop*workerProd);
        return currProd/maxProd;
        */
    }
    public boolean creatingWaste()     {
        int needed = ecology().cleanupAllocationNeeded();
        int curr = ecology().allocation();
        return curr < needed;
    }
    private int cleanupAllocation()    {
        if (cleanupAllocation < 0)
            cleanupAllocation = ecology().cleanupAllocationNeeded();
        return cleanupAllocation;
    }
    @Override public String toString() { return "Colony: " + printString();  }

    public Colony(Empire c, Planet p)  {
        empire = c;
        planet = p;
        init();
    }
    private void init() {
        buildFortress();
		clearTransport();
		spending = new ColonySpendingCategory[] {
				new ColonyShipyard(this),
				new ColonyDefense(this),
				new ColonyIndustry(this),
				new ColonyEcology(this),
				new ColonyResearch(this) };

        setPopulation(2);
		if (empire().isHumanEmpire())
			shipyard().goToDefaultDesign();
		else
			shipyard().goToNextDesign();
        defense().updateMissileBase();
        defense().maxBases(empire().defaultMaxBases());
        cleanupAllocation = -1;

        // empires of orbiting fleets should see ownership change
        StarSystem sys = starSystem();
        List<ShipFleet> fleets = sys.orbitingFleetsNoMonster();
        for (ShipFleet fl: fleets) {
            Empire flEmp = fl.empire();
            if (flEmp != empire && flEmp.sv != null)
                flEmp.sv.refreshFullScan(sys.id);
        }
		if (empire().isHumanEmpire())
			setDefaultGovernor();
    }
    public boolean isBuildingShip() { return shipyard().design() instanceof ShipDesign; }
    private void buildFortress()    { fortressNum = empire.randomFortress(); }
    public boolean isAutopilot()    { return empire.isAIControlled(); }
    // MappedObject overrides
	@Override public float x()		{ return planet.system.x(); }
	@Override public float y()		{ return planet.system.y(); }
	public StarSystem starSystem()	{ return planet.system; }
    public Planet planet()          { return planet; }
    public Empire empire()          { return empire; }
	public int empireId()			{ return empire.id; }
    TechTree tech()                 { return empire.tech(); }
	public String name()			{ return planet.system.name(); }

    public ColonySpendingCategory category(int i) { return spending[i]; }
    public ColonyShipyard shipyard() { return (ColonyShipyard) spending[SHIP]; }
    public ColonyDefense defense()   { return (ColonyDefense) spending[DEFENSE]; }
    public ColonyIndustry industry() { return (ColonyIndustry) spending[INDUSTRY]; }
    public ColonyEcology ecology()   { return (ColonyEcology) spending[ECOLOGY]; }
    public ColonyResearch research() { return (ColonyResearch) spending[RESEARCH]; }

    public boolean hasStargate()         { return shipyard().hasStargate(); }
    public boolean hasStargate(Empire e) { return (empire == e) && hasStargate(); }
    public void removeStargate()         { shipyard().removeStargate(); }
	public float starGateTimeToComplete()	 { return shipyard().starGateTimeToComplete(); }
    public int totalAmountAllocated()     {
        int amt = 0;
        for (ColonySpendingCategory cat : spending)
            amt += cat.allocation();

        return amt;
    }
    public int allocationRemaining()      { return MAX_TICKS - totalAmountAllocated(); }
    public float totalPlanetaryResearch() {
    	float totalBC = totalPlanetaryResearchSpending();
        float totalRP = totalBC * research().researchBonus();
        return max(0, totalRP-research().projectRemainingBC());
    }
    public float totalPlanetaryResearchSpending() {
        float totalBC = research().totalSpending(); 
        if (empire.divertColonyExcessToResearch()) {
        	int id = 1;
            totalBC += shipyard().excessSpending()[id];
            totalBC += defense().excessSpending()[id];
            totalBC += industry().excessSpending()[id];
            totalBC += ecology().excessSpending()[id];
        }
        return totalBC;
    }
	public float totalPlanetaryExcessSpending(int id)	{	// To estimate tax revenue; Player only
		float totalBC = 0; 
		totalBC += shipyard().excessSpending()[id];
		totalBC += defense().excessSpending()[id];
		totalBC += industry().excessSpending()[id];
		totalBC += ecology().excessSpending()[id];
		return totalBC;
	}
    private String printString()          {
        return empire.sv.name(starSystem().id) + "-- pop:"
                + (float) Math.round(population() * 100) / 100 + " reb:"
                + (float) Math.round(rebels * 100) / 100 + " fac:"
                + (float) Math.round(industry().factories() * 100) / 100 + " was:"
                + (float) Math.round(ecology().waste() * 100) / 100 + " bas:"
                + (float) Math.round(defense().rawBases() * 100) / 100 + " shd:"
                + (float) Math.round(defense().shield() * 100) / 100;
    }
	public void takesGauntletRelicDamage()	{
		setPopulation(0.5f * population());
		if (inRebellion())
			rebels(rebels()/2);
	}
    public int displayPopulation()          { return population < 1 ? (int) Math.ceil(population) : (int) population; }
    public float population()               { return population; }
    public void setPopulation(float pop)    { population = pop; colPopulations = null; }
    public int rebels()                     { return rebels; }
    public void rebels(int i)               { rebels = i; }
    public int deltaPopulation()            { return (int) population - (int) previousPopulation - (int) inTransport(); }
    public boolean destroyed()              { return population <= 0; }
    public boolean inRebellion()            { return rebellion && (rebels > 0); }
    public float rebellionPct()             { return rebels / population(); }
    public boolean isUrged(int cat)			{ return cat==RESEARCH && govUrgeResearch(); }
	public boolean hasOrder(int cat)		{ // BR:
		switch (cat) {
			case DEFENSE:
				return orders.containsKey(Orders.SHIELD)
						|| orders.containsKey(Orders.BASES);
			case INDUSTRY:
				return orders.containsKey(Orders.FACTORIES);
			case ECOLOGY:
				return orders.containsKey(Orders.SOIL)
						|| orders.containsKey(Orders.ATMOSPHERE)
			    		|| orders.containsKey(Orders.TERRAFORM)
						|| orders.containsKey(Orders.POPULATION);
			case SHIP:
				return prioritizeShips();
			case RESEARCH:
				return prioritizeResearch();
			default:
				return false;
		}
	}
	private boolean isDeveloped(boolean shieldWithoutBases)	{ return options().isDeveloped(this, shieldWithoutBases); }
	public boolean isDeveloped()	{
		IGameOptions options = options();
        if (empire().isHumanEmpire())
            return options.isDeveloped(this, options.shieldAlones());
		return defense().isCompleted() && industry().isCompleted() && ecology().isCompleted();
	}
    float orderAmount(Colony.Orders order) {
        Colony.Orders priorityOrder = empire.priorityOrders();
        // amount for this order
        float amt = orders.containsKey(order) ? orders.get(order) : 0;
        // if empire has a priority and this is not it, return 0
        if (orders.containsKey(priorityOrder))
            return order == priorityOrder ? amt : 0;
        else
            return amt;
    }
    public void forcePct(int catNum, float d) {
        // occurs when new spending orders are applied
        allocation(catNum, (int) Math.ceil(d*MAX_TICKS));
        realignSpending(spending[catNum]);
        spending[catNum].removeSpendingOrders();
    }
    public void setCleanupPct(float d) {
        // occurs when ai is reseting eco for minimum cleanup
        allocation(ECOLOGY, (int) Math.ceil(d*MAX_TICKS));
        redistributeReducedEcoSpending();
    }
    public boolean increment(int catNum, int amt) {
        if (!canAdjust(catNum))
            return false;

        int newValue = allocation(catNum)+amt;
        if ((newValue < 0) || (newValue > MAX_TICKS))
            return false;

        if (catNum == ECOLOGY)
            keepEcoLockedToClean = false;

        allocation(catNum, newValue);
        realignSpending(spending[catNum]);
        spending[catNum].removeSpendingOrders();
        return true;
    }
    private boolean smoothIncrement(int catNum, int amt, float income) {
        if (!canAdjust(catNum))
            return false;

        int newValue = allocation(catNum)+amt;
        if ((newValue < 0) || (newValue > MAX_TICKS))
            return false;

        if (catNum == ECOLOGY)
            keepEcoLockedToClean = false;

        allocation(catNum, newValue);
        redistributeSpending(catNum, -amt, allocation(SHIP) > 0, true, income);
        return true;
    }
	public boolean showShipyardProject()	{
		ColonyShipyard sh = shipyard();
		if (sh.allocation() <= 0)
			return false;
		if (GameSession.performingTurn())
			return !sh.stargateCompleted() && !sh.shipLimitReached();
		return true;
	}
	public String shipyardProject()	{
		ColonyShipyard sh = shipyard();
		if (sh.allocation() > 0) {
			int limit = sh.buildLimit();
			if (limit == 0 || sh.buildingStargate())
				return sh.design().name();
			else
				return str(limit)+" "+sh.design().name();
		}
		return "";
	}
    public void clearSpending() {
        allocation(SHIP, 0);
        allocation(DEFENSE, 0);
        allocation(INDUSTRY, 0);
        allocation(ECOLOGY, 0);
        allocation(RESEARCH, 0);
    }
    public void clearUnlockedSpending() {
        if (!locked(SHIP))
            allocation(SHIP, 0);
        if (!locked(DEFENSE))
            allocation(DEFENSE, 0);
        if (!locked(INDUSTRY))
            allocation(INDUSTRY, 0);
        if (!locked(ECOLOGY))
            allocation(ECOLOGY, 0);
        if (!locked(RESEARCH))
            allocation(RESEARCH, 0);
    }
    public void addColonyOrder(Colony.Orders order, float amt) {
        if (amt == 0)
            return;
		if (planet.isEnvironmentHostile() && order == Orders.SOIL)
            return;
		if (!planet.isEnvironmentHostile() && order == Orders.ATMOSPHERE)
            return;
        if (starSystem().inNebula() && order == Orders.SHIELD)
            return;

        float existingAmt = orders.containsKey(order) ? orders.get(order) : 0;

        if (amt <= existingAmt)
            return;

        hasNewOrders = true;
        orders.put(order, amt);
        reallocationRequired = true;
    }
    void removeColonyOrder(Colony.Orders order) {
        if (orders.containsKey(order)) {
            orders.remove(order);
            reallocationRequired = true;
        }
    }
    private void forceOrder(int cat)	{ // BR:
    	switch (cat) {
	    	case DEFENSE:
	   			addColonyOrder(Orders.SHIELD, 1);
	   			addColonyOrder(Orders.BASES, 1);
	    		return;
	    	case INDUSTRY:
	   			addColonyOrder(Orders.FACTORIES, 1);
	    		return;
	    	case ECOLOGY:
	   			addColonyOrder(Orders.POPULATION, 1);
	   			keepEcoLockedToClean = false;
	    		return;
	    	case SHIP:
	    		prioritizeShips(true);
	    		return;
	    	case RESEARCH:
	    		prioritizeResearch(true);
	    		return;
			default:
    	}
    }
    public void removeOrder(int cat)	{ // BR:
    	switch (cat) {
	    	case DEFENSE:
	   			removeColonyOrder(Orders.BASES);
	   			removeColonyOrder(Orders.SHIELD);
	    		return;
	    	case INDUSTRY:
	   			removeColonyOrder(Orders.FACTORIES);
	    		return;
	    	case ECOLOGY:
	   			removeColonyOrder(Orders.ATMOSPHERE);
	   			removeColonyOrder(Orders.SOIL);
	   			removeColonyOrder(Orders.TERRAFORM);
	   			removeColonyOrder(Orders.POPULATION);
	   			keepEcoLockedToClean = true;
	    		return;
	    	case SHIP:
	    		prioritizeShips(false);
	    		return;
	    	case RESEARCH:
	    		prioritizeResearch(false);
	    		govUrgeResearch(false);
	    		return;
			default:
		}
    }
	public void toggleOrder(int cat)	{ // BR:
		switch (cat) {
			case RESEARCH:
				if (prioritizeResearch()) {
					prioritizeResearch(false);
					govUrgeResearch(true);
				}
				else if (govUrgeResearch())
					govUrgeResearch(false);
				else
					prioritizeResearch(true);
				return;
			default:
				if (hasOrder(cat))
					removeOrder(cat);
				else
					forceOrder(cat);
		}
	}
	public void smoothMaxSlider(int category, float income) {
		if(locked(category))
			return;
		verifiedSmoothMaxSlider(category, null, true, income);
	}
	public void verifiedSmoothMaxSlider(int category, MouseEvent e, boolean v2, float income) {
    	int prevTech = allocation(RESEARCH);
        checkEcoAtClean(); // BR: to avoid wrong setting if not clean!
//        int allocationNeeded = category(category).smartAllocationNeeded(e);
        int allocationNeeded;
        if (category == SHIP && shipyard().buildLimit() == 0 && !shipyard().buildingStargate())
        	allocationNeeded = MAX_TICKS;
        else
        	allocationNeeded = category(category).smartAllocationNeeded(e, income);
        int prevAllocation = allocation(category);
        boolean decr = allocationNeeded < prevAllocation;
        int incr = decr ? -1 : 1;
        int lim = (allocationNeeded - prevAllocation) * incr;
        for (int i=0; i<lim; i++) {
        	if (v2 && decr) {
        		if(!smoothIncrement(category, incr, income))
            		break;
        	}
    		else if(!increment(category, incr))
	        	break;
        }
        if(category != ECOLOGY)
        	checkEcoAtClean();
        if (category != RESEARCH ) {
        	int deltaTech = allocation(RESEARCH) - prevTech;
        	if (deltaTech > 0) { // Smart distribution of the decremented spending
        		allocation(RESEARCH, prevTech);
        		redistributeSpending(category, allocation(SHIP) > 0, v2, income);
        	}
        }
    }
    // modnar: add challengeMode option from UserPreferences to give AI more initial resources
	private boolean challengeMode = options().selectedChallengeMode();

	public void setHomeworldValues() {
        Empire emp = empire();
        ShipDesignLab lab = emp.shipLab();
        ShipDesign scout = lab.scoutDesign();
        ShipDesign colony = lab.colonyDesign();

		if (emp.isHumanEmpire())
			setDefaultGovernor();
		// modnar: normal resources for player or non-challengeMode
		if (emp.isHumanEmpire() || !challengeMode) {
	        setPopulation(50);
	        previousPopulation = population();
	        industry().factories(30);
	        industry().previousFactories(30);

	        galaxy().ships.buildShips(emp.id, starSystem().id, scout.id(), 2);
	        galaxy().ships.buildShips(emp.id, starSystem().id, colony.id(), 1);
	        lab.recordConstruction(scout, 2);
	        lab.recordConstruction(colony, 1);
		}
		// modnar: add extra starting resources, if challengeMode and AI
		// double initial ships, increase pop/factories to approximately double initial production
		if (!emp.isHumanEmpire() && challengeMode) {
	        setPopulation(80);
	        previousPopulation = population();
	        industry().factories(80);
	        industry().previousFactories(80);
	
	        galaxy().ships.buildShips(emp.id, starSystem().id, scout.id(), 4);
	        galaxy().ships.buildShips(emp.id, starSystem().id, colony.id(), 2);
	        lab.recordConstruction(scout, 4);
	        lab.recordConstruction(colony, 2);
		}
	}

    // modnar: add option to start game with additional colonies
    public void setCompanionWorldValues() {
        Empire emp = empire();

		if (emp.isHumanEmpire())
			setDefaultGovernor();
		// modnar: normal resources for player or non-challengeMode
		if (emp.isHumanEmpire() || !challengeMode) {
	        setPopulation(30);
	        previousPopulation = population();
	        industry().factories(20);
	        industry().previousFactories(20);
		}
		// modnar: add extra starting resources, if challengeMode and AI
		// increase pop/factories to approximately double initial production
		if (!emp.isHumanEmpire() && challengeMode) {
	        setPopulation(50);
	        previousPopulation = population();
	        industry().factories(50);
	        industry().previousFactories(50);
		}
    }

    public void spreadRebellion() {
        inciteRebels(0.50f, "GNN_PLAYER_REBELLION_SPREAD");
    }
    public int inciteRebels(float pct, String messageKey) {
        // always guaranteed to incite at least 1 pop
        int newRebels = max(1, (int) Math.ceil(pct * population()));
        rebels = (int) min(population(), rebels + newRebels);

        if (rebels >= population() / 2)
            rebel(messageKey);
        return newRebels;
    }
    private void rebel(String messageKey) {
        if (inRebellion())
            return;
        StarSystem sys = starSystem();
        rebellion = true;
        sys.addEvent(new SystemRandomEvent("SYSEVENT_REBELLION"));
        empire.setRecalcDistances();
        if (empire.inRevolt()) {
            empire.overthrowLeader();
            return;
        }
        if (session().controllerRegistry() != null)
            return;
        Empire pl = player();
        String message = null;
        if (empire == pl) {
            message = text(messageKey, sys.name(), rebels);
            message = empire.replaceTokens(message, "rebelling");
            galaxy().giveAdvice("MAIN_ADVISOR_REBELLION", sys.name());
            GNNNotification.notifyRebellion(message, true);
        }
        else if (empire.hasContact(pl) && pl.sv.isScouted(sys.id)) {
            message = text("GNN_ALIEN_REBELLION", pl.sv.name(sys.id), rebels);
            message = empire.replaceTokens(message, "rebelling");
            GNNNotification.notifyRebellion(message, false);
        }
		colPopulations = null;
    }

    public void validate() {
        int maxTicks = ColonySpendingCategory.MAX_TICKS;

        // bounds all allocations from 0 to max_ticks (in case negative values in save)
        // do them in spending sequence order to ensure ECO spending doesn't get shorted
        for (int i=0;i<allocation.length;i++) {
            int index = validationSeq[i];
            allocation[index] = min(maxTicks, max(0,allocation[index]));
            maxTicks -= allocation[index];
        }
    }
    public void validateOnLoad() {
        if (population < 0)
            previousPopulation = population = 1;
        if (planet.waste() > planet.maxWaste()) {
            planet.resetWaste();
            planet.addWaste(planet.maxWaste());
        }
        cleanupAllocation = -1;
    }
	public void setPreviousPopulation()	{ previousPopulation = population; }

	// #============================================================
	// Advance Turn Methods following the game Session process
	// LAUNCH
	// gal.preNextTurn() --> Launch Transports
    public void launchTransports() {
        if (transport().isActive()) {
			useDoTurnPopulations();
            transport().launch();
            if (transport().size() >= (int)population()) {
                abandon();
                return;
            }
            setPopulation(population() - transport().size());
            transport = new Transport(starSystem());
            if (empire.isPlayerControlled())
                starSystem().transportSprite().launch();
        }
    }
	// MOVEMENT
	// StarSystem --> Resolve friendly transport -> Land
    public void acceptTransport(Transport t) {
		useDoTurnPopulations();
        if (!t.empire().canColonize(starSystem())) {
            // no appropriate alert message for this transport loss. This is an edge case anyway
            // as it occurs only when the destination system has been rendered inhabitable by a
            // random event while the transport was in transit
            t.size(0);
            return;
        }
        // Xilmi: when landing on our own planet we also can be shot down by orbiting enemies
		int lost = t.takeDamagefromOrbitingEnemies();
        if (lost > 0) {
            log(concat(str(t.launchSize()), " ", t.empire().raceName(), " transports perished at ", name()));
            if (t.empire().isPlayerControlled()) 
                TransportsKilledAlert.create(t.empire(), empire(), starSystem(), lost);
            else if (empire().isPlayerControlled()) 
                InvadersKilledAlert.create(t.empire(), starSystem(), lost);
            if(t.size() == 0)
                return;
        }
        setPopulation(min(planet.currentSize(), (population() + t.size())));
        log("Accepting ", str(t.size()), " transports at: ", starSystem().name(), ". New pop:", fmt(population(), 2));
        t.size(0);
    }

    public void nextTurn() {
		useDoTurnPopulations();
        log("Colony: ", empire.sv.name(starSystem().id),  ": NextTurn [" , shipyard().design().name() , "|" ,str(shipyard().allocation()) , "-"
                    , str(defense().allocation()) , "-" , str(industry().allocation()) , "-" , str(ecology().allocation()) , "-"
                    , str(research().allocation()) , "]");

		PopData popData = currentPopulations();
        keepEcoLockedToClean = empire().isPlayerControlled() && (allocation[ECOLOGY] <= cleanupAllocation());
 
        reallocationRequired = false;
        ensureProperSpendingRates();
        validateOnLoad();

        // if rebelling, nothing happens (only enough prod assumed to clean new
        // waste and maintain existing structures)
        if (inRebellion())
            return;

        // after turn is over, we may need to reset ECO spending to adjust for cleanup
        // make sure that the colony's expenses aren't too high
        empire().governorAI().lowerExpenses(this);

        // if colony is still in the hole, give it up
        float totalProd = totalProductionIncome();
        float reserveIncome = maxReserveIncome();

        if ((totalProd <= 0) && (reserveIncome <= 0))
            return;

		// BR: Add the real waste now, before the robotic level could change 
		// add new waste created from this turn & clean it up
		float newWaste = newWaste();
		planet.addWaste(newWaste);

        float usedReserve = maxReserveIncome();

        shipyard().nextTurn(totalProd, reserveIncome);
        defense().nextTurn(totalProd, reserveIncome);
        industry().nextTurn(totalProd, reserveIncome);
        ecology().nextTurn(totalProd, reserveIncome);
        research().nextTurn(totalProd, reserveIncome);

        // COMMIT CONTRIBUTIONS
        defense().commitTurn();
        industry().commitTurn();
        ecology().commitTurn();
        research().commitTurn();

		planet.removeExcessWaste();
        adjustReserveIncome(-usedReserve);

        if ((shipyard().allocation() < 0) || (defense().allocation() < 0) || (industry().allocation() < 0)
            || (ecology().allocation() < 0) || (research().allocation() < 0)) {
            err("ERROR: bad allocation for " + starSystem().name() + " ship:" + shipyard().allocation() + " def:"
                    + defense().allocation() + " ind:" + industry().allocation() + " eco:" + ecology().allocation()
                    + " res:" + research().allocation());
            throw new RuntimeException("ERROR: bad allocation for " + starSystem().name() + " ship:"
                    + shipyard().allocation() + " def:" + defense().allocation() + " ind:" + industry().allocation()
                    + " eco:" + ecology().allocation() + " res:" + research().allocation());
        }
    }
    public void assessTurn() {
		useDoTurnPopulations();
        underSiege = orbitingEnemyShips();
        shipyard().assessTurn();
        defense().assessTurn();
        industry().assessTurn();
        ecology().assessTurn();
        research().assessTurn();
        checkEcoAtClean();

        if (reallocationRequired)
            empire().governorAI().setColonyAllocations(this);
    }
	// -#-
    void addFollowUpSpendingOrder(float orderAmt) {
        if (orderAmt <= 0)
            return;

        // a spending order has completed, ripple it down to the next priority
        // so the colony progresses to completion
        ColonyEcology eco = ecology();
        ColonyIndustry ind = industry();
        ColonyDefense def = defense();
        if (!eco.terraformCompleted()) 
            addColonyOrder(Colony.Orders.TERRAFORM, orderAmt);
        else if (!ind.isCompleted())
            addColonyOrder(Colony.Orders.FACTORIES, orderAmt);
        else if (!eco.populationGrowthCompleted())
            addColonyOrder(Colony.Orders.POPULATION, orderAmt);
        else if (!def.shieldAtMaxLevel())
            addColonyOrder(Colony.Orders.SHIELD, orderAmt);
        else if (!def.missileBasesCompleted())
            addColonyOrder(Colony.Orders.BASES, orderAmt/5);
    }
    public int[] needCleaning()	{
        int[] needCleaning = new int[DIRTY_TYPES_NUM];
        if (allocation[ECOLOGY] < ecology().cleanupAllocationNeeded()) {
        	if (isGovernor())
        		if (locked[ECOLOGY])
            		needCleaning[GOV_LOCKED_DIRTY] = 1;
            	else
            		needCleaning[GOV_UNLOCKED_DIRTY] = 1;
        	else if (locked[ECOLOGY])
        		needCleaning[LOCKED_DIRTY] = 1;
        	else
        		needCleaning[UNLOCKED_DIRTY] = 1;
        }
        return needCleaning;
    }
    private void forceClean() {
    	boolean oldState = locked[ECOLOGY];
    	locked(ECOLOGY, false);
		checkEcoAtClean();
		locked(ECOLOGY, oldState);
    }
    public void checkEcoAtClean(MouseEvent e) {
    	if (e.isControlDown()) { // All clean
    		forceClean();
    		return;
    	}
    	else if (e.isShiftDown()) { // Specific clean
        	if (isGovernor()) {
        		if (locked[ECOLOGY] && SwingUtilities.isLeftMouseButton(e))
        			forceClean();
   				return;
        	}
        	else {
        		if (locked[ECOLOGY]) {
        			if (SwingUtilities.isRightMouseButton(e))
        				forceClean();
        			return;
        		}
        		else if (SwingUtilities.isMiddleMouseButton(e))
        			checkEcoAtClean();
    			return;
        	}
    	}
    	else { // Large Clean
    		if (isGovernor()) {
        		if (locked[ECOLOGY] &&
        				(SwingUtilities.isLeftMouseButton(e) || SwingUtilities.isRightMouseButton(e)))
        			forceClean();
   				return;
        	}
    		else {
    			if (locked[ECOLOGY]) {
        			if (SwingUtilities.isRightMouseButton(e))
        				forceClean();
        			return;
        		}
        		else
        			checkEcoAtClean();
    			return;
    		}
    	}
    }
    public void checkEcoAtClean() {
        recalcSpendingForNewTaxRate = false;
        if (locked[ECOLOGY]) 
            return;

        int cleanAlloc = ecology().cleanupAllocationNeeded();
        if (allocation[ECOLOGY] == cleanAlloc)
            return;
        
        // always ensure we are at least at clean
        if (allocation[ECOLOGY] < cleanAlloc) {
            allocation[ECOLOGY] = cleanupAllocation = cleanAlloc;
            redistributeReducedEcoSpending();
            return;
        }

        // if we are over clean but the colony started its turn at clean
        // then lower
        if ((allocation[ECOLOGY] > cleanAlloc) && keepEcoLockedToClean) {
            allocation[ECOLOGY] = cleanupAllocation = cleanAlloc;
            redistributeReducedEcoSpending();
        }
    }
    public void checkEcoAtTerraform() {
        recalcSpendingForNewTaxRate = false;
        if (locked[ECOLOGY]) 
            return;
        int terraformAlloc = ecology().terraformAllocationNeeded();
        if (allocation[ECOLOGY] == terraformAlloc)
            return;
        allocation[ECOLOGY] = cleanupAllocation = terraformAlloc;
        redistributeReducedEcoSpending();
    }
    public void lowerECOToCleanIfEcoComplete() {
        // this will NOT adjust ECO spending if it is locked
        // or manually set to level lower than clean
        if (locked[ECOLOGY])
            return;

        int cleanAlloc = ecology().cleanupAllocationNeeded();
        if (allocation[ECOLOGY] < cleanAlloc)
            return;

        // if ECO spending is complete, just lower ECO to clean
        // and auto-realign the other categories
//        if (ecology().isCompleted()) {
        if (ecology().isTerraformed()) { // BR: 
            if (allocation[ECOLOGY] != cleanAlloc) {
                allocation(ECOLOGY, cleanAlloc);
                realignSpending(ecology());
            }
            return;
        }

        // if ECO is not complete, then if it exceeds
        // maxAlloc, then lower it to that and realign
        int maxAlloc = ecology().maxAllocationNeeded();
        if (allocation[ECOLOGY] > maxAlloc) {
                allocation(ECOLOGY, maxAlloc);
                realignSpending(ecology());
        }
    }
    public boolean canLowerMaintenance() { return transporting(); }

    public void lowerMaintenance() {
        if (transporting()) {
            int maxSize = maxTransportsAllowed();
            if (inTransport() > maxSize) {
                // log("reducing transport levels from ", planet.name(), " to ",
                // str(transport().originalSize), " to avoid income loss");
                transport().size(maxSize);
                transport().launchSize(maxSize);
            } else {
                // log("canceling transports from ", planet.name(), " to
                // avoid income loss");
                clearTransport();
            }
        }
    }
    public void redistributeReducedEcoSpending() {
        int maxAllocation = ColonySpendingCategory.MAX_TICKS;
        // determine how much categories are over/under spent
        int spendingTotal = 0;
        for (int i = 0; i < NUM_CATS; i++) {
        	spendingTotal += spending[i].allocation();
        }

        int adj = maxAllocation - spendingTotal;
        if (adj == 0)
            return;

        // if we are building ships and doing no research, then assume this is a shipbuilding
        // colony and put the rest of the excess in shipbuilding. Good catch, Xilmi
        if (!locked(SHIP) && (spending[SHIP].allocation() > 0) && (spending[RESEARCH].allocation() == 0) && shipyard().buildLimit() == 0)
            adj -= spending[SHIP].adjustValue(adj);
        
        // funnel excess to industry if it's not completed
        if (!industry().isCompleted() && adj > 0)
            adj -= spending[INDUSTRY].adjustValue(min(industry().maxAllocationNeeded() - industry().allocation(), adj));

        if (adj == 0)
            return;
        // put whatever is left or take whatever is missing according to the spending-sequence
        for (int i = 0; i < NUM_CATS; i++) {
            ColonySpendingCategory currCat = spending[spendingSeq[i]];
            if ((spendingSeq[i] != ECOLOGY) && !locked(spendingSeq[i]))
                adj -= currCat.adjustValue(adj);
        }
        if (adj == 0)
            return;
        // All other sliders are locked! Put back to eco!
        spending[ECOLOGY].adjustValue(adj);
    }
    private void realignSpending(ColonySpendingCategory cat) {
        int maxAllocation = ColonySpendingCategory.MAX_TICKS;
        // determine how much categories are over/under spent
        int spendingTotal = 0;
        for (int i = 0; i < NUM_CATS; i++)
            spendingTotal += spending[i].allocation();

        int adj = maxAllocation - spendingTotal;

        for (int i = 0; i < NUM_CATS; i++) {
            ColonySpendingCategory currCat = spending[spendingSeq[i]];
            if ((currCat != cat) && !locked(spendingSeq[i]))
                adj -= currCat.adjustValue(adj);
        }

        // if any adj remaining, send back to original cat
        // this is always player-driver, so remove spending orders
        if (adj != 0) {
            cat.adjustValue(adj);
            cat.removeSpendingOrders();
        }
    }
    // BR: For spending panel UI
    private int smoothAdjust(int cat, int adj, boolean prioritized, boolean hadShipSpending, float targetPopPct, float income) {
    	ColonySpendingCategory currCat = spending[cat];
    	int currentAllocation = currCat.allocation();
    	int allocationNeeded  = currCat.refreshAllocationNeeded(prioritized, hadShipSpending, targetPopPct, income);
    	int increment = allocationNeeded - currentAllocation;
    	increment = bounds(0, increment, adj);
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
    public void redistributeSpending(int cat, boolean hadShipSpending, boolean v2, float income) {
    	redistributeSpending(cat, hadShipSpending, v2, false, 1.0f, income);
    }
    private void redistributeSpending(int cat, boolean hadShipSpending, boolean v2,
			boolean ignoreOrders, float targetPopPct, float income) {
        int maxAllocation = ColonySpendingCategory.MAX_TICKS;
        // determine how much categories are over/under spent
        int spendingTotal = 0;
        for (int i = 0; i < NUM_CATS; i++)
            spendingTotal += spending[i].allocation();
        int adj = maxAllocation - spendingTotal;
        if (adj==0)
    		return;
        for (int i=0; i<adj; i++) {
        	redistributeSpending(cat, 1, hadShipSpending, v2, ignoreOrders, targetPopPct, income);
        }
    }
    private void redistributeSpending(int category, int adj, boolean hadShipSpending, boolean v2, float income) {
    	redistributeSpending(category, adj, hadShipSpending, v2, false, 1.0f, income);
    }
    private void redistributeSpending(int category, int adj, boolean hadShipSpending,
    		boolean v2, boolean ignoreOrders, float targetPopPct, float income) {
        if (adj==0)
    		return;

        // If a fixed number of ship is requested, then do it
        if (!locked(SHIP) && shipyard().buildLimit() > 0) {
        	adj -= smoothAdjust(SHIP, adj, false, hadShipSpending, targetPopPct, income);
        	if (adj==0)
        		return;
        }
        // Look for orders
        if(!ignoreOrders)
	        for (int i : refreshSeq) {
	            if ((i != category) && !locked(i) && hasOrder(i)) {
	            	adj -= smoothAdjust(i, adj, true, hadShipSpending, targetPopPct, income);
	            	if (adj==0)
	            		return;
	            }
	        }
        // If we where building ships then continue
        if (!locked(SHIP) && hadShipSpending) {
        	adj -= smoothAdjust(SHIP, adj, false, hadShipSpending, targetPopPct, income);
        	if (adj==0)
        		return;
        }
        if (!v2) {
            // funnel excess to industry if it's not completed
            if (category != INDUSTRY && !locked(INDUSTRY) && !industry().isCompleted()) {
            	adj -= smoothAdjust(INDUSTRY, adj, true, hadShipSpending, targetPopPct, income);
	        	if (adj==0)
	        		return;
            }
        }
        // distribute the remaining
        for (int i : refreshSeq) {
            if ((i != category) && !locked(i)) {
            	adj -= smoothAdjust(i, adj, false, hadShipSpending, targetPopPct, income);
            	if (adj==0)
            		return;
            }
        }
        // if any adj remaining, send back to original cat
        // this is always player-driver, so remove spending orders
        if (adj != 0)
            if (category > 0) {
	        	ColonySpendingCategory cat = category(category);
	            cat.adjustValue(adj);
	            //cat.removeSpendingOrders();
	        }
            else
            	redistributeReducedEcoSpending();
    }
    public float transportPriority() {
        float pr;
        if (inRebellion())
            pr = planet.currentSize() + rebels;
        else
            pr = (planet.currentSize() - expectedPopulationLongTerm()) / expectedPopPct();

        pr *= planet.productionAdj();
        if (planet.isOrionArtifact())
            pr *= 3;
        else if (planet.isArtifact())
            pr *= 2; // float for artifacts, triple for super-artifacts

        return pr;
    }
    private boolean orbitingEnemyShips() {
        List<ShipFleet> fleets = starSystem().orbitingFleets();
        for (ShipFleet fleet : fleets) {
            if (fleet.isArmed() && empire.atWarWith(fleet.empId()))
                return true;
        }
        return false;
    }
    public boolean hasInterdiction()  { return tech().subspaceInterdiction();  }
    public boolean isHomeworld()      { return ((empire != null) && (empire.homeSysId() == starSystem().id)); }
    public boolean isCapital()        { return ((empire != null) && (empire.capitalSysId() == starSystem().id)); }
//    public float workingPopulation() { return population() - inTransport(); }
	public float workingPopulation()	{ return currentPopulations().workingPopulation(); }
	float usedFactories()			{ return usedFactories(workingPopulation()); }
	int usedFactories(float prod)	{ return (int) min(industry().factories(), prod * industry().effectiveRobotControls()); }
	public float totalIncomeForecast()	{ // total Income After Next Turn Transports
		final float nextTurnProd = productionForecast();
		final float nextTurnRsv = min(nextTurnProd, reserveIncome());
		return nextTurnProd + nextTurnRsv;
	}
	/**
	 * Only incoming and outgoing transport
	 * Local growth not included
	 */
	private float workingPopulationForecast()	{
		float pop = population() - inTransport() + incomingTransportsNextTurn(false);
		pop = min(pop, planet.currentSize());
		return pop;
	}
	float productionForecast()	{
		if (inRebellion())
			return 0.0f;

		// modnar: add dynamic difficulty option, change AI colony production
		float dynaMod = 1.0f;
		boolean isPlayer = empire.isHumanEmpire();
		IGameOptions opts = options();
		if (!isPlayer && opts.selectedDynamicDifficulty() && !(galaxy().currentTurn() < 4))
			dynaMod = empire.dynaMod();

		float mod = isPlayer ? 1.0f : (opts.aiProductionModifier()*dynaMod);

		// Currently, this assumes that all incoming transports will not be shot down.
		float workingPop = workingPopulationForecast();
		float workerProd = workingPop * empire.workerProductivity();
		float usedFactories = (int) min(industry().factories(), workingPop * industry().effectiveRobotControls());
		float factoryOutput = mod*(workerProd + usedFactories);
		return factoryOutput;
	}
	float wasteForecast()	{ return newWaste(workingPopulationForecast()); } // TODO BR: NEW
    public float production() {
        if (inRebellion())
            return 0.0f;

        // modnar: add dynamic difficulty option, change AI colony production
        float dynaMod = 1.0f;
		boolean isPlayer = empire.isHumanEmpire();
		IGameOptions opts = options();
		if (!isPlayer && opts.selectedDynamicDifficulty() && !(galaxy().currentTurn() < 5))
			dynaMod = empire.dynaMod();

		float mod = isPlayer ? 1.0f : (opts.aiProductionModifier()*dynaMod);

        float workerProd = workingPopulation() * empire.workerProductivity();
		return mod * (workerProd + usedFactories());
    }
    // modnar: add dynamic difficulty option, change AI colony production
    // create unscaled production, nonDynaProd, to avoid infinite recursion
    public float nonDynaProd() {
        if (inRebellion())
            return 0.0f;
        float mod = empire().isHumanEmpire() ? 1.0f : options().aiProductionModifier();
        float workerProd = workingPopulation() * empire.workerProductivity();
		return mod * (workerProd + usedFactories());
    }
    public float maxProduction() {
		float workerProd = planet.maxSize() * empire.workerProductivity();
        return workerProd + industry().maxFactories();
    }
    public float maxReserveUseable(){ return production(); }
    float maxReserveIncome()		{ return min(reserveIncome(), maxReserveUseable()); }
    public float maxReserveNeeded()	{ return max(0, maxReserveUseable() - reserveIncome()); }
    public boolean embargoed()		{ return underSiege() || starSystem().piracy() || quarantined(); }
    private float actualTradeIncome() {
        if (embargoed())
            return 0;
        else
            return production() * empire.tradeIncomePerBC();
    }
    public float totalIncome()	{ return max(0.1f, totalProductionIncome() + maxReserveIncome()); }
	private boolean subjectToTaxes()	{
		if (embargoed() || inRebellion() || reserveIncome() > 1 || isGrowing())
			return false;
		if (empire.empireTaxOnlyDeveloped())
			return !((planet.isArtifact() && !planet.isHighResource()) || planet.isLowResource()) && isDeveloped();
		// Taxes non developed and developed Artifacts
		if (planet.isArtifact() && !planet.isHighResource())
			return isDeveloped();
		return true;
	}
    private float colonyTaxPct() { // not in %
        // we are taxed at the empire rate if the empire is taxing all colonies, or we are finished developing
        int empireTaxPct = empire.empireTaxLevel();
        // let's avoid unnecessary calls to isDeveloped()
        if (empireTaxPct > 0 && subjectToTaxes())
            return empireTaxPct * 0.01f;
        return 0f;
    }
	public float colonyTaxes(int empireTaxPct)	{
		// let's avoid unnecessary calls to isDeveloped() and production()
		if (empireTaxPct == 0 || !subjectToTaxes())
			return 0f;
		// we are taxed at the empire rate if the empire is taxing all colonies, or we are finished developing
		return 0.01f * production() * empireTaxPct;
	}
    private void ensureProperSpendingRates() {
        if (recalcSpendingForNewTaxRate) 
        {
            checkEcoAtClean();
        }
    }
    public float totalProductionIncome() {
        if (inRebellion())
            return 0.1f;

        ensureProperSpendingRates();

        float prod = production();
        float reserveCost = prod * colonyTaxPct();
        float securityCost = prod * empire.totalSecurityCostPct();
        float shipCost = prod * empire.shipMaintCostPerBC();
        float stargateCost = prod * empire.stargateCostPerBC();
        float tradeIncome = actualTradeIncome();
        float defenseCost = prod * empire.missileBaseCostPerBC();

		return max(0, prod - reserveCost - securityCost - defenseCost + tradeIncome - shipCost - stargateCost);
    }
    public float expectedPopulationLongTerm() {
        return workingPopulation() + normalPopGrowth() + incomingTransports();
    }
    // GameSession.nextTurnProcess() processes transports before normal population growth.
	private int incomingTransports()	{ return planet.system.friendlyPopApproachingLongTerm(); }
    public float populationPct()	{ return (population() / planet.currentSize()); }
    private float expectedPopPct()	{ return (expectedPopulationLongTerm() / planet.currentSize()); }
	public int calcPopNeeded(float desiredPct, boolean excludeUnderSiege)	{ // TODO BR: Add option for local exclusion
		if (excludeUnderSiege && underSiege())
			return 0;
        return (int) ((planet.currentSize() * desiredPct) - expectedPopulationLongTerm());
    }
	float newWaste(float workingPop)	{
		float mod = empire().isHumanEmpire() ? 1.0f : options().aiWasteModifier();
		return max(0, usedFactories(workingPop) * tech().factoryWasteMod() * mod);
	}
	float newWaste()	{ return newWaste(workingPopulation()); }
    private float wastePerFactory()	{
        float mod = empire().isHumanEmpire() ? 1.0f : options().aiWasteModifier();
        return max(0, tech().factoryWasteMod() * mod);
    }
    public float factoryNetProductivity()	{
    	if (empire.ignoresPlanetEnvironment())
            return 1;
    	return 1 - wastePerFactory() / tech().wasteElimination();
    }
	public float wasteCleanupCost(float workingPop)	{
		if (empire.ignoresPlanetEnvironment())
			return 0;
		return (min(planet.maxWaste(), planet.waste()) + newWaste(workingPop)) / tech().wasteElimination();
	}
    public float wasteCleanupCost() {
        if (empire.ignoresPlanetEnvironment())
            return 0;

        return (min(planet.maxWaste(), planet.waste()) + newWaste()) / tech().wasteElimination();
    }
    public float minimumCleanupCost() {
        return min(wasteCleanupCost(), totalIncome());
    }
    public void ensureMinimumCleanup() {
        float pct = wasteCleanupCost()/totalIncome();
        if (ecology().pct() < pct)
            forcePct(ECOLOGY, pct);
    }
    // BR: ultimate max size, used by system panel.
    // may probably be used instead of maxSize in some other case... 
    public float ultimateMaxSize() { // After Enrichment
        float terraformAdj  = tech().terraformAdj();
        float potentialBaseSize = planet.potentialSize(tech());

        if (planet.isEnvironmentHostile() && tech().topAtmoEnrichmentTech() == null)
       		terraformAdj *= options().hostileTerraformingPct();
        return max(planet.currentSize(), potentialBaseSize+terraformAdj);
    }
    public float maxSize() { // After terraform
    	float terraformAdj = tech().terraformAdj();
        if (planet.isEnvironmentHostile())
            terraformAdj *= options().hostileTerraformingPct();
        return max(planet.currentSize(), planet.baseSize()+terraformAdj);
    }
    public float maxUseableFactories() {
        return workingPopulation() * empire().maxRobotControls();
    }
    /**
     * Local growth only, from working population.
     * Outgoing transport are not part of the working population
     */
    public float normalPopGrowth()	{ return planet.normalPopGrowth(workingPopulation()); }
    // public ShipFleet homeFleet()	{ return starSystem().orbitingFleetForEmpire(empire()); }
    public float defenderCombatAdj()	{ return tech().troopCombatAdj(true); }
    public Transport transport() {
        if (transport == null)
            transport = new Transport(starSystem());
        return transport;
    }
    public StarSystem transportDestination() {
        if ((transport == null) || !transport.isActive())
            return null;
        return transport.destination();
    }
    public boolean transporting()	{ return (transport().isActive()); }
    public boolean canTransport()	{ return (!inRebellion() && !transporting()); }
    public float inTransport()		{ return transporting() ? transport().size() : 0; }
    public void clearTransport() {
        starSystem().clearTransportSprite();
        StarSystem oldDest = transport().destination();
        transport().reset(empire);
        // recalculate destination and this colony if applicable
        if (oldDest != null) {
			oldDest.removePlannedIncomingTransport(transport());
            oldDest.colony().governIfNeeded();
        }
        if (empire.isPlayerControlled() && transportAutoEco()) {
			smoothMaxSlider(ECOLOGY, totalIncomeForecast());
			redistributeReducedEcoSpending();
        }

		colPopulations = null;
        governIfNeeded();
    }
    public int maxTransportsAllowed() {
        if (quarantined())
            return 0;
        else
            return (int) (population() / 2);
    }
//    public void launchTransports() {
//        if (transport().isActive()) {
//            transport().launch();
//            if (transport().size() >= (int)population()) {
//                abandon();
//                return;
//            }
//            setPopulation(population() - transport().size());
//            transport = new Transport(starSystem());
//            if (empire.isPlayerControlled())
//                starSystem().transportSprite().launch();
//        }
//    }
	public void scheduleTransportsToSystem(StarSystem dest, int pop, float travelTime, boolean govern) {
		scheduleTransportsToSystem(dest, pop, true, govern);
        if (dest != starSystem()) {
            float dist = starSystem().distanceTo(dest);
            transport().travelSpeed(dist/travelTime);
        }
    }
	// To avoid involuntary abandon!
	public void scheduleTransportsToSystem(StarSystem dest, int pop) {
		scheduleTransportsToSystem(dest, pop, true, true);
	}
	public void scheduleTransportsToSystem(StarSystem dest, int pop, boolean adjustPop, boolean govern) {
		if (dest == null) {
			// BR: Should not happen! but it happens!
			// little fix while searching for the initial bug to be fixed! 
			clearTransport();
			return;
		}

        // adjust pop to max allowed... But still send original pop to allow abandon!
        int xPop = min(pop, maxTransportsAllowed());
		if (adjustPop)
			pop = xPop;
        log("Scheduling " + xPop + " transports from: " + starSystem().name() + "  to: " + dest.name());

        // if zero or to this system, then clear
        if ((dest == starSystem()) || (xPop == 0))
            clearTransport();
        else {
			final Transport tr = transport();
			final StarSystem oldDest = tr.destination();
			tr.size(pop);
			tr.setDest(dest);
			tr.setDefaultTravelSpeed();
			dest.addPlannedIncomingTransport(tr);
            if (oldDest != null && oldDest != dest) {
				oldDest.removePlannedIncomingTransport(tr);
                oldDest.colony().governIfNeeded();
            }
        }
        empire().flagColoniesToRecalcSpending();
        checkEcoAtClean();
        // reset ship views
        if (empire.isPlayerControlled()) {
        	// To activate the path
        	starSystem().transportDestId = dest.id;
			starSystem().transportAmt(pop);
        	starSystem().transportSprite().clickedDest(dest);
        	empire.setVisibleShips();
        	if (transportAutoEco())
        		smoothMaxSlider(ECOLOGY, totalIncomeForecast());
        }
		colPopulations = null;
		// recalculate governor if transports are sent but not if it's to restore the transient
		if (govern) {
			governIfNeeded();
			// recalculate destination colony
			if (dest.colony() != null) // BR: For abandoned colonies
				dest.colony().governIfNeeded();
		}
    }
    // public float maxTransportsToReceive()	{ return planet.currentSize() - workingPopulation(); }
    public void resistTransportWithRebels(Transport tr) {
        log(str(rebels), " ", empire().raceName(), " rebels at ", starSystem().name(), " resisting ",
                    str(tr.size()), " ", tr.empire().raceName(), " transports");

        // Xilmi: when landing on our own planet we also can be shot down by orbiting enemies
		int lost = tr.takeDamagefromOrbitingEnemies();
        // BR: No more than allowed
        // Removed the limit for to avoid impossible take back 
        // passed = min(passed, (int)options().maxLandingTroops(starSystem()));
        if (lost > 0) {
            log(concat(str(tr.launchSize()), " ", tr.empire().raceName(), " transports perished at ", name()));
            if (tr.empire().isPlayerControlled()) 
                TransportsKilledAlert.create(tr.empire(), empire(), starSystem(), lost);
            else if (empire().isPlayerControlled()) 
                InvadersKilledAlert.create(tr.empire(), starSystem(), lost);
            if(tr.size() == 0)
                return;
        }

        captives = population() - rebels;
        setPopulation(rebels);

        if (population() > 0) {
            if (session().controllerRegistry() == null
                    && (empire.isPlayerControlled() || tr.empire().isPlayerControlled()))
                RotPUI.instance().selectGroundBattlePanel(this, tr);
            else
                completeDefenseAgainstTransports(tr);
        }

        rebels = (int) population();
        setPopulation(rebels + captives);
        captives = 0;

        // are there rebels left?
        if (rebels > 0)
            return;

        empire.setRecalcDistances();
        rebellion = false;
        setPopulation(max(1, min(planet.currentSize(), tr.size() + population)));
        tr.size(0);
    }
    public void resistTransport(Transport tr) {
        log(empire().raceName() + " colony at " + starSystem().name() + " resisting " + tr.size() + " "
                        + tr.empire().raceName() + " transports");

        if (!tr.empire().canColonize(starSystem())) {
            if (tr.empire().isPlayerControlled())
                TransportsKilledAlert.create(tr.empire(), empire(), starSystem(), tr.launchSize());
            else if (empire().isPlayerControlled())
                InvadersKilledAlert.create(tr.empire(), starSystem(), tr.launchSize());
            tr.size(0);
            return;
        }

        int passed = 0;
        int num = tr.size();
        float pct = tr.combatTransportPct();

        EmpireView ev = tr.empire().viewForEmpire(empire);

        if (ev != null) {
            if (ev.embassy().unity())
                return;
            // don't cause war if treaty signed since launch
            if (!ev.embassy().anyWar() && (ev.embassy().treatyDate() >= tr.launchTime()))
                return;
            // don't cause war if planet now occupied by another race
            if (!ev.embassy().anyWar() && (empire != tr.targetCiv()))
                return;
            if (!ev.embassy().anyWar())
                ev.embassy().declareWar();
        }

        if (tech().subspaceInterdiction())
            pct /= 2;

        // check for automatic passing if combat transporters
        if (pct > 0) {
            for (int i = 0; i < num; i++) {
                if (random() <= pct)
                    passed++;
            }
        }

        num -= passed;

        // choose most effective missile dmg
        int missileDmg = 0;
        MissileBase base = defense().missileBase();
        TechMissileWeapon scatter = base.scatterPack() == null ? null : base.scatterPack().tech();
        TechMissileWeapon missile = defense().missileBase().missile().tech();
        if (scatter != null)
            missileDmg = 3*max(missile.damage(), scatter.damage() * scatter.scatterAttacks());
        else 
            missileDmg = 3*missile.damage();

        int lost = 0;

        // start with base missile damage
        float defenderDmg = defense().activeBases() * missileDmg;

        // add fire power for each allied ship in orbit
            // modnar: use firepowerAntiShip to only count ship weapons that can hit ships
            // to prevent ground bombs from being able to damage transports
		defenderDmg += tr.fleetDamagePerRoundToArrivingTransports(tr.empId());

        // run the gauntlet
        for (int j = 0; j < tr.gauntletRounds(); j++)
            lost += (int) (defenderDmg / tr.hitPoints());

        passed += max(0, (num - lost));
        lost = min(lost, num);

        // BR: No more than allowed
        passed = min(passed, (int)options().maxLandingTroops(starSystem(), tr.empire().isHumanEmpire()));
        lost = max(0, (num - passed));
        tr.size(passed);

        // if gauntlet not passed, stop and inform player (if player)
        // neither of these incidents are added to the embassies. They are for
        // player notification only.
        if (lost > 0) {
            log(concat(str(tr.launchSize()), " ", tr.empire().raceName(), " transports perished at ", name()));
            if (tr.empire().isPlayerControlled()) 
                TransportsKilledAlert.create(tr.empire(), empire(), starSystem(), lost);
            else if (empire().isPlayerControlled()) 
                InvadersKilledAlert.create(tr.empire(), starSystem(), lost);
            if(tr.size() == 0)
                return;
        }

        float startingPop = population();
        if (population() > 0) {
            if (session().controllerRegistry() == null
                    && (empire.isPlayerControlled() || tr.empire().isPlayerControlled()))
                RotPUI.instance().selectGroundBattlePanel(this, tr);
            else
                completeDefenseAgainstTransports(tr);
        }

        float pctLost = min(1, ((startingPop - population()) / startingPop));
        int popLost = (int) startingPop -  (int) population();
        int rebelsLost = (int) Math.ceil(pctLost*rebels);
        rebels = rebels - rebelsLost;

        DiplomaticTreaty treaty = empire().treaty(tr.empire());
        if (treaty != null) {
            treaty.losePopulation(empire(), startingPop-population());
            treaty.losePopulation(tr.empire(), tr.launchSize()-tr.size());
        }

        // did planet ownership change?
        if (session().hotSeatInbox() != null) {
            for (Empire participant : new Empire[] {empire(), tr.empire()})
                if (session().controllerRegistry().isHumanControlled(participant.id))
                    session().hotSeatInbox().append(galaxy().currentTurn(), participant.id, "INVASION",
                            text("HOTSEAT_INVASION"), java.util.List.of(participant.sv.name(starSystem().id),
                                    text(tr.size() > 0 ? "HOTSEAT_INVASION_CAPTURED" : "HOTSEAT_INVASION_DEFENDED"),
                                    text("HOTSEAT_POPULATION", String.valueOf(startingPop), String.valueOf(population()))));
        }
        if (tr.size() > 0) {
            ColonyCapturedIncident.create(tr.empire(), empire(), starSystem(), popLost);
            capturedByTransport(tr);
        } else
            ColonyInvadedIncident.create(tr.empire(), empire(), starSystem(), popLost);
    }
    public void completeDefenseAgainstTransports(Transport tr) {
        while ((tr.size() > 0) && (defense().troops() > 0))
            singleCombatAgainstTransports(tr);
    }
    public boolean singleCombatAgainstTransports(Transport tr) {
        float attRoll = random(100) + tr.combatAdj();
        float defRoll = random(100) + defenderCombatAdj();

        if (attRoll < defRoll)
            tr.size(tr.size() - 1);
        else
            setPopulation(population() - 1);

        if (population() <= 0)
            setPopulation(0);

        // true: attacker defeated
        // false: defender defeated
        return attRoll < defRoll;
    }
    private void capturedByTransport(Transport tr) {
        Empire loser = empire();
        if (isCapital())
            loser.chooseNewCapital();

        loser.lastAttacker(tr.empire());
        starSystem().addEvent(new SystemCapturedEvent(tr.empId()));
        tr.empire().lastAttacker(loser);

        Empire pl = tr.empire();
        if (tr.empire().isPlayerControlled()) {
            allocation(SHIP, 0);
            allocation(DEFENSE,0);
            allocation(INDUSTRY,0);
            allocation(ECOLOGY,0);
            allocation(RESEARCH,0);
            String str1 = text("MAIN_ALLOCATE_COLONY_CAPTURED", pl.sv.knownName(starSystem().id), pl.raceName());
            str1 = pl.replaceTokens(str1, "spy");
            session().addSystemToAllocateForEmpire(pl.id, starSystem(), str1);
        }
        // list of possible techs that could be recovered from factories
        List<Tech> possibleTechs = empire().tech().techsUnknownTo(tr.empire(), false);
        int techsCaptured = 0;
        int maxTechsCaptured = options().maxTechsCaptured();
        // each factory is 2% chance to plunder an unknown tech
        for (int i = 0; i < (int) industry().factories(); i++) {
            if (techsCaptured >= maxTechsCaptured)
                break;
            if (!possibleTechs.isEmpty() && (random() <= TECH_PLUNDER_PCT)) {
                Tech t = random(possibleTechs);
                possibleTechs.remove(t);
                tr.empire().plunderTech(t, starSystem(), empire());
                techsCaptured++;
            }
        }

        setPopulation(min(planet.currentSize(), tr.size()));
        tr.size(0);
        shipyard().capturedBy(tr.empire());
        industry().capturedBy(tr.empire());
        defense().capturedBy(tr.empire());
        ecology().capturedBy(tr.empire());
        research().capturedBy(tr.empire());

        StarSystem sys = starSystem();
        empire.removeColonizedSystem(sys);
        empire.stopRalliesWithSystem(sys);
        tr.empire().addColonizedSystem(sys);

        empire = tr.empire();
        defense().maxBases(empire.defaultMaxBases());
        buildFortress();
		if (tr.empire().isHumanEmpire())
			shipyard().goToDefaultDesign();
		else
			shipyard().goToNextDesign();

        rebels = 0;
        rebellion = false;
        clearReserveIncome();
        clearTransport();
        loser.sv.refreshFullScan(sys.id);
        empire.sv.refreshFullScan(sys.id);

        // empires of orbiting fleets should see ownership change
        List<ShipFleet> fleets = sys.orbitingFleetsNoMonster();
        for (ShipFleet fl: fleets) {
            Empire flEmp = fl.empire();
            if ((flEmp != loser) && (flEmp != empire))
                flEmp.sv.refreshFullScan(sys.id);
        }

        // if system was captured, clear shipbuilding, we don't want systems just captured building ships
        // Do that if governor is on by default, otherwise stick to default behaviour
        if (tr.empire().isPlayerControlled()) {
        	// BR: Set the new governor
        	setGovernor(govOptions().isGovernorOnByDefault());
            if (isGovernor()) {
	            //System.out.println("System captured "+name()+", clearing shipbuilding");
	            locked(SHIP, false);
	            locked(INDUSTRY, false);
	            setAllocation(SHIP, 0);
	        }
        }

        if (loser.numColonies() == 0)
            loser.goExtinct();
    }
    public void takeCollateralDamage(float damage) {
        if (destroyed())
            return;

        if (defense().rawBases() < 1)
            takeUntargetedCollateralDamage(damage);
        else
            takeTargetedCollateralDamage(damage);
    }
    private void takeTargetedCollateralDamage(float damage) {
        float newPop = max(0, population() - (damage / TARGETED_DAMAGE_FOR_POPLOSS));
        float newFact = max(0, industry().factories() - (damage / TARGETED_DAMAGE_FOR_FACTLOSS));

        setPopulation(newPop);
        industry().factories(newFact);

        if (population() <= 0)
            destroy();
    }
    private void takeUntargetedCollateralDamage(float damage) {
        float newPop = max(0, population() - (damage / UNTARGETED_DAMAGE_FOR_POPLOSS));
        float newFact = max(0, industry().factories() - (damage / UNTARGETED_DAMAGE_FOR_FACTLOSS));

        setPopulation(newPop);
        industry().factories(newFact);

        if (population() <= 0)
            destroy();
    }
    public void takeBioweaponDamage(float damage) {
        float popLost = damage;

        setPopulation(max(0, population() - popLost));

        float newWaste = popLost * 10;
        ecology().addWaste(newWaste);
		planet.removeExcessWaste();

        if (population() <= 0)
            destroy();
    }
    private void abandon() {
        if (isCapital())
            empire.chooseNewCapital();

        StarSystem sys = starSystem();
        sys.addEvent(new SystemAbandonedEvent(empire.id));
        sys.abandoned(true);

        setPopulation(0);
        rebels = 0;
        captives = 0;
        rebellion = false;
        planet.addAlienFactories(empire.id, (int) industry().factories());

        transport = null;
        clearReserveIncome();
        empire.removeColonizedSystem(sys);
        empire.stopRalliesWithSystem(sys);
        planet.setColony(null);
        // update system views of civs that would notice
        empire.sv.refreshFullScan(sys.id);
        List<ShipFleet> fleets = sys.orbitingFleetsNoMonster();
        for (ShipFleet fl : fleets) 
            fl.empire().sv.refreshFullScan(sys.id);

        for (Empire emp: galaxy().empires()) {
            if (emp.knowsOf(empire) && emp.sv.hasName(sys.id)) 
                emp.sv.view(sys.id).setEmpire();
        }
    }
    public void destroy() {
        if (isCapital())
            empire.chooseNewCapital();

        StarSystem sys = starSystem();
        sys.addEvent(new SystemDestroyedEvent(empire.lastAttacker()));

        setPopulation(0);
        rebels = 0;
        captives = 0;
        rebellion = false;
        planet.addAlienFactories(empire.id, (int) industry().factories());

        transport = null;
        clearReserveIncome();
        empire.removeColonizedSystem(sys);
        empire.stopRalliesWithSystem(sys);
        planet.setColony(null);
        // update system views of civs that would notice
        empire.sv.refreshFullScan(sys.id);
        List<ShipFleet> fleets = sys.orbitingFleetsNoMonster();
        for (ShipFleet fl : fleets) 
            fl.empire().sv.refreshFullScan(sys.id);

        for (Empire emp: galaxy().empires()) {
            if (emp.knowsOf(empire) && emp.sv.hasName(sys.id)) 
                emp.sv.view(sys.id).setEmpire();
        }
    }

    public boolean isGovernor() { return governor; }
    private void setDefaultGovernor()	{ setGovernor(govOptions().isGovernorOnByDefault()); }
    public void setGovernor(boolean governor) {
        this.governor = governor;
        //removing locks after disabling governor:
        if(!isGovernor())
        {
            for (int i = 0; i <= 4; i++) {
                locked(i, false);
            }
        }
    }

    public boolean isAutoShips()                        { return autoShips; }			// Not yet implemented
    public void setAutoShips(boolean autoShips)         { this.autoShips = autoShips; }	// Not yet implemented
    boolean prioritizeShips()                           { return prioritizeShips; }
    private void prioritizeShips(boolean prioritize)    { prioritizeShips = prioritize; }
    boolean prioritizeResearch()                        { return prioritizeResearch; }
    private void prioritizeResearch(boolean prioritize) { prioritizeResearch = prioritize; }
    private boolean balanceCategories(int[] categories, GovWorksheet gws)	{
    	for (int cat : categories)
            if (!locked(cat))
            	if (adjustGovSpending(cat, 1, MAX_TICKS, false, gws) == 1)
            		return true;
    	return false;
    }
    private int urgeShieldSpending(int maxAlloc, GovWorksheet gws) {
    	ColonyDefense currCat = defense();
    	int currentAllocation = currCat.allocation();
    	int allocationNeeded  = currCat.shieldAllocationNeeded(gws.totalIncome);
    	allocationNeeded = min(allocationNeeded, maxAlloc);
    	if (allocationNeeded == 0) {
    		govUrgeShield(false);
    		return 0;
    	}
    	int increment = allocationNeeded - currentAllocation;
    	increment = max(0, increment);
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
    private int urgeBasesSpending(int maxAlloc, GovWorksheet gws) {
    	ColonyDefense currCat = defense();
    	int currentAllocation = currCat.allocation();
    	int allocationNeeded  = currCat.maxAllocationNeeded(gws.totalIncome);
    	allocationNeeded = min(allocationNeeded, maxAlloc);
    	if (allocationNeeded == 0) {
    		govUrgeBases(false);
    		return 0;
    	}
    	int increment = allocationNeeded - currentAllocation;
    	increment = max(0, increment);
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
    private int urgePopSpending(int maxAlloc, GovWorksheet gws) {
    	ColonyEcology currCat = ecology();
    	int currentAllocation = currCat.allocation();
    	int allocationNeeded  = currCat.maxAllocationNeeded(gws);
    	int increment = allocationNeeded - currentAllocation;
    	increment = min(increment, maxAlloc);
    	increment = max(0, increment);
    	if (increment == 0) {
    		govUrgePop(false);
    		return 0;
    	}
    	else
    		return currCat.adjustValue(increment);
    }
	private int urgeFactoriesSpending(int maxAlloc, GovWorksheet gws) {
		ColonyIndustry currCat = industry();
		int currentAllocation = currCat.allocation();
		int allocationNeeded  = currCat.maxAllocationNeeded(gws.totalIncome);
		int increment = allocationNeeded - currentAllocation;
		increment = min(increment, maxAlloc);
		if (debug)
			System.out.println("urgeFactoriesSpending maxAlloc: " + maxAlloc
					+ " currentAllocation: " + currentAllocation
					+ " allocationNeeded: " + allocationNeeded
					+ " increment: " + increment);

		if (allocationNeeded == 0) {
			govUrgeFactories(false);
			return 0;
		}
		if (increment == 0)
			return 0;
		else
			return currCat.adjustValue(increment);
	}
	private int urgeTerraformSpending(int maxAlloc, GovWorksheet gws) {
		ColonyEcology currCat = ecology();
		int currentAllocation = currCat.allocation();
		int allocationNeeded  = currCat.terraformAllocationNeeded();
		int increment = allocationNeeded - currentAllocation;
		increment = min(increment, maxAlloc);

		if (debug)
			System.out.println("urgeTerraformSpending maxAlloc: " + maxAlloc
					+ " currentAllocation: " + currentAllocation
					+ " allocationNeeded: " + allocationNeeded
					+ " increment: " + increment);

		if (allocationNeeded == currCat.cleanupAllocationNeeded()) {
			if (debug)
				System.out.println("Terraforming ended => now urge factories");
			govUrgeFactories(true);
		}

		int unusedAlloc = maxAlloc;
		if (increment > 0)
			unusedAlloc -= currCat.adjustValue(increment);

		// factory building may still be limited:
		unusedAlloc -= urgeFactoriesSpending(unusedAlloc, gws);

		// If remaining, uses it to grow people, to later allow factory building
		if (unusedAlloc == 0)
			return maxAlloc;

		currentAllocation = currCat.allocation();
		allocationNeeded  = currCat.maxAllocationNeeded();
		increment = allocationNeeded - currentAllocation;
		increment = min(increment, unusedAlloc);
		if (debug)
			System.out.println("Growth after terraforming unusedAlloc: " + unusedAlloc
					+ " currentAllocation: " + currentAllocation
					+ " allocationNeeded: " + allocationNeeded
					+ " increment: " + increment);

		if (increment > 0)
			unusedAlloc -= currCat.adjustValue(increment);

		return maxAlloc - unusedAlloc;
	}
	private int urgeBuildUpSpending(int maxAlloc, GovWorksheet gws) {
		int alloc = maxAlloc;
		if (gws.promoteTerraform) {
			alloc -= urgeTerraformSpending(alloc, gws);
			if (debug)
				System.out.println("promoteTerraform maxAlloc: " + alloc);
			if (alloc==0)
				return maxAlloc;
		}

		if (debug)
			System.out.println("urgeBuildUpSpending ==> maxAlloc: " + alloc);
		while (balanceCategories(gws.govBuildSeq(), gws)) {
			alloc--;
			if (alloc==0)
				return maxAlloc;
		}
		return maxAlloc - alloc;
	}
    private int urgeShipSpending(int maxAlloc, GovWorksheet gws) {
    	ColonyShipyard currCat = shipyard();
    	int currentAllocation = currCat.allocation();
		int allocationNeeded  = currCat.smoothAllocationNeeded(gws.promoteShips, gws.totalIncome);
    	allocationNeeded = min(allocationNeeded, maxAlloc);
    	if (allocationNeeded == 0) {
    		govUrgeShips(false);
    		return 0;
    	}
    	int increment = allocationNeeded - currentAllocation;
    	increment = max(0, increment);
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
    private int urgeResearchSpending(int maxAlloc, GovWorksheet gws) {
    	if (empire().tech().researchCompleted()) {
    		govUrgeResearch(false);
    		return 0;
    	}
    	ColonyResearch currCat = research();
    	int increment = max(0, maxAlloc - currCat.allocation());
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
    private int adjustGovSpending(int cat, int alloc, int maxAlloc, boolean prioritized, GovWorksheet gws) {
    	ColonySpendingCategory currCat = spending[cat];
    	int currentAllocation = currCat.allocation();
    	int allocationNeeded  = currCat.govAllocationNeeded(prioritized, gws);
    	allocationNeeded = min(allocationNeeded, maxAlloc);
    	int increment = allocationNeeded - currentAllocation;
    	increment = bounds(0, increment, alloc);
    	if (increment == 0)
    		return 0;
    	else
    		return currCat.adjustValue(increment);
    }
	private int urgeStargate(int maxAlloc, GovWorksheet gws)	{
		if (!shipyard().buildingStargate())
			if (!shipyard().buildStargate())
				return maxAlloc;
		return urgeShipSpending(maxAlloc, gws);
	}
	private void handleGovSpending(GovWorksheet gws)	{
		int maxAlloc = gws.getRemainingAllocation();
		if (debug)
			System.out.println(gws.toString() + System.lineSeparator() + "maxAlloc: " + maxAlloc);
		if (maxAlloc==0)
			return;
		// First the Emergencies
		if (govUrgeShield) {
			maxAlloc -= urgeShieldSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgeShield ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgeBases) {
			maxAlloc -= urgeBasesSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgeBases ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgePop) {
			maxAlloc -= urgePopSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgePop ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgeFactories) {
			maxAlloc -= urgeFactoriesSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgeFactories ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgeBuildUp) {
			maxAlloc -= urgeBuildUpSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgeBuildUp ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		// Then the prioritized, with limited allocation 
		if (!locked(SHIP) && gws.promoteShips) {
			maxAlloc -= urgeShipSpending(gws.updateLimitedAllocation(maxAlloc), gws);
			if (debug)
				System.out.println("promoteShips ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgeResearch) {
			maxAlloc -= urgeResearchSpending(gws.updateLimitedAllocation(maxAlloc), gws);
			if (debug)
				System.out.println("govUrgeResearch ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (gws.promoteBases) {
			maxAlloc -= urgeBasesSpending(maxAlloc, gws);
			if (debug)
				System.out.println("promoteBases ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		// Then the normal growth
		if (debug)
			System.out.println("Then the normal growth ==> maxAlloc: " + maxAlloc);
		maxAlloc -= urgeBuildUpSpending(maxAlloc, gws);
		if (debug)
			System.out.println("urgeBuildUpSpending ==> maxAlloc: " + maxAlloc);
		if (maxAlloc==0)
			return;
		// then back to prioritized task, but without fund limits
		if (!locked(SHIP) && gws.promoteShips) {
			maxAlloc -= urgeShipSpending(maxAlloc, gws);
			if (debug)
				System.out.println("promoteShips ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		if (govUrgeResearch) {
			maxAlloc -= urgeResearchSpending(maxAlloc, gws);
			if (debug)
				System.out.println("govUrgeResearch ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		// Check for stargate auto-build
		if (gws.shouldBuildGate) {
			maxAlloc -= urgeStargate(gws.updateLimitedAllocation(maxAlloc), gws);
			if (debug)
				System.out.println("shouldBuildGate ==> maxAlloc: " + maxAlloc);
			if (maxAlloc==0)
				return;
		}
		// Then follow tag preferences: Defense / Ship / Research
		for (int i : govTagSeq) {
			if (debug)
				System.out.println("Then follow tag preferences ==> " + i);
			if (!locked(i) && hasOrder(i)) {
				maxAlloc -= adjustGovSpending(i, maxAlloc, MAX_TICKS, true, gws);
				if (debug)
					System.out.println("adjustGovSpending ==> maxAlloc: " + maxAlloc);
				if (maxAlloc==0)
					return;
			}
		}
		// The remaining goes to defense then research
		for (int i : govFinalSeq) {
			if (debug)
				System.out.println("The remaining goes to defense then research ==> " + i);
			if (!locked(i)) {
				maxAlloc -= adjustGovSpending(i, maxAlloc, MAX_TICKS, false, gws);
				if (debug)
					System.out.println("adjustGovSpending ==> maxAlloc: " + maxAlloc);
				if (maxAlloc==0)
					return;
			}
		}
		// This code should never be reached, but...
		System.out.println("This code should never be reached, but... ==> maxAlloc: " + maxAlloc);
		if (maxAlloc != 0)
			redistributeReducedEcoSpending();
	}
    public void governIfNeeded(boolean lowerShipPriority) {
        if (!this.isAutopilot() && this.isGovernor())
            govern(lowerShipPriority);
    }
    public void governIfNeeded() {
        if (!this.isAutopilot() && this.isGovernor())
            govern(false);
    }
    /**
     * Manage the colony following the Player Request for each individual colony.
     * Will Govern when nothing specific is requested.
     * - Always start by balancing ECO
     * - Then use the remaining BC to fulfill the player requests
     * - Then Govern with the remaining BC.
     * - ...
     * - Send auto transports if enabled
     * - Then balance ecology and industry spending for maximum production
     * - Then set defense to maximum.
     * - Then build a stargate if applicable
     *
     * This is quite crude- works by moving slider by 1 tick until desired results happen.
     * Better way would be to calculate and set each slider directly to the right percentage.
     *
     */
    private void manage(boolean loweredShipPriority) {
		debug = false;	// TO DO BR: Set to false
        GovernorOptions gov = govOptions();
        GovWorksheet gws	= new GovWorksheet(this, loweredShipPriority);
		float prevTech		= totalPlanetaryResearch();
		// optimized for No Ship guessing: To build ship, the player should ask for it.
		// Either by setting a target number
		// or by tagging the field. (blue)
		// or by locking it
		// Will still try to keep direct allocations.

		// unlock always managed sliders
        locked(DEFENSE,  false);
        locked(INDUSTRY, false);
        locked(ECOLOGY,  false);
        locked(RESEARCH, false);

        boolean preventiveShiedLock	= !gov.getShieldWithoutBases() && defense().maxBases() == 0;

        if (!locked(SHIP))
        	allocation(SHIP, 0);
    	allocation(DEFENSE, 0);
    	if (preventiveShiedLock)
    		locked(DEFENSE, true);
        allocation(INDUSTRY, 0);
        allocation(ECOLOGY, 0);
        allocation(RESEARCH, 0);

        // ECO and Mandatory task
        int ecoAll = max(ecology().cleanupAllocationNeeded(), ceil(gws.cleanupCost/gws.totalIncome * MAX_TICKS));
		allocation(ECOLOGY, ecoAll);
        handleGovSpending(gws);

		// Check if Rich and Ultra contribute to reserve
		checkForReserveFromRich();

        // To prevent change!
        locked(DEFENSE, allocation(DEFENSE) != 0);
        locked(ECOLOGY, true);
        //locked(INDUSTRY, true);

		float techAdj = totalPlanetaryResearch() - prevTech;
        if (session().controllerRegistry() == null)
            RotPUI.instance().techUI().adjustPlanetaryResearch(techAdj);
    }
	private void checkForReserveFromRich() {
		// Check if Rich and Ultra contribute to reserve
		if (!govUrgeResearch() && planet.isHighResource() && govOptions().isReserveFromRich()
				&& !options().divertColonyExcessToResearch() && !budget().isNeedy()) {
			int research = allocation(RESEARCH);
			allocation(RESEARCH, 0);
			addAllocation(INDUSTRY, research);
		}
	}
    public void govern() { govern(false); }
    /**
     * Govern the colony.
     * - First, send auto transports if enabled
     * - Then balance ecology and industry spending for maximum production
     * - Then set defense to maximum.
     * - Then build a stargate if applicable
     *
     * This is quite crude- works by moving slider by 1 tick until desired results happen.
     * Better way would be to calculate and set each slider directly to the right percentage.
     *
     */
    private void govern(boolean loweredShipPriority) {
        // don't govern if it hasn't been fully initialized
        // I added this due to adding governor logic in clearTransports which is called
        // during the initialization process
		if (spending == null)
			return;
//        for (int i = 0; i < spending.length; i++)
//            if (spending[i] == null || spending[i].colony() == null)
//                return;
        if (session().controllerRegistry() == null)
            RotPUI.instance().techUI().resetPlanetaryResearch();
        if (governorGotPlayerRequest()) {
        	manage(loweredShipPriority);
        	return;
        }
        GovernorOptions gov = govOptions();
        // Set max missile bases if minimum is set
        float prevTech = totalPlanetaryResearch();
        if (gov.getMinimumMissileBases() > 0) {
            if (defense().maxBases() < gov.getMinimumMissileBases()) {
                defense().maxBases(gov.getMinimumMissileBases());
            }
        }
        // unlock all sliders
        for (int i = 0; i <= 4; i++) {
            locked(i, false);
        }
        // remember if the planet was building a stargate (might have been manually started by the player)
        boolean buildingStargate = allocation[SHIP] > 0 &&
                shipyard().design().equals(empire.shipLab().stargateDesign()) &&
                !shipyard().stargateCompleted();
        // remember if this planet was building ships. Stargate doesn't count
        // if we just finished building a stargate, we're not building ships
        boolean buildingShips = (allocation[SHIP] > 0 || shipyard().buildLimit() > 0 || prioritizeShips()) &&
                !shipyard().design().equals(empire.shipLab().stargateDesign()) &&
                !buildingStargate;

        int shipAllocNeeded = shipyard().maxAllocationNeeded();
        // start from scratch
        clearSpending();
        /**
         * 2022-02-20 Obsolete, back to old transport logic. 10bc transport cost was never implemented by Ray.
         *
         * I took this out with the new autotransport logic.  If you want to slow down autotransports,
         * then change it back to something like this that will leave 2 population to grow naturally.
         * Leaving it at always balanceEcoAndInd(1) will enable rapid growth and much more spending on
         * population growth.
        */
//        balanceEcoAndInd(1);

//        if (session().getGovernorOptions().isAutotransport())
//            balanceEcoAndInd(1 - Math.max(normalPopGrowth(), 3) / maxSize(), buildingShips, true);
//        else
//            balanceEcoAndInd(1, buildingShips, true);

        // Leave some room for normal population growth if we're auto transporting
        if (gov.isAutotransportFull())
            balanceEcoAndInd(1 - max(normalPopGrowth(), 3) / maxSize(), buildingShips, false);
        else
            balanceEcoAndInd(1, buildingShips, false);
        // unlock all sliders except for ECO. Thanks DM666a
        for (int i = 0; i <= 4; i++) {
            locked(i, false);
        }
        // add maximum defense
        // don't allocate just for "upgrades" if there are no bases or if there are more bases than we want
        if (!defense().isCompleted()
        		&& (defense().maxBases() > 0 && defense().maxBases() >= defense().rawBases())
        		|| gov.getShieldWithoutBases()) {
            int allocationAvailableForDefense = allocation(RESEARCH) + allocationRemaining();
            if(allocation(SHIP) > 1)
                allocationAvailableForDefense += allocation(SHIP) - 1;
            increment(DEFENSE, min(defense().maxAllocationNeeded(), allocationAvailableForDefense));
            locked(DEFENSE, true);
        }

        // Build gate if tech is available. Also add a system property to turn it off.
        // Don't build gate if shipbuilding on governor is enabled, and planet is already building ships
        if (!buildingShips || !gov.isShipbuilding()) {
            buildStargate(buildingStargate);
        }

        // put rest into research.
        allocation(RESEARCH, 0); // BR: Clear the research before computing the remaining available
        if(allocationRemaining() > 0)
            allocation(RESEARCH, allocationRemaining());

        // if we were building ships, or a stargate, keep 1 tick in shipbuilding
		if ((buildingShips && gov.isShipbuilding())
				|| (buildingStargate && gov.governorCanBuildGates()))
			//only do it if we aren't already spending into ship as we otherwise could get waste
			if(allocation(SHIP) < 1 && shipAllocNeeded < 1)
				increment(SHIP, 1);

        if ((buildingStargate || buildingShips)
                && gov.isShipbuilding() && allocation[RESEARCH] > 0) {
            // if we were building ships, push all research into shipbuilding.
            locked(Colony.SHIP, false);
            int allocForShips = allocation(RESEARCH);
            if(shipAllocNeeded > 0)
                allocForShips = min(allocForShips, shipAllocNeeded);
            increment(Colony.SHIP, allocForShips);
        }
        locked(Colony.ECOLOGY, true);

		// Check if Rich and Ultra contribute to reserve
		checkForReserveFromRich();

		float techAdj = totalPlanetaryResearch() - prevTech;
        if (session().controllerRegistry() == null)
            RotPUI.instance().techUI().adjustPlanetaryResearch(techAdj);
        /*System.out.println(galaxy().currentTurn()+" "+empire.name()+" "+name()+" After Govern:");
        System.out.println(galaxy().currentTurn()+" "+empire.name()+" Ship: "+allocation(SHIP));
        System.out.println(galaxy().currentTurn()+" "+empire.name()+" Def : "+allocation(DEFENSE));
        System.out.println(galaxy().currentTurn()+" "+empire.name()+" Ind : "+allocation(INDUSTRY));
        System.out.println(galaxy().currentTurn()+" "+empire.name()+" Eco : "+allocation(ECOLOGY));
        System.out.println(galaxy().currentTurn()+" "+empire.name()+" Res : "+allocation(RESEARCH));*/
    }

    /**
     * Balances ECO and IND spending for maximum production next turn.
     * - targetPopPercent is between 0 and 1 for target population size by spending on ECO.
     *   So, you can say 0.99 to leave a little population for natural growth, or use 0.5 to
     *   maximize growth rate, 1 to always grow to max size, or 0 to never spend on pop growth.
     * - It will also not spend to grow larger than max size less all incoming transports.
     *   So if you have 10 transports arriving in 5 turns, it won't spend ECO to grow the last 10,
     *   but it will spend IND to build factories for them.
     *
     * - first allocate minimum ECO spend to prevent waste
     * - then prioritize IND for refitting / converting factories
     * - then prioritize IND up to maximum controlled by next turn's population
     * - then spend ECO to improve environment (atmosphere, soil, terraforming)
     * - then spend ECO to grow population enough to control existing factories
     * - then spend ECO/IND proportionally to build factories at the rate the new pop can control
     * - then build any remaining factories that can be built (if target population percent is not 1)
     * - then make sure we don't allocate more than needed for either ECO or IND (can happen due to
     *   rounding or situations like terraforming where the factories for the new population can't be
     *   built until the next turn).  If there is extra, assign it to the other category if it can be used
     * - finally make sure that we aren't over MAX_TICKS for both ECO and IND (can happen due to rounding).
     *   If we are, prioritize IND making sure to keep ECO at least at minimum spend to prevent waste
     */
    private void balanceEcoAndInd(float targetPopPercent, boolean buildingShip, boolean test) {
    	GovernorOptions gov = govOptions();
    	ColonyEcology   eco = ecology();
    	float   earlyFactor     = gov.terraformEarly()/100f;
    	boolean terraformEarly  = earlyFactor>0;
    	float maxSize = ultimateMaxSize(); // instead of maxSize();
    	float currentSize = planet.currentSize();
        targetPopPercent = Math.min(Math.max(targetPopPercent, 0), 1);
        // new pop next turn before spending
        float baseNewPop = Math.min(currentSize, workingPopulation() + normalPopGrowth() + incomingTransportsNextTurn(false));
        // transports coming after next turn; use to limit pop growth spending
        float additionalTransports = Math.max(incomingTransports() - incomingTransportsNextTurn(false), 0);
        // population target for growth spending
        float popTarget = Math.min(maxSize * targetPopPercent, maxSize - additionalTransports);

        float totalBC = totalIncome();
        float cleanupCost = minimumCleanupCost();
        int minEcoAll = eco.cleanupAllocationNeeded();
        // ECO allocation to clean up + everything else
        // I compute it here instead of adding maxSpendingAllocation + cleanupAllocationNeeded because that could produce
        // a result too high by 1 due to rounding.
        int maxEcoAll = eco.maxAllocationNeeded();
        int maxIndAll = industry().maxAllocationNeeded();
        // Factor for industry spending based on planet adjustment (rich, poor, etc.).  Reserve
        // spending doesn't get adjusted, so we calculate an overall factor here.
        float indFactor = totalIncome() / (maxReserveIncome() + totalProductionIncome() * planet.productionAdj());
        float maxIndBC = industry().maxSpendingNeeded();
        // check if it's adjusted or not, then fix if not
        if (Math.ceil(Math.min(1, maxIndBC / totalBC) * MAX_TICKS) != maxIndAll)
            maxIndBC *= indFactor;
        float remainingBC = Math.max(totalBC - cleanupCost, 0);  // BC remaining to allocate
        float popCost = tech().populationCost();
        float factoryCost = industry().newFactoryCost() * indFactor;
        float robotControls = industry().effectiveRobotControls();
        if(empire().ignoresFactoryRefit())
            robotControls = industry().maxRobotControls();
        float factories = industry().factories();
        float canBeUsed = baseNewPop * robotControls;
        // limit growth based on target population
        float maxGrowth = Math.max(popTarget - baseNewPop, 0);
        float ecoBC = cleanupCost;
        float indBC = 0;
        int ecoAll = 0;
        int indAll = 0;
        boolean refit = industry().effectiveRobotControls() < empire().maxRobotControls() && !empire.ignoresFactoryRefit();

        float[] planetBoostCost = eco.planetBoostCost();
        float   totalBoostCost  = planetBoostCost[4];
        boolean needTerraform   = totalBoostCost > 0;

        /*
        System.out.println("balance "+this.name()+" popTarget "+popTarget);
        System.out.println("balance "+this.name()+" baseNewPop "+baseNewPop);
        System.out.println("balance "+this.name()+" totalBC "+totalBC);
        System.out.println("balance "+this.name()+" cleanupCost "+cleanupCost);
        System.out.println("balance "+this.name()+" minEcoAll "+minEcoAll);
        System.out.println("balance "+this.name()+" maxEcoAll "+maxEcoAll);
        System.out.println("balance "+this.name()+" maxIndAll "+maxIndAll);
        System.out.println("balance "+this.name()+" maxIndBC "+maxIndBC);
        System.out.println("balance "+this.name()+" indFactor "+indFactor);
        System.out.println("balance "+this.name()+" popCost "+popCost);
        System.out.println("balance "+this.name()+" factoryCost "+factoryCost);
        System.out.println("balance "+this.name()+" robotControls "+robotControls);
        System.out.println("balance "+this.name()+" factories "+factories);
        System.out.println("balance "+this.name()+" canBeUsed "+canBeUsed);
        System.out.println("balance "+this.name()+" maxGrowth "+maxGrowth);
        System.out.println("balance "+this.name()+" remainingBC "+remainingBC);
        System.out.println("balance "+this.name()+" maxControls "+empire().maxRobotControls());
        System.out.println("balance "+this.name()+" industry complete "+industry().isCompleted());
        System.out.println("balance "+this.name()+" refit "+refit);
        System.out.println("balance "+this.name()+" needTerraform "+needTerraform);
        System.out.println("balance "+this.name()+" totalBoostCost "+totalBoostCost);
        System.out.println("balance "+this.name()+" planetBoostCost "+planetBoostCost);
        */

        // If there's alien factories or refitting, allocate ECO to clean and then the rest (up to max needed) to industry.
        // Any leftovers go to ECO up to max.
        // To properly balance this would require changes to ColonyIndustry to expose some internal numbers.

        if ( !industry().isCompleted() && refit && !needTerraform
        		&& baseNewPop >= factories / empire().maxRobotControls() ) {
        	if (options().useSmartRefit()) {
        		ecoAll = ceil(ecoBC / totalBC * MAX_TICKS);
        		allocation(ECOLOGY, ecoAll);
                locked(SHIP, true);
                locked(DEFENSE, true);
                redistributeSpending(-1, false, true, true, targetPopPercent, totalBC);
                locked(SHIP, false);
                locked(DEFENSE, false);

                indAll	= allocation(INDUSTRY);
                indBC	= indAll * totalBC / MAX_TICKS;
                ecoAll	= allocation(ECOLOGY);
                ecoBC	= ecoAll * totalBC / MAX_TICKS;
                remainingBC = max(totalBC - indBC - ecoBC, 0);
                // To prevent change!
                maxIndAll = max(maxIndAll, indAll);
                maxEcoAll = max(maxEcoAll, ecoAll);
                if (test) {
                    allocation(ECOLOGY, 0);
                    allocation(INDUSTRY, 0);
                }
        	}
        	else {
                //System.out.println("balance "+this.name()+" has alien factories or refit");
                indAll = Math.min(MAX_TICKS - ecoAll, industry().maxAllocationNeeded());
                indBC = indAll * totalBC / MAX_TICKS;
                remainingBC = Math.max(remainingBC - indBC, 0);
                // max out pop growth if there is some leftover production
                ecoBC += Math.min(eco.maxSpendingNeeded(), remainingBC);
                ecoAll = Math.max((int) Math.ceil(ecoBC / totalBC * MAX_TICKS), minEcoAll);
        	}
        }
        else {
            // For all other situations (no refit; no alien factories), max out IND first to usefulness, then
            // balance ECO and IND spend to get max production next turn

        	// Check for planet boost priority
        	boolean boostedAction = needTerraform && terraformEarly;
        	if (boostedAction && !test) {
        		// Do instant Buy
        		float originalBC = remainingBC;
        		int   mistId = 0;
        		for (int i=0; i<4; i++) {
        			float cost = planetBoostCost[i];
        			if (cost <= remainingBC) {
        				ecoBC += cost;
        				remainingBC -= cost;
        				planetBoostCost[i] = 0;
        				totalBoostCost -= cost;
        			}
        			else {
        				mistId = i;
        				break;
        			}
        		}
         		needTerraform = totalBoostCost > 0;

         		// Test for partial buy
        		if (needTerraform) {
					float buyFactor = earlyFactor;
					float limSize	= 20.0f;
					if(originalBC == remainingBC) { // There was no instant buy
        				switch (mistId) {
	        				case 0: // Hostile, very good improvement value -> max buy
	        					// buyFactor *= 1.0f;
	        					break;
	        				case 1: // Normal, good improvement value
	        				case 2: // fertile, good improvement value
	        					if (currentSize > limSize)
	        						buyFactor *= bounds(0.5f, baseNewPop/(planet.currentSize()-limSize), 1.0f);
	        					break;
	        				case 3: // Terraform, keep some bc for normal process
	        					if (currentSize > limSize)
	        						buyFactor *= bounds(0.25f, baseNewPop/(planet.currentSize()-20.0f), 1.0f);
        				}
        			}
        			else { // already bought something
        				if (currentSize > limSize)
        					buyFactor = max(0.25f, baseNewPop/currentSize);
        			}
					float partialBuy = remainingBC * bounds(0, buyFactor, 1.0f);
    				ecoBC += partialBuy;
    				remainingBC -= partialBuy; // Do not take all
    				planetBoostCost[mistId] -= partialBuy;
    				totalBoostCost -= partialBuy;
                    //System.out.println("balance "+name()+" buyFactor "	+buyFactor);
        		}
                //System.out.println("balance "+name()+" originalBC "	+originalBC);
                //System.out.println("balance "+name()+" ecoOverClean " +(ecoBC - cleanupCost));
        	}

            // Build factories to max out population use of factories
            indBC = Math.min(Math.max(canBeUsed - factories, 0) * factoryCost, remainingBC);
            remainingBC = Math.max(remainingBC - indBC, 0);
            //System.out.println("balance "+this.name()+" newFactories "+newFactories);
            //System.out.println("balance "+this.name()+" indBC "+indBC);
            //System.out.println("balance "+this.name()+" remainingBC "+remainingBC);

            // Check for terraforming / atmosphere / soil enrichment
            // Since 2.05 or so eco.terraformSpendingNeeded() includes cleanup cost
            float terraformBC = Math.min(totalBoostCost, remainingBC);
            ecoBC += terraformBC;
            remainingBC = Math.max(remainingBC - terraformBC, 0);
            //System.out.println("balance "+this.name()+" terraformBC "+terraformBC);
            //System.out.println("balance "+this.name()+" remainingBC "+remainingBC);

            // Grow population to use existing factories
            float popGrowth = Math.min(Math.max(factories - canBeUsed, 0) / robotControls, maxGrowth);
            float popBC = Math.min(popGrowth * popCost, remainingBC);
            ecoBC += popBC;
            remainingBC = Math.max(remainingBC - popBC, 0);
            //System.out.println("balance "+this.name()+" popGrowth "+popGrowth);
            //System.out.println("balance "+this.name()+" popBC "+popBC);
            //System.out.println("balance "+this.name()+" remainingBC "+remainingBC);

            // room left we can grow
            maxGrowth = Math.max(maxGrowth - popGrowth, 0);
            float workerROI = empire.tech().populationCost() / empire.workerProductivity();
            float popGrowthROI = Float.MAX_VALUE;
            if (normalPopGrowth() > 0)
                popGrowthROI = empire.tech().populationCost() / normalPopGrowth();
            maxGrowth = min(0, maxGrowth, industry().factories() / empire.maxRobotControls() - workingPopulation() - normalPopGrowth());
            if(popGrowthROI > workerROI 
            		|| gov.legacyGrowthMode() || terraformEarly
            		|| (!buildingShip && empire.tech().researchCompleted()))
                maxGrowth = maxSize - workingPopulation();

            maxGrowth -= additionalTransports;
            maxGrowth = max(0, maxGrowth);
            //System.out.println("balance "+this.name()+" maxGrowth "+maxGrowth);

            // Allocate remaining BC between ECO and IND to get max production benefit
            float factoryCostPerPop = factoryCost * robotControls;
            float totalCostPerPop = popCost + factoryCostPerPop;
            popGrowth = Math.min(remainingBC / totalCostPerPop, maxGrowth);
            indBC += popGrowth * factoryCostPerPop;
            ecoBC += popGrowth * popCost;
            remainingBC = Math.max(remainingBC - popGrowth * totalCostPerPop, 0);
            //System.out.println("balance "+this.name()+" popGrowth "+popGrowth);
            //System.out.println("balance "+this.name()+" added ind BC "+popGrowth * factoryCostPerPop);
            //System.out.println("balance "+this.name()+" added eco BC "+popGrowth * popCost);
            //System.out.println("balance "+this.name()+" remainingBC "+remainingBC);

            // If we're not growing some pop, still build out those factories for when natural growth/transports need them
            if (popTarget < maxSize && indBC < maxIndBC) {
                float extraIndBC = Math.min(maxIndBC - indBC, remainingBC);
                indBC += extraIndBC;
                //System.out.println("balance "+this.name()+" extraIndBC "+extraIndBC);
                //System.out.println("balance "+this.name()+" remainingBC "+remainingBC);
            }

            ecoAll = (int) Math.ceil(ecoBC / totalBC * MAX_TICKS);
            indAll = (int) Math.ceil(indBC / totalBC * MAX_TICKS);
        }
        //System.out.println("balance "+this.name()+" indAll before min/max checks "+indAll);
        //System.out.println("balance "+this.name()+" ecoAll before min/max checks "+ecoAll);

        // we over allocated industry (can be due to terraforming or industry reserve)
        if (indAll > maxIndAll) {
            // assign excess to ECO
            ecoAll = Math.min(ecoAll + indAll - maxIndAll, maxEcoAll);
            indAll = maxIndAll;
        }
        // we over allocated ecology, so reduce to max needed
        if (ecoAll > maxEcoAll) {
            // assign excess to IND
            indAll = Math.min(indAll + ecoAll - maxEcoAll, maxIndAll);
            ecoAll = maxEcoAll;
        }

        // adjust allocations to maximum total if we exceeded due to rounding
        if (indAll + ecoAll > MAX_TICKS) {
            // favor IND over ECO, but don't reduce ECO below minimum
            ecoAll = Math.max(MAX_TICKS - indAll, minEcoAll);
            indAll = Math.max(MAX_TICKS - ecoAll, 0);
        }
        //System.out.println("balance "+this.name()+" indAll final "+indAll+" maxIndAll "+maxIndAll);
        //System.out.println("balance "+this.name()+" ecoAll final "+ecoAll+" maxEcoAll "+maxEcoAll);
        //xilmi: We need to reset ecology-spending because totalIncome conditionally calls a function that sets eco to clean, if we don't we can end up having twice the eco-spending we want

/*        if (boostedAction) {
           // System.out.println("balance "+name()+" ->remainingBC "	+remainingBC);
           // System.out.println("balance "+name()+" ->ecoBC "		+ecoBC);        	
            System.out.println("balance "+name()+" ->ecoOverClean "	+(ecoBC - cleanupCost));        	
        }*/

        if (test)
        	return;
	
        allocation(ECOLOGY, 0);
        locked(ECOLOGY, false);
        allocation(ECOLOGY, ecoAll);
        locked(ECOLOGY, true);
        allocation(INDUSTRY, indAll);
        locked(INDUSTRY, true);
    }
    public float unrestrictedPopGrowth() {
        // calculate growth rate based on current pop, environment & race
        float baseGrowthRate = max(0, (1 - (workingPopulation() / planet.currentSize())) / 10);
        baseGrowthRate *= empire.growthRateMod();
        if (!empire.ignoresPlanetEnvironment())
            baseGrowthRate *= planet.growthAdj();

        // always at least .1 base growth in pop
        float newGrownPopulation = max(.1f, workingPopulation() * baseGrowthRate);
        return newGrownPopulation;
    }
    private int upcomingPopGrowth(int toSend) {
    	float oldPop	 = population;
    	int oldTransport = transport().size();
    	int oldEco		 = allocation(ECOLOGY);
        allocation(ECOLOGY, 50);
        transport().size(0);
        population -= toSend;
        int expectedPopGrowth = ecology().upcomingPopGrowth();
        transport().size(oldTransport);
        population = oldPop;
        allocation(ECOLOGY, oldEco);
        return expectedPopGrowth;
    }
    private boolean willBeFilled(int toSend) {
    	float expectedPop = population - toSend + upcomingPopGrowth(toSend);
    	return planet.currentSize() <= expectedPop;
    }
    private boolean willNotDecline(int toSend) {
    	float expectedPop = population - toSend + upcomingPopGrowth(toSend);
    	return population <= expectedPop;
    }
    public int maxTransportToFill() {
    	int lim = maxTransportsAllowed();
    	int maxTransport = 0;
    	for (int i=0; i<=lim; i++) {
    		if (willBeFilled(i))
    			maxTransport = i;
    		else
    			return maxTransport;
    	}
    	return maxTransport;
    }
    public int maxTransportNoLoss() {
    	int lim = maxTransportsAllowed();
    	int maxTransport = 0;
    	for (int i=0; i<=lim; i++) {
    		if (willNotDecline(i))
    			maxTransport = i;
    		else
    			return maxTransport;
    	}
    	return maxTransport;
    }
    public boolean showTransports() {
        if (isPlayer(empire())) {
			int sentPop   = (int) inTransport();
			int friendPop = playerPopApproachingSystem(true);
			int enemyPop  = enemyPopApproachingSystem(true);
			return (friendPop>0 || enemyPop>0 || sentPop>0);
		}
        else {
			int playerPop  = playerPopApproachingSystem(true);
			return (playerPop>0);
        }
    }
    public int plannedTransport(int destId) {
		StarSystem sys = starSystem();
		if ( sys.transportSprite != null) {
			StarSystem destSys = sys.transportSprite.clickedDest();
			if ( destSys != null && destSys.id == destId)
				return sys.transportAmt();

			destSys = sys.transportSprite.hoveringDest();
			if ( destSys != null && destSys.id == destId)
				return 0;
		}
		if (transporting() && transport().destSysId() == destId)
			return (int) inTransport();
		return 0;
    }
    // Try to transport extra population to other plants.
    // Since 1.9 minimum cost to transport population is 10 BC which means
    // we have to transport in bunches of ~10 (configurable).
    // This introduces some restrictions:
    // We only transport when planet is fully built (eco, industry, etc).
    // (I won't wait for defenses)
    // We only transport limited distance.
    // Should we transport from hostile planets (?)
    // We chose targets more carefully.
    // Autotransport was Moved to Empire.autotransport()

	public int enemyPopApproachingSystem(boolean forUI)	{	// player call only
		if (forUI)
			return galaxy().enemyPopApproachingPlayerSystem(starSystem());
		else
			return starSystem().enemyPopApproachingSystem();
	}
	public int playerPopApproachingSystem(boolean forUI)	{	// player call only
		if (forUI)
			return galaxy().playerPopApproachingSystem(starSystem());
		else
			return planet.system.empirePopApproachingSystem(player().id);
	}
	private int incomingTransportsNextTurn(boolean forUI)	{	// player call only
		if (forUI)
			return galaxy().friendlyPopApproachingSystemNextTurn(starSystem());
		else
			return starSystem().friendlyPopApproachingNextTurn();
	}
//	public int enemyPopApproachingSystem()	{ return starSystem().enemyPopApproachingSystem(); }	// player call only
//	public int playerPopApproachingSystem()	{ return planet.system.empirePopApproachingSystem(player().id); }	// player call only
//	private int incomingTransportsNextTurn()	{ return starSystem().friendlyPopApproachingNextTurn(); }	// player call only
    private void buildStargate(final boolean wasPreviouslyBuildingStargate) {
        if (!this.shipyard().canBuildStargate()) {
            return;
        }
        // if the stargate build was already started (whether by governor or by the player),
        // then continue building it
		if (!wasPreviouslyBuildingStargate && !session().getGovernorOptions().shouldBuildGate(this))
			return;
        // don't build gate if planet production is below 300
        // Not sure about this one, now that maintenance is taken from global pool
//        if (production() < 300) {
//            return;
//        }
        Design first = this.shipyard().design();
        Design current = this.shipyard().design();
        while (!this.empire.shipLab().stargateDesign().equals(current)) {
            this.shipyard().goToNextDesign();
            current = this.shipyard().design();
            if (current.equals(first)) {
                System.out.println("unable to cycle to Shargate design");
                break;
            }
        }
        if (this.empire.shipLab().stargateDesign().equals(current)) {
            locked(Colony.SHIP, false);
            int needed = shipyard().maxAllocationNeeded();
            needed = min(needed, allocationRemaining() + allocation(RESEARCH));
            allocation(SHIP, needed);
        }
    }
	public boolean showTriggeredROI()	{
		GovernorOptions gov = govOptions();
		if (!gov.showTriggeredROI())
			return false;
		float industryBC = totalIncome() * allocation(Colony.INDUSTRY)/MAX_TICKS;
		float factoryNetCost = industry().bestFactoryCost(industryBC) / planet.productionAdj();
		float factoryNetROI	 = factoryNetProductivity() / factoryNetCost;
		float workerToFactoryROI = empire.workerProductivity() / tech().populationCost() / factoryNetROI;
		float workerToFactoryROILimit = gov.workerToFactoryROILimit();
		return workerToFactoryROI > workerToFactoryROILimit;
	}
	public static BufferedImage getBaseCoinImage(int width) {
		int w = width + width;

		BufferedImage buffer = new BufferedImage (w, w, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = buffer.createGraphics();

		g.setColor(new Color(255, 215, 0));
		g.fillOval(0, 0, w, w);

		int margin = ScaledInteger.s6;
		int coinTL = margin;
		int coinW = w - margin - margin;
		int coinBR = coinTL + coinW;

		Image img = GameSession.instance().session().galaxy().player().flagNorm();
		int imgH = img.getHeight(null);
		int imgW = img.getWidth(null);
		Composite prevComp = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.XOR, 0.4f));
		g.drawImage(img, coinTL, coinTL, coinBR, coinBR, 0, 0, imgW, imgH, null);
		margin = ScaledInteger.s4;
		coinTL = margin;
		coinW = w - margin - margin;
		coinBR = coinTL + coinW;
		g.setStroke(ScaledInteger.stroke3);
		g.drawOval(coinTL, coinTL, coinW, coinW);
		g.setComposite(prevComp);
		g.setStroke(ScaledInteger.stroke3);
		g.dispose();
		return buffer;
	}
	public boolean isGrowing()	{ // Player Only
		if (planet.isResourceNormal()) {
			if (planet.isAntaran())
				return currentProductionCapacity() <= govOptions().autospendMaxIndRatioAntaran();
			if (planet.isOrionArtifact())
				return currentProductionCapacity() <= govOptions().autospendMaxIndRatioOrion();
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioNormal();
		}

		if (planet.isResourceRich())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioRich();
		if (planet.isResourcePoor())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioPoor();
		if (planet.isResourceUltraRich())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioURich();
		if (planet.isResourceUltraPoor())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioUPoor();

		if (planet.isAntaran())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioAntaran();
		if (planet.isOrionArtifact())
			return currentProductionCapacity() <= govOptions().autospendMaxIndRatioOrion();

		return currentProductionCapacity() <= govOptions().autospendMaxIndRatioNormal();
	}
	private Colony colony()	{ return this; }

	public class ColonyBudget implements Serializable {
		private static final long serialVersionUID = 1L;
		private boolean colonyIsDeveloped, colonyIsGrowing;
		private int reserveNeededBC		= 0;
		private Integer governorBudgetBC= null; // What the governor would do
		private Integer playerBudgetBC	= null; // What the player want to force
		private float budgetSubsidiesBC	= 0;	// BC available to fill all or part of the budget

		public int resourcesSort()				{ return planet.resourcesSort(); }
		private void resetGrant(boolean govern)	{
			budgetSubsidiesBC(0);
			governorBudgetBC(null);
			updateReserveNeeded();
			if (govern)
				governIfNeeded();
		}
		private void resetRaise(boolean govern)	{
			if (govern)
				governIfNeeded();
		}
		private void updateReserveNeeded()	{ 
			if(isGovernor() && govAutoFundTag().isCrossed())
				reserveNeededBC(0);
			else
				reserveNeededBC(max(0, ceil(productionForecast() - rawReserveIncome())));
		}
		public void budgetReset(boolean shieldWithoutBases)	{ // For Ungoverned
			colonyIsDeveloped = isDeveloped(shieldWithoutBases);
			colonyIsGrowing	= isGrowing();
			updateReserveNeeded();
		}
		public void budgetReset(boolean shieldWithoutBases, boolean grant, boolean raise, boolean govern)	{
			govFundColonyUpdated();
			colonyIsDeveloped = isDeveloped(shieldWithoutBases);
			colonyIsGrowing	= isGrowing();
			boolean hasGrant = hasGrant();
			if (grant) {
				resetGrant(false);
				if (hasGrant)
					if (govern)
						governIfNeeded();
					else
						checkEcoAtClean();
			}
			if (raise)
				resetRaise(govern && !hasGrant);
		}
		public boolean hasGrant()	{ return playerBudgetBC()!=null || (governorBudgetBC()!=null && governorBudgetBC()>0) || budgetSubsidiesBC()!=0; }
		public boolean isNeedy()	{ return  hasGrant() || govFundColony(); }
		@Override public String toString()		{
			String str = name();
			str += " finalBudget: "	+ displayBudgetBC();
			str += " Subsidies: "	+ budgetSubsidiesBC();
			str += " Contribute: "	+ budgetContributeBC();
//			str += System.lineSeparator();
			str += " Taxed: "		+ budgetTaxedBC();
			str += " PlayerBudget: "	+ playerBudgetBC();
			str += " GovernorBudget: "	+ governorBudgetBC();
//			str += System.lineSeparator();
			str += " NextProduction: "	+ production();
			str += " ReserveNeeded: "	+ reserveNeededBC();
			str += " IsDeveloped: "		+ colonyIsDeveloped();
//			str += System.lineSeparator();
			return str;
		}
		public boolean hasProject()				{ return research().hasProject(); }
		public boolean noMinimumReserve()		{ return getFundFromReserve(); }
		public boolean isGovernorBudget()		{ return isGovernor() && govFundColony(); }
		public boolean isNewColony()			{ return isGrowing(); }
		public boolean isArtifact()				{ return planet.isArtifact(); }
		public boolean isOrionArtifact()		{ return planet.isOrionArtifact(); }
		public boolean isAntaran()				{ return planet.isAntaran(); }
		public boolean colonyIsDeveloped()		{ return colonyIsDeveloped; }
		public boolean isHighResource()			{ return planet.isHighResource(); }
		public float budgetContributeBC()		{ return empire.divertColonyExcessToResearch()? 0 : totalPlanetaryExcessSpending(0)/2;
		}
		public void transfertBudget(boolean carryUnfunded)	{
			// System.out.println("transfertBudget " + toString());
			final float transfered = empire.allocateReserve(colony(), budgetSubsidiesBC());
			if (budgetSubsidiesBC() - transfered > 1) {
				float mismatch = budgetSubsidiesBC() - transfered;
				System.out.println("Budget Transfert Mismatch: " + mismatch + " " + toString());
			}
			budgetSubsidiesBC(0);
			governorBudgetBC(null);
			updateReserveNeeded();
			if (carryUnfunded) {
				if (isPlayerBudget()) {
					playerBudgetBC(playerBudgetBC() - ceil(transfered));
					if (playerBudgetBC() < 1)
						playerBudgetBC(null);
					return;
				}
			}
			else
				playerBudgetBC(null);
		}
		public float tryToContribute(float goalProd, boolean toEco)	{
			int tick = research().allocation();
			if (tick == 0)
				return 0;
			float nextProduction = production();
			float maxAlloc = nextProduction * tick / MAX_TICKS;
			float ratio = min(1, goalProd / maxAlloc);
			int adjust = ceil(ratio * tick);
			research().adjustValue(-adjust);
			if (toEco) {
				ecology().adjustValue(adjust); 
				return adjust * nextProduction / MAX_TICKS /2;
			}
			else {
				industry().adjustValue(adjust); 
				return adjust * nextProduction / MAX_TICKS /2;
			}
		}
		public float resetExess(float goalProd, boolean fromEco, boolean fromInd)	{
			float totalIncome = totalIncome();
			int tickNeeded = ceil(MAX_TICKS * goalProd / totalIncome);
			int tickAdjust = 0;
			if (fromEco) {
				int ticks = ecology().allocation();
				int minTick = ecology().maxAllocationNeeded();
				int adj = ticks - minTick;
				if (adj > 0) {
					adj = min(adj, tickNeeded);
					ecology().adjustValue(-adj);
					research().adjustValue(adj);
					tickAdjust = adj;
					tickNeeded -= adj;
				}
			}
			if (fromInd) {
				int ticks = industry().allocation();
				int minTick = industry().maxAllocationNeeded();
				int adj = ticks - minTick;
				if (adj > 0) {
					adj = min(adj, tickNeeded);
					industry().adjustValue(-adj);
					research().adjustValue(adj);
					tickAdjust += adj;
				}
			}
			return tickAdjust * totalIncome / MAX_TICKS /2;
		}
		public boolean isSubjectToTaxes()		{ return subjectToTaxes(); }
		public float budgetTaxedBC()			{ return colonyTaxes(empire.empireTaxLevel()) / 2; }

		private Integer displayBudgetBC()		{
			if (isPlayerBudget())
				return playerBudgetBC();
			else if (hasGovernorBudget())
				return governorBudgetBC();
			else
				return 0;
		}

		public int noNullDisplayBudgetBC()		{ return displayBudgetBC() == null ? -1 : displayBudgetBC(); }
		public String displayBudgetBCStr()		{
			if (isPlayerBudget())
				return "*" + ceil(playerBudgetBC());
			else if (hasGovernorBudget())
				return Integer.toString(governorBudgetBC());
			else
				return "";
		}

		private boolean hasGovernorBudget()		{ return governorBudgetBC() != null; }
		public Integer governorBudgetBC()		{ return governorBudgetBC; }
		public void governorBudgetBC(Integer bc){ governorBudgetBC = bc; }

		public String budgetSubsidiesStr()		{ return budgetSubsidiesBC() == 0? "" : str((int)budgetSubsidiesBC()); }
		public float budgetSubsidiesBC()		{ return budgetSubsidiesBC; }
		private void budgetSubsidiesBC(float bc){ budgetSubsidiesBC = bc; }
		public void budgetSubsidiesAndGovern(float bc)	{
//			System.out.println("budgetSubsidiesAndGovern: name = " + name() + " BC = " + bc);
			budgetSubsidiesBC(bc);
			governIfNeeded();
		}

		public boolean isPlayerBudget()			{ return playerBudgetBC() != null; }
		public Integer playerBudgetBC()			{ return playerBudgetBC; }
		public void playerBudgetBC(Integer bc)	{ playerBudgetBC = bc; }

		private void reserveNeededBC(int bc)	{ reserveNeededBC = bc; }
		public int reserveNeededBC()			{ return reserveNeededBC; }
//		public int reserveNeededBC()			{ return max (0, ceil(nextProduction - rawReserveIncome())); }
		public void budgetizeRatio(float ratio)	{ playerBudgetBC(ceil(reserveNeededBC() * ratio)); }
		public void budgetizeNeeded()			{ playerBudgetBC(reserveNeededBC()); }
		public Color factoryRatioColor(Palette palette)	{
			if (colonyIsGrowing)
				return palette.white;
			if (colonyIsDeveloped)
				return palette.black;
			return palette.darkGray;
		}
	}

	public final class GovAutoFundTag implements ScaledInteger, Serializable	{
		private static final long serialVersionUID = 1L;
		private static final Color COIN_GOLD_COLOR	= new Color(255, 215, 0);
		private static final Color COIN_GRAY_COLOR	= new Color(160, 160, 160);
		private static final Color UNDEFINED_COLOR	= new Color(178, 124, 87);
		private static final Color GROWING_COLOR	= new Color(95, 255, 48);
		private static final Color ORDER_COLOR		= new Color(31, 63, 255);
		private static final Color URGENCY_COLOR	= new Color(160, 0, 160);
		private static final Color SHIP_COLOR		= new Color(15, 15, 15);
		private static final Color GRANTED_COLOR	= GROWING_COLOR;
		private static final int CROSSED	= -10;
		private static final int UNFUNDED	= 0;
		private static final int GROWING	= 10;
		private static final int ORDERS		= 20;
		private static final int URGENCY	= 30;
		private static final int SHIP_WORK	= 40;
		private static final int UNLIMITED	= 50;
		private static final int UNDEFINED	= 1000;

		private int fundingMandate = 0;
		private boolean canUseReserve = false;

		@Override public String toString()	{
			String str = name();
			str += " Can Use reserves: " + canUseReserve;
			str += " Mandate: " + fundingMandate;
			return str;
		}
		private static List<StarSystem> governedSystems(List<StarSystem> systems)	{
			List<StarSystem> governedSystems = new ArrayList<>();
			for (StarSystem sys: systems)
				if (sys.colony().isGovernor())
					governedSystems.add(sys);
			return governedSystems;
		}
		private static List<Integer> allowedFundingMandates(List<StarSystem> governedSystems)	{
			List<Integer> allowedFundingMandates = null;
			for (StarSystem sys: governedSystems)
				if (allowedFundingMandates == null)
					allowedFundingMandates = sys.colony().allowedMandates();
				else
					allowedFundingMandates.retainAll(sys.colony().allowedMandates());
			return allowedFundingMandates;
		}
		public static void toggle(MouseEvent e, List<StarSystem> systems)	{
			List<StarSystem> governedSystems = governedSystems(systems);
			boolean reserve = SwingUtilities.isRightMouseButton(e);
			boolean setToDefault = SwingUtilities.isMiddleMouseButton(e);
			if (reserve)
				toggleReserve(governedSystems);
			else if(setToDefault)
				setFunding(UNFUNDED, governedSystems);
			else {
				List<Integer> allowedMandate = allowedFundingMandates(governedSystems);
				Colony firstColony = governedSystems.get(0).colony();
				int newFundingMandate = firstColony.toggleMandate(allowedMandate);
				setFunding(newFundingMandate, governedSystems);
			}
		}
		private static void toggleReserve(List<StarSystem> governedSystems)	{
			Colony firstColony = governedSystems.get(0).colony();
			boolean newReserveState = !firstColony.govAutoFundTag().canUseReserve;
			for (StarSystem sys: governedSystems) {
				final Colony colony = sys.colony();
				colony.govAutoFundTag().canUseReserve = newReserveState;
				colony.empire.budget().makeBudgetColonyObsolete();
				colony.empire.budget().colonyBudget(sys);
			}
		}
		private static void setFunding(int mandate, List<StarSystem> governedSystems)	{
			for (StarSystem sys: governedSystems) {
				final Colony colony = sys.colony();
				colony.setFundingMandate(mandate);
				colony.empire.budget().colonyBudget(sys);
			}
		}
		private void toggle(MouseEvent e)	{
			boolean reserve = isRightClick(e);
			boolean setToDefault = isMidClick(e);
			if (reserve)
				toggleReserve();
			else if(setToDefault)
				fundingMandate = UNFUNDED;
			else
				fundingMandate = toggleMandates();
			if (isGovernor())
				empire.budget().colonyBudget(starSystem());
		}
		private boolean setFundingMandate(int mandate)	{
			if (allowedMandates().contains(mandate)) {
				fundingMandate = mandate;
				if (isGovernor())
					empire.budget().colonyBudget(starSystem());
				return true;
			}
			if (isGovernor())
				empire.budget().colonyBudget(starSystem());
			return false;
		}
		private int toggleMandates()	{
			int mandate = UNFUNDED;
			switch (fundingMandate) {
				case UNFUNDED:	if (isGrowing())	return GROWING;
				case GROWING:	if (hasOrders())	return ORDERS;
				case ORDERS:	if (hasUrgency())	return URGENCY;
				case URGENCY:	if (hasShipWork())	return SHIP_WORK;
				case SHIP_WORK:	return UNLIMITED;
				case UNLIMITED:	return CROSSED;
				case CROSSED:	return UNFUNDED;
			}
			return mandate;
		}
		private int toggleMandate(List<Integer> allowedMandates)	{ // For Multi-Selection
			int mandate = UNFUNDED;
			switch (fundingMandate) {
				case UNFUNDED:	if (allowedMandates.contains(GROWING))	return GROWING;
				case GROWING:	if (allowedMandates.contains(ORDERS))	return ORDERS;
				case ORDERS:	if (allowedMandates.contains(URGENCY))	return URGENCY;
				case URGENCY:	if (allowedMandates.contains(SHIP_WORK))return SHIP_WORK;
				case SHIP_WORK:	return UNLIMITED;
				case UNLIMITED:	return CROSSED;
				case CROSSED:	return UNFUNDED;
			}
			return mandate;
		}
		private List<Integer> allowedMandates()	{
			List<Integer> allowedMandate = new ArrayList<>();
			allowedMandate.add(CROSSED);
			allowedMandate.add(UNFUNDED);
			if (isGrowing())
				allowedMandate.add(GROWING);
			if (hasOrders())
				allowedMandate.add(ORDERS);
			if (hasUrgency())
				allowedMandate.add(URGENCY);
			if (hasShipWork())
				allowedMandate.add(SHIP_WORK);
			allowedMandate.add(UNLIMITED);
			return allowedMandate;
		}
		private boolean hasOrders()		{ return !orders.isEmpty(); }
		private boolean hasUrgency()	{
			return govUrgeBases || govUrgePop || govUrgeFactories || govUrgeShips || govUrgeBuildUp || govUrgeResearch;
		}
		private boolean hasShipWork()	{ return shipyard().buildLimit() > 0; }

		private int fundingMandate()	{ return fundingMandate; }
		private void toggleReserve()	{ canUseReserve = !canUseReserve; empire.budget().makeBudgetColonyObsolete(); }
		private boolean useReserve()	{ return canUseReserve && govFundColony(); }
		private boolean updateAndGetIsFunded()	{
			// check if there are changes and return the new state
			// debug = true;
			switch (fundingMandate) {
				case CROSSED:	return false;
				case UNFUNDED:	return false;
				case UNLIMITED:	return true;
				case GROWING:
					if (isGrowing()) {
						if (debug)
							System.out.println("Colony " + name() + " still IS_GROWING " + (int)(currentProductionCapacity() * 100) + "%");
						return true;
					}
					if (debug)
						System.out.println("Colony " + name() + " finished IS_GROWING " + (int)(currentProductionCapacity() * 100) + "%");
					break;
				case ORDERS:
					if (hasOrders()) {
						if (debug)
							System.out.println("Colony " + name() + " still has ORDERS");
						return true;
					}
					if (debug)
						System.out.println("Colony " + name() + " finished ORDERS");
					break;
				case URGENCY:
					if (hasUrgency()) {
						if (debug)
							System.out.println("Colony " + name() + " still has URGENCY");
						return true;
					}
					if (debug)
						System.out.println("Colony " + name() + " finished URGENCY");
					break;
				case SHIP_WORK:
					if (hasShipWork()) {
						if (debug)
							System.out.println("Colony " + name() + " still has SHIP_WORK");
						return true;
					}
					if (debug)
						System.out.println("Colony " + name() + " finished SHIP_WORK");
					break;
			}
			fundingMandate = UNFUNDED;
			return false;
		}
		public boolean isTagged()		{ return fundingMandate != UNFUNDED; }
		public boolean isCrossed()		{ return fundingMandate == CROSSED; }
		public boolean isFunded()		{ return fundingMandate > UNFUNDED; }
		public BufferedImage getCoinImage(int width) {
			return getCoinImage(width, empire(), fundingMandate, canUseReserve, budget().budgetSubsidiesBC() > 0);
		}
		public static BufferedImage getUndefinedCoinImage(int width, Species empire, Integer fundingMandate, Boolean canUseReserve) {
			if (fundingMandate == null)
				fundingMandate = UNDEFINED;
			return getCoinImage(width, empire, fundingMandate, canUseReserve, false);
		}
		private static BufferedImage getCoinImage(int width, Species empire, int fundingMandate, Boolean useReserve, boolean granted) {
			int w = width + width;

			BufferedImage buffer = new BufferedImage (w, w, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = buffer.createGraphics();
			empire.setRenderingHints(g);
			if (fundingMandate != UNFUNDED) {
				if (fundingMandate == UNDEFINED)
					g.setColor(UNDEFINED_COLOR);
				else
					g.setColor(COIN_GOLD_COLOR);
				g.fillOval(0, 0, w, w);

				int margin = w/8;
				int coinTL = margin;
				int coinW = w - margin - margin;
				int coinBR = coinTL + coinW;

				Image img = empire.flagNorm();
				float circleAlpha = 0.4f;
				float flagAlpha = empire.coinAlpha();
				int imgH = img.getHeight(null);
				int imgW = img.getWidth(null);
				Composite prevComp = g.getComposite();
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.XOR, flagAlpha));
				g.drawImage(img, coinTL, coinTL, coinBR, coinBR, 0, 0, imgW, imgH, null);
				g.setComposite(AlphaComposite.getInstance(AlphaComposite.XOR, circleAlpha));
				margin = w/12;
				coinTL = margin;
				coinW = w - margin - margin;
				coinBR = coinTL + coinW;
				g.setStroke(stroke3);
				g.drawOval(coinTL, coinTL, coinW, coinW);
				g.setComposite(prevComp);
				g.setStroke(stroke3);
				switch (fundingMandate) {
					case GROWING:
						g.setColor(GROWING_COLOR);
						g.drawOval(coinTL, coinTL, coinW, coinW);
						break;
					case ORDERS:
						g.setColor(ORDER_COLOR);
						g.drawOval(coinTL, coinTL, coinW, coinW);
						break;
					case URGENCY:
						g.setColor(URGENCY_COLOR);
						g.drawOval(coinTL, coinTL, coinW, coinW);
						break;
					case SHIP_WORK:
						g.setColor(SHIP_COLOR);
						g.drawOval(coinTL, coinTL, coinW, coinW);
						break;
					case CROSSED:
						g.setStroke(stroke4);
						g.setColor(Color.RED);
						int tl = s3;
						int w1 = w - tl - tl;
						g.drawOval(tl, tl, w1, w1);
						tl = w/4;
						w1 = w - tl;
						g.drawLine(tl, tl, w1, w1);
						g.dispose();
						return buffer;
					case UNDEFINED:
						String label = "?";
						g.setColor(Color.WHITE);
						g.setFont(FontManager.current().narrowFont(28));
						int sw = g.getFontMetrics().stringWidth(label);
						int x0 = (w-sw)/2;
						int y0 = s35;  
						g.drawString(label, x0, y0);
						break;
				}
				if (useReserve == null) {
					g.setStroke(stroke3);
					g.setColor(Color.RED);
					g.drawArc(coinTL, coinTL, coinW, coinW, 0, 45);
					g.drawArc(coinTL, coinTL, coinW, coinW, 135, 45);
				}
				else if (useReserve) {
					g.setStroke(stroke3);
					g.setColor(Color.RED);
					g.drawArc(coinTL, coinTL, coinW, coinW, 30, 120);
				}
			}
			else { // Unfunded
				g.setColor(COIN_GRAY_COLOR);
				g.fillOval(0, 0, w, w);
				int margin = w/8;
				int coinTL = margin;
				int coinW = w - margin - margin;
				int coinBR = coinTL + coinW;
	
				Image img =  empire.flagNorm();
				int imgH = img.getHeight(null);
				int imgW = img.getWidth(null);
				g.drawImage(img, coinTL, coinTL, coinBR, coinBR, 0, 0, imgW, imgH, null);
			}

			if (granted) {
				int dia = w/6;
				int tl = (w - dia)/2;
				g.setColor(GRANTED_COLOR);
				g.fillOval(tl, tl, dia, dia);
			}

			g.dispose();
			return buffer;
		}
	}
	public static final Comparator<ColonyBudget> INCREASING_BUDGET = (ColonyBudget c1, ColonyBudget c2) -> {
		return Float.compare(c1.reserveNeededBC(), c2.reserveNeededBC());
	};
	public static final Comparator<ColonyBudget> DECREASING_BUDGET = (ColonyBudget c1, ColonyBudget c2) -> {
		return Float.compare(c2.reserveNeededBC(), c1.reserveNeededBC());
	};
	public static final class CoinAdvisor implements IAdvisor {
		public static  BufferedImage getSubsidiesInstruction ()	{
			int imgWidth	= s400;
			int imgHeight	= s700;
			int coinSide	= s25;
			int coinStep	= coinSide + s3;

			BufferedImage img = new BufferedImage(imgWidth, imgHeight, BufferedImage.TYPE_INT_ARGB);
			Graphics2D gi = (Graphics2D) img.getGraphics();
			ADVISOR.setHiRenderingHints(gi);

			String[] keys = {
					"ALLOCATE_SUBSIDIES_ORDER",
					"ALLOCATE_SUBSIDIES_SHIPYARD",
					"ALLOCATE_SUBSIDIES_GROWING",
					"ALLOCATE_SUBSIDIES_URGENCY",
					"ALLOCATE_SUBSIDIES_GRANTED",
					"ALLOCATE_SUBSIDIES_DRAW",
					"ALLOCATE_SUBSIDIES_UNLIMITED",
					"ALLOCATE_SUBSIDIES_ALLOCATE",
					"ALLOCATE_SUBSIDIES_DEFAULT",
					"ALLOCATE_SUBSIDIES_NONE"
					};
			Species species = ADVISOR.getSpecies();
			BufferedImage[] coins = {
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.ORDERS,	 false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.SHIP_WORK, false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.GROWING,	 false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.URGENCY,	 false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.UNLIMITED, false, true),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.UNLIMITED, true,  false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.UNLIMITED, false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.UNLIMITED, false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.UNFUNDED,  false, false),
					GovAutoFundTag.getCoinImage(coinSide, species, GovAutoFundTag.CROSSED,	 false, false)
					};
			int[] yLines = new int[keys.length];
			int y = imgHeight;
			int xCoin = 0;
			int xText = coinSide + TEXT_MARGIN;
			int textWidth	= imgWidth - xText;
			int maxTextW	= 0;
			int coinDY = RotPUI.scaledSize(IAdvisor.advisorFontSize.get()) /4;

			for (int i=0; i<keys.length ; i++) {
				// Init text and get height
				ADVISOR.initGuideBox(gi, ADVISOR.text(keys[i]), textWidth, 0);

				// Get Location
				y = Math.min(y - coinStep, y - GUIDE_BOX.getHeight());
				yLines[i] = y;
				maxTextW = Math.max(maxTextW, GUIDE_BOX.getWidth());

				// Draw coin
				int imgH = coins[i].getHeight();
				int imgW = coins[i].getWidth();
				gi.setColor(Color.BLACK);
				int yCoin = y + coinDY;
				gi.fillOval(xCoin, yCoin, coinSide, coinSide);
				gi.drawImage(coins[i], xCoin, yCoin, xCoin + coinSide, yCoin + coinSide, 0, 0, imgW, imgH, null);

				// draw text
				gi.translate(xText, y);
				GUIDE_BOX.paint(gi);
				gi.translate(-xText, -y);
			}

			// head
			maxTextW += xText;
			ADVISOR.initGuideBox(gi, ADVISOR.text("ALLOCATE_SUBSIDIES_HEAD"), maxTextW, 0);
			xText = (maxTextW - GUIDE_BOX.getWidth())/2;
			y -= GUIDE_BOX.getHeight()+s5;
			gi.translate(xText, y);
			GUIDE_BOX.paint(gi);
			gi.translate(-xText, -y);

			// draw lines
			int lineX1 = coinSide/2;
			int lineX2 = maxTextW - lineX1;
			gi.setColor(SystemPanel.whiteText);
			for (int i=0; i<yLines.length ; i++) {
				gi.drawLine(lineX1, yLines[i], lineX2, yLines[i]);
			}
			gi.dispose();
			return img.getSubimage(0, y, maxTextW, imgHeight-y);
		}
	}
//	public interface IProdReport	{
//		float colTotalProductionIncome();
//		float colMaxReserveIncome();
//		float colTotalIncome();
//		float colProduction();
//	}
	public static record PopData (
			Colony colony,
			float planetSize,	// !!! probably not required
			float population,
			float inTransport,			// Population ready to leave
			float workingPopulation,	// Population before all the "nextTurn()" were called
			float naturalGrowth,	// !!! probably not required
			float incomingTransports,	// Long term Transports
			float longTermPopulation	// Population after all friendly transport landed
			) {}
	public static PopData createCurrentPopulation(Colony c)	{
		final float population	= c.population();
		final float inTransport	= c.inTransport();
		final float workingPopulation	= population - inTransport;
		final float naturalPopGrowth	= c.planet.normalPopGrowth(workingPopulation);
		final float incomingTransports	= c.planet.system.friendlyPopApproachingLongTerm(); // probably not required there
		final float longTermPopulation	= population + incomingTransports; // TODO

		return new PopData(
				c,
				c.planet.currentSize(),	// !!! probably not required
				population,
				inTransport,
				workingPopulation,
				naturalPopGrowth,	// !!! probably not required
				incomingTransports,	// !!! probably not required
				longTermPopulation
				);
	}
	public static PopData createUpcomingPopulation(Colony c, UpcomingData upcomingData)	{ // TODO
		PopData current = c.colPopulations().current();
		final float workingPopulation	= current.population + upcomingData.friendlyNewPopNextTurn;
		final float naturalGrowth		= c.planet.normalPopGrowth(workingPopulation);
		final float population			= workingPopulation + naturalGrowth; // TODO account for forced growth
		final float incomingTransports	= upcomingData.friendlyNewPopMidTerm;
		final float longTermPopulation	= population + incomingTransports; // TODO

		return new PopData(
				c,
				current.planetSize,
				population,
				0,
				workingPopulation,
				naturalGrowth,
				incomingTransports,
				longTermPopulation
				);
	}
	public class ColonyPopulations	{
		PopData current;

		public PopData getPopulation(boolean isUpcoming)	{ return isUpcoming? upcoming() : current(); }
		public PopData current()	{
			if (current == null)
				current = createCurrentPopulation(colony());
			return current;
		}
		public PopData upcoming()	{ return planet.system.upcomingData().upcoming(colony()); }
	}
}
