package com.innopolis.olang;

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
 * Точка входа компилятора.
 *
 * Конвейер: лексер - парсер - семантика - оптимизация - генерация кода
 *
 * Флаги:
 *   --tokens напечатать поток токенов и выйти
 *   --no-optimize проверить, дерево не трогать
 *   --diff напечатать дерево до и после оптимизации
 *   --jasmin сгенерировать файлы .j в папку out
 */
public final class Main {

    private static final Path OUTPUT = Path.of("out");

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            System.err.println(
                    "usage: olang [--tokens | --no-optimize | --diff | --jasmin] <file.o91>");
            System.exit(1);
        }

        String flag = args.length == 2 ? args[0] : "";
        Path file = Path.of(args[args.length - 1]);
        String source = Files.readString(file);
        String name = String.valueOf(file.getFileName());

        try {
            List<Token> tokens = new Lexer(source).tokenize();

            if (flag.equals("--tokens")) {
                for (Token token : tokens) {
                    System.out.println(token);
                }
                System.out.println("total tokens: " + tokens.size());
                return;
            }

            Program program = new Parser(tokens).parseProgram();

            if (report(name, new SemanticAnalyzer().analyze(program))) {
                return;
            }

            if (flag.equals("--no-optimize")) {
                System.out.print(new AstPrinter().print(program));
                return;
            }

            if (flag.equals("--diff")) {
                System.out.println("-- before optimization");
                System.out.print(new AstPrinter().print(program));
                System.out.println();
            }

            Optimizer optimizer = new Optimizer();
            Program optimized = optimizer.optimize(program);

            if (flag.equals("--jasmin")) {
                generate(name, optimized);
                return;
            }

            if (flag.equals("--diff")) {
                System.out.println("-- after optimization");
            }
            System.out.print(new AstPrinter().print(optimized));

            if (!optimizer.getApplied().isEmpty()) {
                System.out.println();
                System.out.println("-- optimizations applied:");
                for (String message : optimizer.getApplied()) {
                    System.out.println("   " + message);
                }
            }

        } catch (LexicalException | SyntaxException e) {
            System.err.println(name + ":" + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Генерация кода идёт по дереву, которое вернул оптимизатор, поэтому анализ
     * запускается второй раз. Это нужно по делу: типы и разрешённые вызовы были
     * записаны для старых узлов, а оптимизатор построил новые. Заодно получается
     * бесплатная проверка, что оптимизации не сломали программу - если бы сломали,
     * второй анализ выдал бы ошибки.
     */
    private static void generate(String name, Program optimized) throws IOException {
        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        if (report(name, analyzer.analyze(optimized))) {
            return;
        }

        Files.createDirectories(OUTPUT);
        Map<String, String> files = new JasminGenerator(analyzer).generate(optimized);
        for (Map.Entry<String, String> entry : files.entrySet()) {
            Path target = OUTPUT.resolve(entry.getKey() + ".j");
            Files.writeString(target, entry.getValue());
            System.out.println("written " + target);
        }
    }

    /** Печатает ошибки и говорит, надо ли останавливаться. */
    private static boolean report(String name, List<SemanticError> errors) {
        if (errors.isEmpty()) {
            return false;
        }
        for (SemanticError error : errors) {
            System.err.println(name + ":" + error);
        }
        System.err.println(errors.size() + " semantic error(s)");
        System.exit(1);
        return true;
    }
}
