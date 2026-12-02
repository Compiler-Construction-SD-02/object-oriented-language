package com.innopolis.olang.parser.ast;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Корневой узел AST, представляющий всю программу
 *
 * В языке O программа состоит из последовательности объявлений классов
 *
 * Содержит список ClassDeclaration
 * Список может быть пустым
 *
 * Пример:
 * class A is end
 * class B is end
 *
 * Program
 * ├── ClassDeclaration(A)
 * └── ClassDeclaration(B)
 *
 * Создаётся методом Parser.parseProgram()
 */
@Getter
@RequiredArgsConstructor
public final class Program extends Node {

    private final List<ClassDeclaration> classes;
}