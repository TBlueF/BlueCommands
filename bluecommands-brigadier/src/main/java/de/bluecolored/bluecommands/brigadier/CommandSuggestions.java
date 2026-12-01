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

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.bluecolored.bluecommands.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class CommandSuggestions<C> {

    private final Command<C, ?> command;

    public CommandSuggestions(Command<C, ?> command) {
        this.command = command;
    }

    public CompletableFuture<Suggestions> suggest(C context, CommandContext<?> brigadierContext, SuggestionsBuilder suggestionsBuilder) {
        String input = brigadierContext.getInput();
        int start = brigadierContext.getRange().getStart();

        return CompletableFuture.supplyAsync(() -> {
            InputReader inputReader = new InputReader(input);
            inputReader.setPosition(start);
            ParseResult<C, ?> result = command.parse(context, inputReader);

            // only get suggestions for last word
            int wordStart = suggestionsBuilder.getInput().lastIndexOf(' ') + 1;
            SuggestionsBuilder builder = suggestionsBuilder.createOffset(wordStart);

            Map<String, Suggestion> suggestionMap = new HashMap<>();
            for (ParseFailure<?, ?> failure : result.getFailures()) {
                if (failure.getPosition() != builder.getStart()) continue;
                for (var suggestion : failure.getSuggestions()) {
                    suggestionMap.put(suggestion.getString(), suggestion);
                }
            }

            for (var suggestion : suggestionMap.values()) {
                if (suggestion instanceof TooltipSuggestion tooltipSuggestion) {
                    builder.suggest(suggestion.getString(), tooltipSuggestion.getTooltip());
                } else {
                    builder.suggest(suggestion.getString());
                }
            }

            return builder.build();
        });
    }

}
