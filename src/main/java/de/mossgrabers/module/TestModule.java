// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.Preferences;
import com.bitwig.extension.controller.api.SettableEnumValue;

import de.mossgrabers.BooleanSetting;
import de.mossgrabers.TestFramework;


/**
 * Base class for test modules.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public abstract class TestModule
{
    private final String moduleName;


    /**
     * Constructor.
     *
     * @param moduleName The name of the module
     */
    protected TestModule (final String moduleName)
    {
        this.moduleName = moduleName;
    }


    /**
     * Register the tests of a module.
     *
     * @param tf The API test framework
     * @param host The controller host
     * @return Returns true if the module is enabled
     */
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        final Preferences preferences = host.getPreferences ();
        final SettableEnumValue setting = preferences.getEnumSetting ("All", this.moduleName, BooleanSetting.OPTIONS, BooleanSetting.OPTIONS[0]);
        setting.markInterested ();
        final boolean isEnabled = BooleanSetting.isTrue (setting);
        if (isEnabled)
            tf.beginModuleTest (this.moduleName);
        return isEnabled;
    }
}
