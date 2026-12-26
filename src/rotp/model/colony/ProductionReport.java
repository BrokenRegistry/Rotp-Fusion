package rotp.model.colony;

public class ProductionReport	{ // Player only
	protected final Colony colony;
	protected final float currentSize, currentPop, inTransport;
	protected final float workerProductivity, reserveIncome;
	protected Integer nextTurnTransport, midTermTransport, incomingTransports;
	protected Float longtermMissingPop;
	protected float workingPopulation, workerProduction, production;
	protected int usedFactories;
	protected float totalProductionIncome, maxReserveIncome, totalIncome;

	ProductionReport(Colony col)	{
		colony = col;
		currentSize	= colony.planet.currentSize();
		currentPop	= colony.population();
		inTransport	= colony.inTransport();
		reserveIncome	= colony.reserveIncome();
		workerProductivity	= colony.empire().workerProductivity();
	}
	ProductionReport(Colony col, float size, float pop, float inTr, float wProd, float rsvInc)	{
		colony = col;
		currentSize	= size;
		currentPop	= pop;
		inTransport	= inTr;
		reserveIncome	= rsvInc;
		workerProductivity	= wProd;
	}

	float longtermMissingPop()	{
		if (longtermMissingPop == null)
			longtermMissingPop = currentSize - currentPop + inTransport - incomingTransports();
		return longtermMissingPop;
	}
	int incomingTransports()	{
		if (incomingTransports == null)
			initTransports();
		return incomingTransports;
	}
	int midTermTransport()	{
		if (midTermTransport == null)
			initTransports();
		return midTermTransport;
	}
	int nextTurnTransport()	{
		if (nextTurnTransport == null)
			initTransports();
		return nextTurnTransport;
	}
	void initTransports()	{
		nextTurnTransport	= colony.planet.system.friendlyPopApproachingNextTurn();
		midTermTransport	= colony.planet.system.friendlyPopApproachingMidTerm();
		incomingTransports	= nextTurnTransport + midTermTransport;
		longtermMissingPop	= currentSize - currentPop + inTransport - incomingTransports;
	}
}

class CurrentProductionReport extends ProductionReport	{ // Player only
	CurrentProductionReport(Colony col)	{
		super(col);
		workingPopulation	= currentPop - inTransport;	// also old way workingPop
		usedFactories		= colony.usedFactories(workingPopulation);
		workerProduction	= workingPopulation *  workerProductivity;
		production			= workerProduction + usedFactories;
		maxReserveIncome	= Math.min(production, reserveIncome);
		totalProductionIncome = colony.totalProductionIncome();
		totalIncome	= totalProductionIncome + maxReserveIncome;
	}
	CurrentProductionReport(Colony col, float size, float pop, float inTr, float wProd, float rsvInc)	{
		super(col, size, pop, inTr, wProd, rsvInc);
		workingPopulation	= currentPop - inTransport;	// also old way workingPop
		usedFactories		= colony.usedFactories(workingPopulation);
		workerProduction	= workingPopulation *  workerProductivity;
		production			= workerProduction + usedFactories;
		maxReserveIncome	= Math.min(production, reserveIncome);
		totalProductionIncome = colony.totalProductionIncome();
		totalIncome	= totalProductionIncome + maxReserveIncome;
	}
}

class UpcomingProductionReport extends ProductionReport	{ // Player only
	private final CurrentProductionReport cpr;

	UpcomingProductionReport(Colony col)	{
		super(col);
		cpr = new CurrentProductionReport(colony, currentSize, currentPop, inTransport, workerProductivity, reserveIncome);
		initTransports();

		workingPopulation	= nextTurnTransport + cpr.workingPopulation;
		usedFactories		= colony.usedFactories(workingPopulation);
		workerProduction	= workingPopulation * workerProductivity;
		production			= workerProduction + usedFactories;
		maxReserveIncome	= Math.min(production, reserveIncome);
		float gross2Net		= colony.inRebellion() ? 1f : cpr.totalProductionIncome / cpr.production;
		totalProductionIncome = production * gross2Net;
		totalIncome	= totalProductionIncome + maxReserveIncome;
	}
}
