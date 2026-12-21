package rotp.model.empires.species;

import static java.awt.GridBagConstraints.CENTER;
import static java.awt.GridBagConstraints.EAST;
import static java.awt.GridBagConstraints.HORIZONTAL;
import static java.awt.GridBagConstraints.NONE;
import static java.awt.GridBagConstraints.NORTH;
import static java.awt.GridBagConstraints.NORTHWEST;
import static java.awt.GridBagConstraints.REMAINDER;
import static java.awt.GridBagConstraints.SOUTH;
import static java.awt.GridBagConstraints.SOUTHEAST;
import static java.awt.GridBagConstraints.WEST;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import static rotp.model.game.IBaseOptsTools.LIVE_OPTIONS_FILE;
import static rotp.model.game.IMainOptions.speciesDirectory;
import static rotp.model.ships.ShipDesign.HUGE;
import static rotp.model.ships.ShipDesign.LARGE;
import static rotp.model.ships.ShipDesign.MEDIUM;
import static rotp.model.ships.ShipDesign.SMALL;
import static rotp.ui.util.IParam.baseSeparator;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import rotp.Rotp;
import rotp.model.ai.AIList;
import rotp.model.empires.Empire;
import rotp.model.empires.species.DNAFactory.RaceList;
import rotp.model.empires.species.SpeciesSettings.AllSpeciesAttributes;
import rotp.model.empires.species.SpeciesSettings.AvatarKey;
import rotp.model.empires.species.SpeciesSettings.PreferredShipSet;
import rotp.model.empires.species.SpeciesSettings.PreferredShipSize;
import rotp.model.empires.species.SpeciesSettings.PrefixSufix;
import rotp.model.empires.species.SpeciesSettings.RaceKey;
import rotp.model.game.DynOptions;
import rotp.model.game.IGameOptions;
import rotp.model.ships.ShipImage;
import rotp.model.ships.ShipLibrary;
import rotp.ui.BasePanel;
import rotp.ui.RotPUI;
import rotp.ui.components.RComboBox;
import rotp.ui.components.RLabel;
import rotp.ui.components.RSeparator;
import rotp.ui.components.RotPButtons;
import rotp.ui.components.RotPButtons.RButton;
import rotp.ui.components.RotPComponents;
import rotp.ui.game.GameUI;
import rotp.ui.game.GuideUI;
import rotp.ui.game.GuideUI.IGuide;
import rotp.ui.game.SetupGalaxyUI;
import rotp.ui.main.SystemPanel;
import rotp.ui.races.RacesUI;
import rotp.ui.util.IParam;
import rotp.ui.util.ListDialogUI;
import rotp.util.AnimationManager;
import rotp.util.Base;
import rotp.util.FontManager;
import rotp.util.ImageManager;

public final class DNAWorkshopUI extends BasePanel implements RotPComponents {//, KeyListener {
	private static final long serialVersionUID = 1L;
	private static final String ROOT		= DNAFactory.ROOT;
	private static final int BUTTON_SEP_H	= s5;
	private static final int BUTTON_SEP_W	= s10;
	private static final int LEFT_MARGIN	= s20;
	private static final int RIGHT_MARGIN	= LEFT_MARGIN;
	private static final int VERTICAL_GAP	= s5;
	private static final int BORDER_WIDTH	= s15;

	private static final String	TOTAL_COST_KEY	= ROOT + "GUI_COST";
	private static final String	MALUS_COST_KEY	= ROOT + "GUI_MALUS";
	private static final Color	COST_COLOR		= SystemPanel.blackText;
	private static final Color	MALUS_COLOR		= SystemPanel.redText;
	private static final int	COST_FONT_SIZE	= 18;
	private	static final Font	DESC_FONT		= FontManager.current().narrowFont(14);
	private static final int	ANIM_DIVISOR	= 3;
	private static final int	BG_ALPHA		= 200;

	private final Object lock = new Object();

	private boolean allowEdit;
	private DNAFactory dnaFactory;
	private Image backImage;

	// Panels
	private final DNAWorkshopUI workshop;
	private ContentPanel contentPane;
	private CostPanel	 costPanel;
	private FleetPanel	 fleetPanel;
	private RButton		 empireAIButton;

	// private working
	private boolean oldTooltipState;
	private boolean animateFleet = true;
	private	List<Integer> spacerList;
	private List<Integer> columnList;
	private List<ICRSettings<?>> settingList, randomGeneratorList;
	private AvatarKey avatarKey;
	private PreferredShipSet prefFleet;
	private PreferredShipSize prefSize;
	private RaceKey raceKey;
	private int settingSize, hMargin, wMargin;
	private String emptyDescription;

	private RSettingPanel hasPopUp;
	private RaceList raceList;

