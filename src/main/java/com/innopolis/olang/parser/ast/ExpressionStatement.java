package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет выражение, используемое
 * в качестве самостоятельного оператора
 *
 * Пример:
 * a.Print()
 *
 * Сам вызов представлен узлом MethodCall,
 * который реализует Expression, но не BodyElement
 *
 * Чтобы поместить выражение в тело метода,
 * его необходимо обернуть в ExpressionStatement
 *
 * ExpressionStatement
 * └── expression: MethodCall(Print)
 *
 * В отличие от выражения внутри объявления переменной
 * или return, результат самостоятельного выражения
 * не используется
 *
 * Может содержать любую реализацию Expression
 */
@Getter
@RequiredArgsConstructor
public final class ExpressionStatement extends Node implements Statement {

    private final Expression expression;

    /**
     * Координаты начала выражения
     */
    private final Span span;
}
