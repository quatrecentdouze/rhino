/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.javascript.tests;

import org.junit.jupiter.api.Test;
import org.mozilla.javascript.testutils.Utils;

/** A function that exits with an exception must not change the strictness of its caller. */
public class StrictModeFunctionExitTest {

    private static final String SLOPPY_CALLER =
            "function check(fn) {\n"
                    + "  var f = Object.freeze({ x: 1 });\n"
                    + "  try { fn(); } catch (e) {}\n"
                    + "  try { f.x = 2; } catch (e) { return e.name; }\n"
                    + "  return 'ok';\n"
                    + "}\n";

    private static final String STRICT_CALLER =
            "function check(fn) {\n"
                    + "  'use strict';\n"
                    + "  var f = Object.freeze({ x: 1 });\n"
                    + "  try { fn(); } catch (e) {}\n"
                    + "  try { f.x = 2; } catch (e) { return e.name; }\n"
                    + "  return 'ok';\n"
                    + "}\n";

    @Test
    public void strictFunctionThrows() {
        Utils.assertWithAllModes_ES6(
                "ok", SLOPPY_CALLER + "check(function() { 'use strict'; throw 1; });");
    }

    @Test
    public void sloppyFunctionThrows() {
        Utils.assertWithAllModes_ES6(
                "TypeError", STRICT_CALLER + "check(function() { throw 1; });");
    }

    @Test
    public void strictFunctionWithActivationThrows() {
        Utils.assertWithAllModes_ES6(
                "ok",
                SLOPPY_CALLER
                        + "check(function() {\n"
                        + "  'use strict';\n"
                        + "  var k = 1;\n"
                        + "  var c = function() { return k; };\n"
                        + "  throw 1;\n"
                        + "});");
    }

    @Test
    public void sloppyFunctionWithActivationThrows() {
        Utils.assertWithAllModes_ES6(
                "TypeError",
                STRICT_CALLER
                        + "check(function() {\n"
                        + "  var k = 1;\n"
                        + "  var c = function() { return k; };\n"
                        + "  throw 1;\n"
                        + "});");
    }

    @Test
    public void strictFunctionRuntimeError() {
        Utils.assertWithAllModes_ES6(
                "ok", SLOPPY_CALLER + "check(function() { 'use strict'; return null.x; });");
    }

    @Test
    public void strictFunctionDefaultParameterThrows() {
        Utils.assertWithAllModes_ES6(
                "ok",
                SLOPPY_CALLER
                        + "check((function() {\n"
                        + "  'use strict';\n"
                        + "  return function(a = null.x) { return a; };\n"
                        + "})());");
    }

    @Test
    public void finallyDuringUnwind() {
        Utils.assertWithAllModes_ES6(
                "ok",
                "function strict() { 'use strict'; throw 1; }\n"
                        + "var r = 'ok';\n"
                        + "(function() {\n"
                        + "  try {\n"
                        + "    try { strict(); }\n"
                        + "    finally {\n"
                        + "      var f = Object.freeze({ x: 1 });\n"
                        + "      try { f.x = 2; } catch (e) { r = e.name; }\n"
                        + "    }\n"
                        + "  } catch (e) {}\n"
                        + "})();\n"
                        + "r");
    }
}