	public DNAWorkshopUI()	{
		workshop = this;
		setName("CustomSpeciesUI");
		setOpaque(true);
	}
	public void init(boolean allowEdit) { //, DynOptions speciesOptions)	{
		this.allowEdit	= allowEdit;
		oldTooltipState	= isTooltipEnabled();
		setTooltipEnabled(false);
		setEnabled(true);
		setVisible(true);
		enterGuide(this);
		this.removeAll();
		setLayout(new GridBagLayout());
		setGuideColors(GameUI.loadHoverBackground(), Color.BLACK);

		addVariableSpace(this, 0, 0);
		contentPane	= new ContentPanel(allowEdit);
		hMargin = unscaled(Rotp.winH())-Rotp.IMG_H;
		if (hMargin > 0)
			hMargin = scaled(hMargin)/2;

		wMargin = unscaled(Rotp.winW())-Rotp.IMG_W;
		if (wMargin > 0)
			wMargin = scaled(wMargin)/2;
		add(contentPane, newGbc(1,1, 1,1, 0,0, SOUTHEAST, NONE, new Insets(0, 0, hMargin, wMargin), 0,0));
		fleetPanel = new FleetPanel(new Dimension(scaled(368), scaled(230)));
		add(fleetPanel, newGbc(0,0, 0,2, 0,0, NORTHWEST, NONE, new Insets(hMargin + s15, wMargin + s25, 0, 0), 0,0));

		if (allowEdit)
			dnaFactory().setSettingTools(guiOptions().selectedPlayerCustomRace());
		else
			species().initCRToShow(dnaFactory());
		emptyDescription = htmlText("CUSTOM_RACE_EMPTY_DESCRIPTION");

		backImage = null;
		refreshPanel(true);
	}
	public void returnFromNameEditor(boolean cancelled)	{
		dnaFactory().postNameEditor(cancelled);
		setGuideColors(GameUI.loadHoverBackground(), Color.BLACK);
		refreshAll();
	}
	private RacesUI racesUI()	{ return RotPUI.instance().racesUI(); }
	private Species species()	{ return racesUI().selectedEmpire(); }
	// ========================================================================
	// #=== Main Methods
	//
	private String totalCostStr()	{ return text(TOTAL_COST_KEY, Math.round(dnaFactory().getTotalCost())); }
	private String malusCostStr()	{ return text(MALUS_COST_KEY, Math.round(dnaFactory().getMalusCost())); }
	private void initLists() {
		columnList	= dnaFactory().columnList();
		spacerList	= dnaFactory().spacerList();
		settingList	= dnaFactory().settingList();
		settingSize	= settingList.size();
		raceList	= dnaFactory().initRaceList();
		randomGeneratorList = dnaFactory().guiList();

		for (ICRSettings<?> setting : settingList) {
			if (setting instanceof AvatarKey)
				avatarKey = (AvatarKey) setting;
			else if (setting instanceof PreferredShipSet)
				prefFleet = (PreferredShipSet) setting;
			else if (setting instanceof PreferredShipSize)
				prefSize = (PreferredShipSize) setting;
			else if (setting instanceof RaceKey)
				raceKey = (RaceKey) setting;
		}
	}
	private void close()	{
		buttonClick();
		setTooltipEnabled(oldTooltipState);
		leaveGuide();
		descriptionPane.setActive(false);

		if (allowEdit)
			RotPUI.instance().selectSetupRacePanel();
		else
			RotPUI.instance().returnToDiplomacyPanel();

		setVisible(false);
		setEnabled(false);
		removeAll();
		randomGeneratorList	= null;
		dnaFactory	= null;
		contentPane	= null;
		costPanel	= null;
		fleetPanel	= null;
		backImage	= null;
		columnList	= null;
		spacerList	= null;
		settingList	= null;
		avatarKey	= null;
		prefFleet	= null;
		raceKey		= null;
		raceList	= null;
	}
	private void refreshAll()	{
		backImage = null;
		refreshPanel(true);
		workshop.repaint();
	}
	private void refreshPanel(boolean forced)	{ contentPane.settingsPane.updatePanel(forced); }
	private void reloadRaceList(boolean foldersRework) {
		raceList.reload(foldersRework);
		contentPane.settingsPane.gmoSelection.updateList(raceList.getListForUI());
		// refreshAll(); // BR: !!! NO DO NOT REFRESH HERE, it's to early for some callers (Save To File)
	}
	private Rectangle getLocationOnScreen(JComponent c)	{
		return new Rectangle(c.getLocationOnScreen(), c.getSize());
	}
	private boolean isInside(MouseEvent e, JComponent c)	{
		return getLocationOnScreen(c).contains(e.getLocationOnScreen());
	}
	private Image backImage()	{
		if (backImage == null) {

			int blank = unscaled(Rotp.winW())-Rotp.IMG_W;
			if (blank > 0)
				blank = scaled(blank)/2;

			int w = getWidth();
			int h = getHeight();
			backImage = createImage(w, h);
			Graphics2D g = (Graphics2D) backImage.getGraphics();
			setRenderingHints(g);
			BufferedImage starBG = newStarBackground(this, w, h);
			g.setColor(Color.BLACK);
			g.fillRect(0, 0, w, h);
			g.drawImage(starBG, 0, 0, w, h, this);

			// draw avatar
			if (!allowEdit) {
				// draw background image
				BufferedImage labImg = species().laboratory();
				int sw = Rotp.IMG_W;
				int sh = Rotp.IMG_H;
				g.drawImage(labImg, wMargin,hMargin, w-wMargin,h-hMargin, 0,0, sw,sh, null);

				// draw avatar
				int dy2 = h - hMargin;
				int dy1 = dy2 - scaled(4*sh/6);
				int dx2 = scaled(4*sw/6);
				species().resetScientist();
				Image avatarImg = species().scientistQuiet();
				g.drawImage(avatarImg, wMargin,dy1, wMargin+dx2,dy2, 0,0, sw, sh, null);
			}
			else if (avatarKey.isDefaultValue()) {
				// draw background image
				String key = random(new String[] {"LANDSCAPE_RUINS_ANTARAN", "LANDSCAPE_RUINS_ORION", "DERELICT_SHIP"});
				Image ruinImg = ImageManager.current().image(key);
				g.drawImage(ruinImg, 0,0, w, h, 0, 0, ruinImg.getWidth(this), ruinImg.getHeight(this), null);
			}
			else {
				Race avatar = Species.getAnim(avatarKey.settingValue());
				// draw background image
				BufferedImage labImg = avatar.laboratory();
				int sw = Rotp.IMG_W;
				int sh = Rotp.IMG_H;
				g.drawImage(labImg, wMargin,hMargin, w-wMargin,h-hMargin, 0,0, sw,sh, null);

				// draw avatar
				int dy2 = h - hMargin;
				int dy1 = dy2 - scaled(4*sh/6);
				int dx2 = scaled(4*sw/6);
				avatar.resetScientist();
				Image avatarImg = avatar.scientistQuiet();
				g.drawImage(avatarImg, wMargin,dy1, wMargin+dx2,dy2, 0,0, sw, sh, null);
			}

			// draw Title
			String title = guiTitle();
			g.setFont(narrowFont(50));
			int sw = g.getFontMetrics().stringWidth(title);
			int cw = contentPane.getWidth();
			int cx = contentPane.getX();
			int cy = contentPane.getY();
			int x = cx + (cw-sw)/2;
			drawBorderedString(g, title, 2, x, cy - s10, Color.darkGray, Color.white);

			g.dispose();
		}
		return backImage;
	}

