/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2019, Thales Corporate Services SAS, Gregory Boissinot, Guillaume Tanier, Nikolas Falco
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package org.jenkinsci.lib.dtkit.util.converter;


import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.xml.transform.stream.StreamSource;
import org.junit.Test;
import org.xml.sax.InputSource;

import static org.junit.Assert.assertEquals;

public class ConversionServiceParametersTest {
    private static final String STYLESHEET =
            "<xsl:stylesheet version='2.0' xmlns:xsl='http://www.w3.org/1999/XSL/Transform'>"
            + "<xsl:output method='text'/>"
            + "<xsl:param name='suiteName' select=\"'default'\"/>"
            + "<xsl:param name='reportLeaks' select=\"'false'\"/>"
            + "<xsl:template match='/'>"
            + "<xsl:value-of select=\"concat($suiteName, ':', $reportLeaks)\"/>"
            + "</xsl:template></xsl:stylesheet>";

    private String transform(Map<String, Object> params) throws ConversionException {
        StreamSource stylesheet = new StreamSource(new StringReader(STYLESHEET));
        InputSource report = new InputSource(new ByteArrayInputStream("<report/>".getBytes(StandardCharsets.UTF_8)));
        return new ConversionService().convertAndReturn(stylesheet, report, params);
    }

    @Test
    public void passesStylesheetParametersAsLiteralStrings() throws ConversionException {
        Map<String, Object> params = new HashMap<>();
        params.put("suiteName", "team's A & B");
        params.put("reportLeaks", "true");
        assertEquals("team's A & B:true", transform(params));
    }

    @Test
    public void keepsDefaultsForOmittedParameters() throws ConversionException {
        assertEquals("default:false", transform(null));
        assertEquals("default:false", transform(Collections.emptyMap()));
        assertEquals("custom:false", transform(Collections.singletonMap("suiteName", "custom")));
    }
}
