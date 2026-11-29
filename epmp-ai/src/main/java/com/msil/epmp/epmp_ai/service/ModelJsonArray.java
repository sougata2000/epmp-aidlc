package com.msil.epmp.epmp_ai.service;

import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

/** Emits each complete object in a streamed JSON array, even when a model chunk ends mid-object. */
final class ModelJsonArray {

    private static final int MAX_ITEM_LENGTH = 16_384;
    private static final int MAX_OUTPUT_LENGTH = 128_000;

    private enum State { ARRAY_START, FIRST_ITEM, NEXT_ITEM, ITEM, AFTER_ITEM, ARRAY_END }

    private final StringBuilder item = new StringBuilder();
    private State state = State.ARRAY_START;
    private int received;
    private int depth;
    private boolean quoted;
    private boolean escaped;

    static Flux<String> frame(Flux<String> chunks) {
        return Flux.defer(() -> {
            ModelJsonArray parser = new ModelJsonArray();
            return chunks.concatMapIterable(parser::accept)
                    .concatWith(Flux.defer(() -> {
                        if (parser.state != State.ARRAY_END) {
                            return Flux.error(new IllegalStateException("Incomplete planning output array"));
                        }
                        return Flux.empty();
                    }));
        });
    }

    private List<String> accept(String chunk) {
        received += chunk.length();
        if (received > MAX_OUTPUT_LENGTH) {
            throw new IllegalStateException("Planning output exceeds its size limit");
        }

        List<String> items = new ArrayList<>();
        for (int index = 0; index < chunk.length(); index++) {
            char character = chunk.charAt(index);
            if (state == State.ITEM) {
                append(character, items);
            } else if (!Character.isWhitespace(character)) {
                advance(character);
            }
        }
        return items;
    }

    private void advance(char character) {
        if (state == State.ARRAY_START && character == '[') {
            state = State.FIRST_ITEM;
        } else if ((state == State.FIRST_ITEM || state == State.NEXT_ITEM) && character == '{') {
            state = State.ITEM;
            depth = 1;
            item.append(character);
        } else if ((state == State.FIRST_ITEM || state == State.AFTER_ITEM) && character == ']') {
            state = State.ARRAY_END;
        } else if (state == State.AFTER_ITEM && character == ',') {
            state = State.NEXT_ITEM;
        } else {
            throw new IllegalStateException("Unexpected content in planning output array");
        }
    }

    private void append(char character, List<String> items) {
        item.append(character);
        if (item.length() > MAX_ITEM_LENGTH) {
            throw new IllegalStateException("Planning output item exceeds its size limit");
        }
        if (quoted) {
            if (escaped) escaped = false;
            else if (character == '\\') escaped = true;
            else if (character == '"') quoted = false;
        } else if (character == '"') {
            quoted = true;
        } else if (character == '{') {
            depth++;
        } else if (character == '}' && --depth == 0) {
            items.add(item.toString());
            item.setLength(0);
            state = State.AFTER_ITEM;
        }
    }
}
