/*
 * This file is part of BlueCommands, licensed under the MIT License (MIT).
 *
 * Copyright (c) Blue (Lukas Rieger) <https://bluecolored.de>
 * Copyright (c) contributors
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
package de.bluecolored.bluecommands;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public sealed interface PermissionRequirement {

    boolean test(Predicate<String> hasPermission);

    static PermissionRequirement none() {
        return None.INSTANCE;
    }

    static PermissionRequirement permission(String permission) {
        return new Single(permission);
    }

    static PermissionRequirement allOf(PermissionRequirement... requirements) {
        return allOf(Arrays.asList(requirements));
    }

    static PermissionRequirement allOf(Collection<? extends PermissionRequirement> requirements) {
        Set<PermissionRequirement> flattened = new LinkedHashSet<>();
        for (var requirement : requirements) {
            switch (requirement) {
                case None _ -> {}
                case AllOf(List<PermissionRequirement> nested) -> flattened.addAll(nested);
                default -> flattened.add(requirement);
            }
        }

        if (flattened.isEmpty()) return none();
        if (flattened.size() == 1) return flattened.iterator().next();
        return new AllOf(List.copyOf(flattened));
    }

    static PermissionRequirement anyOf(PermissionRequirement... requirements) {
        return anyOf(Arrays.asList(requirements));
    }

    static PermissionRequirement anyOf(Collection<? extends PermissionRequirement> requirements) {
        Set<PermissionRequirement> flattened = new LinkedHashSet<>();
        for (var requirement : requirements) {
            switch (requirement) {
                case None _ -> { return none(); }
                case AnyOf(List<PermissionRequirement> nested) -> flattened.addAll(nested);
                default -> flattened.add(requirement);
            }
        }

        if (flattened.isEmpty()) return none();
        if (flattened.size() == 1) return flattened.iterator().next();
        return new AnyOf(List.copyOf(flattened));
    }

    record None() implements PermissionRequirement {
        private static final None INSTANCE = new None();

        @Override
        public boolean test(Predicate<String> hasPermission) {
            return true;
        }

        @Override
        public @NotNull String toString() {
            return "none";
        }
    }

    record Single(String permission) implements PermissionRequirement {
        public Single {
            Objects.requireNonNull(permission, "permission");
        }

        @Override
        public boolean test(Predicate<String> hasPermission) {
            return hasPermission.test(permission);
        }

        @Override
        public @NotNull String toString() {
            return permission;
        }
    }

    record AllOf(List<PermissionRequirement> requirements) implements PermissionRequirement {
        public AllOf {
            requirements = List.copyOf(requirements);
        }

        @Override
        public boolean test(Predicate<String> hasPermission) {
            return requirements.stream().allMatch(requirement -> requirement.test(hasPermission));
        }

        @Override
        public @NotNull String toString() {
            return requirements.stream()
                    .map(PermissionRequirement::toString)
                    .collect(Collectors.joining(", ", "allOf(", ")"));
        }
    }

    record AnyOf(List<PermissionRequirement> requirements) implements PermissionRequirement {
        public AnyOf {
            requirements = List.copyOf(requirements);
        }

        @Override
        public boolean test(Predicate<String> hasPermission) {
            return requirements.stream().anyMatch(requirement -> requirement.test(hasPermission));
        }

        @Override
        public @NotNull String toString() {
            return requirements.stream()
                    .map(PermissionRequirement::toString)
                    .collect(Collectors.joining(", ", "anyOf(", ")"));
        }
    }

}
