package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет логический литерал true или false
 *
 * Парсер преобразует токены TRUE и FALSE
 * в соответствующее значение типа boolean
 *
 * Является конечным узлом AST и не содержит дочерних узлов
 */
@Getter
@RequiredArgsConstructor
public final class BooleanLiteral extends Node implements Expression {

    private final boolean value;

    private final Span span;
}
