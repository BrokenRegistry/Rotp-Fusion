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
package rotp;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.URISyntaxException;
import java.util.ArrayList; // modnar: change to cleaner icon set
import java.util.List; // modnar: change to cleaner icon set

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import rotp.model.game.GameSession;
import rotp.model.game.MOO1GameOptions;
import rotp.model.game.RulesetManager;
import rotp.model.planet.PlanetFactory;
import rotp.model.ships.ShipLibrary;
import rotp.model.tech.TechLibrary;
import rotp.multiplayer.session.Phase1ConsoleHarness;
import rotp.ui.BasePanel;
import rotp.ui.RotPUI;
import rotp.ui.SwingExceptionHandler;
import rotp.ui.UserPreferences;
import rotp.ui.diplomacy.DialogueManager;
import rotp.ui.util.planets.PlanetImager;
import rotp.util.AnimationManager;
import rotp.util.FontManager;
import rotp.util.ImageManager;
import rotp.util.LanguageManager;
import rotp.util.Logger;
import rotp.util.OSUtil;
import rotp.util.Rand;
import rotp.util.sound.SoundManager;

public final class Rotp {
    private static final int MB = 1048576;
    public static final String version   = RotpGovernor.governorVersion();
    public static final String buildTime = RotpGovernor.governorBuildTime();
    public static final String repName   = RotpGovernor.governorRepName();
    public static final int IMG_W = 1229;
    public static final int IMG_H = 768;
	private static int winW	= IMG_W;
	private static int winH	= IMG_H;
	private static boolean noOptions	= true;		// BR: Options are not ready to be called
	private static boolean initialized	= false;	// BR: Options are not ready to be called
    private static Rand random = new Rand(); // BR: to allow RNG reset
	public static int IMG_W()		{ return IMG_W; }
	public static int IMG_H()		{ return IMG_H; }
	public static int winW()		{ return winW; }
	public static int winH()		{ return winH; }
	public static int xMargin()		{ return (winW - IMG_W)/2; }
	public static int xMarginS()	{ return (int) (resizeAmt()/2 * (winW - IMG_W)); }
    public static Rand rand()		{ return random; }
    public static void rand(Rand r)	{ random = r; }

    public static String jarFileName = "rotp-" + version + RotpGovernor.miniSuffix() + ".jar";
    private static String exeFileName = "rotp-" + version + ".exe";
    public static boolean countWords = false;
    private static String startupDir;
    private static boolean underTest = false; // TO DO BR: set to false
    private static Boolean isIDE;
    private static JFrame frame;
    public static String releaseId = version;
    public static long startMs = System.currentTimeMillis();
    public static long maxHeapMemory = Runtime.getRuntime().maxMemory() / MB;
	// public static int maximumSystems = (maxHeapMemory > 4096 ?  75 : 100) * (int)(maxHeapMemory-600);
	// BR: limited to 50k as it's already unplayable at this amount....
	public static int maximumSystems = Math.min(100000, 25 * (int)(maxHeapMemory-600));
    //public static long maxUsedMemory;
    //public static long maxAllocatedMemory;
    //public static long memoryReserve = -1;
    //public static boolean isMemoryMonitored = false;
    public static boolean logging;
    private static float resizeAmt =  -1.0f;
    private static int actualAlloc = -1;
    private static boolean reloadRecentSave = false;
    private static MemoryTracker memoryTracker;

    private static GraphicsDevice device;

	public static boolean initialized()	{ return initialized; }
	public static JFrame getFrame()		{ return frame; }
	public static boolean memoryLow()	{ return memoryTracker().memoryLow(); }
	public static String getMemoryInfo(boolean screen)	{ return(memoryTracker().getMemoryInfo(screen)); }
	public static boolean noOptions(String id)	{ // NO_UCD // Keep for debug
		if (noOptions)
			ifIDE("### noOptions() usefully called from " + id + " ###");
		return noOptions;
	}
	public static void noOptions(boolean noOpt)	{ noOptions = noOpt; }
	public static boolean noOptions()			{ return noOptions; }

