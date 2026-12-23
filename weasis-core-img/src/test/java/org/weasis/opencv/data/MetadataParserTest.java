/*
 * Copyright (c) 2026 Weasis Team and other contributors.
 *
 * This program and the accompanying materials are made available under the terms of the Eclipse
 * Public License 2.0 which is available at https://www.eclipse.org/legal/epl-2.0, or the Apache
 * License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR Apache-2.0
 */
package org.weasis.opencv.data;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator.ReplaceUnderscores;
import org.junit.jupiter.api.Test;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.weasis.opencv.natives.NativeLibrary;

@DisplayNameGeneration(ReplaceUnderscores.class)
class MetadataParserTest {

  private static final int PARSED_EXIF_TYPE = 1000;

  @BeforeAll
  static void load_native_library() {
    NativeLibrary.loadLibraryFromLibraryName();
  }

  @Test
  void should_return_an_unmodifiable_list_of_trimmed_tags() {
    var tags = new Mat(2, 5, CvType.CV_8UC1);
    var types = new MatOfInt(PARSED_EXIF_TYPE);
    try {
      tags.put(0, 0, "Make Model".getBytes(StandardCharsets.UTF_8));

      var result = MetadataParser.parseExifParseMetadata(List.of(tags), types);

      assertEquals(List.of("Make", "Model"), result);
      assertThrows(UnsupportedOperationException.class, () -> result.add("other"));
    } finally {
      types.release();
      tags.release();
    }
  }

  @Test
  void should_return_an_unmodifiable_empty_list_without_metadata() {
    var result = MetadataParser.parseExifParseMetadata(null, null);

    assertTrue(result.isEmpty());
    assertThrows(UnsupportedOperationException.class, () -> result.add("other"));
  }
}
