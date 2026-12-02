package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет целочисленный литерал
 *
 * Примеры: 0, 42, 123
 *
 * В токене значение хранится в виде строки,
 * а в данном узле уже преобразовано парсером в int
 *
 * Является конечным узлом AST и не содержит дочерних узлов
 */
@Getter
@RequiredArgsConstructor
public final class IntegerLiteral extends Node implements Expression {

    private final int value;

    private final Span span;
}
