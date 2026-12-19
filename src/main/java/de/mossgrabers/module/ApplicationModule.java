// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.Application;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.QuantizeSettings;

import java.util.Set;


/**
 * Module tests for the Application class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class ApplicationModule extends TestModule
{
    private static final Set<String> PANEL_LAYOUTS            = Set.of ("ARRANGE", "MIX", "EDIT", "PLAY");
    private static final Set<String> FOCUSED_PANELS           = Set.of ("ARRANGER", "LAUNCHER", "MIXER", "DETAIL_EDITOR", "DEVICES", "BROWSER", "INSPECTOR", "PROJECT", "STUDIO_IO", "OTHER");
    private static final Set<String> DISPLAY_LAYOUTS          = Set.of ("Single Display (Small)", "Single Display (Large)", "Dual Display (Studio)", "Dual Display (Arranger/Mixer)", "Dual Display (Master/Detail)", "Triple Display", "Tablet");
    private static final String []   RECORD_QUANTIZATION_GRID =
    {
        "OFF",
        "1/32",
        "1/16",
        "1/8",
        "1/4"
    };
    private static final String []   QUANTIZE_GRID            =
    {
        "halfs",
        "quarters",
        "eighth",
        "sixteenth",
        "thirty_seconds",
        "sixty_fourth",
        "hundred_twenty_eighth",
        "two_hundred_fifty_sixth"
    };
    private static final String []   QUANTIZE_SUBDIVISION     =
    {
        "straight",
        "triplet",
        "quintole",
        "septole"
    };
    private static final String []   END_QUANTIZATION         =
    {
        "duration",
        "fixed_duration",
        "end_time",
        "legato"
    };


    /**
     * Constructor.
     */
    public ApplicationModule ()
    {
        super ("Application");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final Application application = host.createApplication ();
        tf.assertNotNull ("Application not created.", application);

        tf.testBooleanValue ("application.hasActiveEngine", application.hasActiveEngine ());
        tf.testStringValue ("application.projectName", application.projectName (), "UnitTestsProject");
        tf.testStringValue ("application.panelLayout", application.panelLayout (), PANEL_LAYOUTS);
        tf.testStringValue ("application.displayProfile", application.displayProfile (), DISPLAY_LAYOUTS);

        // API 10
        tf.testEnumValue ("application.recordQuantizationGrid", application.recordQuantizationGrid (), RECORD_QUANTIZATION_GRID, RECORD_QUANTIZATION_GRID[0], RECORD_QUANTIZATION_GRID[4], RECORD_QUANTIZATION_GRID[2]);
        tf.testBooleanValue ("application.recordQuantizeNoteLength", application.recordQuantizeNoteLength ());

        // API 15 - depend on the undo history, therefore both values are allowed
        tf.testBooleanValue ("application.canUndo", application.canUndo ());
        tf.testBooleanValue ("application.canRedo", application.canRedo ());

        // API 26 - the focused panel depends on the user interface, therefore all values are
        // allowed
        tf.testEnumValue ("application.focusedPanel", application.focusedPanel (), FOCUSED_PANELS, null, null, null);

        final QuantizeSettings quantizeSettings = application.quantizeSettings ();
        tf.assertNotNull ("Quantize settings not created.", quantizeSettings);
        tf.testSettableEnumValue ("application.quantizeSettings.grid", quantizeSettings.grid (), QUANTIZE_GRID, "sixteenth");
        tf.testSettableEnumValue ("application.quantizeSettings.gridSubdivision", quantizeSettings.gridSubdivision (), QUANTIZE_SUBDIVISION, "straight");
        tf.testSettableBooleanValue ("application.quantizeSettings.useEditorGrid", quantizeSettings.useEditorGrid (), Boolean.TRUE, null, null);
        tf.testSettableRangedValue ("application.quantizeSettings.startAmount", quantizeSettings.startAmount (), Double.valueOf (1.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), "1.0");
        tf.testSettableRangedValue ("application.quantizeSettings.endAmount", quantizeSettings.endAmount (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), "0.0");
        tf.testSettableRangedValue ("application.quantizeSettings.positionAmount", quantizeSettings.positionAmount (), Double.valueOf (1.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), "1.0");
        tf.testSettableEnumValue ("application.quantizeSettings.endQuantization", quantizeSettings.endQuantization (), END_QUANTIZATION, "duration");
        tf.testSettableRangedValue ("application.quantizeSettings.humanize", quantizeSettings.humanize (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), "0.0");
        tf.testSettableRangedValue ("application.quantizeSettings.swing", quantizeSettings.swing (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), "0.0");
        tf.testSettableBooleanValue ("application.quantizeSettings.overlapCorrection", quantizeSettings.overlapCorrection (), Boolean.FALSE, null, null);

        return true;
    }
}