	@Override public void paintComponent(Graphics g)	{
		super.paintComponent(g);
		setHiRenderingHints(g);
		int w = getWidth();
		int h = getHeight();
		g.drawImage(backImage(), 0, 0, w, h, this);
	}
	@Override public void keyReleased(KeyEvent e)	{
		switch(e.getKeyCode()) {
			case KeyEvent.VK_ESCAPE:
				setModifierKeysState(e);
				close();
				return;
			case KeyEvent.VK_G:
				IGuide.buttonGuideAction(null);
				return;
			default:
				super.keyReleased(e);
		}
	}
	@Override public String ambienceSoundKey()	{ return allowEdit? "UnspecifiedAction" : "ResearchAmbience"; }
	@Override public JComponent getComponent()	{ return this; }
	@Override public void animate()				{
		if (AnimationManager.current().playAnimations())
			if (animateFleet && animationCount() % ANIM_DIVISOR == 0)
				fleetPanel.repaint();
	}
	// -#-
	// ========================================================================
	// #=== getters and setters
	//
	private void dnaFactory(DNAFactory sf)	{ this.dnaFactory = sf; }
	private DNAFactory dnaFactory()	{
		if (dnaFactory == null)
			dnaFactory(DNAFactory.getSkillsFactoryForEditor(this));
		return dnaFactory;
	}
	private boolean isGMO()		{ return racesUI().selectedEmpire().isCustomSpecies(); }
	private boolean isRandom()	{ return racesUI().selectedEmpire().isRandomized(); }
	private String guiTitleID()	{
		if (allowEdit)
			return ROOT + "GUI_TITLE";
		else
			if (isRandom())
				return ROOT + "SHOW_TITLE_RANDOM";
			else if (isGMO())
				return ROOT + "SHOW_TITLE_CUSTOM";
			else
				return ROOT + "SHOW_TITLE";
	}
	private String guiTitle()	{ return text(guiTitleID()); }
	// -#-
	// ========================================================================
	// #=== Event calls
	//
	@Override public void cancelHelp()	{
		if (hasPopUp != null)
			hasPopUp.highLighted(false);
		hasPopUp = null;
	}
	@Override public void advanceHelp()	{ 
		if (hasPopUp != null)
			hasPopUp.highLighted(false);
		hasPopUp = null;
	}
	private final class SettingListener extends MouseAdapter	{
		@Override public void mouseClicked(MouseEvent e)	{ }
		@Override public void mousePressed(MouseEvent e)	{ }
		@Override public void mouseReleased(MouseEvent e)	{ toggle(e); }
		@Override public void mouseEntered(MouseEvent e)	{ setDescBox(e); }
		@Override public void mouseExited(MouseEvent e)		{ clearDescBox(e); }
		@Override public void mouseDragged(MouseEvent e)	{ }
		@Override public void mouseMoved(MouseEvent e)		{ }
		@Override public void mouseWheelMoved(MouseWheelEvent w)	{ toggle(w); }

		private RSettingPanel panel(MouseEvent e)		{ return (RSettingPanel) e.getComponent(); }
		private void toggle(MouseWheelEvent w)	{
			if (allowEdit) {
				RSettingPanel panel = panel(w);
				ICRSettings<?> setting = panel.setting;
				if (setting instanceof AvatarKey || setting instanceof PreferredShipSet) {
					setting.toggle(w);
					backImage = null;
					panel.updateGui(true);
					workshop.repaint();
					setDescBox(w);
					return;
				}
				if (setting instanceof SettingString)
					return;
				else if (setting.toggle(w)) {
					refreshPanel(false);
					setDescBox(w);
					return;
				}
				panel.updateGui(true);
				setDescBox(w);
				if (!setting.hasNoCost()) {
					costPanel.updateCost();
					costPanel.paintImmediately();
					refreshPanel(false);
				}
			}
		}
		private void toggle(MouseEvent e)	{
			if (allowEdit) {
				RSettingPanel panel = panel(e);
				ICRSettings<?> setting = panel.setting;
				if (setting instanceof AvatarKey || setting instanceof PreferredShipSet) {
					setting.toggle(e, workshop);
					backImage = null;
					panel.updateGui(true);
					workshop.repaint();
					setDescBox(e);
					return;
				}
				if (setting instanceof PrefixSufix) {
					setting.toggle(e, workshop);
					return;
				}
				if (setting instanceof SettingString) {
					selectNamesAction(null);
					return;
				}
				if (setting.isBullet())
					panel.setBullet(e);
				else
					setting.toggle(e, workshop);
				panel.updateGui(true);
				refreshPanel(false);
				setDescBox(e);

				if (!setting.hasNoCost()) {
					costPanel.updateCost();
					costPanel.paintImmediately();
					refreshPanel(false);
				}
			}
		}
		private void setDescBox(MouseEvent e)	{
			RSettingPanel panel = panel(e);
			ICRSettings<?> setting = panel.setting;
			if (hasPopUp != null && panel != hasPopUp)
				hasPopUp.highLighted(false);
			hasPopUp = panel;
			panel.highLighted(true);
			String description = setting.getGuiDescription();
			descriptionPane.setText(description);
			GuideUI.open(panel, setting.getGuide());
		}
		private void clearDescBox(MouseEvent e)	{
			RSettingPanel panel = panel(e);
			if (!isVisible() || !panel.isVisible()) {
				panel.highLighted(false);
				GuideUI.close();
				descriptionPane.setText(emptyDescription);
				hasPopUp = null;
			}
			else if (!isInside(e, panel)) {
				panel.highLighted(false);
				GuideUI.close();
				descriptionPane.setText(emptyDescription);
				hasPopUp = null;
			}
			panel.setting.updateGui();
		}
		private void selectNamesAction(ActionEvent e)	{
			AllSpeciesAttributes settings = dnaFactory().preNameEditor();
			RotPUI.instance().selectNameEditorPanel(workshop, settings);
			workshop.setVisible(false);
			workshop.setEnabled(false);
		}
	}
	// -#-
	// ========================================================================
	// #=== Level 1: Content Panel (set as content pane to be able to access paintComponent to gives a background
	//
	private class ContentPanel extends BasePanel {
		private static final long serialVersionUID = 1L;
		private static final String NAME = "MainPanel";
		private SettingsPane settingsPane;

