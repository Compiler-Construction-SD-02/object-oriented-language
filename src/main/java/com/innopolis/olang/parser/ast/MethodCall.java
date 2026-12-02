package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Вызов метода
 * Например, a.Plus(b).
 * receiver - это всё, что стоит слева от точки, само выражение
 */
@Getter
@RequiredArgsConstructor
public final class MethodCall extends Node implements Expression {

    /**
     * Объект, у которого зовём метод
     */
    private final Expression receiver;

    private final String methodName;

    private final List<Expression> arguments;

    /** Координаты имени метода. */
    private final Span span;
}
