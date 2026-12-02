package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Тип не пишется - он берётся из выражения справа
 *
 * Объявить переменную можно и в классе, и в теле метода, поэтому узел
 * реализует обе роли сразу.
 */
@Getter
@RequiredArgsConstructor
public final class VariableDeclaration extends Node implements MemberDeclaration, BodyElement {

    private final String name;

    /**
     * Выражение справа от двоеточия. Оно же задаёт тип переменной
     * Объект ConstructorInvocation
     */
    private final Expression initializer;

    /**
     * Координаты имени переменной
     */
    private final Span span;
}
