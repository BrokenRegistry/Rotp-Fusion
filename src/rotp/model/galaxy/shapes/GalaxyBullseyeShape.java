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

import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import rotp.model.game.IGalaxyOptions.IShapeOption;
import rotp.model.game.IGalaxyOptions.ShapeOptionList;
import rotp.model.game.IGameOptions;

// modnar: custom map shape, Bulls eye
public final class GalaxyBullseyeShape extends GalaxyShape {
	private static final long serialVersionUID = 1L;
	private	static final String SHORT_NAME	= "BULLSEYE";
	private	static final String BASE_NAME	= ROOT_NAME + SHORT_NAME;
	public	static final String NAME		= UI_KEY + BASE_NAME;
	private	static final int DEFAULT_OPT_1	= 0;
	private	static final double RING_4	= 0.953;
	private	static final double RING_3	= 0.675;
	private	static final double RING_2	= 0.629;
	private	static final double RING_1	= 0.0935;
	private	static final double RING_0	= 0.0374;
	private	static final double RING_RG	= RING_0 * RING_0;
	private static ShapeOptionList param1;

	private static ShapeOptionList param1()	{
		if (param1 == null) {
			param1 = new ShapeOptionList(
			BASE_NAME, 1,
			new ArrayList<>(Arrays.asList(
				"SETUP_BULLSEYE_0",
				"SETUP_BULLSEYE_1",
				"SETUP_BULLSEYE_2",
				RANDOM_OPTION
				) ),
			DEFAULT_OPT_1);
		}
		return param1;
	}

	private Shape square;
	private Area totalArea, squareArea;
	private float adjust_density = 2.0f;
	private double rWidth, rMax, rndOffset, rndMult;
	private int numElements;

	public GalaxyBullseyeShape(IGameOptions options, boolean[] rndOpt)	{ super(options, rndOpt); }

	@Override public IShapeOption<?> paramOption1()	{ return param1(); }
	@Override public List<String> options1()		{ return param1().getOptions(); }
	@Override public String name()					{ return NAME; }
	@Override public GalaxyShape get()				{ return this; }