    public static void main(String[] args) {
        frame = new JFrame("Remnants of the Precursors");
        String loadSaveFile = "";
        if (args.length == 0) {
            if (restartWithMoreMemory(frame, false))
                return;
            logging = false;
        }
        else {
            if (args[0].toLowerCase().endsWith(".rotp"))
                loadSaveFile = args[0];
        }

        reloadRecentSave = containsArg(args, "reload");
        logging = containsArg(args, "log");
        stopIfInsufficientMemory(frame, (int)maxHeapMemory);
        Thread.setDefaultUncaughtExceptionHandler(new SwingExceptionHandler());
        frame.addWindowListener(new ExitCloseWindowAdapter());
		frame.setLayout(new BorderLayout());

		// BR: Split the static initialization to get some control over it.
		// note: referencing the RotPUI class was executing its static block
		// which loads in sounds, images, etc
		// Init Self Instanced Utility classes
		initUtils();

		// Init the interfaces that create all the options tools
		// This will create newGameOptions
		RulesetManager.current();

		// Create all the UI panels stored in RotPUI
		RotPUI rotpUI = new RotPUI();

		// Assign the UI to the Frame
		frame.add(rotpUI, BorderLayout.CENTER);

		// Initialize the UI panels
		rotpUI.initModel();
		initialized = true;

		// Initialize the option tools
		rotpUI.init();

        // modnar: change to cleaner icon set
        List<Image> iconImages = new ArrayList<>();
        iconImages.add(ImageManager.current().image("ROTP_MOD_ICON3"));
        iconImages.add(ImageManager.current().image("ROTP_MOD_ICON2"));
        iconImages.add(ImageManager.current().image("ROTP_MOD_ICON1"));
        frame.setIconImages(iconImages);

        // check after ROTPUI is created
        stopIfNoFilePermissions(frame);

        Image img = ImageManager.current().image("LANDSCAPE_RUINS_ORION");
        BufferedImage bimg = RotpGovernor.toBufferedImage(img);
        BufferedImage square = bimg.getSubimage(bimg.getWidth()-bimg.getHeight(), 0, bimg.getHeight(), bimg.getHeight());
        frame.setIconImage(square);

        boolean failedFullScreen = false;
        if (UserPreferences.fullScreen()) {
            if (device().isFullScreenSupported()) {
            	frame.setUndecorated(true);
            	device().setFullScreenWindow(frame);
            	resizeAmt();
            }
            else
            	failedFullScreen = true;
        }
        else if (failedFullScreen || UserPreferences.borderless()) {
        	frame.setLocation(device().getDefaultConfiguration().getBounds().x,
					  device().getDefaultConfiguration().getBounds().y);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setUndecorated(true);
            resizeAmt();
        }
        else {
            frame.setResizable(false);
            device().setFullScreenWindow(null);
        	frame.setLocation(device().getDefaultConfiguration().getBounds().x,
        					  device().getDefaultConfiguration().getBounds().y);
            setFrameSize();
        }

        // this will not catch 32-bit JREs on all platforms, but better than nothing
        String bits = System.getProperty("sun.arch.data.model").trim();
        if (bits.equals("32"))
            rotpUI.mainUI().showJava32BitPrompt();
        else if (reloadRecentSave)
            GameSession.instance().loadRecentSession(false);
        else if (!loadSaveFile.isEmpty())
            GameSession.instance().loadSession("", loadSaveFile, false);

        becomeVisible();
        if (containsArg(args, "phase1")) {
            Thread harness = new Thread(Phase1ConsoleHarness::run, "Phase1ConsoleHarness");
            harness.setDaemon(true);
            harness.start();
        }
        installGCMonitoring();
		System.out.println("OS = " + OSUtil.getOS()); // To initialize the value
//        isIDE(); // To initialize the value
        if(isIDE())
        	PomUpdater.updatePom();
    }
	private static MemoryTracker memoryTracker()	{
		if (memoryTracker == null)
			memoryTracker = new MemoryTracker(maxHeapMemory);
		return memoryTracker;
	}
    private static void installGCMonitoring() { memoryTracker(); }
    private static GraphicsDevice device() {
    	if (device == null) {
            int selectedScreen = UserPreferences.selectedScreen();
            if (selectedScreen < 0)
            	device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            else {
                GraphicsDevice[] gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
                selectedScreen = Math.min(selectedScreen, gd.length-1);
                device = gd[selectedScreen];
            }
    	}
        return device;
    }
    public static int maxScreenIndex() {
    	return GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices().length-1;
    }
    public static void becomeVisible() { frame.setVisible(true); }
    public static void setVisible(boolean b) { frame.setVisible(b); } // BR: used by command console only

