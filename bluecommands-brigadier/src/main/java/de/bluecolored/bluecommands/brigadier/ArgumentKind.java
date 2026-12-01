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
package de.bluecolored.bluecommands.brigadier;

import com.mojang.brigadier.arguments.*;
import de.bluecolored.bluecommands.ArgumentCommand;
import de.bluecolored.bluecommands.parsers.NumberArgumentParser;
import de.bluecolored.bluecommands.parsers.SimpleArgumentParser;

public enum ArgumentKind {

    // Sorted: later kinds always need to "include" all previous ones.
    // Meaning any kind accepts at least the same argument-strings that all previous kinds would accept.
    INTEGER (LongArgumentType.longArg()),
    NUMBER (DoubleArgumentType.doubleArg()),
    WORD (StringArgumentType.word()),
    STRING (StringArgumentType.string()),
    GREEDY (StringArgumentType.greedyString());

    private final ArgumentType<?> defaultType;

    ArgumentKind(ArgumentType<?> defaultType) {
        this.defaultType = defaultType;
    }

    public ArgumentType<?> getDefaultType() {
        return defaultType;
    }

    public boolean hasSuggestions() {
        return this == WORD || this == STRING || this == GREEDY;
    }

    public static ArgumentKind of(ArgumentCommand<?, ?> argumentCommand) {
        var parser = argumentCommand.getArgumentParser();

        if (parser instanceof NumberArgumentParser<?, ?> numberParser) {
            Class<?> numberType = numberParser.getType();
            if (numberType == Float.class || numberType == Double.class) return NUMBER;
            return INTEGER;
        }

        if (parser instanceof SimpleArgumentParser<?, ?> simpleParser) {
            if (simpleParser.isGreedy()) return GREEDY;
            if (simpleParser.isAllowQuoted()) return STRING;
            return WORD;
        }

        return GREEDY;
    }

}