	@Override public float maxScaleAdj()			{ return 1.0f; }
	@Override float	minEmpireFactor()				{ return 4f; }
	@Override boolean	allowExtendedPreview()		{ return false; }
	@Override void init(int n)	{
		super.init(n);
		// modnar: different bulls eye/target configurations with options1
		switch(option1) {
			case 0: { // standard dart board, exclusiveOr
				adjust_density = 2f;
				// reset w/h vars since aspect ratio may have changed
				float gH = galaxyHeightLY();
				rMax = gH/2;
	
				// number of arc sections in the dart board
				numElements = (int) Math.min(20, Math.ceil(Math.sqrt(nominalSystemNumber) / 4.0f));
				break;
			}
			case 1: { // concentric ring target
				adjust_density = 1.0f;
				// reset w/h vars since aspect ratio may have changed
				float gH = galaxyHeightLY();
				rMax = gH/2;

				// number of rings/halos
				numElements = 1 + (int) Math.min(50, Math.floor(Math.sqrt(nominalSystemNumber)/2.5f));
				rWidth = rMax/numElements/2;
				final double rStepMin = 3 * Math.sqrt(sysBuffer);
				if (rWidth < rStepMin) {
					adjust_density *= rStepMin / rWidth;
					rWidth = rStepMin;
				}
				initWidthHeight();
				rndOffset = rWidth * rWidth / (rMax * rMax);
				rndMult = 1 - rndOffset;
				break;
			}
            case 2: { // concentric square target
                adjust_density = 1.2f;
                // reset w/h vars since aspect ratio may have changed
                initWidthHeight();

				float gE = galaxyEdgeBuffer();
				float gH = galaxyHeightLY();

                // number of rings/halos
                int nRings = (int) Math.min(200, Math.floor(Math.sqrt(nominalSystemNumber)/3));

                // width of each ring/halo, in ly
				float rWidth = max(3, gH/62);

                // create each square ring/halo
                square = new Rectangle2D.Float(gE,gE,gH,gH);
                squareArea = new Area(square);
                totalArea = squareArea;
                square = new Rectangle2D.Float(gE+rWidth/2, gE+rWidth/2, gH-rWidth, gH-rWidth);
                squareArea = new Area(square);
                totalArea.subtract(squareArea);

                for ( int i = 1; i < nRings; i++ ){
                    float ringD = 1.0f-1.0f*i/nRings;
                    float ringPos = 0.5f*(1.0f-ringD);

                    square = new Rectangle2D.Float(gE+ringPos*gH, gE+ringPos*gH, ringD*gH, ringD*gH);
                    squareArea = new Area(square);
                    totalArea.add(squareArea);
                    square = new Rectangle2D.Float(gE+ringPos*gH+rWidth/2, gE+ringPos*gH+rWidth/2, ringD*gH-rWidth, ringD*gH-rWidth);
                    squareArea = new Area(square);
                    totalArea.subtract(squareArea);
                }

                // central bulls-eye
                square = new Rectangle2D.Float(gE+0.5f*gH*(1.0f-0.5f/nRings), gE+0.5f*gH*(1.0f-0.5f/nRings), 0.5f*gH/nRings, 0.5f*gH/nRings);
                squareArea = new Area(square);
                totalArea.add(squareArea);
                break;
            }
        }
    }
	private void setRandomForRing(StarPt pt)	{
		double angle = randY.nextDouble() * twoPI;
		double delta = rand.nextFloat() * rWidth;
		int ring = 1 + 2 * (int) (Math.sqrt(randX.nextDouble() * rndMult + rndOffset) * numElements);
		double radius = ring * rWidth + delta;
		pt.x = (float) (cx + radius * Math.cos(angle));
		pt.y = (float) (cy + radius * Math.sin(angle));
	}
	private void setRandomForTarget(StarPt pt)	{
		double radius = Math.sqrt(randX.nextDouble(RING_RG, 1));
		if (radius < RING_1) {		// Center full ring
			radius *= rMax;
			double angle = randY.nextDouble() * twoPI;
			pt.x = (float) (cx + radius * Math.cos(angle));
			pt.y = (float) (cy + radius * Math.sin(angle));
			return;
		}
		double angle = randY.nextDouble();
		int arc = rand.nextInt(numElements);
		if (radius > RING_4 || radius < RING_3 && radius > RING_2)	// Darker Arc
			angle += 1;
		radius *= rMax;
		angle = (angle/2 + arc) * twoPI / numElements;
		pt.x = (float) (cx + radius * Math.cos(angle));
		pt.y = (float) (cy + radius * Math.sin(angle));
	}
	@Override void setRandom(StarPt pt)	{
		if (option1 == 0)
			setRandomForTarget(pt);
		else if (option1 == 1)
			setRandomForRing(pt);
		else {
			int edgeBuffer = galaxyEdgeBuffer();
			pt.x = edgeBuffer + (fullWidth  - 2*edgeBuffer) * randX.nextFloat();
			pt.y = edgeBuffer + (fullHeight - 2*edgeBuffer) * randY.nextFloat();
		}
	}
	private int getSide()	{
		double side = Math.sqrt(adjust_density * nominalSystemNumber * adjustedSizeFactor());
		rMax = side/2;
		rWidth = rMax/numElements/2;
		rndOffset = rWidth * rWidth / (rMax * rMax);
		rndMult = 1 - rndOffset;
		return (int) side;
	}
	@Override int galaxyWidthLY()		{ return (int) getSide(); }
	@Override int galaxyHeightLY()		{ return (int) getSide(); }
	@Override boolean valid(StarPt p)	{
		if (option1 <= 1)
			return true;
		else
			return totalArea.contains(p.x, p.y);
	}
	@Override boolean nebulaValid(StarPt p)	{
		if (option1 <= 1) {
			final double dx = p.x - cx;
			final double dy = p.y - cy;
			return (dx*dx + dy*dy) < (rMax * rMax);
		}
		else
			return totalArea.contains(p.x, p.y);
	}
	@Override float sizeFactor(String size)	{ return settingsFactor(1f); }
}
