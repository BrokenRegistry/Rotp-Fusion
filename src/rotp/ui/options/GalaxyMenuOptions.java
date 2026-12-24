package rotp.ui.options;

import java.util.Arrays;

import rotp.model.game.SafeListPanel;
import rotp.model.game.SafeListParam;

public final class GalaxyMenuOptions extends AbstractOptionsSubUI {
	static final 		String OPTION_ID = "GALAXY_SUBUI";
	public static final String GALAXY_ID = OPTION_ID;
	
	@Override public String optionId()			{ return OPTION_ID; }

	@Override public SafeListPanel optionsMap()	{
		SafeListPanel map = new SafeListPanel(OPTION_ID);
		map.add(optionsGalaxy());
		return map;
	}
	static SafeListParam optionsGalaxy()	{
		return new SafeListParam(GALAXY_ID,
			Arrays.asList(
					showNewRaces,
					globalCROptions,
					useSelectableAbilities,
					galaxyRandSource,
					previewNebula,
					empiresSpreadingFactor,

					LINE_SPACER_25,
					randomNumStarsLim1,
					randomNumStarsLim2,

					LINE_SPACER_25,
					randomNumStarsPerEmpLim1,
					randomNumStarsPerEmpLim2,

					LINE_SPACER_25,
					randomNumAliens,
					randomNumAliensLim1,
					randomNumAliensLim2,
					dynStarsPerEmpire // This one is a duplicate, but it helps readability
					));
	}
}
