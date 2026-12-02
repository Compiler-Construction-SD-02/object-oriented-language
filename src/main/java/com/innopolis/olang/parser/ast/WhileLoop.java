package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет цикл с условием
 *
 * Пример:
 * while i.Less(10) loop
 *     i := i.Plus(1)
 * end
 *
 * condition = MethodCall(Less)
 * body = список с Assignment(i)
 *
 * Тело может содержать VariableDeclaration
 * и любые реализации Statement,
 * включая вложенные циклы и условные операторы
 *
 * Сам узел не выполняет цикл, а только хранит его структуру
 *
 * Условие должно иметь тип Boolean,
 * что проверяется при семантическом анализе
 */
@Getter
@RequiredArgsConstructor
public final class WhileLoop extends Node implements Statement {

    /**
     * Условие
     */
    private final Expression condition;

    private final List<BodyElement> body;

    /** Координаты ключевого слова while. */
    private final Span span;
}
