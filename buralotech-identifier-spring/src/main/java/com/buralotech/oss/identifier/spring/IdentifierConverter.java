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
import com.buralotech.oss.identifier.api.IdentifierService;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.converter.ConditionalGenericConverter;
import org.springframework.http.ETag;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Set;

/**
 * Used to bind/inject identifiers in their text representation as identifiers objects.
 */
public class IdentifierConverter implements ConditionalGenericConverter {

    /**
     * The identifier service.
     */
    private final IdentifierService identifierService;

    /**
     * Initialize the converter.
     *
     * @param identifierService The identifier service.
     */
    public IdentifierConverter(final IdentifierService identifierService) {
        this.identifierService = identifierService;
    }

    /**
     * Get source and target type combinations that are supported.
     * @return A structure that says {@link String} can be converted to {@link Identifier} or {@link List}.
     */
    @Override
    public Set<ConvertiblePair> getConvertibleTypes() {
        return Set.of(
                new ConvertiblePair(String.class, Identifier.class),
                new ConvertiblePair(String.class, List.class));
    }

    /**
     * Use the type descriptors to determine if the conversion can be performed based on the source and detination types.
     *
     * @param sourceType Describes the type of the source for the conversion.
     * @param targetType Describes the type of the target for the conversion.
     * @return {@code true} if the conversion should be performed. Otherwise, {@code false}.
     */
    @Override
    public boolean matches(final TypeDescriptor sourceType,
                           final TypeDescriptor targetType) {
        final var annotation = targetType.getAnnotation(RequestHeader.class);
        if (annotation == null) {
            return targetType.getType() == Identifier.class;
        } else {
            if (HttpHeaders.IF_NONE_MATCH.equalsIgnoreCase(annotation.value()) || HttpHeaders.IF_MATCH.equalsIgnoreCase(annotation.value())) {
                if (targetType.getType() == Identifier.class) {
                    return true;
                }
                if (targetType.getType() == List.class) {
                    final var elementType = targetType.getElementTypeDescriptor();
                    return elementType != null && elementType.getType() == Identifier.class;
                }
            }
            return false;
        }
    }

    /**
     * Perform the conversion by delegating to the identifier service.
     *
     * @param source An object that can be converted to a textual representation of the identifier.
     * @param sourceType Describes the type of the source for the conversion.
     * @param targetType Describes the type of the target for the conversion.
     * @return The identifier object.
     */
    @Override
    public Object convert(@Nullable final Object source,
                          final TypeDescriptor sourceType,
                          final TypeDescriptor targetType) {
        if (source == null) {
            throw new IllegalArgumentException("null not allowed");
        }
        final var sourceStr = source.toString();
        final var annotation = targetType.getAnnotation(RequestHeader.class);
        if (annotation == null) {
            if (targetType.getType() == Identifier.class) {
                return identifierService.fromText(sourceStr);
            }
            throw new IllegalArgumentException("unsupported type: " + targetType);
        } else {
            if (HttpHeaders.IF_NONE_MATCH.equalsIgnoreCase(annotation.value()) || HttpHeaders.IF_MATCH.equalsIgnoreCase(annotation.value())) {
                final var tags = ETag.parse(sourceStr);
                if (targetType.getType() == Identifier.class) {
                    if (tags.isEmpty()) {
                        throw new IllegalArgumentException("no ETags");
                    } else if (tags.size() > 1) {
                        throw new IllegalArgumentException("too many ETags: " + tags.size());
                    }
                    return identifierService.fromText(tags.getFirst().tag());
                }
                if (targetType.getType() == List.class) {
                    final var elementType = targetType.getElementTypeDescriptor();
                    if (elementType != null && elementType.getType() == Identifier.class) {
                        return tags.stream().map(ETag::tag).map(identifierService::fromText).toList();
                    }
                }
                throw new IllegalArgumentException("unsupported type: " + targetType);
            } else {
                throw new IllegalArgumentException("unsupported header: " + annotation.value());
            }
        }
    }
}