		ContentPanel(boolean allowEdit)	{
			setOpaque(false);
			setName(NAME);
			initLists();

			setLayout(new GridBagLayout());
			GridBagConstraints gbc;
			int x = 0;
			int y = 0;

			settingsPane = new SettingsPane(allowEdit);
			gbc = newGbc(x,y, 1,1, 0,0, EAST, NONE, new Insets(0, LEFT_MARGIN, 0, RIGHT_MARGIN), 0,0);
			add(settingsPane, gbc);

			// Description
			y++;
			gbc = newGbc(x,y, 1,1, 0,0, EAST, HORIZONTAL, new Insets(VERTICAL_GAP, LEFT_MARGIN, 0, RIGHT_MARGIN), 0,0);
			Color bgC = Base.setAlpha(GameUI.raceCenterColor(), BG_ALPHA);
			descriptionPane.init(bgC, SystemPanel.blackText, DESC_FONT, emptyDescription, 1, s41);
			descriptionPane.setActive(true);
			add(descriptionPane, gbc);

			// Bottom buttons
			y++;
			gbc = newGbc(x,y, 1,1, 0,0, EAST, HORIZONTAL, new Insets(VERTICAL_GAP, LEFT_MARGIN, VERTICAL_GAP, RIGHT_MARGIN), 0,0);
			add(new BottomPane(allowEdit), gbc);

			y++;
			BufferedImage blankLine = new BufferedImage(s20, s10, TYPE_INT_ARGB);
			JLabel picLabel = new JLabel(new ImageIcon(blankLine));
			add(picLabel, newGbc(x,y, 1,1, 0,0, EAST, HORIZONTAL, ZERO_INSETS, 0,0));
		}
	}
	// -#-
	// ========================================================================
	// === Level 2: ==> Settings Panel
	//
	private class SettingsPane extends JPanel	{
		private static final long serialVersionUID = 1L;

		private BufferedImage backImg;
		private int width, height;
		private List<RSettingPanel> settingPanelList = new ArrayList<>();
		private RComboBox<String> gmoSelection;

		SettingsPane(boolean allowEdit)	{ buildPanel(allowEdit); }
		@Override public void paintComponent(Graphics g) {
			super.paintComponent(g);
			int w = getWidth();
			int h = getHeight();
			setHiRenderingHints(g);
			g.drawImage(backImg(), 0, 0, w, h, this);
		}
		private void buildPanel(boolean allowEdit) {
			setOpaque(false);
			setLayout(new GridBagLayout());
			Color borderColor = Base.setAlpha(GameUI.setupShade(), BG_ALPHA/2);
			Border border = BorderFactory.createLineBorder(borderColor, BORDER_WIDTH);
			setBorder(border);

			// Min Size
			add(new JLabel(), newGbc(0, 0, 4,2, 0,0, CENTER, NONE, new Insets(scaled(540), scaled(680), 0, 0), 0,0));

			int side = s10;
			int[] settingWidth	= {s160, s160, s160, s160};
			int[] subPanelWidth	= {s180, s180, s180, s180};
			int x = 0;
			int y = 0;
			JPanel  subPanel = newSubPanel(subPanelWidth[x]);
			subPanel.setBorder(new EmptyBorder(s5, side, s5, 0));
			add(subPanel, newGbc(0,1, 1,1, 1,0, NORTH, NONE, ZERO_INSETS, 0,0));

			if (allowEdit) {
				RandomizePane rg = new RandomizePane();
				add(rg, newGbc(0,1, 1,1, 1,0, SOUTH, NONE, new Insets(0, side, side, 0), 0,0));

				add(new FolderSelectionPanel(s180), newGbc(x, y, 1,1, 0,0, CENTER, NONE, new Insets(side, s10, 0, 0), 0,0));
				y++;
				gmoSelection = newGMOSelection();
				subPanel.add(gmoSelection, newGbc(x, y, 1,1, 0,0, CENTER, HORIZONTAL, new Insets(s5, 0, side, 0), 0,0));
			}
			else {
				empireAIButton = newAIButton(empireAIButtonTxt());
				empireAIButton.setToolTipText(text(ROOT + "RACE_AI" + LABEL_DESCRIPTION));
				add(empireAIButton, newGbc(x, y, 1,1, 0,0, CENTER, NONE, new Insets(side, 0, side, 0), 0,0));
				y++;
			}

			Insets bulletInset = new Insets(0, 0, s5, 0);
			costPanel = new CostPanel(settingWidth[x]);
			add(costPanel, newGbc(1,1, 2,1, 1,0, SOUTH, HORIZONTAL, new Insets(0, side, side, 0), 0,0));
			y++;

			for (int i=0; i<settingSize; i++) {
				if (spacerList.contains(i)) {
					new RSeparator(subPanel, true, s2, null, 0, y ,0, s4, GameUI.loadHoverBackground());
					y++;
					//continue;
				}
				if (columnList.contains(i)) {
					// add empty space in the last column to gives space to the Total Value
					subPanel.add(new JLabel(), newGbc(0, y, 1,1, 0,0, SOUTH, NONE, new Insets(s30, 0, 0, 0), 0,0));
					x+=1;
					y = 0;
					subPanel = newSubPanel(subPanelWidth[x]);
					subPanel.setBorder(new EmptyBorder(side, 0, s5, x==3? side:0));
					add(subPanel, newGbc(x,0, 1,2, 1,0, NORTH, HORIZONTAL, new Insets(0, side, 0, 0), 1,0));
					//continue;
				}
				ICRSettings<?> setting = settingList.get(i);
				RSettingPanel settingPanel = new RSettingPanel(this, setting, settingWidth[x], new SettingListener());
				settingPanelList.add(settingPanel);
				if (setting.isBullet())
					subPanel.add(settingPanel, newGbc(0,y, REMAINDER,1, 1,0, WEST, HORIZONTAL, bulletInset, 0,0));
				else
					subPanel.add(settingPanel, newGbc(0,y, REMAINDER,1, 1,0, WEST, HORIZONTAL, ZERO_INSETS, 0,0));
				y++;
			}
		}
		private RComboBox<String> newGMOSelection()	{
			RComboBox<String> box = new RComboBox<>(raceList);
			box.setPopupLocation(SwingConstants.SOUTH);
			box.enableArrow(true);
			box.setMaximumRowCount(30);
			box.addActionListener(e -> gmoSelectionAction(e));
			return box;
		}
		private void gmoSelectionAction(ActionEvent evt)	{
			String prevValue = raceList.settingValue();
			String selection = (String) gmoSelection.getSelectedItem();
			if (selection == null)
				return;
			raceList.selectedValue(selection);
			// Test validity
			if (!raceList.settingValue().equals(selection)) {
				// May happen when clearing the list to reload a new one.
				// Toolkit.getDefaultToolkit().beep();
				reloadRaceList(false);
				raceList.selectedValue(prevValue);
			}
			refreshAll();
		}
		private void updatePanel(boolean forced)	{
			costPanel.updateCost();
			for(RSettingPanel pane : settingPanelList)
					pane.updateGui(forced);
		}
		private JPanel newSubPanel(int minWidth)	{
			JPanel panel = new JPanel();
			JLabel minWidthLabel = new JLabel();
			minWidthLabel.setPreferredSize(new Dimension(minWidth, 1));
			panel.add(minWidthLabel);
			panel.setOpaque(false);
			panel.setLayout(new GridBagLayout());
			panel.setAlignmentY(0);
			panel.setAlignmentX(0);
			return panel;
		}
		private BufferedImage backImg()	{
			int w = getWidth();
			int h = getHeight();
			if (backImg == null || w != width || h != height)
				initBackImg(w, h, BG_ALPHA);
			return backImg;
		}
		private void initBackImg(int w, int h, int alpha)	{
			width = w;
			height = h;
			backImg = new BufferedImage(w, h, TYPE_INT_ARGB);;
			Graphics2D g = backImg.createGraphics();
			setHiRenderingHints(g);
			g.setPaint(GameUI.modBackground(0, w, alpha));
			g.fillRect(0, 0, w, h);

			g.dispose();
		}
	}
	// ========================================================================
	// === Level 2: ==> BottomPane
	//
	private class BottomPane extends JPanel	{
		private static final long serialVersionUID = 1L;
		private BottomPane(boolean allowEdit) {
			setOpaque(false);
			setLayout(new GridBagLayout());
			int x = 0;
			int y = 0;
			add(newGuideButton(true), newGbc(x, y, 1,1, 0,0, EAST, NONE, new Insets(0, 0, BUTTON_SEP_H, BUTTON_SEP_W), 0,0));

			x++;
			addVariableSpace(this, x, y);

			if (allowEdit) {
				x++;
				add(newLoadPlayerButton(), newGbc(x, y, 1,1, 0,0, CENTER, NONE, new Insets(0, BUTTON_SEP_W, BUTTON_SEP_H, 0), 0,0));
				x++;
				add(newSetPlayerButton(), newGbc(x, y, 1,1, 0,0, CENTER, NONE, new Insets(0, BUTTON_SEP_W, BUTTON_SEP_H, 0), 0,0));
				x++;
				add(newSaveButton(), newGbc(x, y, 1,1, 0,0, CENTER, NONE, new Insets(0, BUTTON_SEP_W, BUTTON_SEP_H, BUTTON_SEP_W), 0,0));
			}

			x++;
			addVariableSpace(this, x, y);

			x++;
			add(newExitButton(), newGbc(x, y, 1,1, 0,0, WEST, NONE, new Insets(0, BUTTON_SEP_W, BUTTON_SEP_H, 0), 0,0));
		}
		private RButton newExitButton()		{
			RButton button = RotPButtons.newBigButton(ROOT + "BUTTON_EXIT", true);
			button.setLabelKey();
			button.setMinimumSize(new Dimension(s150, s30));
			button.addActionListener(evt -> exitAction(evt));
			return button;
		}
		private void exitAction(ActionEvent e)	{
			synchronized (lock) {
				close();
			}
		}

