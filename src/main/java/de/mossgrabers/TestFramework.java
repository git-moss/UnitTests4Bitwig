// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.Set;

import com.bitwig.extension.controller.api.BooleanValue;
import com.bitwig.extension.controller.api.ColorValue;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.DoubleValue;
import com.bitwig.extension.controller.api.EnumValue;
import com.bitwig.extension.controller.api.IntegerValue;
import com.bitwig.extension.controller.api.Parameter;
import com.bitwig.extension.controller.api.RangedValue;
import com.bitwig.extension.controller.api.SettableBeatTimeValue;
import com.bitwig.extension.controller.api.SettableBooleanValue;
import com.bitwig.extension.controller.api.SettableColorValue;
import com.bitwig.extension.controller.api.SettableDoubleValue;
import com.bitwig.extension.controller.api.SettableEnumValue;
import com.bitwig.extension.controller.api.SettableIntegerValue;
import com.bitwig.extension.controller.api.SettableRangedValue;
import com.bitwig.extension.controller.api.SettableStringValue;
import com.bitwig.extension.controller.api.StringArrayValue;
import com.bitwig.extension.controller.api.StringValue;
import com.bitwig.extension.controller.api.TimeSignatureValue;
import com.bitwig.extension.controller.api.Value;

import de.mossgrabers.module.BrowserModule;


