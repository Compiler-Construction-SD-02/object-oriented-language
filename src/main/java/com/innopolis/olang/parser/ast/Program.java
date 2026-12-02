package com.innopolis.olang.parser.ast;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Корневой узел AST, представляющий всю программу
 * В языке O программа состоит из последовательности объявлений классов
 * Поэтому здесь всего одно поле - список этих классов
 */
@Getter
@RequiredArgsConstructor
public final class Program extends Node {

    private final List<ClassDeclaration> classes;
}