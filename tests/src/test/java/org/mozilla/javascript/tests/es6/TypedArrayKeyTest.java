/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.javascript.tests.es6;

import org.junit.jupiter.api.Test;
import org.mozilla.javascript.testutils.Utils;

/** Typed arrays used as keys of keyed collections are compared by identity. */
public class TypedArrayKeyTest {

    @Test
    public void mapKeyChanged() {
        String code =
                "var key = new Int8Array([1, 2]);\n"
                        + "var map = new Map([[key, 'value']]);\n"
                        + "key[0] = 9;\n"
                        + "map.has(key) + ' ' + map.get(key) + ' ' + map.set(key, 'value').size;";
        Utils.assertWithAllModes_ES6("true value 1", code);
    }

    @Test
    public void setValueChanged() {
        String code =
                "var key = new Int8Array([1, 2]);\n"
                        + "var set = new Set([key]);\n"
                        + "key[0] = 9;\n"
                        + "set.has(key) + ' ' + set.add(key).size;";
        Utils.assertWithAllModes_ES6("true 1", code);
    }

    @Test
    public void weakMapKeyChanged() {
        String code =
                "var key = new Int8Array([1, 2]);\n"
                        + "var weakMap = new WeakMap([[key, 'value']]);\n"
                        + "key[0] = 9;\n"
                        + "weakMap.has(key) + ' ' + weakMap.get(key);";
        Utils.assertWithAllModes_ES6("true value", code);
    }

    @Test
    public void weakMapSameContent() {
        String code =
                "var key = new Int8Array([1, 2]);\n"
                        + "var other = new Int8Array([1, 2]);\n"
                        + "var weakMap = new WeakMap([[key, 'value']]);\n"
                        + "weakMap.get(other) + ' ' + weakMap.delete(other) + ' ' + weakMap.get(key);";
        Utils.assertWithAllModes_ES6("undefined false value", code);
    }

    @Test
    public void weakSetSameContent() {
        String code =
                "var weakSet = new WeakSet([new Uint8Array(0), new Float64Array([1])]);\n"
                        + "weakSet.has(new Float64Array(0)) + ' ' + weakSet.has(new Float64Array([1]));";
        Utils.assertWithAllModes_ES6("false false", code);
    }
}
