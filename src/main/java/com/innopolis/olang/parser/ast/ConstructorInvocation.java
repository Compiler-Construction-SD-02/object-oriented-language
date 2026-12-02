package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет вызов по имени без явно указанного объекта
 *
 * Обычно используется для создания объектов:
 * Integer(42), Counter(), Point(1, 2)
 *
 * Однако вызов метода текущего объекта без this
 * имеет такую же синтаксическую форму:
 * GetValue(), Calculate(5)
 *
 * Парсер создаёт ConstructorInvocation в обоих случаях,
 * поскольку на этапе синтаксического анализа
 * не различает имена классов и имена методов
 *
 * Окончательное назначение вызова определяется
 * при семантическом анализе
 *
 * arguments содержит выражения, переданные в вызов.
 * Список может быть пустым
 */
@Getter
@RequiredArgsConstructor
public final class ConstructorInvocation extends Node implements Expression {

    /**
     * Имя вызываемого класса или метода текущего объекта
     * Точное назначение определяется при семантическом анализе
     */
    private final String className;

    private final List<Expression> arguments;

    /**
     * Координаты имени вызываемого класса или метода
     */
    private final Span span;
}
