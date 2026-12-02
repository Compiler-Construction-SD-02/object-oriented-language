package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет условный оператор.
 *
 * Пример:
 * if x.Greater(0) then
 *     y := 1
 * else
 *     y := 0
 * end
 *
 * condition = MethodCall(Greater)
 * thenBody = список с Assignment(y, 1)
 * elseBody = список с Assignment(y, 0)
 *
 * Обе ветки могут содержать объявления переменных и любые операторы, включая вложенные условия и циклы
 *
 * Ветка else необязательна. Если она отсутствует, elseBody равен null
 *
 * Тип условия проверяется при семантическом анализе
 */
@Getter
@RequiredArgsConstructor
public final class IfStatement extends Node implements Statement {

    /**
     * Выражение условия
     *
     * Может быть BooleanLiteral, NameReference,
     * MethodCall или другим выражением
     *
     * При семантическом анализе должно иметь тип Boolean
     */
    private final Expression condition;

    private final List<BodyElement> thenBody;

    /**
     * Ветка else
     * null, если её не написали
     */
    private final List<BodyElement> elseBody;

    /**
     * Координаты ключевого слова if
     */
    private final Span span;
}
