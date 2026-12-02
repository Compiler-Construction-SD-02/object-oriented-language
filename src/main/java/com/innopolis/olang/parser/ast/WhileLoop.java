package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет цикл
 */
@Getter
@RequiredArgsConstructor
public final class WhileLoop extends Node implements Statement {

    /**
     * Условие
     */
    private final Expression condition;

    private final List<BodyElement> body;

    /** Координаты ключевого слова while. */
    private final Span span;
}
