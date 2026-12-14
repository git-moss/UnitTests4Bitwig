# UnitTests4Bitwig
Some unit tests for the Bitwig Studio API. Only properties are tested.

## Building

Requires Java 21 and Maven. Run `mvn clean install` (or `release.cmd`). The extension is copied as `UnitTests.bwextension` into the folder given by the Maven property `bitwig.extension.directory`, which you need to define (e.g. in your Maven `settings.xml` or with `-Dbitwig.extension.directory=...`). The extension requires Bitwig Studio with extension API version 26.

## Executing the tests

1) Open the included project "UnitTestsProject" in Bitwig.
2) Open the script console to see the results of test logs.
3) Add the extension "Moss -> Unit Tests (by Jürgen Moßgraber)" in the controller settings page.
4) To not get flooded with log messages run each test separately and turn off detailed logging.
5) To re-run with new settings, switch the extension off and on again.
