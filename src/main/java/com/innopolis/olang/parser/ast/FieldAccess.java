package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет обращение к полю объекта
 * например, point.x
 */
@Getter
@RequiredArgsConstructor
public final class FieldAccess extends Node implements Expression {

    /**
     * Выражение, результатом которого является объект, к полю которого мы обращаемся
     */
    private final Expression receiver;

    private final String name;

    /**
     * Координаты имени после точки
     */
    private final Span span;
}
