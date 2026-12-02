package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет присваивание значения переменной
 *
 * Пример: x := a.Plus(1)
 *
 * target = "x"
 * value = MethodCall(Plus)
 *
 * Слева от := допускается только идентификатор,
 * поэтому target имеет тип String, а не Expression
 *
 * Справа может находиться любое выражение
 *
 * Существование переменной и совместимость типов
 * проверяются при семантическом анализе
 */
@Getter
@RequiredArgsConstructor
public final class Assignment extends Node implements Statement {

    /**
     * Имя переменной слева от :=
     */
    private final String target;

    private final Expression value;

    /**
     * Координаты имени слева
     */
    private final Span span;
}
