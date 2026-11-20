package ru.webstudio;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import ru.webstudio.brief.BriefValidator;
import ru.webstudio.estimate.EffortEstimator;
import ru.webstudio.estimate.EstimateResult;
import ru.webstudio.input.OrderJsonIO;
import tools.jackson.core.JacksonException;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.JsonNode;

public final class Main {
    private static final String USAGE = "Запуск: java -jar web-studio-1.0-SNAPSHOT.jar <файл заказа.json>";

    private final OrderJsonIO jsonIO = new OrderJsonIO();
    private final BriefValidator briefValidator = new BriefValidator();
    private final EffortEstimator estimator = new EffortEstimator();
    private final PrintWriter output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
    private final PrintWriter errors = new PrintWriter(System.err, true, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        System.exit(new Main().run(args));
    }

    public int run(String[] args) {
        if (args.length == 1 && (args[0].equals("-h") || args[0].equals("--help"))) {
            output.println(USAGE);
            return 0;
        }

        int fileIndex = args.length > 0 && args[0].equals("--") ? 1 : 0;
        if (args.length != fileIndex + 1
                || (fileIndex == 0 && args[0].startsWith("-") && !args[0].equals("-"))) {
            errors.println("Укажите один JSON-файл заказа.");
            errors.println(USAGE);
            return 2;
        }

        JsonNode order;
        try {
            order = jsonIO.readOrder(Path.of(args[fileIndex]));
        } catch (InvalidPathException error) {
            errors.println("Некорректный путь к файлу заказа.");
            return 2;
        } catch (CharacterCodingException error) {
            errors.println("Файл должен быть в кодировке UTF-8.");
            return 2;
        } catch (IOException error) {
            errors.println("Не удалось прочитать файл: " + error.getMessage());
            return 2;
        } catch (JacksonException error) {
            printJsonError(error);
            return 2;
        }

        if (order == null || order.isMissingNode()) {
            errors.println("Ошибка JSON: пустой документ.");
            return 2;
        }
        if (!order.isObject()) {
            errors.println("Заказ должен быть JSON-объектом.");
            return 2;
        }

        List<String> issues = briefValidator.validate(order.get("customer"), order.get("brief"));
        if (!issues.isEmpty()) {
            issues.forEach(errors::println);
            return 1;
        }

        EstimateResult result;
        try {
            result = estimator.estimate(order.get("catalog"), order.get("work_items"));
        } catch (IllegalArgumentException error) {
            errors.println(error.getMessage());
            return 1;
        }

        jsonIO.writeResult(result, output);
        return 0;
    }

    private void printJsonError(JacksonException error) {
        TokenStreamLocation location = error.getLocation();
        if (location != null && location.getLineNr() > 0 && location.getColumnNr() > 0) {
            errors.printf("Ошибка JSON: строка %d, столбец %d.%n", location.getLineNr(), location.getColumnNr());
        } else {
            errors.println("Не удалось разобрать JSON.");
        }
    }
}