		private RButton newLoadPlayerButton()	{
			RButton button = RotPButtons.newBigButton(ROOT + "LOAD_PLAYER", true);
			button.setMinimumSize(new Dimension(s150, s30));
			button.setLabelKey();
			button.addActionListener(evt -> loadPlayerAction(evt));
			return button;
		}
		private void loadPlayerAction(ActionEvent e)	{
			synchronized (lock) {
				buttonClick();
				IGameOptions opts = guiOptions();
				DynOptions player = opts.selectedPlayerCustomRace();
				dnaFactory().initSkillsForEditor(player);
			}
			refreshAll();
		}

		private RButton newSetPlayerButton()	{
			RButton button = RotPButtons.newBigButton(ROOT + "GUI_SELECT", true);
			button.setMinimumSize(new Dimension(s150, s30));
			button.setLabelKey();
			button.addActionListener(evt -> setPlayerAction(evt));
			return button;
		}
		private void setPlayerAction(ActionEvent e)	{
			synchronized (lock) {
				buttonClick();
				IGameOptions opts = guiOptions();
				DynOptions player = dnaFactory().getAsOptions();
				opts.selectedPlayerCustomRace(player);
				opts.selectedPlayerIsCustom(true);
				String anim = dnaFactory().getPlayerAnim();
				if (anim != null)
					opts.selectedPlayerRace(anim);
				opts.saveOptionsToFile(LIVE_OPTIONS_FILE);
				dnaFactory().saveRace();
				reloadRaceList(false);
				dnaFactory().initSkillsForEditor(player);
			}
			refreshAll();
		}
		private RButton newSaveButton()	{
			RButton button = RotPButtons.newBigButton(ROOT + "GUI_SAVE", true);
			button.setMinimumSize(new Dimension(s150, s30));
			button.setLabelKey();
			button.addActionListener(evt -> saveAction(evt));
			return button;
		}
		private void saveAction(ActionEvent e)	{
			synchronized (lock) {
				buttonClick();
				String currentSpecies = raceKey.settingValue();
				dnaFactory().saveRace();
				reloadRaceList(false);
				raceList.selectedValue(currentSpecies);
			}
			refreshAll();
		}
	}
	// ========================================================================
	// === Level 3: ==> Folder selection
	//
	private class FolderSelectionPanel extends JPanel	{
		private static final long serialVersionUID = 1L;
		private FolderSelectionPanel(int width)	{
			setOpaque(false);
			setLayout(new GridBagLayout());
			add(newFolderButton(), newGbc(0, 0, 1,1, 0,0, WEST, NONE, new Insets(s10, 0, 0, 0), 0,0));
			addVariableSpace(this, 1, 0);
			add(newSampleButton(), newGbc(2, 0, 1,1, 0,0, EAST, NONE, new Insets(s10, 0, 0, 0), 0,0));

		}
		private RButton newFolderButton()	{
			RButton button = new RButton(ROOT + "BUTTON_FOLDER", RotPButtons.DEFAULT_FONT_SIZE);
			button.setMinimumSize(new Dimension(scaled(125), s10));
			button.setParam(speciesDirectory);
			button.setParent(workshop);
			button.setLabelKey();
			button.setListener(e -> selectFolderAction(e));
			return button;
		}
		private String selectFolderAction(MouseEvent e)	{
			if (e.getID() == MouseEvent.MOUSE_RELEASED) {
				synchronized (lock) {
					if (e.isControlDown())
						reloadRaceList(true);
					else
						reloadRaceList(false);
					dnaFactory().loadRace();
				}
				repaint();
			}
			return null;
		}
		private RButton newSampleButton()	{
			RButton button = new RButton(ROOT + "BUTTON_SAMPLE", RotPButtons.DEFAULT_FONT_SIZE);
			button.setMinimumSize(new Dimension(s10, s10));
			button.setParent(workshop);
			button.setLabelKey();
			button.setListener(e -> addSamplesAction(e));
			button.setText("⩢");
			int side = scaled(RotPButtons.DEFAULT_FONT_SIZE);
			int top = s1 + side/10;
			int bottom = s1 + side/20;
			Font font = new Font("SansSerif", Font.BOLD, side);
			button.setFont(font);
			button.setMargin(new Insets(top, s5, bottom, s5));
			return button;
		}
		private String addSamplesAction(MouseEvent e)	{
			if (e.getID() == MouseEvent.MOUSE_RELEASED) {
				dnaFactory().copyGMOSpeciesSamples();
				playAudioClip("SpecialClick");
				reloadRaceList(false);
			}
			return null;
		}
	}
	// ========================================================================
	// === Level 3: ==> Cost Panel
	//
	private class CostPanel extends JPanel implements RotPComponents	{
		private static final long serialVersionUID = 1L;
		RLabel totalCost, malusCost;
		private CostPanel(int width)	{
			setOpaque(false);
			Border border = BorderFactory.createLineBorder(SystemPanel.blackText,1);
			setBorder(border);
			setLayout(new GridBagLayout());
			setAlignmentY(0);
			setAlignmentX(0);
			BufferedImage blankLine = new BufferedImage(width, 1, TYPE_INT_ARGB);
			JLabel picLabel = new JLabel(new ImageIcon(blankLine));
			add(picLabel, newGbc(0,0, 2,0, 0,0, NORTH, NONE, new Insets(0, 0, 0, 0), 0,0));

			totalCost = new RLabel (totalCostStr(), COST_FONT_SIZE, COST_COLOR);
			totalCost.setOpaque(false);
			add(totalCost, newGbc(0,0, 1,0, 0,0, EAST, NONE, new Insets(0, 0, 0, 0), 0,0));

			malusCost = new RLabel (malusCostStr(), COST_FONT_SIZE, MALUS_COLOR);
			malusCost.setOpaque(false);
			add(malusCost, newGbc(1,0, 1,0, 0,0, WEST, NONE, new Insets(0, 0, 0, 0), 0,0));
		}
		private void updateCost()	{
			totalCost.setText(totalCostStr());
			malusCost.setText(malusCostStr());
		}
		@Override public JComponent getComponent()	{ return this; }
	}
	// ========================================================================
	// === Level 3: ==> Random Generator Panel
	//
	private class RandomizePane extends JPanel	{
		private static final long serialVersionUID = 1L;
		private List<RSettingPanel> settingPanelList = new ArrayList<>();
		private RandomizePane() {
			setOpaque(false);
			Border border = new LineBorder(Color.BLACK, 1);
			Border margin = new EmptyBorder(s10, s10, s10, s10);
			setBorder(new CompoundBorder(border, margin));
			setLayout(new GridBagLayout());
			int y = 0;
			add(newRandomGetButton(), newGbc(0, y, 1,1, 0,0, WEST, NONE, new Insets(0, 0, s10, 0), 0,0));
			add(newRandomPushButton(), newGbc(1, y, 1,1, 0,0, EAST, NONE, new Insets(0, 0, s10, 0), 0,0));

			int settingWidth = scaled(180);
			for (ICRSettings<?> setting : randomGeneratorList) {
				RSettingPanel settingPanel = new RSettingPanel(this, setting, settingWidth, new SettingListener());
				y++;
				add(settingPanel, newGbc(0,y, REMAINDER,1, 1,0, WEST, HORIZONTAL, ZERO_INSETS, 0,0));
				settingPanelList.add(settingPanel);
			}

			y++;
			add(newRandomizeButton(), newGbc(0, y, 2,1, 0,0, EAST, NONE, new Insets(s5, 0, 0, 0), 0,0));
		}
		private RButton newRandomGetButton()	{
			RButton button = RotPButtons.newButton(ROOT + "GUI_RANDOM_GET");
			button.setLabelKey();
			button.setMinimumSize(new Dimension(s65, s10));
			button.addActionListener(e -> randomGetAction());
			return button;
		}
		private RButton newRandomPushButton()	{
			RButton button = RotPButtons.newButton(ROOT + "GUI_RANDOM_PUSH");
			button.setLabelKey();
			button.setMinimumSize(new Dimension(s65, s10));
			button.addActionListener(e -> randomPushAction());
			return button;
		}
		private RButton newRandomizeButton()	{
			RButton button = RotPButtons.newBigButton(ROOT + "GUI_RANDOM", true);
			button.setMinimumSize(new Dimension(scaled(158), s10));
			button.setLabelKey();
			button.addActionListener(e -> randomizeAction());
			return button;
		}
		private void randomGetAction()	{
			IGameOptions opts = guiOptions();
			dnaFactory().randomTargetMax.set(opts.randomAlienRacesTargetMax());
			dnaFactory().randomTargetMin.set(opts.randomAlienRacesTargetMin());
			dnaFactory().randomMax.set(opts.randomAlienRacesMax());
			dnaFactory().randomMin.set(opts.randomAlienRacesMin());
			dnaFactory().randomUseTarget.set(opts.randomAlienRacesUseTarget());
			dnaFactory().randomSmoothEdges.set(opts.randomAlienRacesSmoothEdges());
			refreshPanel(true);
		}
		private void randomPushAction()	{
			IGameOptions opts = guiOptions();
			opts.randomAlienRacesTargetMax(dnaFactory().randomTargetMax.settingValue());
			opts.randomAlienRacesTargetMin(dnaFactory().randomTargetMin.settingValue());
			opts.randomAlienRacesMax(dnaFactory().randomMax.settingValue());
			opts.randomAlienRacesMin(dnaFactory().randomMin.settingValue());
			opts.randomAlienRacesUseTarget(dnaFactory().randomUseTarget.settingValue());
			opts.randomAlienRacesSmoothEdges(dnaFactory().randomSmoothEdges.settingValue());
		}
		private void randomizeAction()	{
			dnaFactory().randomizeRace(false);
			refreshPanel(true);
		}
	}
	// -#-
	// ========================================================================
	// #=== Other Specific Components definition : GMO Selection
	//
	private String selectAIFromList(String[] choiceArray, List<String> returnList, String initialLabel, IParam<?> param)	{
		String message = "Make your choice";
		String initialChoice = text(initialLabel);
		ListDialogUI dialog = RotPUI.instance().listDialog();
		dialog.init(
		this, getParent(),			// Frame & Location component
		message,					// Message
		"Empire AI selection",		// Title
		choiceArray,				// List
		initialChoice, 				// Initial choice
		"XXXXXXXXXXXXXXXX",			// long Dialogue
		true,						// isVertical
		-1, -1,						// Position
		scaled(220), scaled(220),	// size
		null, null,					// Font, Preview
		returnList,					// Alternate return
		param); 					// help parameter
		String input = dialog.showDialog(0);
		if (input == null)
		return initialChoice;
		return input;
	}
	private void playerAIBoxAction()	{
		AIList list			= IGameOptions.changePlayAIset();
		List<String> rList	= list.getAutoPlay();
		String[] choices	= list.getNames().toArray(new String[list.size()]);
		IGameOptions opts	= racesUI().options();
		String aiNewKey		= selectAIFromList(choices, rList, opts.selectedAutoplayOption(), opts.autoplay());
		opts.selectedAutoplayOption(aiNewKey);
		racesUI().selectedEmpire().changePlayerAI(aiNewKey);
		empireAIButton.setText(empireAIButtonTxt());
	}
	private void alienAIBoxAction()	{
		AIList list			= IGameOptions.changeAlienAIset();
		List<String> rList	= list.getAliens();
		String[] choices	= list.getNames().toArray(new String[list.size()]);
		Empire emp			= racesUI().selectedEmpire();
		String aiNewKey		= selectAIFromList(choices, rList, emp.getAiName(), SetupGalaxyUI.specificAI());
		emp.changeOpponentAI(aiNewKey);
		empireAIButton.setText(empireAIButtonTxt());
	}
	private void raceAIBoxAction()	{
		if (racesUI().selectedEmpire().isPlayer())
			playerAIBoxAction();
		else
			alienAIBoxAction();
		repaint();
	}
	private RButton newAIButton(String txt)	{
		RButton button = RotPButtons.newBigButton("", false);
		button.setText(txt);
		button.setMinimumSize(new Dimension(scaled(158), s10));
		button.setLabelKey();
		button.addActionListener(e -> raceAIBoxAction());
		return button;
	}
	protected String empireAIButtonTxt()	{
		if (racesUI().selectedEmpire().isPlayer())
			if (racesUI().selectedEmpire().isAIControlled())
				return racesUI().selectedEmpire().getAiName();
			else
				return text("SETUP_OPPONENT_AI_PLAYER");
		else
			return racesUI().selectedEmpire().getAiName();
	}

