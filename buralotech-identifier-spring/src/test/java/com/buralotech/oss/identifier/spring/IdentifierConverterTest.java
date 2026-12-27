/*
 *  Copyright 2022-2026 Búraló Technologies
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 */
package com.buralotech.oss.identifier.spring;

import com.buralotech.oss.identifier.api.Identifier;
import com.buralotech.oss.identifier.uuid.UUIDIdentifier;
import com.buralotech.oss.identifier.uuid.UUIDIdentifierService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.converter.GenericConverter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.buralotech.oss.identifier.uuid.UUIDIdentifierService.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class IdentifierConverterTest {

    private static final String GOOD_ID1_STR = "zf3Wy94UIuel7UXWMryeIF";

    private static final String GOOD_ID2_STR = "l0bK5MCbHUmOpG_nOkbw4k";

    private static final String GOOD_ID3_STR = "6jWm2dtNNDHE_n58TPb00F";

    private static final String GOOD_ID4_STR = "6jWm3hjNNxLE_n58TPb00F";

    private static final String GOOD_ID5_STR = "-Tk3zAmZShTpkXSCMLOF2k";

    private static final String GOOD_ID6_STR = "-Tk3zAmZUTLWhGW7ABHnNF";

    private static final byte[] GOOD_ID1_BIN = {-2, -79, 33, -8, -95, 95, 79, -86, -79, 33, -8, -95, 95, 127, -86, 77};

    private static final byte[] GOOD_ID2_BIN = {-60, 25, -43, 25, 115, 103, 73, -4, -103, -43, 25, 115, 103, 9, -4, 23};

    private static final byte[] GOOD_ID3_BIN = {30, -8, 114, 14, -98, 88, 96, -28, -113, -105, 49, -119, 121, -87, -63, 5};

    private static final byte[] GOOD_ID4_BIN = {30, -8, 114, 18, -37, -40, 99, -43, -113, -105, 49, -119, 121, -87, -63, 5};

    private static final byte[] GOOD_ID5_BIN = {1, -20, 4, -4, -68, -92, 118, -41, -75, -62, 39, 77, 93, 102, 80, 15};

    private static final byte[] GOOD_ID6_BIN = {1, -20, 4, -4, -68, -92, 125, -27, -95, -75, 24, 72, 44, -60, -77, 97};

    private static final Identifier GOOD_ID1 = new UUIDIdentifier(GOOD_ID1_STR, GOOD_ID1_BIN);

    private static final Identifier GOOD_ID2 = new UUIDIdentifier(GOOD_ID2_STR, GOOD_ID2_BIN);

    private static final Identifier GOOD_ID3 = new UUIDIdentifier(GOOD_ID3_STR, GOOD_ID3_BIN);

    private static final Identifier GOOD_ID4 = new UUIDIdentifier(GOOD_ID4_STR, GOOD_ID4_BIN);

    private static final Identifier GOOD_ID5 = new UUIDIdentifier(GOOD_ID5_STR, GOOD_ID5_BIN);

    private static final Identifier GOOD_ID6 = new UUIDIdentifier(GOOD_ID6_STR, GOOD_ID6_BIN);

    private static final RequestHeader IF_MATCH_HEADER = AnnotationUtils.synthesizeAnnotation(Map.of("value", HttpHeaders.IF_MATCH), RequestHeader.class, null);

    private static final RequestHeader IF_NONE_MATCH_HEADER = AnnotationUtils.synthesizeAnnotation(Map.of("value", HttpHeaders.IF_NONE_MATCH), RequestHeader.class, null);

    private static final RequestHeader IF_RANGE_HEADER = AnnotationUtils.synthesizeAnnotation(Map.of("value", HttpHeaders.IF_RANGE), RequestHeader.class, null);

    private static final PathVariable PATH_VARIABLE = AnnotationUtils.synthesizeAnnotation(PathVariable.class);

    private static final TypeDescriptor stringType = TypeDescriptor.valueOf(String.class);

    private static final TypeDescriptor targetTypeForUnannotated = TypeDescriptor.valueOf(Identifier.class);

    private static final TypeDescriptor targetTypeForPathVariable = annotated(ResolvableType.forClass(Identifier.class), PATH_VARIABLE);

    private static final TypeDescriptor targetTypeForSingleIfNoneMatchHeader = annotated(ResolvableType.forClass(Identifier.class), IF_NONE_MATCH_HEADER);

    private static final TypeDescriptor targetTypeForSingleIfMatchHeader = annotated(ResolvableType.forClass(Identifier.class), IF_MATCH_HEADER);

    private static final TypeDescriptor targetTypeForSingleIfRangeHeader = annotated(ResolvableType.forClass(Identifier.class), IF_RANGE_HEADER);

    private static final TypeDescriptor targetTypeForMultiIfNoneMatchHeader = annotated(ResolvableType.forClassWithGenerics(List.class, Identifier.class), IF_NONE_MATCH_HEADER);

    private static final TypeDescriptor targetTypeForMultiIfMatchHeader = annotated(ResolvableType.forClassWithGenerics(List.class, Identifier.class), IF_MATCH_HEADER);

    private static final TypeDescriptor unsupportedTargetTypeForMultiRequestHeader = annotated(ResolvableType.forClassWithGenerics(Set.class, Identifier.class), IF_NONE_MATCH_HEADER);

    private static final TypeDescriptor unsupportedPlainTargetTypeForMultiRequestHeader = annotated(ResolvableType.forClass(List.class), IF_NONE_MATCH_HEADER);

    private static final TypeDescriptor unsupportedElementTargetTypeForMultiRequestHeader = annotated(ResolvableType.forClassWithGenerics(List.class, Integer.class), IF_NONE_MATCH_HEADER);

    private static final String BLANK_STRING = "";

    private static final String SINGLE_SPACE = " ";

    private static TypeDescriptor annotated(ResolvableType type, Annotation... annotations) {
        return new TypeDescriptor(type, null, annotations) {
        };
    }

    @ParameterizedTest
    @ValueSource(strings = {V4, V6, V7})
    void verifyGetConvertible(final String version) {
        final var identifierConverter = new IdentifierConverter(UUIDIdentifierService.forVersion(version));
        assertThat(identifierConverter.getConvertibleTypes())
                .hasSize(2)
                .contains(new GenericConverter.ConvertiblePair(String.class, Identifier.class))
                .contains(new GenericConverter.ConvertiblePair(String.class, List.class));
    }

    static Stream<Arguments> verifyMatches() {
        return Stream.of(
                arguments(V4, targetTypeForUnannotated, true),
                arguments(V4, targetTypeForPathVariable, true),
                arguments(V4, targetTypeForSingleIfNoneMatchHeader, true),
                arguments(V4, targetTypeForSingleIfMatchHeader, true),
                arguments(V4, targetTypeForSingleIfRangeHeader, false),
                arguments(V4, targetTypeForMultiIfNoneMatchHeader, true),
                arguments(V4, TypeDescriptor.valueOf(List.class), false),
                arguments(V4, annotated(ResolvableType.forClass(List.class), IF_MATCH_HEADER), false),
                arguments(V4, annotated(ResolvableType.forClassWithGenerics(List.class, Integer.class), IF_MATCH_HEADER), false),
                arguments(V4, unsupportedTargetTypeForMultiRequestHeader, false),
                arguments(V6, targetTypeForUnannotated, true),
                arguments(V6, targetTypeForPathVariable, true),
                arguments(V6, targetTypeForSingleIfNoneMatchHeader, true),
                arguments(V6, targetTypeForSingleIfMatchHeader, true),
                arguments(V6, targetTypeForSingleIfRangeHeader, false),
                arguments(V6, targetTypeForMultiIfNoneMatchHeader, true),
                arguments(V6, TypeDescriptor.valueOf(List.class), false),
                arguments(V6, annotated(ResolvableType.forClass(List.class), IF_MATCH_HEADER), false),
                arguments(V6, annotated(ResolvableType.forClassWithGenerics(List.class, Integer.class), IF_MATCH_HEADER), false),
                arguments(V6, unsupportedTargetTypeForMultiRequestHeader, false),
                arguments(V7, targetTypeForUnannotated, true),
                arguments(V7, targetTypeForPathVariable, true),
                arguments(V7, targetTypeForSingleIfNoneMatchHeader, true),
                arguments(V7, targetTypeForSingleIfMatchHeader, true),
                arguments(V7, targetTypeForSingleIfRangeHeader, false),
                arguments(V7, targetTypeForMultiIfNoneMatchHeader, true),
                arguments(V7, TypeDescriptor.valueOf(List.class), false),
                arguments(V7, annotated(ResolvableType.forClass(List.class), IF_MATCH_HEADER), false),
                arguments(V7, annotated(ResolvableType.forClassWithGenerics(List.class, Integer.class), IF_MATCH_HEADER), false),
                arguments(V7, unsupportedTargetTypeForMultiRequestHeader, false)
        );
    }

    @ParameterizedTest
    @MethodSource
    void verifyMatches(final String version,
                       final TypeDescriptor targetType,
                       final boolean expectedResult) {
        final var identifierConverter = new IdentifierConverter(UUIDIdentifierService.forVersion(version));
        assertThat(identifierConverter.matches(stringType, targetType)).isEqualTo(expectedResult);
    }

    static Stream<Arguments> conversionSuccesses() {
        return Stream.of(
                arguments(V4, GOOD_ID1_STR, targetTypeForUnannotated, GOOD_ID1),
                arguments(V4, GOOD_ID1_STR, targetTypeForPathVariable, GOOD_ID1),
                arguments(V4, "\"" + GOOD_ID1_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID1),
                arguments(V4, "W/\"" + GOOD_ID1_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID1),
                arguments(V4, GOOD_ID2_STR, targetTypeForUnannotated, GOOD_ID2),
                arguments(V4, GOOD_ID2_STR, targetTypeForPathVariable, GOOD_ID2),
                arguments(V4, "\"" + GOOD_ID2_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID2),
                arguments(V4, "W/\"" + GOOD_ID2_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID2),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",W/\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",W/\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "W/\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "W/\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "W/\"" + GOOD_ID1_STR + "\",W/\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V4, "W/\"" + GOOD_ID1_STR + "\",W/\"" + GOOD_ID2_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID1, GOOD_ID2)),
                arguments(V6, GOOD_ID3_STR, targetTypeForUnannotated, GOOD_ID3),
                arguments(V6, GOOD_ID3_STR, targetTypeForPathVariable, GOOD_ID3),
                arguments(V6, "\"" + GOOD_ID3_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID3),
                arguments(V6, "W/\"" + GOOD_ID3_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID3),
                arguments(V6, GOOD_ID4_STR, targetTypeForUnannotated, GOOD_ID4),
                arguments(V6, GOOD_ID4_STR, targetTypeForPathVariable, GOOD_ID4),
                arguments(V6, "\"" + GOOD_ID4_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID4),
                arguments(V6, "W/\"" + GOOD_ID4_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID4),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",W/\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",W/\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "W/\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "W/\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "W/\"" + GOOD_ID3_STR + "\",W/\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V6, "W/\"" + GOOD_ID3_STR + "\",W/\"" + GOOD_ID4_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID3, GOOD_ID4)),
                arguments(V7, GOOD_ID5_STR, targetTypeForUnannotated, GOOD_ID5),
                arguments(V7, GOOD_ID5_STR, targetTypeForPathVariable, GOOD_ID5),
                arguments(V7, "\"" + GOOD_ID5_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID5),
                arguments(V7, "W/\"" + GOOD_ID5_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID5),
                arguments(V7, GOOD_ID6_STR, targetTypeForUnannotated, GOOD_ID6),
                arguments(V7, GOOD_ID6_STR, targetTypeForPathVariable, GOOD_ID6),
                arguments(V7, "\"" + GOOD_ID6_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID6),
                arguments(V7, "W/\"" + GOOD_ID6_STR + "\"", targetTypeForSingleIfNoneMatchHeader, GOOD_ID6),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",W/\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",W/\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "W/\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "W/\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "W/\"" + GOOD_ID5_STR + "\",W/\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfNoneMatchHeader, List.of(GOOD_ID5, GOOD_ID6)),
                arguments(V7, "W/\"" + GOOD_ID5_STR + "\",W/\"" + GOOD_ID6_STR + "\"", targetTypeForMultiIfMatchHeader, List.of(GOOD_ID5, GOOD_ID6))
        );
    }

    @ParameterizedTest
    @MethodSource
    void conversionSuccesses(final String version,
                             final Object text,
                             final TypeDescriptor targetType,
                             final Object expectedResult) {
        final var identifierConverter = new IdentifierConverter(UUIDIdentifierService.forVersion(version));
        assertThat(identifierConverter.convert(text, stringType, targetType)).isEqualTo(expectedResult);
    }

    private static final String INVALID_REPRESENTATION = "invalid text representation of identifier";

    private static final String NULL_NOT_ALLOWED = "null not allowed";

    private static final String NO_ETAGS = "no ETags";

    private static final String TOO_MANY_TAGS = "too many ETags: 2";

    private static final String UNSUPPORTED_SINGLE_TYPE = "unsupported type: java.lang.Integer";

    private static final String UNSUPPORTED_MULTI_TYPE = "unsupported type: @org.springframework.web.bind.annotation.RequestHeader java.util.Set<com.buralotech.oss.identifier.api.Identifier>";

    private static final String UNSUPPORTED_PLAIN_MULTI_TYPE = "unsupported type: @org.springframework.web.bind.annotation.RequestHeader java.util.List<?>";

    private static final String UNSUPPORTED_ELEMENT_MULTI_TYPE  = "unsupported type: @org.springframework.web.bind.annotation.RequestHeader java.util.List<java.lang.Integer>";

    private static final String UNSUPPORTED_IF_RANGE_HEADER = "unsupported header: If-Range";

    static Stream<Arguments> conversionFailures() {
        return Stream.of(
                arguments(V4, null, targetTypeForUnannotated, NULL_NOT_ALLOWED),
                arguments(V4, null, targetTypeForPathVariable, NULL_NOT_ALLOWED),
                arguments(V4, null, targetTypeForSingleIfNoneMatchHeader, NULL_NOT_ALLOWED),
                arguments(V4, BLANK_STRING, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, BLANK_STRING, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, BLANK_STRING, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, SINGLE_SPACE, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, SINGLE_SPACE, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, SINGLE_SPACE, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, "zf3Wy94UIuel7UXWMryeI", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, "zf3Wy94UIuel7UXWMryeI", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, "zf3Wy94UIuel7UXWMryeI", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, "zf3Wy94UIuel7UXWMryeIFF", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, "zf3Wy94UIuel7UXWMryeIFF", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, "zf3Wy94UIuel7UXWMryeIFF", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, ":f3Wy94UIuel7UXWMryeIF", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, ":f3Wy94UIuel7UXWMryeIF", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, ":f3Wy94UIuel7UXWMryeIF", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, GOOD_ID3_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID3_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID3_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, GOOD_ID4_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID4_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID4_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, GOOD_ID5_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID5_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID5_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, GOOD_ID6_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID6_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V4, GOOD_ID6_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V4, GOOD_ID1_STR, TypeDescriptor.valueOf(Integer.class), UNSUPPORTED_SINGLE_TYPE),
                arguments(V4, GOOD_ID2_STR, TypeDescriptor.valueOf(Integer.class), UNSUPPORTED_SINGLE_TYPE),
                arguments(V4, GOOD_ID1_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V7, GOOD_ID2_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", targetTypeForSingleIfNoneMatchHeader, TOO_MANY_TAGS),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", unsupportedTargetTypeForMultiRequestHeader, UNSUPPORTED_MULTI_TYPE),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", unsupportedElementTargetTypeForMultiRequestHeader, UNSUPPORTED_ELEMENT_MULTI_TYPE),
                arguments(V4, "\"" + GOOD_ID1_STR + "\",\"" + GOOD_ID2_STR + "\"", unsupportedPlainTargetTypeForMultiRequestHeader, UNSUPPORTED_PLAIN_MULTI_TYPE),
                arguments(V6, null, targetTypeForUnannotated, NULL_NOT_ALLOWED),
                arguments(V6, null, targetTypeForPathVariable, NULL_NOT_ALLOWED),
                arguments(V6, null, targetTypeForSingleIfNoneMatchHeader, NULL_NOT_ALLOWED),
                arguments(V6, BLANK_STRING, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, BLANK_STRING, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, BLANK_STRING, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, SINGLE_SPACE, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, SINGLE_SPACE, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, SINGLE_SPACE, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00FF", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00FF", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, "6jWm2dtNNDHE_n58TPb00FF", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, ":jWm2dtNNDHE_n58TPb00F", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, ":jWm2dtNNDHE_n58TPb00F", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, ":jWm2dtNNDHE_n58TPb00F", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, GOOD_ID1_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID1_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID1_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, GOOD_ID2_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID2_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID2_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, GOOD_ID5_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID5_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID5_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, GOOD_ID6_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID6_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V6, GOOD_ID6_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V6, GOOD_ID3_STR, TypeDescriptor.valueOf(Integer.class), UNSUPPORTED_SINGLE_TYPE),
                arguments(V6, GOOD_ID4_STR, TypeDescriptor.valueOf(Integer.class), UNSUPPORTED_SINGLE_TYPE),
                arguments(V6, GOOD_ID3_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V6, GOOD_ID4_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", targetTypeForSingleIfNoneMatchHeader, TOO_MANY_TAGS),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", unsupportedTargetTypeForMultiRequestHeader, UNSUPPORTED_MULTI_TYPE),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", unsupportedElementTargetTypeForMultiRequestHeader, UNSUPPORTED_ELEMENT_MULTI_TYPE),
                arguments(V6, "\"" + GOOD_ID3_STR + "\",\"" + GOOD_ID4_STR + "\"", unsupportedPlainTargetTypeForMultiRequestHeader, UNSUPPORTED_PLAIN_MULTI_TYPE),
                arguments(V7, null, targetTypeForUnannotated, NULL_NOT_ALLOWED),
                arguments(V7, null, targetTypeForPathVariable, NULL_NOT_ALLOWED),
                arguments(V7, null, targetTypeForSingleIfNoneMatchHeader, NULL_NOT_ALLOWED),
                arguments(V7, BLANK_STRING, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, BLANK_STRING, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, BLANK_STRING, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, SINGLE_SPACE, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, SINGLE_SPACE, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, SINGLE_SPACE, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2kk", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2kk", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, "-Tk3zAmZShTpkXSCMLOF2kk", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, ":Tk3zAmZShTpkXSCMLOF2k", targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, ":Tk3zAmZShTpkXSCMLOF2k", targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, ":Tk3zAmZShTpkXSCMLOF2k", targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, GOOD_ID2_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID2_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID2_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, GOOD_ID3_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID3_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID3_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, GOOD_ID4_STR, targetTypeForUnannotated, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID4_STR, targetTypeForPathVariable, INVALID_REPRESENTATION),
                arguments(V7, GOOD_ID4_STR, targetTypeForSingleIfNoneMatchHeader, NO_ETAGS),
                arguments(V7, GOOD_ID5_STR, TypeDescriptor.valueOf(Integer.class), UNSUPPORTED_SINGLE_TYPE),
                arguments(V7, GOOD_ID5_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V7, GOOD_ID6_STR, targetTypeForSingleIfRangeHeader, UNSUPPORTED_IF_RANGE_HEADER),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", targetTypeForSingleIfNoneMatchHeader, TOO_MANY_TAGS),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", unsupportedTargetTypeForMultiRequestHeader, UNSUPPORTED_MULTI_TYPE),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", unsupportedElementTargetTypeForMultiRequestHeader, UNSUPPORTED_ELEMENT_MULTI_TYPE),
                arguments(V7, "\"" + GOOD_ID5_STR + "\",\"" + GOOD_ID6_STR + "\"", unsupportedPlainTargetTypeForMultiRequestHeader, UNSUPPORTED_PLAIN_MULTI_TYPE));
    }

    @ParameterizedTest
    @MethodSource
    void conversionFailures(final String version,
                            final String text,
                            final TypeDescriptor targetType,
                            final String expectedMesssage) {
        final var identifierConverter = new IdentifierConverter(UUIDIdentifierService.forVersion(version));
        assertThatThrownBy(() -> identifierConverter.convert(text, stringType, targetType))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(expectedMesssage);
    }
}
