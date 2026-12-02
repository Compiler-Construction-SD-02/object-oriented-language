package com.innopolis.olang.cli;

import java.nio.file.Path;

/**
 * Обработчик аргументов командной строки компилятора языка O
 *
 * Выполняет разбор и валидацию переданных аргументов,
 * формирует объект конфигурации компилятора
 *
 * Поддерживает комбинирование флагов и их передачу
 * в произвольном порядке. По умолчанию включены оптимизация
 * и генерация Jasmin-кода.
 *
 * @see CompilerOptions
 */
public class ArgumentParser {

    private ArgumentParser() {
    }

    /**
     * Преобразует аргументы командной строки в конфигурацию компилятора
     *
     * Проверяет корректность флагов, количество исходных файлов
     * и совместимость параметров
     *
     * При запуске компиляции необходимо указать ровно один
     * исходный файл. В режиме справки указание файла необязательно
     *
     * @param args аргументы командной строки
     * @return сформированная конфигурация компилятора
     * @throws IllegalArgumentException при передаче неизвестных флагов,
     *         нескольких исходных файлов, некорректного пути,
     *         отсутствии обязательного файла или несовместимости параметров
     */
    public static CompilerOptions parse(String[] args) {
        Path sourceFile = null;

        boolean printTokens = false;
        boolean printAst = false;
        boolean printDiff = false;
        boolean optimize = true;
        boolean checkOnly = false;
        boolean help = false;
        boolean jasmin = false;

        for (String arg : args) {
            switch (arg) {
                case "--tokens" -> printTokens = true;
                case "--ast" -> printAst = true;
                case "--diff" -> printDiff = true;
                case "--no-optimize" -> optimize = false;
                case "--check" -> checkOnly = true;
                case "--help", "-h" -> help = true;
                case "--jasmin" -> jasmin = true;

                default -> {
                    if (arg.startsWith("-")) {
                        throw new IllegalArgumentException(
                                "Unknown option: " + arg
                        );
                    }

                    if (sourceFile != null) {
                        throw new IllegalArgumentException(
                                "Only one source file is allowed"
                        );
                    }

                    sourceFile = Path.of(arg);
                }
            }
        }

        if (!help) {
            if (sourceFile == null) {
                throw new IllegalArgumentException(
                        "Source file is required"
                );
            }

            if (printDiff && !optimize) {
                throw new IllegalArgumentException(
                        "--diff cannot be used with --no-optimize"
                );
            }

            if (jasmin && checkOnly) {
                throw new IllegalArgumentException(
                        "--jasmin cannot be used with --check"
                );
            }
        }

        return new CompilerOptions(
                sourceFile,
                printTokens,
                printAst,
                printDiff,
                optimize,
                checkOnly,
                help
        );
    }

    /**
     * Выводит справочную информацию о формате запуска компилятора,
     * доступных флагах и их назначении в стандартный поток вывода
     */
    public static void printUsage() {
        System.out.println("""
                Usage: olang [options] <file.o91>

                Options:
                  --tokens       Print tokens
                  --ast          Print original AST
                  --diff         Print AST before and after optimization
                  --no-optimize  Disable optimizations
                  --check        Check without generating code
                  --jasmin       Generate Jasmin (default behavior)
                  --help, -h     Show this help message

                Options can be combined and specified in any order.
                """);
    }
}