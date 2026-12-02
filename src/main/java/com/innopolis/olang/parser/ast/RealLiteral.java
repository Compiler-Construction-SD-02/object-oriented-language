package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет вещественный литерал
 *
 * Примеры: 0.0, 1.5, 3.14
 *
 * В токене значение хранится в виде строки,
 * а в данном узле уже преобразовано парсером в double
 *
 * Является конечным узлом AST и не содержит дочерних узлов
 */
@Getter
@RequiredArgsConstructor
public final class RealLiteral extends Node implements Expression {

    private final double value;

    private final Span span;
}
