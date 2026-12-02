package com.innopolis.olang;

import com.innopolis.olang.cli.ArgumentParser;
import com.innopolis.olang.cli.CompilerOptions;
import com.innopolis.olang.codegen.JasminGenerator;
import com.innopolis.olang.lexer.LexicalException;
import com.innopolis.olang.lexer.Lexer;
import com.innopolis.olang.lexer.Token;
import com.innopolis.olang.parser.AstPrinter;
import com.innopolis.olang.parser.Parser;
import com.innopolis.olang.parser.SyntaxException;
import com.innopolis.olang.parser.ast.Program;
import com.innopolis.olang.semantic.Optimizer;
import com.innopolis.olang.semantic.SemanticAnalyzer;
import com.innopolis.olang.semantic.SemanticError;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Точка входа компилятора объектно-ориентированного языка O
 *
 * Управляет последовательным выполнением этапов компиляции:
 *
 *     Лексический анализ
 *     Синтаксический анализ
 *     Семантический анализ
 *     Оптимизация абстрактного синтаксического дерева
 *     Повторный семантический анализ после оптимизации
 *     Генерация Jasmin-кода
 *
 * Оптимизация, генерация кода и вывод промежуточных результатов
 * управляются параметрами командной строки
 *
 * Результатом генерации являются файлы с расширением .j
 * Ассемблирование и выполнение сгенерированного
 * кода осуществляются отдельно
 *
 * @see ArgumentParser
 * @see CompilerOptions
 * @see JasminGenerator
 */
public final class Main {

    /**
     * Путь к директории для сохранения сгенерированных Jasmin-файлов
     */
    private static final Path OUTPUT = Path.of("out");

    /**
     * Обрабатывает аргументы командной строки и запускает компиляцию
     *
     * В режиме справки выводит информацию о доступных параметрах
     * При возникновении ошибок завершает работу компилятора
     * с ненулевым кодом возврата
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        try {
            CompilerOptions options = ArgumentParser.parse(args);

            if (options.help()) {
                ArgumentParser.printUsage();
                return;
            }

            compile(options);

        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            ArgumentParser.printUsage();
            System.exit(1);
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Выполняет этапы компиляции согласно переданной конфигурации
     *
     * Считывает исходный файл, выполняет лексический,
     * синтаксический и семантический анализ.
     * При необходимости оптимизирует AST и генерирует Jasmin-код
     *
     * После оптимизации повторно выполняется семантический анализ,
     * поскольку оптимизатор может создавать новые узлы AST,
     * для которых необходимо заново определить семантическую информацию.
     *
     * При обнаружении лексических, синтаксических или
     * семантических ошибок компиляция прекращается
     *
     * @param options конфигурация компилятора
     * @throws IOException при ошибке чтения исходного файла или записи сгенерированного кода
     */
    private static void compile(CompilerOptions options) throws IOException {

        Path file = options.sourceFile();
        // считывает всё содержимое файла в одну строку
        String source = Files.readString(file);
        String name = file.getFileName().toString();

        try {
            // 1. Lexical analysis
            List<Token> tokens = new Lexer(source).tokenize();

            if (options.printTokens()) {
                printTokens(tokens);
            }

            // 2. Syntax analysis
            Program program = new Parser(tokens).parseProgram();

            if (options.printAst() || options.printDiff()) {
                printAst("Original AST", program);
            }

            // 3. Semantic analysis
            SemanticAnalyzer analyzer = new SemanticAnalyzer();

            if (report(name, analyzer.analyze(program))) {
                System.exit(1);
                return;
            }

            // 4. Optimization
            if (options.optimize()) {
                Optimizer optimizer = new Optimizer();
                program = optimizer.optimize(program);

                if (options.printDiff()) {
                    printAst("Optimized AST", program);
                    printOptimizations(optimizer);
                }

                // 5. Semantic analysis of the optimized AST
                analyzer = new SemanticAnalyzer();

                if (report(name, analyzer.analyze(program))) {
                    System.exit(1);
                    return;
                }
            }

            // 6. Code generation
            if (!options.checkOnly()) {
                generate(program, analyzer);
            } else {
                System.out.println(
                        "Semantic checks passed successfully."
                );
            }

        } catch (LexicalException | SyntaxException e) {
            System.err.println(name + ":" + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Выводит список токенов, полученных в результате
     * лексического анализа, и их общее количество
     *
     * @param tokens список токенов исходной программы
     */
    private static void printTokens(List<Token> tokens) {
        System.out.println("-- Tokens --");

        for (Token token : tokens) {
            System.out.println(token);
        }

        System.out.println("Total tokens: " + tokens.size());
        System.out.println();
    }

    /**
     * Выводит текстовое представление абстрактного
     * синтаксического дерева с указанным заголовком
     *
     * @param title   заголовок перед выводом дерева
     * @param program корневой узел AST
     */
    private static void printAst(String title, Program program) {
        System.out.println("-- " + title + " --");
        System.out.print(new AstPrinter().print(program));
        System.out.println();
    }

    /**
     * Выводит информацию об оптимизациях, применённых к AST
     *
     * Если оптимизации не были применены, выводит
     * соответствующее информационное сообщение
     *
     * @param optimizer оптимизатор, содержащий список выполненных преобразований
     */
    private static void printOptimizations(Optimizer optimizer) {
        if (optimizer.getApplied().isEmpty()) {
            System.out.println("No optimizations applied.");
            return;
        }

        System.out.println("-- Optimizations applied --");

        for (String message : optimizer.getApplied()) {
            System.out.println("   " + message);
        }

        System.out.println();
    }

    /**
     * Генерирует Jasmin-код и сохраняет его в выходную директорию
     *
     * Каждый сгенерированный класс записывается в отдельный
     * файл с расширением .j
     * Если выходная директория отсутствует, она создаётся
     *
     * Переданный семантический анализатор должен содержать
     * актуальную семантическую информацию для переданного AST,
     * необходимую для корректной генерации кода.
     *
     * @param program AST, успешно прошедшее семантический анализ
     * @param analyzer семантический анализатор, содержащий информацию о типах и разрешённых ссылках для данного AST
     * @throws IOException при ошибке создания выходной директории или записи сгенерированных файлов
     */
    private static void generate(Program program, SemanticAnalyzer analyzer) throws IOException {
        // Ключ - название генерируемого класса.
        // Значение - весь Jasmin-код этого класса в виде строки
        Map<String, String> files = new JasminGenerator(analyzer).generate(program);

        Files.createDirectories(OUTPUT);

        for (Map.Entry<String, String> entry : files.entrySet()) {
            Path target = OUTPUT.resolve(entry.getKey() + ".j");

            Files.writeString(target, entry.getValue());

            System.out.println("Written " + target);
        }
    }

    /**
     * Выводит обнаруженные семантические ошибки
     *
     * Каждое сообщение об ошибке сопровождается именем
     * исходного файла. При наличии ошибок дополнительно
     * выводится их общее количество
     *
     * Метод не завершает работу компилятора самостоятельно,
     * а сообщает вызывающему методу о наличии ошибок
     *
     * @param name   имя исходного файла
     * @param errors список обнаруженных семантических ошибок
     * @return {@code true}, если обнаружены ошибки,
     *         {@code false} в противном случае
     */
    private static boolean report(String name, List<SemanticError> errors) {
        if (errors.isEmpty()) {
            return false;
        }

        for (SemanticError error : errors) {
            System.err.println(name + ":" + error);
        }

        System.err.println(errors.size() + " semantic error(s)");

        return true;
    }
}