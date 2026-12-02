package com.innopolis.olang.cli;

import java.nio.file.Path;

/**
 * Неизменяемая конфигурация компилятора
 *
 * Хранит путь к исходному файлу и параметры командной строки,
 * управляющие этапами компиляции и выводом диагностической информации.
 *
 * @param sourceFile  путь к исходному файлу; может быть null в режиме справки
 * @param printTokens необходимость вывода списка токенов
 * @param printAst    необходимость вывода исходного AST
 * @param printDiff   необходимость вывода AST до и после оптимизации
 * @param optimize    необходимость выполнения оптимизаций
 * @param checkOnly   режим проверки программы без генерации кода
 * @param help        режим вывода справочной информации
 */
public record CompilerOptions(
        Path sourceFile,
        boolean printTokens,
        boolean printAst,
        boolean printDiff,
        boolean optimize,
        boolean checkOnly,
        boolean help
) {
}