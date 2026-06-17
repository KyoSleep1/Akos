package com.lynnaris.akos.command.argument;

import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.ParseResult;
import com.hypixel.hytale.server.core.command.system.arguments.types.SingleArgumentType;
import com.hypixel.hytale.server.core.command.system.suggestion.SuggestionResult;
import java.util.Collection;
import java.util.Objects;
import java.util.function.Supplier;

public final class RuntimeStringArgumentType extends SingleArgumentType<String> {

    private final Supplier<Collection<String>> valuesSupplier;

    public RuntimeStringArgumentType(String name, String usage, Supplier<Collection<String>> valuesSupplier) {
        super(name, usage, usage);
        this.valuesSupplier = Objects.requireNonNull(valuesSupplier, "valuesSupplier");
    }

    @Override
    public String parse(String input, ParseResult result) {
        return input;
    }

    @Override
    public void suggest(CommandSender sender, String input, int parameterIndex, SuggestionResult result) {
        String lowerInput = input.toLowerCase();

        for (String value : valuesSupplier.get()) {
            if (value.toLowerCase().startsWith(lowerInput)) {
                result.suggest(value);
            }
        }
    }

    @Override
    public int getSuggestionValueCount() {
        return valuesSupplier.get().size();
    }
}