/**
 * Test framework for Bitwig Studio Value properties.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class TestFramework
{
    private static final String        TAG_DISPLAYED_VALUE = ".displayedValue";

    private static final String        OK                  = "', OK.";

    /** The options for testing the value access. */
    public static final String []      VALUE_ACCESS        =
    {
        "Getter",
        "Observer",
        "Both"
    };

    /** The delay to wait for an answer from Bitwig. */
    public static final int            ANSWER_DELAY        = 100;

    private static final String        OBSERVING_PROPERTY  = "Observing property ";
    private static final Set<Boolean>  BOOLEAN_OPTS        = Set.of (Boolean.FALSE, Boolean.TRUE);

    private final ConsoleLogger        logger;
    private final ControllerHost       host;
    private final LinkedList<Runnable> scheduler           = new LinkedList<> ();
    private final Set<ColorValue>      blueFixedColors     = Collections.newSetFromMap (new IdentityHashMap<> ());
    private SettableEnumValue          valueAccessSetting;


    /**
     * Constructor.
     *
     * @param host The controller host
     * @param logger Status logging
     */
    public TestFramework (final ControllerHost host, final ConsoleLogger logger)
    {
        this.host = host;
        this.logger = logger;
    }


    /**
     * Set the settings for dis-/enabling testing getters and/or observers.
     *
     * @param valueAccessSetting Test property getters, observers or both
     */
    public void setSettings (final SettableEnumValue valueAccessSetting)
    {
        this.valueAccessSetting = valueAccessSetting;
    }


    /**
     * Mark a new section for a module test.
     *
     * @param moduleName The name of the module
     */
    public void beginModuleTest (final String moduleName)
    {
        this.host.scheduleTask (() -> this.scheduleFunction (new ModuleSection (moduleName)), ANSWER_DELAY);
    }


    /**
     * Test a time signature property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testTimeSignature (final String propertyName, final TimeSignatureValue property, final String defaultValue, final String minValue, final String maxValue, final String testValue)
    {
        final PropertyTestValues<TimeSignatureValue, String> propertyObject = this.enableTimeSignatureValue (propertyName, property, defaultValue, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a parameter property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     * @param defaultDisplayValue The displayed string value to test
     * @param defaultNameValue The displayed name to test
     */
    public void testParameter (final String propertyName, final Parameter property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue, final String defaultDisplayValue, final String defaultNameValue)
    {
        this.testParameter (propertyName, property, defaultValue, minValue, maxValue, testValue, defaultDisplayValue, defaultNameValue, null, null, null);
    }


    /**
     * Test a beat time value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     * @param expectedFormattedBeatTime The formatted beat time to test
     */
    public void testSettableBeatTimeValue (final String propertyName, final SettableBeatTimeValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue, final String expectedFormattedBeatTime)
    {
        final PropertyTestValues<SettableBeatTimeValue, Double> propertyObject = this.enableSettableBeatTimeValue (propertyName, property, defaultValue, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
        this.host.scheduleTask (() -> this.delayedTestFormattedBeatTime (propertyObject, expectedFormattedBeatTime), ANSWER_DELAY);
    }


    /**
     * Test a parameter property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     * @param defaultDisplayValue The displayed string value to test
     * @param defaultNameValue The displayed name to test
     * @param minNameValue A value for the name to test
     * @param maxNameValue A second value for the name to test
     * @param testNameValue A third value for the name to test
     */
    public void testParameter (final String propertyName, final Parameter property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue, final String defaultDisplayValue, final String defaultNameValue, final String minNameValue, final String maxNameValue, final String testNameValue)
    {
        this.testBooleanValue (propertyName + ".exists", property.exists (), Boolean.TRUE);
        this.testStringValue (propertyName + ".name", property.name (), defaultNameValue, minNameValue, maxNameValue, testNameValue);
        if (minValue != null)
            this.testSettableRangedValue (propertyName + ".value", property.value (), defaultValue, minValue, maxValue, testValue);
        this.testRangedValue (propertyName + ".modulatedValue", property.modulatedValue (), defaultValue);
        this.testStringValue (propertyName + TAG_DISPLAYED_VALUE, property.displayedValue (), defaultDisplayValue);
    }


    /**
     * Test a boolean property value. Note that Value is actually also the SettableValue interface
     * and only different in the documentation!
     *
     * @param propertyName The name of the property
     * @param property The property
     */
    public void testBooleanValue (final String propertyName, final BooleanValue property)
    {
        this.testBooleanValue (propertyName, property, null);
    }


    /**
     * Test a boolean property value. Note that Value is actually also the SettableValue interface
     * and only different in the documentation!
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     */
    public void testBooleanValue (final String propertyName, final BooleanValue property, final Boolean defaultValue)
    {
        final PropertyTestValues<BooleanValue, Boolean> propertyObject = this.enableBooleanValue (propertyName, property, defaultValue, null, null, null);
        this.host.scheduleTask (() -> this.delayedTestBooleanValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a boolean property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     */
    public void testSettableBooleanValue (final String propertyName, final SettableBooleanValue property)
    {
        this.testSettableBooleanValue (propertyName, property, null, null, null);
    }


    /**
     * Test a boolean property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     */
    public void testSettableBooleanValue (final String propertyName, final SettableBooleanValue property, final Boolean defaultValue, final Boolean minValue, final Boolean maxValue)
    {
        final PropertyTestValues<BooleanValue, Boolean> propertyObject = this.enableBooleanValue (propertyName, property, defaultValue, minValue == null ? Boolean.FALSE : minValue, maxValue == null ? Boolean.TRUE : maxValue, null);
        this.host.scheduleTask (() -> this.delayedTestBooleanValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a string property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     */
    public void testStringValue (final String propertyName, final StringValue property, final String defaultValue)
    {
        this.testStringValue (propertyName, property, Collections.singleton (defaultValue));
    }


    /**
     * Test a string property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValues The default values to test
     */
    public void testStringValue (final String propertyName, final StringValue property, final Set<String> defaultValues)
    {
        final PropertyTestValues<StringValue, String> propertyObject = this.enableStringValue (propertyName, property, defaultValues);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a string property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testStringValue (final String propertyName, final StringValue property, final String defaultValue, final String minValue, final String maxValue, final String testValue)
    {
        final PropertyTestValues<StringValue, String> propertyObject = this.enableStringValue (propertyName, property, Collections.singleton (defaultValue), minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a string array property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     */
    public void testStringArrayValue (final String propertyName, final StringArrayValue property, final String [] defaultValue)
    {
        final PropertyTestValues<StringArrayValue, String []> propertyObject = this.enableStringArrayValue (propertyName, property, defaultValue, null, null, null);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a settable enum property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param enumValues The possible values for the enum
     * @param defaultValue The default value to test
     */
    public void testSettableEnumValue (final String propertyName, final SettableEnumValue property, final String [] enumValues, final String defaultValue)
    {
        for (final String enumValue: enumValues)
        {
            final PropertyTestValues<SettableEnumValue, String> propertyObject = this.enableSettableEnumValue (propertyName + " [" + enumValue + "]", property, defaultValue, enumValue);
            this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
        }
    }


    /**
     * Test an integer property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     */
    public void testIntegerValue (final String propertyName, final IntegerValue property, final Integer defaultValue)
    {
        final PropertyTestValues<IntegerValue, Integer> propertyObject = this.enableIntegerValue (propertyName, property, defaultValue, null, null, null);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test an integer property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testIntegerValue (final String propertyName, final IntegerValue property, final Integer defaultValue, final Integer minValue, final Integer maxValue, final Integer testValue)
    {
        final PropertyTestValues<IntegerValue, Integer> propertyObject = this.enableIntegerValue (propertyName, property, defaultValue, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a double property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testDoubleValue (final String propertyName, final DoubleValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue)
    {
        final PropertyTestValues<DoubleValue, Double> propertyObject = this.enableDoubleValue (propertyName, property, defaultValue, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a ranged property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testSettableRangedValue (final String propertyName, final SettableRangedValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue)
    {
        this.testSettableRangedValue (propertyName, property, defaultValue, minValue, maxValue, testValue, null);
    }


    /**
     * Test a ranged property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     * @param defaultDisplayValue The displayed string value
     */
    public void testSettableRangedValue (final String propertyName, final SettableRangedValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue, final String defaultDisplayValue)
    {
        final PropertyTestValues<RangedValue, Double> propertyObject = this.enableRangedValue (propertyName, property, defaultValue, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
        if (defaultDisplayValue != null)
            this.testStringValue (propertyName + TAG_DISPLAYED_VALUE, property.displayedValue (), defaultDisplayValue);
    }


    /**
     * Test a ranged property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     */
    public void testRangedValue (final String propertyName, final RangedValue property, final Double defaultValue)
    {
        this.testRangedValue (propertyName, property, defaultValue, null);
    }


    /**
     * Test a ranged property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test
     * @param defaultDisplayValue The displayed string value
     */
    public void testRangedValue (final String propertyName, final RangedValue property, final Double defaultValue, final String defaultDisplayValue)
    {
        final PropertyTestValues<RangedValue, Double> propertyObject = this.enableRangedValue (propertyName, property, defaultValue, null, null, null);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
        if (defaultDisplayValue != null)
            this.testStringValue (propertyName + TAG_DISPLAYED_VALUE, property.displayedValue (), defaultDisplayValue);
    }


    /**
     * Test an enum property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValues The default values
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testEnumValue (final String propertyName, final EnumValue property, final String [] defaultValues, final String minValue, final String maxValue, final String testValue)
    {
        final Set<String> defaultValuesSet = HashSet.newHashSet (defaultValues.length);
        Collections.addAll (defaultValuesSet, defaultValues);
        this.testEnumValue (propertyName, property, defaultValuesSet, minValue, maxValue, testValue);
    }


    /**
     * Test an enumeration property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValues The default values
     * @param minValue The minimum value to test
     * @param maxValue The maximum value to test
     * @param testValue Another value to test
     */
    public void testEnumValue (final String propertyName, final EnumValue property, final Set<String> defaultValues, final String minValue, final String maxValue, final String testValue)
    {
        final PropertyTestValues<EnumValue, String> propertyObject = this.enableEnumValue (propertyName, property, defaultValues, minValue, maxValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a color property value.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param redValue The value for red
     * @param greenValue The value for green
     * @param blueValue The value for blue
     */
    public void testColorValue (final String propertyName, final ColorValue property, final Double redValue, final Double greenValue, final Double blueValue)
    {
        final PropertyTestValues<ColorValue, Double []> propertyObject = this.enableColorValue (propertyName, property, new Double []
        {
            redValue,
            greenValue,
            blueValue
        }, null);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    /**
     * Test a settable color property value. The color is set to the test value and back to the
     * default value. Only use colors of the Bitwig color palette as the test value since Bitwig
     * might round other colors to the closest palette color.
     *
     * @param propertyName The name of the property
     * @param property The property
     * @param defaultValue The default value to test (red, green, blue)
     * @param testValue The color to set for testing (red, green, blue), must differ from the
     *            default value
     */
    public void testSettableColorValue (final String propertyName, final SettableColorValue property, final Double [] defaultValue, final Double [] testValue)
    {
        final PropertyTestValues<ColorValue, Double []> propertyObject = this.enableColorValue (propertyName, property, defaultValue, testValue);
        this.host.scheduleTask (() -> this.delayedTestValue (propertyObject), ANSWER_DELAY);
    }


    private void delayedTestBooleanValue (final PropertyTestValues<BooleanValue, Boolean> propertyObject)
    {
        // Note that Value is actually also the SettableValue interface and only different in the
        // documentation! Therefore, you need to give no value for minValue to cancel here
        this.delayedTestDefaultValue (propertyObject);

        final Boolean minValue = propertyObject.getMinValue ();
        if (minValue == null)
        {
            this.scheduleFunction (() -> this.logger.fine ("Value is readonly. Done.", 2));
            return;
        }

        final SettableBooleanValue property = (SettableBooleanValue) propertyObject.getProperty ();

        // Don't toggle if not possible
        if (minValue.equals (propertyObject.getMaxValue ()))
        {
            this.scheduleFunction (() -> this.logger.fine ("Value can't be toggled. Done.", 2));
            return;
        }

        // Test if toggling a boolean value works
        this.scheduleFunction (property::toggle);
        this.scheduleFunction (() -> this.assertEqualsValue ("Toggled", getToggledResetValue (propertyObject), propertyObject));

        this.delayedTestValueMinMaxValues (propertyObject);
        this.delayedResetValue (propertyObject);
        this.delayedDisableValueUpdates (propertyObject);

        // Retest, but value must not update
        // Test if toggling a boolean value works
        this.scheduleFunction (property::toggle);
        this.scheduleFunction (() -> this.assertOffValue ("(Off) Toggled", propertyObject));

        this.delayedEnableValueUpdates (property);

        // Now the value update must fire again!
        this.scheduleFunction (() -> this.assertEqualsValue ("(On) Toggled", getToggledResetValue (propertyObject), propertyObject));

        this.delayedResetValue (propertyObject);
    }


    private static Boolean getToggledResetValue (final PropertyTestValues<BooleanValue, Boolean> propertyObject)
    {
        final Boolean value = propertyObject.getResetValue ();
        return value == null ? null : Boolean.valueOf (!value.booleanValue ());
    }


    private <V extends Value<?>, T> void delayedTestValue (final PropertyTestValues<V, T> propertyObject)
    {
        this.delayedTestDefaultValue (propertyObject);

        if (propertyObject.getMinValue () == null)
        {
            this.scheduleFunction (() -> this.logger.fine ("Value is readonly. Done.", 2));
            return;
        }

        final V property = propertyObject.getProperty ();

        // Test setting to a test value
        final T testValue = propertyObject.getTestValue ();
        this.scheduleFunction (() -> this.setPropertyValue (property, testValue));
        this.scheduleFunction (() -> this.assertEqualsValue ("Test", testValue, propertyObject));

        this.delayedTestValueMinMaxValues (propertyObject);
        this.delayedResetValue (propertyObject);
        this.delayedDisableValueUpdates (propertyObject);

        // Test again, but now value must not update
        this.scheduleFunction (() -> this.setPropertyValue (property, testValue));
        this.scheduleFunction (() -> this.assertOffValue ("(Off) Test", propertyObject));

        this.delayedEnableValueUpdates (property);

        // Don't change if not possible
        if (!propertyObject.getMinValue ().equals (propertyObject.getMaxValue ()))
        {
            // Now the value update must fire!
            this.scheduleFunction (() -> this.setPropertyValue (property, testValue));
            this.scheduleFunction (() -> this.assertEqualsValue ("(On) Test", testValue, propertyObject));
        }

        this.delayedResetValue (propertyObject);
    }


    private <V extends Value<?>, T> void delayedTestDefaultValue (final PropertyTestValues<V, T> propertyObject)
    {
        this.logPropertyName (propertyObject);

        // Values arrive asynchronously, therefore read the value when the step is executed and
        // remember it for resetting the property after the test
        this.scheduleFunction (() -> {
            propertyObject.setResetValue (this.readValue (propertyObject));
            this.assertDefaultValue (propertyObject);
        });
    }


    private <V extends Value<?>, T> void assertDefaultValue (final PropertyTestValues<V, T> propertyObject)
    {
        final Set<T> defaultValues = propertyObject.getDefaultValues ();
        if (this.testGetter ())
            this.assertEquals ("Default (get)", defaultValues, this.getPropertyValue (propertyObject.getProperty ()));
        if (!this.testObserver ())
            return;

        // Bitwig only sends an update if the value has changed
        final T observedValue = propertyObject.getObserved ();
        if (observedValue == null)
            this.logger.fine ("Default (observed) value was not reported, unchanged, OK.", 2);
        else
            this.assertEquals ("Default (observed)", defaultValues, observedValue);
    }


    @SuppressWarnings("unchecked")
    private <V extends Value<?>, T> T readValue (final PropertyTestValues<V, T> propertyObject)
    {
        if (this.testGetter ())
            return (T) this.getPropertyValue (propertyObject.getProperty ());

        // If the observer was not called the value is unchanged, use the expected default value
        // for resetting the property, if it is unambiguous
        final T observedValue = propertyObject.getObserved ();
        final Set<T> defaultValues = propertyObject.getDefaultValues ();
        if (observedValue == null && defaultValues.size () == 1)
            return defaultValues.iterator ().next ();
        return observedValue;
    }


    private <V extends Value<?>, T> void logPropertyName (final PropertyTestValues<V, T> propertyObject)
    {
        this.scheduleFunction (() -> this.logger.info ("Test property " + propertyObject.getName (), 1));
    }


    private <V extends Value<?>, T> void delayedTestValueMinMaxValues (final PropertyTestValues<V, T> propertyObject)
    {
        final V property = propertyObject.getProperty ();

        // Test setting to a 'minimum' value
        this.scheduleFunction (() -> this.setPropertyValue (property, propertyObject.getMinValue ()));

        this.scheduleFunction (() -> this.assertEqualsValue ("Min", propertyObject.getMinValue (), propertyObject));

        // Test setting to a 'maximum' value
        this.scheduleFunction (() -> this.setPropertyValue (property, propertyObject.getMaxValue ()));
        this.scheduleFunction (() -> this.assertEqualsValue ("Max", propertyObject.getMaxValue (), propertyObject));
    }


    private void delayedTestFormattedBeatTime (final PropertyTestValues<SettableBeatTimeValue, Double> propertyObject, final String expectedFormattedBeatTime)
    {
        if (this.testGetter ())
            this.scheduleFunction (() -> this.assertEquals (propertyObject.getName () + ".getFormatted", expectedFormattedBeatTime, propertyObject.getProperty ().getFormatted ()));
    }


    private <V extends Value<?>, T> void delayedDisableValueUpdates (final PropertyTestValues<V, T> propertyObject)
    {
        this.scheduleFunction (() -> propertyObject.getProperty ().unsubscribe ());
        // Accept whatever value is reported when unsubscribing but it must not change afterwards
        this.scheduleFunction (() -> propertyObject.setUnsubscribedValue (propertyObject.getObserved ()));
    }


    private void delayedEnableValueUpdates (final Value<?> property)
    {
        this.scheduleFunction (property::subscribe);
    }


    private <V extends Value<?>, T> void delayedResetValue (final PropertyTestValues<V, T> propertyObject)
    {
        this.scheduleFunction (() -> {
            final T value = propertyObject.getResetValue ();
            if (value == null)
            {
                this.logger.error ("Can't reset, the initial value is unknown.", 2);
                return;
            }
            this.logger.fine ("Resetting value to " + printValue (value) + ".", 2);
            this.setPropertyValue (propertyObject.getProperty (), value);
        });
    }


    private PropertyTestValues<BooleanValue, Boolean> enableBooleanValue (final String propertyName, final BooleanValue property, final Boolean defaultValue, final Boolean minValue, final Boolean maxValue, final Boolean testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<BooleanValue, Boolean> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue == null ? BOOLEAN_OPTS : Collections.singleton (defaultValue), minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private PropertyTestValues<TimeSignatureValue, String> enableTimeSignatureValue (final String propertyName, final TimeSignatureValue property, final String defaultValue, final String minValue, final String maxValue, final String testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<TimeSignatureValue, String> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private PropertyTestValues<ColorValue, Double []> enableColorValue (final String propertyName, final ColorValue property, final Double [] defaultValue, final Double [] testValue)
    {
        this.enableGetter (propertyName, property);
        // Set the test color as the minimum and the default color as the maximum value
        final Double [] maxValue = testValue == null ? null : defaultValue;
        final PropertyTestValues<ColorValue, Double []> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, testValue, maxValue, testValue);

        // The blue workaround is only applied to settable colors (tracks, slots, clips) since it
        // was only observed there, see fixBlue
        final boolean isBlueFixed = testValue != null;
        if (isBlueFixed)
            this.blueFixedColors.add (property);

        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver ((red, green, blue) -> propertyObject.setObserved (new Double []
            {
                Double.valueOf (red),
                Double.valueOf (green),
                Double.valueOf (isBlueFixed ? fixBlue (blue) : blue)
            }));
        }
        return propertyObject;
    }


    private PropertyTestValues<StringValue, String> enableStringValue (final String propertyName, final StringValue property, final Set<String> defaultValue)
    {
        return this.enableStringValue (propertyName, property, defaultValue, null, null, null);
    }


    private PropertyTestValues<StringValue, String> enableStringValue (final String propertyName, final StringValue property, final Set<String> defaultValue, final String minValue, final String maxValue, final String testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<StringValue, String> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private PropertyTestValues<StringArrayValue, String []> enableStringArrayValue (final String propertyName, final StringArrayValue property, final String [] defaultValue, final String [] minValue, final String [] maxValue, final String [] testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<StringArrayValue, String []> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private PropertyTestValues<IntegerValue, Integer> enableIntegerValue (final String propertyName, final IntegerValue property, final Integer defaultValue, final Integer minValue, final Integer maxValue, final Integer testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<IntegerValue, Integer> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (value -> propertyObject.setObserved (Integer.valueOf (value)));
        }
        return propertyObject;
    }


    private PropertyTestValues<SettableBeatTimeValue, Double> enableSettableBeatTimeValue (final String propertyName, final SettableBeatTimeValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<SettableBeatTimeValue, Double> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (value -> propertyObject.setObserved (Double.valueOf (value)));
        }
        return propertyObject;
    }


    private PropertyTestValues<SettableEnumValue, String> enableSettableEnumValue (final String propertyName, final SettableEnumValue property, final String defaultValue, final String testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<SettableEnumValue, String> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, testValue, testValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private PropertyTestValues<DoubleValue, Double> enableDoubleValue (final String propertyName, final DoubleValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<DoubleValue, Double> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (value -> propertyObject.setObserved (Double.valueOf (value)));
        }
        return propertyObject;
    }


    private PropertyTestValues<RangedValue, Double> enableRangedValue (final String propertyName, final RangedValue property, final Double defaultValue, final Double minValue, final Double maxValue, final Double testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<RangedValue, Double> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (value -> propertyObject.setObserved (Double.valueOf (value)));
        }
        return propertyObject;
    }


    private PropertyTestValues<EnumValue, String> enableEnumValue (final String propertyName, final EnumValue property, final Set<String> defaultValue, final String minValue, final String maxValue, final String testValue)
    {
        this.enableGetter (propertyName, property);
        final PropertyTestValues<EnumValue, String> propertyObject = new PropertyTestValues<> (propertyName, property, defaultValue, minValue, maxValue, testValue);
        if (this.testObserver ())
        {
            this.logger.fine (OBSERVING_PROPERTY + propertyName, 1);
            property.addValueObserver (propertyObject::setObserved);
        }
        return propertyObject;
    }


    private void enableGetter (final String propertyName, final Value<?> property)
    {
        if (!this.testGetter ())
            return;
        this.logger.fine ("Marking property " + propertyName, 1);
        property.markInterested ();
    }


    private <V extends Value<?>, T> void assertOffValue (final String name, final PropertyTestValues<V, T> propertyObject)
    {
        if (this.testGetter ())
        {
            try
            {
                this.getPropertyValue (propertyObject.getProperty ());
                this.logger.error (name + " (get): No exception was thrown but should be!", 2);
            }
            catch (final RuntimeException ex)
            {
                this.logger.fine (name + " (get): '" + ex.getLocalizedMessage () + OK, 2);
            }
        }

        if (!this.testObserver ())
            return;

        // It is not clearly defined if observers must not be called when unsubscribed, therefore
        // only issue a warning
        final T unsubscribedValue = propertyObject.getUnsubscribedValue ();
        final T observedValue = propertyObject.getObserved ();
        if (isEqual (unsubscribedValue, observedValue))
            this.logger.fine (name + " (observed) value stayed '" + printValue (observedValue) + OK, 2);
        else
            this.logger.warn (name + " (observed) value changed from '" + printValue (unsubscribedValue) + "' to '" + printValue (observedValue) + "' while unsubscribed.", 2);
    }


    private <V extends Value<?>, T> void assertEqualsValue (final String name, final Object expectedValue, final PropertyTestValues<V, T> propertyObject)
    {
        if (this.testGetter ())
            this.assertEquals (name + " (get)", expectedValue, this.getPropertyValue (propertyObject.getProperty ()));
        if (this.testObserver ())
            this.assertEquals (name + " (observed)", expectedValue, propertyObject.getObserved ());
    }


    /**
     * Log the name of a test which does not test a property value.
     *
     * @param name The name of the test
     */
    public void logTestName (final String name)
    {
        this.logger.info ("Test " + name, 1);
    }


    /**
     * Test if the actual value matches the expected value and log the result.
     *
     * @param name The name of the tested value
     * @param expectedValue The expected value, or a set of possible values
     * @param actualValue The actual value
     */
    public void assertEquals (final String name, final Object expectedValue, final Object actualValue)
    {
        // Check for several possible result values
        final boolean isEqual = expectedValue instanceof final Set<?> values ? containsValue (values, actualValue) : isEqual (expectedValue, actualValue);
        this.printEqualsMessage (name, isEqual, expectedValue, actualValue, 2);
    }


    private static boolean containsValue (final Set<?> expectedValues, final Object actualValue)
    {
        for (final Object expectedValue: expectedValues)
        {
            if (isEqual (expectedValue, actualValue))
                return true;
        }
        return false;
    }


    private static boolean isEqual (final Object expectedValue, final Object actualValue)
    {
        // Compare string array
        if (expectedValue instanceof final String [] ev)
            return actualValue instanceof final String [] av && Arrays.equals (ev, av);

        if (expectedValue instanceof final Double ev)
            return actualValue instanceof final Number av && Math.abs (ev.doubleValue () - av.doubleValue ()) < 0.00001;

        // Compare colors
        if (expectedValue instanceof final Double [] ev)
        {
            if (!(actualValue instanceof final Double [] av) || ev.length != av.length)
                return false;
            for (int i = 0; i < ev.length; i++)
            {
                if (!isEqual (ev[i], av[i]))
                    return false;
            }
            return true;
        }

        return expectedValue == null ? actualValue == null : expectedValue.equals (actualValue);
    }


    private void printEqualsMessage (final String prefix, final boolean condition, final Object expectedValue, final Object actualValue, final int padDepth)
    {
        if (condition)
            this.logger.fine (prefix + " value was '" + printValue (actualValue) + OK, padDepth);
        else
            this.logger.error (prefix + " value was '" + printValue (actualValue) + "' but must be '" + printValue (expectedValue) + "'.", padDepth);
    }


    private static String printValue (final Object value)
    {
        if (value == null)
            return "null";

        if (value instanceof final Object [] values)
            return printValue (Arrays.asList (values));

        if (value instanceof Collection)
            return printValue ((Collection<?>) value);

        return value.toString ();
    }


    private static String printValue (final Collection<?> value)
    {
        if (value.size () == 1)
            return printValue (value.iterator ().next ());

        final StringBuilder sb = new StringBuilder ();
        for (final Object s: value)
        {
            if (!sb.isEmpty ())
                sb.append (", ");
            sb.append (printValue (s));
        }
        return "{ " + sb.append (" }").toString ();
    }


    /**
     * Test the given object for null.
     *
     * @param message The message to display
     * @param object The object to test
     */
    public void assertNotNull (final String message, final Object object)
    {
        if (object == null)
            this.logger.error (message, 1);
    }


    /**
     * Execute all scheduled test functions.
     */
    public void executeScheduler ()
    {
        if (this.scheduler.isEmpty ())
        {
            this.logger.finish ();
            return;
        }

        int delay = ANSWER_DELAY;

        final Runnable exec = this.scheduler.remove ();
        try
        {
            exec.run ();

            if (exec instanceof BrowserModule.BrowserStarter)
            {
                delay = 2000;
                this.logger.info ("Waiting 2 seconds for browser...", 1);
            }
        }
        catch (final RuntimeException ex)
        {
            this.logger.error (ex.getLocalizedMessage (), 2);
        }

        this.host.scheduleTask (this::executeScheduler, delay);
    }


    /**
     * Schedule a function for later test processing.
     *
     * @param f The function to schedule
     */
    public void scheduleFunction (final Runnable f)
    {
        this.scheduler.add (f);
    }


    private <V extends Value<?>> Object getPropertyValue (final V property)
    {
        if (property instanceof final BooleanValue booleanValue)
            return Boolean.valueOf (booleanValue.get ());
        if (property instanceof final StringValue stringValue)
            return stringValue.get ();
        if (property instanceof final IntegerValue integerValue)
            return Integer.valueOf (integerValue.get ());
        if (property instanceof final DoubleValue doubleValue)
            return Double.valueOf (doubleValue.get ());
        if (property instanceof final RangedValue rangedValue)
            return Double.valueOf (rangedValue.get ());
        if (property instanceof final EnumValue enumValue)
            return enumValue.get ();
        if (property instanceof final TimeSignatureValue timeSignatureValue)
            return timeSignatureValue.get ();
        if (property instanceof final ColorValue colorValue)
        {
            final double blue = colorValue.blue ();
            return new Double []
            {
                Double.valueOf (colorValue.red ()),
                Double.valueOf (colorValue.green ()),
                Double.valueOf (this.blueFixedColors.contains (colorValue) ? fixBlue (blue) : blue)
            };
        }
        if (property instanceof final StringArrayValue stringArrayValue)
            return stringArrayValue.get ();

        this.logger.error ("Not implemented property type: " + property.getClass (), 2);
        return null;
    }


    private <V extends Value<?>, T> void setPropertyValue (final V property, final T testValue)
    {
        if (property instanceof final SettableBooleanValue settableBooleanValue)
        {
            settableBooleanValue.set (((Boolean) testValue).booleanValue ());
            return;
        }

        if (property instanceof final SettableStringValue settableStringValue)
        {
            settableStringValue.set ((String) testValue);
            return;
        }

        if (property instanceof final SettableIntegerValue settableIntegerValue)
        {
            settableIntegerValue.set (((Integer) testValue).intValue ());
            return;
        }

        if (property instanceof final SettableDoubleValue settableDoubleValue)
        {
            settableDoubleValue.set (((Double) testValue).doubleValue ());
            return;
        }

        if (property instanceof final SettableEnumValue settableEnumValue)
        {
            settableEnumValue.set ((String) testValue);
            return;
        }

        if (property instanceof final SettableRangedValue settableRangedValue)
        {
            settableRangedValue.setImmediately (((Double) testValue).doubleValue ());
            return;
        }

        if (property instanceof final TimeSignatureValue timeSignatureValue)
        {
            timeSignatureValue.set ((String) testValue);
            return;
        }

        if (property instanceof final SettableColorValue settableColorValue)
        {
            final Double [] color = (Double []) testValue;
            settableColorValue.set (color[0].floatValue (), color[1].floatValue (), color[2].floatValue ());
            return;
        }

        this.logger.error ("Not implemented settable property type: " + property.getClass (), 2);
    }


    /**
     * WORKAROUND: Bitwig reports the blue component of a color (getter and observer) one 8 bit step
     * lower than the stored value, e.g. 112/255 instead of 113/255, while red and green are
     * correct. This was observed for colors picked in the Bitwig UI as well as for colors set via
     * the API. Writing back a color that was read therefore makes it darker with each test run. To
     * get the real value, one step is added again. A value of 0 is kept since it can't be
     * distinguished from a stored value of 1. Remove this when Bitwig reports the correct value.
     *
     * @param blue The blue component as reported by Bitwig in the range of [0..1]
     * @return The corrected blue component
     */
    private static double fixBlue (final double blue)
    {
        final long step = Math.round (blue * 255.0);
        if (step == 0)
            return blue;
        return Math.min (step + 1, 255) / 255.0;
    }


    private boolean testObserver ()
    {
        final String val = this.valueAccessSetting.get ();
        return VALUE_ACCESS[1].equals (val) || VALUE_ACCESS[2].equals (val);
    }


    private boolean testGetter ()
    {
        final String val = this.valueAccessSetting.get ();
        return VALUE_ACCESS[0].equals (val) || VALUE_ACCESS[2].equals (val);
    }


    /**
     * Prints the header of a module section when executed.
     */
    private final class ModuleSection implements Runnable
    {
        private final String moduleName;


        /**
         * Constructor.
         *
         * @param moduleName The name of the module
         */
        public ModuleSection (final String moduleName)
        {
            this.moduleName = moduleName;
        }


        /** {@inheritDoc} */
        @Override
        public void run ()
        {
            TestFramework.this.logger.header (this.moduleName);
        }
    }
}
