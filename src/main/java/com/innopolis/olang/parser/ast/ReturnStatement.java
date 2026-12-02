package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет возврат из метода
 *
 * Примеры:
 * return 42        -> IntegerLiteral
 * return x         -> NameReference
 * return a.Plus(b) -> MethodCall
 * return           -> null
 *
 * Также создаётся парсером при обработке
 * короткой формы объявления метода:
 *
 * method Get : Integer => count
 *
 * Соответствие возвращаемого значения типу метода
 * проверяется при семантическом анализе
 */
@Getter
@RequiredArgsConstructor
public final class ReturnStatement extends Node implements Statement {

    /**
     * Что возвращаем
     * null, если просто return
     */
    private final Expression value;

    /**
     * Координаты ключевого слова return
     */
    private final Span span;
}
