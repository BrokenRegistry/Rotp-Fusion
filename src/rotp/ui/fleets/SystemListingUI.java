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
package rotp.ui.fleets;

import static rotp.ui.game.IAdvisor.ADVISOR;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LinearGradientPaint;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import javax.swing.SwingUtilities;
import javax.swing.border.Border;

import rotp.model.IAdvice;
import rotp.model.colony.Colony;
import rotp.model.empires.SystemView;
import rotp.model.galaxy.StarSystem;
import rotp.model.ships.ShipLibrary;
import rotp.ui.BasePanel;
import rotp.ui.BaseTextField;
import rotp.ui.RotPUI;
import rotp.ui.game.AdvisorPanel;
import rotp.ui.game.IAdvisor;
import rotp.ui.main.SystemPanel;
import rotp.ui.sprites.SystemTransportSprite;
import rotp.util.AdviceBox;
import rotp.util.Base;
import rotp.util.Palette;

public abstract class SystemListingUI extends BasePanel implements MouseListener, MouseMotionListener, MouseWheelListener {
    private static final long serialVersionUID = 1L;
    private static LinearGradientPaint headerBack;
    private static Border cellBorder;
    private static final Color headerCenterC = new Color(162,110,77);
    private static final Color headerEdgeC = new Color(100,70,50);
    private static final Color cellBorderC = new Color(150,129,108);
    protected static final Color selectedC = new Color(178,124,87);
    protected static final Color unselectedC = new Color(112,85,68);
	private static final Color selectedRedC = new Color(192,0,0);
	private static final Color unselectedRedC = new Color(128,0,0);
	private static final Color scrollBarC = new Color(211,166,125);

    public static final int LEFT = -1;
    public static final int CENTER = 0;
    public static final int RIGHT = 1;

    // unique ids for various button types that may be on a row
	private int TRANSPORT_SLIDER = 1;
	private int TRANSPORT_DECREMENT = 2;
	private int TRANSPORT_INCREMENT = 3;
	private int TRANSPORT_STOP = 4;
	private int SYSTEM_FLAG = 5;

    private final BasePanel topParent;
    protected Palette palette;
    private final List<Sprite> sprites = new ArrayList<>();
    private final List<List<SystemButton>> rowButtons = new ArrayList<>();
	private SystemButton hoveringButton;

    private final AdviceBox listBox = new AdviceBox();
	private Shape hoverBox;
    private boolean dragging = false;
    private final int dragStartX = 0;
    private final int dragStartY = 0;
    private int dragY = 0;
    private int lastMouseY;
    private int yOffset = 0;
    private Sprite hoveringSprite;
    private Column hoveringHeader;
    private Column selectedColumn;
    private boolean redrawHeaders = false;
	private final Rectangle listScroller = new Rectangle();
	private final Rectangle backScroller = new Rectangle();
	private int startY = 0;
	private int maxY = 0;
	private int minDisplayY, maxDisplayY;
	private boolean scrolling = false;
	private int minSelectableIndex = -1;
	private int maxSelectableIndex = -1;