    private static boolean containsArg(String[] argList, String key) {
        for (String s: argList) {
            if (s.equalsIgnoreCase(key))
                return true;
        }
        return false;
    }
    public static void setFrameSize() {
        resizeAmt = -1;
		Dimension size = getSize();
        FontManager.current().resetFonts();
        if (logging)
			System.out.println("setting size to: " + size.width + " x " + size.height);
		frame.getContentPane().setPreferredSize(new Dimension(size.width, size.height));
        frame.pack();
    }
	public static Dimension getSize() {
		Rectangle rect = device().getDefaultConfiguration().getBounds();
		if (UserPreferences.isWindowed()) {
			float sizeAdj = UserPreferences.screenSizePct() / 100f;
			winW = (int) (sizeAdj * rect.width);
			winH = (int) (winW / UserPreferences.screenRatio());
			if (winH < IMG_H) {
				winH = IMG_H;
				winW = (int) (winH * UserPreferences.screenRatio());
				SoundManager.current().playAudioClip("MisClick");
			}
			return new Dimension(winW, winH);
		}
			winW = rect.width;
			winH = rect.height;
		return new Dimension(rect.width, rect.height);
	}
    public static float resizeAmt() {
        if (resizeAmt < 0) {
			int pct = UserPreferences.isWindowed() ? UserPreferences.screenSizePct() : 100;
            if (pct==-1)
            	resizeAmt = 1f;
            else {
                Dimension size = getSize();
				float adjW = (float) size.width/IMG_W;
				float adjH = (float) size.height/IMG_H;
				resizeAmt = adjH > adjW? adjW : adjH;
            }
            //(new BasePanel()).loadScaledIntegers();
            new BasePanel();
            if (logging)
                System.out.println("resize amt:"+resizeAmt);
        }
        return resizeAmt;
    }
    public static String jarPath()		 {
        if (startupDir == null) {
            try {
                File jarFile = new File(Rotp.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath());
                startupDir = jarFile.getParentFile().getPath();
            } catch (URISyntaxException ex) {
                System.out.println("Unable to resolve jar path: "+ex.toString());
                startupDir = ".";
            }
        }
        return startupDir;
    }
	public	static boolean isUnderTest()	{ return underTest && isIDE(); }
	public	static boolean isIDE()			{
		if (isIDE == null) {
			isIDE = jarPath().toUpperCase().endsWith("TARGET");
			ifIDE("IDE detected");
		}
		return isIDE;
	}
	public	static boolean ifIDE(String out)		{
		if (isIDE()) {
			System.out.println("@ " + out);
			return true;
		}
		return false;
	}
	public	static boolean ifUnderTest(String out)	{
		if (isUnderTest()) {
			System.out.println("^@ " + out);
			return true;
		}
		return false;
	}
    private static void stopIfInsufficientMemory(JFrame frm, int allocMb) {
        if (allocMb < 260) {
            JOptionPane.showMessageDialog(frm, "Error starting game: Not enough free memory to play");
            System.exit(0);
        }
    }
    private static void stopIfNoFilePermissions(JFrame frm) {
        if (UserPreferences.save() < 0) {
            JOptionPane.showMessageDialog(frm, "Error starting game: Installed in directory with insufficient file permissions.");
            System.exit(0);
        }
    }
	public static void restart() {
        File exeFile = new File(startupDir+"/"+exeFileName);
        String execStr = exeFile.exists() ? exeFileName : actualAlloc < 0 ? "java -jar "+jarFileName : "java -Xmx"+actualAlloc+"m -jar "+jarFileName+" arg1";

        try {
            Runtime.getRuntime().exec(execStr);
            System.exit(0);
        } catch (IOException ex) {
            System.err.println("Error attempting restart: ");
            ex.printStackTrace();
        }
    }
    public static void restartFromLowMemory() {
        restartWithMoreMemory(frame, true);
    }