	// -#-
	// ========================================================================
	// #=== Other Classes: FleetPanel
	//
	private final class FleetPanel extends BasePanel implements RotPComponents, MouseListener, MouseWheelListener	{
		private static final long serialVersionUID = 1L;
		private static final int DRAG = 10;
		private Dimension size;
		private ShipLibrary sl = ShipLibrary.current();

		private FleetPanel(Dimension size)	{
			this.size = size;
			setOpaque(false);
			setAlignmentY(0);
			setAlignmentX(0);

			setVisible(true);
			setEnabled(true);
			addMouseListener(this);
			addMouseWheelListener(this);
		}
		@Override public Dimension getPreferredSize()		{ return size; }
		@Override public void paintComponent(Graphics g)	{
			if (prefFleet.isDefaultValue())
				return;
			setRenderingHints(g);
			int w = getWidth();
			int h = getHeight();
			fleetImage((Graphics2D) g, prefFleet.index(), w, h);
		}
		@Override public IParam<?> getParam()				{ return prefFleet; }
		@Override public JComponent getComponent()			{ return this; }
		@Override public void mouseClicked(MouseEvent evt)	{ }
		@Override public void mousePressed(MouseEvent evt)	{ }
		@Override public void mouseReleased(MouseEvent evt)	{
			if (SwingUtilities.isRightMouseButton(evt))
				prefFleet.toggle(evt, workshop);
			else if (SwingUtilities.isMiddleMouseButton(evt))
				prefFleet.toggle(evt, workshop);
			else if (evt.isControlDown())
				prefFleet.toggle(evt, workshop);
			else
				animateFleet = !animateFleet;
			mouseEntered(evt);
		}
		@Override public void mouseEntered(MouseEvent evt)	{
			String desc = text(ROOT + "FLEET_HELP");
			popGuide(prefFleet.getGuide() + baseSeparator() + desc, -s36, -s36);
			setDescription(desc);
		}
		@Override public void mouseExited(MouseEvent evt)	{
			hideGuide();
			clearDescription();
		}
		@Override public void mouseWheelMoved(MouseWheelEvent evt)	{
			prefFleet.toggle(evt);
			mouseEntered(evt);
		}