    public SystemListingUI(BasePanel p) {
        topParent = p;
        cellBorder = newLineBorder(cellBorderC, 1);
        initModel();
    }
	private void initPalette() { palette = Palette.named("Brown"); }
    protected void postInit() { }
    protected abstract List<StarSystem> systems();
    protected abstract StarSystem lastSelectedSystem();
    protected abstract void selectedSystem(StarSystem sv, boolean updateFieldValues);
    protected abstract void shiftSelectedSystem(StarSystem sv, boolean updateFieldValues);
    protected abstract void controlSelectedSystem(StarSystem sv, boolean updateFieldValues);
	protected void doubleClickSelectedSystem(StarSystem sv)	{}
    protected boolean isSelected(StarSystem sys) {  return lastSelectedSystem() == sys; }
    protected abstract DataView dataView();
    protected boolean selectRows()  { return true; }
	protected int rowHeight()		{ return s30; }
    protected Color selectedC()     { return selectedC; }
	private Color unselectedC()		{ return unselectedC; }
	private Color selectedRedC()	{ return selectedRedC; }
	private Color unselectedRedC()	{ return unselectedRedC; }
	protected int dataFontSize()	{ return 20; }
    @Override
    public void open() { 
        int rowH = rowHeight();
        int listH = getHeight()-rowH;
        float displayedRows = (float) listH/rowH;
        
        int selectedIndex = systems().indexOf(lastSelectedSystem());
        int rowIndex = selectedIndex+1;
        if (rowIndex <= displayedRows)
            startY = 0;
        else
            startY = (int) (rowH * (rowIndex - displayedRows));
    }
    public void close() { }
    private void initModel() {
        initPalette();
        setOpaque(true);
        setBackground(palette.darkBack);
        setLayout(null);
        addMouseListener(this);
        addMouseMotionListener(this);
        addMouseWheelListener(this);
        postInit();
		listBox.init(this, null, "", "PLANETS_LIST_HELP");
    }
    public void selectedColumn(Column col)  { selectedColumn = col; }
    public DataView newDataView() { return new DataView(); }
    public RowNumColumn newRowNumColumn(String s, int i, int align) {
        return new RowNumColumn(s, i, align);
    }
	public SystemDataColumn newSystemDataColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align, Function<StarSystem, String> valueProvider) {
		return new SystemDataColumn(s1, s2, i, clr, c, align, valueProvider);
	}
    public SystemDataColumn newSystemDataColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
        return new SystemDataColumn(s1, s2, i, clr, c, align);
    }
	public SystemColorDataColumn newSystemColorDataColumn(String s1, String s2, int i, Palette palette, Comparator<StarSystem> c, int align) {
		return new SystemColorDataColumn(s1, s2, i, palette, c, align);
	}
    public SystemDeltaDataColumn newSystemDeltaDataColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
        return new SystemDeltaDataColumn(s1, s2, i, clr, c, align);
    }
    public SystemFlagColumn newSystemFlagColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
        return new SystemFlagColumn(s1, s2, i, clr, c, align);
    }
	public SystemStargateColumn newSystemStargateColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
		return new SystemStargateColumn(s1, s2, i, clr, c, align);
	}
 	public SystemGovPlanColumn newSystemGovPlanColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
		return new SystemGovPlanColumn(s1, s2, i, clr, c, align);
	}
    public SystemNameColumn newSystemNameColumn(BaseTextField field, String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int align) {
        return new SystemNameColumn(field, s1, s2, i, clr, c, align);
    }
    public SystemNotesColumn newSystemNotesColumn(BaseTextField field, String s1, String s2, int i, Color clr) {
        return new SystemNotesColumn(field, s1, s2, i, clr);
    }
    public PlanetTypeColumn newPlanetTypeColumn(String s1, String s2, int i, Comparator<StarSystem> c) {
        return new PlanetTypeColumn(s1, s2, i, c);
    }
	SystemSetTransportsColumn newSystemSetTransportsColumn(String s1, SystemListingUI ui, int i) {
        return new SystemSetTransportsColumn(s1, ui, i);
    }
	private void sort(Comparator<StarSystem> comp, boolean reversed) {
        Collections.sort(systems(), comp);
        if (reversed)
            Collections.reverse(systems());
    }
    @Override
    public void paintComponent(Graphics g0) {
        sprites.clear();
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        int w = getWidth();
        int h = getHeight();

        int leftM = 0;
        int rightM = 0;
        int topM = 0;
        int cellSpacing = 0;
        int scrollBoxW = s20;

        // draw the gradient background for the header row
        if (headerBack == null) {
            Point2D start = new Point2D.Float(leftM, 0);
            Point2D end = new Point2D.Float(w-rightM, 0);
            float[] dist = {0.0f, 0.25f, 0.5f, 0.75f, 1.0f};
            Color[] colors = {headerEdgeC, headerEdgeC, headerCenterC, headerEdgeC, headerEdgeC };
            headerBack = new LinearGradientPaint(start, end, dist, colors);
        }
        g.setPaint(headerBack);
        g.fillRect(leftM,topM,w-leftM-rightM,rowHeight());


        int rowH = rowHeight()+cellSpacing;
        int listH = h-topM-rowH; // don't count header row in height
        int numRows = systems().size();
        maxY = max(0, (numRows*rowH)-listH);
        scrolling = numRows*rowH > listH;
        if (scrolling)
            rightM = scrollBoxW;

        g.setFont(narrowFont(dataFontSize()));

        DataView dv = dataView();
        int x0 = leftM;
        int y0 = topM+rowHeight();
        for (Column col: dv.columns) {
            int colWidth = min(col.width(), w-rightM-x0);
            col.drawHeader(g, x0, y0, colWidth);
            x0 += (col.width() + cellSpacing);
            sprites.add(new HeaderSprite(col, this, colWidth));
        }
        int row1Y = y0;
        //y0 += (rowHeight()+cellSpacing);
        int rowNum = 0;
		while (rowButtons.size() > numRows)
			rowButtons.remove(rowButtons.size()-1);
        int y1 = rowH; // already drew the header row
        g.setClip(leftM, y1, w-rightM-leftM, listH);
        minDisplayY = y1+rowH;
        maxDisplayY = minDisplayY+listH;
        y0 = minDisplayY-startY;
        minSelectableIndex = numRows;
        maxSelectableIndex = 0;
        RowSprite anchorRow = null;
        for (int i=0;i<systems().size();i++) {
            if (rowButtons.size() <= rowNum)
                rowButtons.add(new ArrayList<>());
            StarSystem sys = systems().get(i);
			boolean isLastSelected = isLastSelected(sys);
            if ((y0 >= minDisplayY) && ((y0+rowH) <= maxDisplayY)) {
                minSelectableIndex = min(minSelectableIndex, i);
                maxSelectableIndex = max(maxSelectableIndex, i);
            }
			boolean visible = (y0 >= y1) && ((y0) <= maxDisplayY);
			int ys = visible? y0 : 0;
			List<SystemButton> buttons = rowButtons.get(rowNum);
			for (SystemButton button : buttons)
				button.reset();
			RowSprite row = new RowSprite(sys, buttons, leftM, ys, 0, rowHeight());
			x0 = leftM;
			if (visible || isLastSelected) {
				for (Column col: dv.columns) {
					int colWidth = min(col.width(), w-rightM-x0);
					col.draw(g, row, sys, x0, ys, colWidth);
					x0 += (col.width() + cellSpacing);
				}
			}
            row.w = x0-leftM;
            if (isLastSelected(sys))
                anchorRow = row;
            sprites.add(row);
            y0 += rowH;
            rowNum++;
        }

        if (anchorRow != null) {
            Stroke prev = g.getStroke();
            g.setStroke(stroke2);
            g.setColor(SystemPanel.whiteText);
            g.drawRect(anchorRow.x, anchorRow.y-anchorRow.h-s1, anchorRow.w-s2, anchorRow.h+s2);
            g.setStroke(prev);
        }

        g.setClip(null);
        listBox.setBounds(0,row1Y,w,h-row1Y);
        if (maxY == 0) {
        	listScroller.setBounds(0,0,0,0);
        	backScroller.setBounds(0,0,0,0);
        }
        else {
            g.setColor(scrollBarC);
            int scrollW = scrollBoxW-s5;
            int scrollH = (int) ((float)listH*listH/(listH+maxY));
            int scrollX = w-rightM+s3;
            int scrollY =(int) (minDisplayY-rowH+ (float)listH*startY/(maxY+listH));
            g.fillRoundRect(scrollX, scrollY, scrollW, scrollH, s4, s4);
            backScroller.setBounds(scrollX, row1Y,   scrollW, h-row1Y);
            listScroller.setBounds(scrollX, scrollY, scrollW, scrollH);
            if (hoverBox == listScroller) {
                Stroke prev = g.getStroke();
                g.setColor(Color.yellow);
                g.setStroke(stroke2);
                g.drawRoundRect(scrollX, scrollY, scrollW, scrollH, s4, s4);
                g.setStroke(prev);
            }
        }
    }
    public boolean scrollUp()    { 
        int prevY = startY;
        startY = max(0, startY-s9);
        boolean changed = startY != prevY;
        return changed;
    }
    public boolean scrollDown()  { 
        int prevY = startY;
        startY = min(maxY, startY+s9);

        boolean changed = startY != prevY;
        return changed;
    }
    private boolean isLastSelected(StarSystem sys) { return sys == lastSelectedSystem(); }
    private boolean isDisplayed(StarSystem sys) {
        int index = systems().indexOf(sys);
        return (index >= minSelectableIndex) && (index <= maxSelectableIndex);
    }
    private void scrollY(int deltaY) {
        yOffset += deltaY;
        if ((yOffset > rowHeight())) {
            yOffset -= rowHeight();
            if (scrollUp())
                repaint();
        }
        else if (yOffset < -rowHeight()) {
            yOffset += rowHeight();
            if (scrollDown())
                repaint();
        }
    }
    private Sprite matchingSprite(int x, int y) {
        for (Sprite s: sprites)
            if (s.isSelectableAt(x, y))
                return s;

        return null;
    }
    private SystemButton matchingButton(int x, int y) {
        for (List<SystemButton> buttons : rowButtons) {
            for (SystemButton button: buttons) {
                if (button.contains(x, y))
                    return button;
            }
        }
        return null;
    }
    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
        int x = e.getX();
        int y = e.getY();
        // if y < rowHeight() then we are clicking on the header row
        // we don't want to accidentally trigger row buttons that are
        // vertically scrolled up behind the header row
        if (y >= rowHeight()) {
            SystemButton button = matchingButton(x,y);
            if ((button != null) && button.wantsMouseWheel()) {
                Sprite sprite = matchingSprite(x,y);
				if (sprite == null) // it's uncommon, but could happen
					return;
                button.mouseWheelMoved(sprite.system(), e);
                topParent.repaint();
                return;
            }
        }
        if (!scrolling)
            return;
        boolean scrolled = (e.getWheelRotation() < 0) ? scrollUp() : scrollDown();
        if (scrolled)
            topParent.repaint();
    }
    @Override
    public void mouseDragged(MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
        int x = e.getX();
        int y = e.getY();
        int dY = y-dragY;
        dragY = y;
        if (listScroller == hoverBox) {
            if ((y >= listBox.y) || (y <= (listBox.y+listBox.height))) { 
                int h = (int) listBox.getHeight();
                int dListY = (int)((float)dY*(h+maxY)/h);
                if (dY < 0)
                    startY = max(0,startY+dListY);
                else 
                    startY = min(maxY,startY+dListY);
            }
            repaint(listBox);
            return;
        }
        else if (listBox == hoverBox) {
            if (listBox.contains(x,y)) { 
                int h = (int) listBox.getHeight();
                int dListY = (int)(-(float)dY*(h+maxY)/h);
                if (dListY < 0)
                    startY = max(0,startY+dListY);
                else 
                    startY = min(maxY,startY+dListY);
            }
            repaint(listBox);
            return;
        }
    }
	@Override public void mouseMoved(MouseEvent e)	{
		int x = e.getX();
		int y = e.getY();

		if (listScroller.contains(x, y)) {
			hoverBox = hoverBox(listScroller, hoverBox);
			return;
		}
		if (backScroller.contains(x, y)) {
			hoverBox = hoverBox(backScroller, hoverBox);
			return;
		}
		if (listBox.contains(x, y)) {
			hoverBox = hoverBox(listBox, hoverBox);
			return;
		}
		hoverBox = hoverBox(null, hoverBox);

        int deltaY = y - lastMouseY;
        lastMouseY = y;

        if (dragging && listBox.contains(x,y))
            scrollY(deltaY);

        // check for hovering buttons within rows first
        SystemButton prevButton = hoveringButton;
        hoveringButton = matchingButton(x,y);
        if (prevButton != hoveringButton) {
            repaint();
            return;
        }

        // check for row highlighting
        Sprite sprite = matchingSprite(x,y);
        boolean sameSprite = (sprite == hoveringSprite)
                         || ((sprite != null) && sprite.equalsSprite(hoveringSprite));

        if (!sameSprite) {
            if (hoveringSprite != null)
                hoveringSprite.exit();
            hoveringSprite = sprite;
            if (hoveringSprite != null)
                hoveringSprite.enter();
            if (redrawHeaders) {
                repaint();
                redrawHeaders = false;
            }
        }
    }
    @Override
    public void mouseClicked(MouseEvent arg0) { }
    @Override
    public void mouseEntered(MouseEvent arg0) { }
    @Override
    public void mouseExited(MouseEvent arg0) {
        hoveringSprite = null;
        hoveringHeader = null;
        hoveringButton = null;
        repaint();
    }
    @Override
    public void mousePressed(MouseEvent e) {
        dragY = e.getY();
    }
    @Override
    public void mouseReleased(MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
        dragY = 0;
        if (e.getButton() > 3)
            return;
        int x = e.getX();
        int y = e.getY();

        boolean shift = e.isShiftDown();
        boolean ctrl = e.isControlDown();

        if (hoverBox == listScroller)
            return;

        // Click outside the scroller to move the scroller
        if (hoverBox == backScroller) {
        	double deltaMax = listBox.height - listScroller.height;
        	double deltaY   = y - listBox.y - listScroller.height/2;
        	deltaY = Math.max(deltaY, 0);
        	deltaY = Math.min(deltaY, deltaMax);
        	double ratioH = deltaY / deltaMax;
        	int    shiftY = (int)(maxY * ratioH);
        	startY = shiftY;
        	repaint();
        }

        if (dragging) {
            dragging = false;
            int dragDist = unscaled((int)distance(x, y, dragStartX, dragStartY));
            // if >20px, then this was a real drag event and not a sloppy click
            if (dragDist >= 20)
                return;
        }

        if (e.getSource() instanceof BaseTextField)
            return;

        // check for hovering buttons within rows first
        // if y < rowHeight() then we are clicking on the header row
        // we don't want to accidentally trigger row buttons that are
        // vertically scrolled up behind the header row
        if (y >= rowHeight()) {
            SystemButton button = matchingButton(x,y);
            if ((button != null) && button.wantsMouseRelease()) {
                Sprite sprite = matchingSprite(x,y);
				if (sprite == null) // it's uncommon, but could happen
					return;
                button.mouseReleased(sprite.system(), e);
                topParent.repaint();
                return;
            }
        }

        Sprite sprite = matchingSprite(x,y);
        if (sprite == null) // it's uncommon, but could happen
			return;
        if (sprite instanceof RowSprite && !selectRows()) {
        	return;
        }

        if (shift)
            sprite.shiftClick();
        else if (ctrl)
            sprite.controlClick();
        else
            sprite.click();

		int count = e.getClickCount();
		boolean isMiddleButton = SwingUtilities.isMiddleMouseButton(e);
		if (count == 2 || isMiddleButton)
			sprite.doubleClick();

        topParent.repaint();
    }
	public final class DataView {
		private final List<Column> columns = new ArrayList<>();
        public void addColumn(Column c)   { columns.add(c); }
    }
    public abstract class Column implements Base {
		static final String YEARS_OR_TURNS = "YEARS_OR_TURNS";
        String headerKey;
        int width;
        int x, y;
        int align = LEFT;
        boolean reversed = false;
        public int width()             { return width; }
        public void click()            { selectedColumn = this; }
		private void drawCell(Graphics g, Color c, int x, int y, int w) {
            g.setColor(c);
            g.fillRect(x, y-rowHeight(), w, rowHeight());
            cellBorder.paintBorder(topParent, g, x, y-rowHeight(), w, rowHeight());
        }
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            g.setFont(narrowFont(dataFontSize()));
            SystemView sv = player().sv.view(sys.id);
            boolean alert = sv.isAlert();
            Color selectedC = alert ? selectedRedC() : selectedC();
            Color unselectedC = alert ? unselectedRedC() : unselectedC();
            Color backC = (isSelected(sys)) || (selectedColumn == this) ? selectedC : unselectedC;
            drawCell(g, backC, x,y,w);
        }
        public void drawHeader(Graphics g, int x0, int y0, int w) {
            x = x0;
            y = y0;

            int displayW = w;

            String title;
            if (headerKey.equals(YEARS_OR_TURNS)) {
                if (options().displayYear())
                    title = text("PLANETS_LIST_YEARS");
                else
                    title = text("PLANETS_LIST_TURNS");
            }
            else
                title = text(headerKey);

            int sw = Integer.MAX_VALUE;
            int fontSize = dataFontSize();

            int minFont = 14;
            while ((sw > displayW) && (fontSize > minFont)) {
                g.setFont(narrowFont(fontSize));
                sw = g.getFontMetrics().stringWidth(title);
                fontSize--;
            }

            if (sw > displayW) {
                width = sw;
                displayW = sw;
            }

            Color c0 = hoveringHeader == this ? palette.yellow : palette.white;

            // always draw header centered
            drawShadowedString(g, title, 3, x+((displayW-sw)/2), y-s8, SystemPanel.textShadowC, c0);
        }
    }
	private final class RowNumColumn extends Column {
		private RowNumColumn(String s, int w, int a) {
            headerKey = s;
            width = w;
            align = a;
        }
        @Override
        public int width() {
            int n = player().numColonies();
            if (n < 100)
                return width * 2;
            else if (n < 1000)
                return width * 3 - s5;
            else
                return width * 4 - s10;
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);
            String val = str(systems().indexOf(sys)+1);
            int sw = g.getFontMetrics().stringWidth(val);
            if (sys.hasEvent())
                g.setColor(palette.black);
            else
                g.setColor(palette.maroon);
            int yb = y-s7;
            switch(align) {
                case LEFT:    drawString(g,val, x+s5, yb); break;
                case RIGHT:   drawString(g,val, x+w-s10-sw, yb); break;
                case CENTER:  drawString(g,val, x+((w-sw)/2), yb); break;
            }
        }
    }
	final class SystemSetTransportsColumn extends Column {
		private StarSystem targetSystem;
		private SystemListingUI parentUI;
        private final Color sliderBoxBlue		 = new Color(34,140,142);
        private final Color sliderButtonColor	 = Color.black;
        private final Color sliderBoxEcoGreen	 = new Color(34,210,72);
        private final Color sliderButtonEcoColor = Color.gray;

		private int boxAreaL, boxAreaW;
        // polygon coordinates for left & right increment buttons
        private final int leftButtonX[] = new int[3];
        private final int leftButtonY[] = new int[3];
        private final int rightButtonX[] = new int[3];
        private final int rightButtonY[] = new int[3];
		private SystemSetTransportsColumn(String s1, SystemListingUI ui, int i) {
            headerKey = s1;
            parentUI = ui;
            width = scaled(i);
        }
		void targetSystem(StarSystem s)  { targetSystem = s; }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);

            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.black);
            if (targetSystem == null)
                return;

            if (!player().canSendTransportsFrom(sys)) {
				removeTransportButtons(row);
				if (sys.colony().inRebellion()) {
					int rebels =sys.colony().rebels();
					drawErrorString(g2, text("MAIN_PLANET_REBELLION", rebels), x+s10, y-s6);
				}
                else if (sys.colony().quarantined())
                    drawErrorString(g2, text("MAIN_PLANET_QUARANTINE"), x+s10, y-s6);
                return;
            }

            StarSystem dest = sys.colony().transportDestination();
            if ((dest == null) || (dest == targetSystem)) {
                drawSliderBox(g2, row, sys, x, y - s23, w);
            } else {
                drawExistingTransports(g2, row, sys, x, y - s26, w);
            }
        }
		private void removeSliderButtons(RowSprite row) {
			row.removeButton(TRANSPORT_SLIDER);
			row.removeButton(TRANSPORT_DECREMENT);
			row.removeButton(TRANSPORT_INCREMENT);
		}
		private void removeTransportButtons(RowSprite row) {
			removeSliderButtons(row);
			row.removeButton(TRANSPORT_STOP);
		}
        private void drawErrorString(Graphics2D g, String err, int x0, int y1) {
            g.setFont(narrowFont(18));
            g.setColor(SystemPanel.blackText);
            drawString(g,err,x0,y1);
        }
        private void drawSliderBox(Graphics2D g, RowSprite row, StarSystem sys, int x0, int y1, int w) {
        	boolean autoEco	 = sys.transportAutoEco();
        	Color sliderBoxC = autoEco ? sliderBoxEcoGreen : sliderBoxBlue;
        	Color sliderBgC	 = autoEco ? sliderButtonEcoColor : sliderButtonColor;
            int amt = sys.transportSprite().amt();
            int maxAmt = player().sv.maxTransportsToSend(sys.id);
			row.removeButton(TRANSPORT_STOP);
            if (maxAmt == 0) {
                drawUnableToSendTransports(g, row, sys, x0, y1-s3, w);
                return;
            }

            TransportSliderButton sliderBox = (TransportSliderButton) row.getButton(TRANSPORT_SLIDER);
            if (sliderBox == null) {
                sliderBox = new TransportSliderButton();
                row.addButton(sliderBox);
            }
            TransportDecrementButton leftArrow = (TransportDecrementButton) row.getButton(TRANSPORT_DECREMENT);
            if (leftArrow == null) {
                leftArrow = new TransportDecrementButton();
                row.addButton(leftArrow);
            }
            TransportIncrementButton rightArrow = (TransportIncrementButton) row.getButton(TRANSPORT_INCREMENT);
            if (rightArrow == null) {
                rightArrow = new TransportIncrementButton();
                row.addButton(rightArrow);
            }
            // slider arrow buttons
            int arrowLeftM = x0+s15;
            int arrowRightM = x0+w-s60;
            int arrowW = s8;
            int arrowTopY = y1;
            int arrowH = s16;
            leftButtonX[0] = arrowLeftM; leftButtonX[1] = arrowLeftM+arrowW; leftButtonX[2] = arrowLeftM+arrowW;
            leftButtonY[0] = arrowTopY+(arrowH/2); leftButtonY[1] = arrowTopY; leftButtonY[2] = arrowTopY+arrowH;
            rightButtonX[0] = arrowRightM; rightButtonX[1] = arrowRightM-arrowW; rightButtonX[2] = arrowRightM-arrowW;
            rightButtonY[0] = arrowTopY+(arrowH/2); rightButtonY[1] = arrowTopY; rightButtonY[2] = arrowTopY+arrowH;
            leftArrow.reset();
            rightArrow.reset();
            for (int i=0;i<3;i++) {
                leftArrow.addPoint(leftButtonX[i], leftButtonY[i]);
                rightArrow.addPoint(rightButtonX[i], rightButtonY[i]);
            }

            if (parentUI.hoveringButton == leftArrow)
                g.setColor(Color.yellow);
            else
                g.setColor(sliderBgC);
            g.fillPolygon(leftButtonX, leftButtonY, 3);
            if (parentUI.hoveringButton == rightArrow)
                g.setColor(Color.yellow);
            else
                g.setColor(sliderBgC);
            g.fillPolygon(rightButtonX, rightButtonY, 3);

            // slider box
            int boxL = arrowLeftM+arrowW+s4;
            int boxR = arrowRightM-arrowW-s4;
            int boxW = boxR - boxL;
            int boxTopY = arrowTopY;
            int boxH = arrowH;
            int boxBorderW = s2;

            g.setColor(sliderBgC);
            g.fillRect(boxL, boxTopY, boxW, boxH);
            g.setColor(sliderBoxC);
            g.fillRect(boxL, boxTopY+s1, boxW*amt/maxAmt, boxH-s2);

            if (parentUI.hoveringButton == sliderBox) {
                g.setColor(Color.yellow);
                Stroke prev = g.getStroke();
                g.setStroke(stroke2);
                g.drawRect(boxL, boxTopY, boxW, boxH);
                g.setStroke(prev);
            }

            boxAreaL = boxL+boxBorderW;
            boxAreaW = boxW-boxBorderW-boxBorderW;
            sliderBox.setBounds(boxAreaL, boxTopY, boxAreaW, boxH);

            if (amt > 0) {
                g.setColor(Color.black);
                g.setFont(narrowFont(dataFontSize()));
                String amtStr = str(amt);
                int amtW = g.getFontMetrics().stringWidth(amtStr);
                drawString(g,amtStr, arrowRightM+s35-amtW, boxTopY+boxH-s1);
            }
        }
        private void drawUnableToSendTransports(Graphics2D g, RowSprite row, StarSystem sys, int x0, int y1, int w) {
			removeTransportButtons(row);
            g.setColor(Color.black);
            String sysName = player().sv.knownName(sys.id);
            String detail = text("FLEETS_CANNOT_SEND_TRANSPORTS", sysName);
            scaledFont(g, detail, w-s20, 20, 12);
            drawString(g,detail, x0+s10, y1+s18);
        }
        private void drawExistingTransports(Graphics2D g, RowSprite row, StarSystem sys, int x0, int y1, int w) {
			removeSliderButtons(row);
            TransportStopButton stopButton = (TransportStopButton) row.getButton(TRANSPORT_STOP);
            if (stopButton == null) {
                stopButton = new TransportStopButton();
                row.addButton(stopButton);
            }
            g.setFont(narrowFont(16));
            String lbl = text("FLEETS_EXISTING_STOP");
            int lblW = g.getFontMetrics().stringWidth(lbl);

            // button
            int boxR = x0+w-s10;
            int boxL = boxR-lblW-s10;
            int boxW = boxR - boxL;
            int boxTopY = y1;
            int boxH = s20;

            g.setColor(Color.black);
            g.fillRect(boxL+s2, boxTopY+s2, boxW, boxH);
            g.setColor(palette.medBack);
            g.fillRect(boxL, boxTopY, boxW, boxH);

            Stroke prev = g.getStroke();
            Color c0 = parentUI.hoveringButton == stopButton ? Color.yellow : SystemPanel.whiteText;
            g.setColor(c0);
            g.setStroke(stroke1);
            g.drawRect(boxL, boxTopY, boxW, boxH);
            g.setStroke(prev);

            drawShadowedString(g, lbl, 2, boxL+s5, boxTopY+boxH-s5, SystemPanel.textShadowC, c0);

            stopButton.setBounds(boxL, boxTopY, boxW, boxH);

            g.setColor(Color.black);
            SystemTransportSprite spr = sys.transportSprite();
            String sysName = player().sv.knownName(spr.starSystem().id);
            String detail = text("FLEETS_EXISTING_TRANSPORT", str(spr.amt()), sysName);
            List<String> detailLines = scaledWrappedLines(g, detail, boxL-s25-x0, 2, 14, 12);


            //this.scaledFont(g, detail, boxL-s5-x0, 20, 12);
            if (detailLines.size() == 1)
                drawString(g,detail, x0+s10, boxTopY+boxH-s2);
            else {
                drawString(g,detailLines.get(0), x0+s10, y1+boxH-s12);
                drawString(g,detailLines.get(1), x0+s10, y1+boxH+s1);            
            }
        }
    }
	private class SystemDataColumn extends Column {
		protected String attributeKey;
		private final Color color;
		private final Comparator<StarSystem> comp;
		private final Function<StarSystem, String> valueProvider;

		private SystemDataColumn(String s1, String s2, int w, Color clr, Comparator<StarSystem> c, int a)	{ this(s1, s2, w, clr, c, a, null); }
		private SystemDataColumn(String s1, String s2, int w, Color clr, Comparator<StarSystem> c, int a, Function<StarSystem, String> valueProvider) {
            headerKey = s1;
            attributeKey = s2;
            width = w;
            color = clr;
            comp = c;
            align = a;
			this.valueProvider = valueProvider;
        }
        protected Color color(StarSystem sys)   { return color; }
		private boolean enabled()	{ return comp != null; }
        @Override
        public void click() {
            super.click();
            if (enabled()) {
                reversed = !reversed;
                sort(comp, reversed);
            }
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);
            if (attributeKey.isEmpty())
                return;

			String val = valueProvider == null ? sys.getAttribute(attributeKey) : valueProvider.apply(sys);
            int sw = g.getFontMetrics().stringWidth(val);
            int w0 = w-s10;
            if (sw > w0)
                scaledFont(g, val, w0, dataFontSize()-1, 8);
            g.setColor(color(sys));
            int yb = y-s7;
            switch(align) {
                case LEFT:    drawString(g,val, x+s5, yb); break;
                case RIGHT:   drawString(g,val, x+w-s5-sw, yb); break;
                case CENTER:  drawString(g,val, x+((w-sw)/2), yb); break;
            }
        }
    }
	private final class SystemFlagColumn extends SystemDataColumn {
		private SystemFlagColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int a) {
            super(s1, s2,i,clr,c,a);
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);
            SystemFlagButton flagButton = (SystemFlagButton) row.getButton(SYSTEM_FLAG);
            if (flagButton == null) {
                flagButton = new SystemFlagButton();
                row.addButton(flagButton);
            }
            flagButton.setBounds(x, y-row.h, w, row.h);

           SystemView sv = player().sv.view(sys.id);
            int sz = s35;
            int shY = (options().selectedFlagColorCount() == 1)? 0 : s3; // BR: flagColorCount
            Image img = sv.flagImage();

            g.drawImage(img, x+w-sz+shY, y-sz+s3, sz, sz, null);
        }
    }
	private final class SystemStargateColumn extends SystemDataColumn	{
		private SystemStargateColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int a) {
			super(s1, s2, i, clr, c, a);
		}
		@Override public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
			super.draw(g, row, sys, x, y, w);
			float rawTime = sys.colony().starGateTimeToComplete();
			if (rawTime == Float.MAX_VALUE)
				return;

			int iconWidth = s14;
			int time = ceil(rawTime);
			if (time == 0) {
				Image img = ShipLibrary.current().stargate.getImage();
				int imgW = img.getWidth(null);
				int imgH = img.getHeight(null);
				int imgX = x + (w-iconWidth)/2 + s1;
				int imgY = y - (rowHeight() + iconWidth)/2;
				g.drawImage(img, imgX, imgY, imgX+iconWidth, imgY+iconWidth, 0, 0, imgW, imgH, null);
				return;
			}

			String val = "" + time;
			int sw = g.getFontMetrics().stringWidth(val);
			int w0 = w-s10;
			if (sw > w0) {
				scaledFont(g, val, w0, dataFontSize()-1, 8);
				sw = g.getFontMetrics().stringWidth(val);
			}
			g.setColor(color(sys));
			drawString(g,val, x+((w-sw)/2), y-s5);
		}
		@Override public void drawHeader(Graphics g, int x0, int y0, int w) {
			x = x0;
			y = y0;
			int iconWidth = s14;
			int dotWidth = s6;
			if (iconWidth > w)
				width = iconWidth;

			Image img = ShipLibrary.current().stargate.getImage();
			int imgW = img.getWidth(null);
			int imgH = img.getHeight(null);
			int imgX = x + (w-iconWidth)/2;
			int imgY = y - (rowHeight() + iconWidth)/2 + s1;
			g.drawImage(img, imgX, imgY, imgX+iconWidth, imgY+iconWidth, 0, 0, imgW, imgH, null);
			if (hoveringHeader == this) {
				imgX = x + (w-dotWidth)/2;
				imgY = y - iconWidth -s2;
				g.setColor(palette.yellow);
				g.fillRoundRect(imgX, imgY, dotWidth, dotWidth, dotWidth, dotWidth);
			}
		}
	}
	private final class SystemGovPlanColumn extends SystemDataColumn	{
		private SystemGovPlanColumn(String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int a) {
			super(s1, s2, i, clr, c, a);
		}
		@Override public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
			super.draw(g, row, sys, x, y, w);
			Colony col = sys.colony();
			if (!col.hasFundColonyTag())
				return;

			int iconWidth = s18;
			int tmpW = s30;
			BufferedImage img = col.getCoinImage(s25);
			int imgH = img.getHeight();
			int imgW = img.getWidth();

			BufferedImage buffer = new BufferedImage (tmpW, tmpW, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = buffer.createGraphics();
			setRenderingHints(g2);
			g2.drawImage(img, 0, 0,tmpW, tmpW, 0, 0, imgW, imgH, null);
			g2.dispose();

			int imgX = x + (w-iconWidth)/2;
			int imgY = y - (rowHeight() + iconWidth)/2;
			g.setColor(Color.BLACK);
			g.fillOval(imgX, imgY, iconWidth, iconWidth);
			g.drawImage(buffer, imgX, imgY, imgX + iconWidth, imgY + iconWidth, 0, 0, tmpW, tmpW, null);
		}
		@Override public void drawHeader(Graphics g, int x0, int y0, int w) {
			x = x0;
			y = y0;
			int iconWidth = s18;
			if (iconWidth > w)
				width = iconWidth;

			int tmpW = s30;
			BufferedImage img = Colony.getBaseCoinImage(s25);
			int imgH = img.getHeight();
			int imgW = img.getWidth();

			BufferedImage buffer = new BufferedImage (tmpW, tmpW, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = buffer.createGraphics();
			setRenderingHints(g2);
			g2.drawImage(img, 0, 0,tmpW, tmpW, 0, 0, imgW, imgH, null);
			g2.dispose();

			int imgX = x + (w-iconWidth)/2;
			int imgY = y - (rowHeight() + iconWidth)/2;
			if (hoveringHeader == this)
				g.setColor(Color.WHITE);
			else
				g.setColor(Color.BLACK);
			g.fillOval(imgX, imgY, iconWidth, iconWidth);
			g.drawImage(buffer, imgX, imgY, imgX + iconWidth, imgY + iconWidth, 0, 0, tmpW, tmpW, null);
		}
	}
	private final class SystemNameColumn extends SystemDataColumn {
        private final BaseTextField nameField;
		private SystemNameColumn(BaseTextField fld, String s1, String s2, int i, Color clr, Comparator<StarSystem> c, int a) {
            super(s1,s2,i,clr,c,a);
            nameField = fld;
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            boolean selected = isSelected(sys);
            boolean lastSelected = isLastSelected(sys);
            boolean displayed = isDisplayed(sys);
            boolean editable = lastSelected && displayed && selected;
            boolean editableIfDisplayed = lastSelected && selected;
            int rowHeight = rowHeight();

            if (!editable) {
                if (editableIfDisplayed)
                    nameField.setVisible(false);
                super.draw(g, row, sys, x, y, w);
                return;
            }

           if (nameField.isVisible()) {
               nameField.setForeground(color(sys));
                if (nameField.getY() != (y-rowHeight)) {
                    nameField.setBounds(x, y-rowHeight, w, rowHeight);
                    nameField.repaint();
                }
                return;
            }

            SystemView sv = player().sv.view(sys.id);
            if (sv.isAlert())
                nameField.setBackground(selectedRedC());
            else
                nameField.setBackground(selectedC());

            nameField.setBounds(x, y-rowHeight, w, rowHeight);
            nameField.setForeground(color(sys));
            nameField.setVisible(true);
            nameField.repaint();
        }

        @Override
        protected Color color(StarSystem sys) {
            if (sys.colony().isGovernor()) {
                return Color.green;
            } else {
                return super.color(sys);
            }
        }
    }
	private final class SystemNotesColumn extends SystemDataColumn {
        private final BaseTextField notesField;
		private SystemNotesColumn(BaseTextField fld, String s1, String s2, int i, Color clr) {
            super(s1,s2, RotPUI.scaledSize(i),clr,StarSystem.NOTES, LEFT);
            notesField = fld;
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            boolean selected = isSelected(sys);
            boolean lastSelected = isLastSelected(sys);
            boolean displayed = isDisplayed(sys);
            boolean editable = lastSelected && displayed && selected;
            boolean editableIfDisplayed = lastSelected && selected;
            int rowHeight = rowHeight();

            if (!editable) {
                if (editableIfDisplayed)
                    notesField.setVisible(false);
                super.draw(g, row, sys, x, y, w);
                return;
            }

            if (notesField.isVisible()) {
                if (notesField.getY() != (y-rowHeight)) {
                    notesField.setBounds(x, y-rowHeight, w, rowHeight);
                    notesField.repaint();
                }
                return;
            }

            SystemView sv = player().sv.view(sys.id);
            if (sv.isAlert())
                notesField.setBackground(selectedRedC());
            else
                notesField.setBackground(selectedC());
            notesField.setBounds(x, y-rowHeight, w, rowHeight);
            notesField.setVisible(true);
            notesField.repaint();
        }
    }
	private final class PlanetTypeColumn extends Column {
		private String attributeKey;
		private Comparator<StarSystem> comp;
		private PlanetTypeColumn(String s1, String s2, int w, Comparator<StarSystem> c) {
            headerKey = s1;
            attributeKey = s2;
            width = w;
            comp = c;
            align = CENTER;
        }
		private boolean enabled()  { return comp != null; }
        @Override
        public void click() {
            super.click();
            if (enabled()) {
                reversed = !reversed;
                sort(comp, reversed);
            }
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);
            String val = sys.getAttribute(attributeKey);
            int sw = g.getFontMetrics().stringWidth(val);

            // if (player().isEnvironmentFertile(sys) || player().isEnvironmentGaia(sys))
            //     g.setColor(palette.green);
            if (player().isEnvironmentFertile(sys))
                g.setColor(greenFertileText);
            else if (player().isEnvironmentGaia(sys))
                g.setColor(greenGaiaText);
            else if (player().isEnvironmentHostile(sys))
                g.setColor(palette.maroon);
            else
                g.setColor(palette.black);
            int yb = y-s7;
            switch(align) {
                case LEFT:    drawString(g,val, x+s5, yb); break;
                case RIGHT:   drawString(g,val, x+w-s10-sw, yb); break;
                case CENTER:  drawString(g,val, x+((w-sw)/2), yb); break;
            }
        }
    }
	private final class SystemColorDataColumn extends SystemDataColumn {
		private Palette palette;
		private SystemColorDataColumn(String s1, String s2, int w, Palette palette, Comparator<StarSystem> c, int a) {
			super(s1, s2, w, palette.black, c, a);
			this.palette = palette;
		}
		@Override protected Color color(StarSystem sys)	{ return sys.getAttributeColor(attributeKey, palette); }
	}
	private final class SystemDeltaDataColumn extends Column {
		private String attributeKey;
		private String deltaKey;
		private Color color;
		private Comparator<StarSystem> comp;
		private int px[] = new int[3];
		private int py[] = new int[3];
		private SystemDeltaDataColumn(String s1, String s2, int w, Color clr, Comparator<StarSystem> c, int a) {
            headerKey = s1;
            attributeKey = s2;
            width = w;
            color = clr;
            comp = c;
            align = a;
            deltaKey = concat("DELTA_", attributeKey);
        }
		private boolean enabled()  { return comp != null; }
        @Override
        public void click() {
            super.click();
            if (enabled()) {
                reversed = !reversed;
                sort(comp, reversed);
            }
        }
        @Override
        public void draw(Graphics g, RowSprite row, StarSystem sys, int x, int y, int w) {
            super.draw(g, row, sys, x, y, w);
            String val1 = sys.getAttribute(attributeKey);
            String val2 = sys.getAttribute(deltaKey);
            // remove leading - from negative deltas
            int delta = 0; try { delta = Integer.parseInt(val2); } catch (NumberFormatException e) {}
            val2 = delta < 0 ? str(Math.abs(delta)) : val2;

            int sw1 = g.getFontMetrics().stringWidth(val1);
            int sw2 = g.getFontMetrics().stringWidth(val2);
            g.setColor(color);
            int w1 = w*2/3;
            int w2 = w - w1;
            int x0 = x+w1;
            int yb = y-s7;
            switch(align) {
                case LEFT:    drawString(g,val1, x+s5, yb); break;
                case RIGHT:   drawString(g,val1, x+w1-s10-sw1, yb); break;
                case CENTER:  drawString(g,val1, x+((w1-sw1)/2), yb); break;
            }
            if (delta != 0) {
                int x1 = 0;
                int x2 = 0;
                switch(align) {
                    case LEFT:
                        x2 = x0+s5;
                        x1 = x2+s11;
                        break;
                    case RIGHT:
                        x1 = x0+w2-s5-sw2;
                        x2 = x1-s11;
                        break;
                    case CENTER:
                        x1 = x0+((w2-sw2)/2);
                        x2 = x1-s11;
                        break;
                }
                Color c;
                if (isLastSelected(sys))
                    c = delta < 0 ? palette.red : palette.forest;
                else
                    c = delta < 0 ? palette.red : palette.green;

                g.setColor(c);
                drawString(g,val2, x1, yb);

                // arrow (up or down)
                int xHalfHead=s10/2;
                int xHalfTail=s10/5;
                int xMid=x2+xHalfHead;
                int sh=s14-xHalfHead;
                px[0]=xMid-xHalfHead; px[1]=xMid+xHalfHead; px[2]=xMid;
                if (delta < 0) {
                    py[0]=yb-xHalfHead; py[1]=yb-xHalfHead; py[2]=yb;
                    g.fillRect(xMid-xHalfTail, yb-sh-xHalfHead, xHalfTail*2, sh);
                }
                else {
                    py[0]=yb-sh+1; py[1]=yb-sh+1; py[2]=yb-sh-xHalfHead;
                    g.fillRect(xMid-xHalfTail, yb-sh, xHalfTail*2, sh);
                }
                g.fillPolygon(px, py, 3);
            }
        }
    }
	private abstract class Sprite {
        public void exit()   { hoveringSprite = null; }
        public void enter()  { hoveringSprite = this; }
        public void click()  { }
        public void shiftClick()  { }
        public void controlClick()  { }
		public void doubleClick()	{ }
        public abstract boolean isSelectableAt(int x, int y);
        public boolean equalsSprite(Sprite s)  { return this == s; }
        public StarSystem system()             { return null; }
    }
	private final class HeaderSprite extends Sprite implements IAdvice {
		private Column column;
		private AdviceBox adviceBox = new AdviceBox();
		private HeaderSprite(Column col, BasePanel parent, int colWidth) {
			column = col;
			adviceBox.init(parent, null, col.headerKey, col.headerKey + IAdvisor.HELP_KEY);
			adviceBox.setBounds(column.x+colWidth/2-s5, column.y-rowHeight()+s5, s10, rowHeight());
			adviceBox.setSelectionBounds(column.x, column.y-rowHeight(), colWidth, rowHeight());
		}
		@Override public boolean hovering()	{ return adviceBox.hovering(); }
		@Override public AdviceBox getBox()	{ return adviceBox; }
		@Override public boolean equalsSprite(Sprite s)	{
			return (s instanceof HeaderSprite) && (((HeaderSprite) s).column == column);
		}
		@Override public boolean isSelectableAt(int x, int y)	{ return adviceBox.isSelectableAt(x, y); }
        @Override public void enter()	{
            super.enter();
            if (hoveringHeader != column) {
                hoveringHeader = column;
                redrawHeaders = true;
				adviceBox.hovering(true);
            }
        }
        @Override public void exit()	{
            super.exit();
            hoveringHeader = null;
            redrawHeaders = true;
			ADVISOR.leavedElement(this);
			adviceBox.hovering(false);
			repaint();
        }
        @Override public void click()	{ column.click(); }
    }
	private final class RowSprite extends Sprite {
		private StarSystem system;
		private List<SystemButton> buttons;
		private int x, y, w, h;
		private RowSprite(StarSystem sys, List<SystemButton> btns, int x0, int y0, int w0, int h0) {
            system = sys;
            buttons = btns;
            x = x0;
            y = y0;
            w = w0;
            h = h0;
        }
        @Override
        public StarSystem system()             { return system; }
		private void addButton(SystemButton b) {
            if (!buttons.contains(b))
                buttons.add(b);
        }
		private SystemButton getButton(int id) {
            for (SystemButton b: buttons) {
                if (b.id() == id)
                    return b;
            }
            return null;
        }
		private void removeButton(int id) {
			for (int i=buttons.size()-1; i>=0; i--)
				if (buttons.get(i).id() == id)
					buttons.remove(i);
		}
		@Override public boolean isSelectableAt(int x0, int y0)	{
			boolean hovering = (x0 >= x)
					&& (x0 <= x+w)
					&& (y0 <= y)
					&& (y0 >= y-h);
			if (hovering && AdvisorPanel.isAdvising())
				ADVISOR.hoveringOverElement(null);
			return hovering;
		}
		@Override public void enter()	{ ADVISOR.hoveringOverElement(null); }
        @Override
        public void exit()  {  }
        @Override
        public void click() { selectedSystem(system, true); }
        @Override
        public void shiftClick() { shiftSelectedSystem(system, true); }
        @Override
        public void controlClick() { controlSelectedSystem(system, true); }
		@Override public void doubleClick()	{ doubleClickSelectedSystem(system); }
    }
	private interface SystemButton {
        void reset();
        int id();
        boolean contains(int x, int y);
        default boolean wantsMouseRelease()    { return true; }
        default boolean wantsMouseWheel()      { return false; }
        default void mouseReleased(StarSystem s, MouseEvent e) { }
        default void mouseWheelMoved(StarSystem s, MouseWheelEvent e) { }
    }
	private final class TransportSliderButton extends Rectangle implements SystemButton {
        private static final long serialVersionUID = 1L;
        @Override
        public void mouseReleased(StarSystem sys, MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
            if (e.getButton() > 3)
                return;
            if (sys == null)
                return;
            if (e.isControlDown()) {
            	if (sys.toggleTransportAutoEco())
            		softClick();
            	else
            		misClick();
            }

            int maxSendingSize = player().sv.maxTransportsToSend(sys.id);
            float pct = (float) (e.getX() -x) / width;
            int oldAmt = sys.transportSprite().amt();
            int newAmt;
            if (SwingUtilities.isMiddleMouseButton(e))
            	newAmt = max(0, player().sv.maxTransNoLoss(sys.id));
            else if (SwingUtilities.isRightMouseButton(e))
            	newAmt = max(0, player().sv.maxTransToFill(sys.id));
            else
            	newAmt = max(0, (int) Math.ceil(pct*(maxSendingSize+1))-1);
            if (oldAmt != newAmt) {
                softClick();
                sys.transportSprite().amt(newAmt);
                repaint();
            }
        }
        @Override
        public void reset() { setBounds(0,0,0,0); }
        @Override
        public int id()     { return TRANSPORT_SLIDER; }
        @Override
        public boolean contains(int x, int y)  { return super.contains(x,y); }
        @Override
        public boolean wantsMouseWheel()       { return true; }
        @Override
        public void mouseWheelMoved(StarSystem sys, MouseWheelEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
            int rot = e.getWheelRotation();
            if (rot > 0)
                sys.transportSprite().decrement(rot);
            else if (rot  < 0)
                sys.transportSprite().increment(-rot);
        }
    }
	private final class TransportDecrementButton extends Polygon implements SystemButton {
        private static final long serialVersionUID = 1L;
        @Override
        public void mouseReleased(StarSystem sys, MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
            if (e.getButton() > 3)
                return;
            if (sys.transportSprite().decrement(1)) {
                softClick();
                repaint();
            }
            else
                misClick();
        }
        @Override
        public void reset() { super.reset(); }
        @Override
        public int id()     { return TRANSPORT_DECREMENT; }
        @Override
        public boolean contains(int x, int y)  { return super.contains(x,y); }
    }
	private final class TransportIncrementButton extends Polygon implements SystemButton {
        private static final long serialVersionUID = 1L;
        @Override
        public void mouseReleased(StarSystem sys, MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
            if (e.getButton() > 3)
                return;
            if (sys.transportSprite().increment(1)) {
                softClick();
                repaint();
            }
            else
                misClick();
        }
        @Override
        public void reset() { super.reset(); }
        @Override
        public int id()     { return TRANSPORT_INCREMENT; }
        @Override
        public boolean contains(int x, int y)  { return super.contains(x,y); }
    }
	private final class TransportStopButton extends Rectangle implements SystemButton {
        private static final long serialVersionUID = 1L;
        @Override
        public void mouseReleased(StarSystem sys, MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
            if (e.getButton() > 3)
                return;
            sys.transportSprite().clear();
            softClick();
            repaint();
        }
        @Override
        public void reset() { setBounds(0,0,0,0); }
        @Override
        public int id()     { return TRANSPORT_STOP; }
        @Override
        public boolean contains(int x, int y)  { return super.contains(x,y); }
    }
	private final class SystemFlagButton extends Rectangle implements SystemButton {
        private static final long serialVersionUID = 1L;
        @Override
        public void mouseReleased(StarSystem sys, MouseEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
        	setModifierKeysState(e); // BR: For the Flag color selection
            if (e.getButton() > 3)
                return;
            boolean rightClick  = SwingUtilities.isRightMouseButton(e);
            boolean middleClick = SwingUtilities.isMiddleMouseButton(e);            
        	// BR: if 3 buttons:
        	//   - Middle click = Reset
        	//   - Right click = Reverse
            if (middleClick)
                player().sv.resetFlagColor(sys.id);
            else if (rightClick)
            	if (has3Buttons())
                    player().sv.toggleFlagColor(sys.id, true);
            	else
            		player().sv.resetFlagColor(sys.id);
            else
                player().sv.toggleFlagColor(sys.id, false);
            softClick();
            repaint();
        }
        @Override
        public void mouseWheelMoved(StarSystem sys, MouseWheelEvent e) {
        if (!hotSeatCanEdit(player().id)) return;
        	setModifierKeysState(e); // BR: For the Flag color selection
            int rot = e.getWheelRotation();
            if (rot < 0)
                player().sv.toggleFlagColor(sys.id, true);
            else 
                player().sv.toggleFlagColor(sys.id, false);
        }
        @Override
        public boolean wantsMouseWheel()       { return true; }
        @Override
        public void reset() { setBounds(0,0,0,0); }
        @Override
        public int id()     { return SYSTEM_FLAG; }
        @Override
        public boolean contains(int x, int y)  { return super.contains(x,y); }
    }
}