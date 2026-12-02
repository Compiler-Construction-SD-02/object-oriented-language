package com.innopolis.olang.parser.ast;

import com.innopolis.olang.lexer.Span;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Представляет объявление метода класса
 *
 * Пример:
 * method Add(a: Integer, b: Integer) : Integer is
 *     return a.Plus(b)
 * end
 *
 * name = "Add"
 * parameters = два узла ParameterDeclaration
 * returnTypeName = "Integer"
 * body = список с одним ReturnStatement
 *
 * Метод может не иметь параметров или возвращаемого значения
 *
 * Короткая форма:
 * method Get : Integer => count
 *
 * Парсер преобразует её в тело из одного ReturnStatement
 * Поэтому отдельный тип узла для коротких методов не нужен
 */
@Getter
@RequiredArgsConstructor
public final class MethodDeclaration extends Node implements MemberDeclaration {

    private final String name;

    private final List<ParameterDeclaration> parameters;

    /**
     * Имя класса-результата
     * null, если метод ничего не возвращает
     */
    private final String returnTypeName;

    /**
     * Тело метода
     *
     * Может содержать VariableDeclaration и любые реализации
     * Statement: Assignment, IfStatement, WhileLoop,
     * ReturnStatement, ExpressionStatement
     *
     * Пустой список означает, что тело существует, но не содержит
     * ни одного оператора
     *
     * null означает, что тело метода отсутствует
     */
    private final List<BodyElement> body;

    /**
     * Координаты имени метода
     */
    private final Span span;

    /**
     * Проверяет, отсутствует ли тело метода
     *
     * @return true, если метод объявлен без тела
     */
    public boolean isAbstract() {
        return body == null;
    }
}