		private void fleetImage(Graphics2D g, int shipStyle, int w0, int h0)	{
			// Star background
			g.setColor(starBackgroundC());
			g.fillOval(0, 0, w0, h0);
			g.setClip(new Ellipse2D.Float(0, 0, w0, h0));	
			if(animationCount() % DRAG == 0)
				starScrollX++;
			drawStars(g, w0, h0);

			// Add cloud as nebulae
			int rule = AlphaComposite.SRC_OVER;
			float alpha = 0.25f;
			AlphaComposite comp = AlphaComposite.getInstance(rule , alpha);
			Composite oldComp = g.getComposite();
			g.setComposite(comp);
			Image cloud = icon("images/planets/Clouds_Inferno_02.png").getImage();
			g.drawImage(cloud, 0,0, w0,h0, 0,0, cloud.getWidth(this), cloud.getHeight(this), this);
			g.setComposite(oldComp);

			int xc = w0/2;
			int x3 = w0/3;
			int x4 = w0/4;
			int x5 = w0/5;
			int ex = 2*w0/5;
			int x8 = w0/8;
			int x0 = w0/10;
			int xx = w0/16;

			int cy = h0/2;
			int y3 = h0/3;
			int y4 = h0/4;
			int y6 = h0/5;
			int y8 = h0/8;
			int y0 = h0/10;
			int ty = h0/12;
			// Central Ship
			int shipH[], shipY[], shipX[], size[], shape[];
			switch (prefSize.index()) {
			case 0:
				shipH = new int[] { h0/10,	h0/10,	h0/10,	h0/8,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/8,	h0/8,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10};
				shipY = new int[] { cy,		cy-y6,	cy+y6,	cy,		cy-y3,	cy+y3,	cy-y6,	cy+y6,	cy-y3,	cy+y3,	cy-y4,	cy+y4,	cy-y4,	cy+y4,	cy-y0,	cy+y0,	cy-y8,	cy+y8,	cy-y0,	cy+y0,	cy,		cy};
				shipX = new int[] { xc+x8,	xc+x8,	xc+x8,	xc-x5,	xc+x0,	xc+x0,	xc-x8,	xc-x8,	xc-xx,	xc-xx,	xc+x4,	xc+x4,	xc-x4,	xc-x4,	xc-ex,	xc-ex,	xc,		xc,		xc+x3,	xc+x3,	xc+ex,	xc+x4};
				size  = new int[] { LARGE,	SMALL,	SMALL,	HUGE,	MEDIUM,	MEDIUM,	SMALL,	SMALL,	SMALL,	SMALL,	MEDIUM,	MEDIUM,	SMALL,	SMALL,	MEDIUM,	MEDIUM,	MEDIUM,	MEDIUM,	SMALL,	SMALL,	SMALL,	SMALL};
				shape = new int[] { 4,		2,		2,		3,		4,		4,		3,		3,		5,		5,		2,		2,		1,		1,		3,		3,		5,		5,		0,		0,		4,		4};
				break;
			case 1:
				shipH = new int[] { h0/10,	h0/8,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10,	h0/8,	h0/8,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10};
				shipY = new int[] { cy,		cy,		cy-y3,	cy+y3,	cy-y3,	cy+y3,	cy-y4,	cy+y4,	cy-y4,	cy+y4,	cy-y0,	cy+y0,	cy,		cy-ty,	cy+ty};
				shipX = new int[] { xc+x8,	xc-x8,	xc+x0,	xc+x0,	xc-x0,	xc-x0,	xc+x4,	xc+x4,	xc-x4,	xc-x4,	xc-ex,	xc-ex,	w0-x5,	xc+ex,	xc+ex};
				size  = new int[] { LARGE,	HUGE,	MEDIUM,	MEDIUM,	MEDIUM,	MEDIUM,	LARGE,	LARGE,	MEDIUM,	MEDIUM,	LARGE,	LARGE,	SMALL,	SMALL,	SMALL};
				shape = new int[] { 4,		3,		4,		4,		5,		5,		2,		2,		1,		1,		3,		3,		5,		0,		0};
				break;
			case 3:
				shipH = new int[] { h0/8,	h0/7,	h0/7,	h0/7,	h0/7,	h0/7,	h0/7,	h0/7,	h0/8,	h0/8,	h0/8,	h0/8};
				shipY = new int[] { cy,		cy,		cy-y3,	cy+y3,	cy-y4,	cy+y4,	cy-y4,	cy+y4,	cy-y0,	cy+y0,	cy-ty,	cy+ty};
				shipX = new int[] { xc+x8,	xc-x8,	xc,		xc,		xc+x4,	xc+x4,	xc-x4,	xc-x4,	xc-ex,	xc-ex,	xc+ex,	xc+ex};
				size  = new int[] { LARGE,	HUGE,	HUGE,	HUGE,	HUGE,	HUGE,	MEDIUM,	MEDIUM,	LARGE,	LARGE,	SMALL,	SMALL};
				shape = new int[] { 4,		3,		5,		5,		2,		2,		1,		1,		3,		3,		0,		0};
				break;
			case 2:
			default:
				shipH = new int[] { h0/10,	h0/8,	h0/8,	h0/8,	h0/10,	h0/10,	h0/8,	h0/8,	h0/10,	h0/10,	h0/10,	h0/10,	h0/10};
				shipY = new int[] { cy,		cy,		cy-y3,	cy+y3,	cy-y4,	cy+y4,	cy-y4,	cy+y4,	cy-y0,	cy+y0,	cy,		cy-ty,	cy+ty};
				shipX = new int[] { xc+x8,	xc-x8,	xc,		xc,		xc+x4,	xc+x4,	xc-x4,	xc-x4,	xc-ex,	xc-ex,	w0-x5,	xc+ex,	xc+ex};
				size  = new int[] { LARGE,	HUGE,	HUGE,	HUGE,	LARGE,	LARGE,	MEDIUM,	MEDIUM,	LARGE,	LARGE,	SMALL,	SMALL,	SMALL};
				shape = new int[] { 4,		3,		5,		5,		2,		2,		1,		1,		3,		3,		5,		0,		0};
				break;
			}

			for (int i=0; i<shipH.length; i++)
				drawImage(g, shipStyle, shape[i], size[i], shipH[i], shipX[i], shipY[i], i);

			g.setClip(null);
			g.setStroke(stroke2);
			g.setColor(new Color(100,161,231));
			g.drawOval(1, 1, w0-2, h0-2);
		}
		private void drawImage(Graphics2D g0, int shipStyle, int shapeId, int shipSize, int shipHeight, int x0, int y0, int i)	{
			int shipWidth = (int) (shipHeight * 1.3314f);
			BufferedImage shipImg = getShipImage(shipStyle, shapeId, shipSize, shipWidth, shipHeight, i);
			int x = x0 - shipImg.getWidth(this)/2 + s5;
			int y = y0 - shipImg.getHeight(this)/2;
			g0.drawImage(shipImg, x,y, this);
		}
		private BufferedImage getShipImage(int shipStyle, int shapeId, int shipSize, int shipWidth, int shipHeight, int i)	{
			ShipImage images = sl.shipImage(shipStyle, shipSize, shapeId);
			Image img = icon(images.animIcon(i)).getImage();
			int w0 = img.getWidth(null);
			int h0 = img.getHeight(null);
			float scale = min(shipWidth*2f/w0, shipHeight*2f/h0);
			int w1 = (int)(scale*w0);
			int h1 = (int)(scale*h0);
			BufferedImage resizedImg = new BufferedImage(w1,h1, TYPE_INT_ARGB);
			Graphics2D g = resizedImg.createGraphics();
			// modnar: one-step progressive image downscaling, mostly for Sakkra ships (higher-res image files)
			// there should be better methods
			if (scale < 0.5) {
				BufferedImage tmp = new BufferedImage(w0/2, h0/2, TYPE_INT_ARGB);
				Graphics2D g2D = tmp.createGraphics();
				setHiRenderingHints(g2D);
				g2D.drawImage(img, 0, 0, w0/2, h0/2, 0, 0, w0, h0, this);
				g2D.dispose();
				img = tmp;
				w0 = img.getWidth(null);
				h0 = img.getHeight(null);
				scale = scale*2;
			}
			setHiRenderingHints(g);
			g.drawImage(img, 0, 0, w1, h1, 0, 0, w0, h0, null);
			g.dispose();
			return resizedImg;
		}
	}
	// -#-
}