	private static boolean restartWithMoreMemory(JFrame frm, boolean reload) {
        // MXBeans are not supported by GraalVM Native, so skip this part
        if (RotpGovernor.GRAALVM_NATIVE) {
            System.out.println("Running as GraalVM Native image");
            return false;
        }
		long memorySize = ((com.sun.management.OperatingSystemMXBean) ManagementFactory
							.getOperatingSystemMXBean()).getTotalMemorySize();
		long freeMemory = ((com.sun.management.OperatingSystemMXBean) ManagementFactory
							.getOperatingSystemMXBean()).getFreeMemorySize();
        int maxMb = (int) (memorySize / MB);
        long allocMb = Runtime.getRuntime().maxMemory() / MB;
        int freeMb = (int) (freeMemory / MB);
        String bits = System.getProperty("sun.arch.data.model");

        System.out.println("maxMB:"+maxMb+"  freeMB:"+freeMb+"  allocMb:"+allocMb+"   bits:"+bits);
        // if system has given us 2.5G+, then we're good
        if (!reload && (allocMb >= 2560))
            return false;
//        if (!reload && (allocMb >= 1536)) // TO DO BR: Remove -Xmx1536m
//            return false;

        // desiredAlloc is 1G or 1/3rd of max memory, whichever is higher
        int desiredAlloc = Math.max(1024, maxMb/3);
        // we'll alloc smallest of the desired Alloc or 75% of free memory (after 500mb overhead)
        actualAlloc = Math.min(desiredAlloc, (int)((freeMb+allocMb-500)*0.75));
        // if we're not a 64-bit JVM, limit requested heap to 1600Mb
        if (!bits.equals("64"))
            actualAlloc = Math.min(actualAlloc, 1200);
        // if that amount is <500M, then show an error
        System.out.println("restarting with MB:"+actualAlloc);
        if (!reload && (actualAlloc < allocMb))
            return false;

        try {
            stopIfInsufficientMemory(frm, actualAlloc*9/10);
            String argString = reload ? " reload" : " arg1";
            String execStr  = "java -Xmx"+actualAlloc+"m -jar "+jarFileName+argString;
            System.out.println("Only "+(int) allocMb+"Mb memory allocated by OS. Restarting game with command: "+execStr);
            Runtime.getRuntime().exec(execStr);
            System.exit(0);
            return true;
        } catch (IOException ex) {
            System.err.println("Error attempting restart: ");
            ex.printStackTrace();
        }
        return false;
    }

	public static Throwable startupException;
	private static void initUtils()	{
		Logger.registerLogListener(Logger::logToFile);
		// startupException = new Throwable("For debug");
		// needed for opening ui
		try { UserPreferences.load(true); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: UserPreferences init " + t.getMessage());
		}
		try { TechLibrary.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: TechLibrary init: " + t.getMessage());
		}
		try { LanguageManager.current().selectedLanguageName(); }
		catch (Throwable t) {
			System.out.println("Err: LanguageManager init: " + t.getMessage());
		}
		try { SoundManager.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: SoundManager init: " + t.getMessage());
		}
		try { ImageManager.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: ImageManager init: " + t.getMessage());
		}
		try { AnimationManager.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: AnimationManager init: " + t.getMessage());
		}
		try { DialogueManager.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: DialogueManager init: " + t.getMessage());
		}
		try { ShipLibrary.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: ShipLibrary init: " + t.getMessage());
		}
		try { PlanetImager.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: PlanetImager init: " + t.getMessage());
		}
		try { PlanetFactory.current(); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: PlanetFactory init: " + t.getMessage());
		}
		// IGameOption statics elements creation
		try { new MOO1GameOptions(false); }
		catch (Throwable t) {
			startupException = t;
			System.out.println("Err: IGameOption statics elements creation: " + t.getMessage());
		}
	}
	private static class ExitCloseWindowAdapter extends WindowAdapter {
		@Override public void windowClosing(WindowEvent e) { System.exit(0); }
	}
}
