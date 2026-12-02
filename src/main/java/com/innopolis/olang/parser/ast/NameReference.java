package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Представляет использование имени в качестве выражения
 *
 * Имя может обозначать локальную переменную, параметр метода или поле класса
 *
 * Примеры:
 * var x : y
 * return count
 * x := a.Plus(b)
 *
 * В последнем примере a и b представлены узлами NameReference
 *
 * Парсер сохраняет только имя, не определяя, на какую сущность оно ссылается
 *
 * Разрешение имён выполняется при семантическом анализе
 */
@Getter
@RequiredArgsConstructor
public final class NameReference extends Node implements Expression {

    private final String name;

    private final Span span;
}
