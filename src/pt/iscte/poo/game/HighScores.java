package pt.iscte.poo.game;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

//le e guarda as dez melhores partidas
final class HighScores {

    private static final int LIMIT = 10;
    private static final Comparator<Score> ORDER = Comparator.comparingLong(Score::millis)
            .thenComparingInt(Score::moves);

    record Score(long millis, int moves) {
    }

    //agrupa as operacoes de leitura e escrita das pontuacoes
    private HighScores() {
    }

    //junta o resultado aos anteriores e guarda os dez melhores
    static List<Score> record(Path file, Score result) throws IOException {
        List<Score> scores = load(file);
        scores.add(result);
        scores.sort(ORDER);
        List<Score> best = List.copyOf(scores.subList(0, Math.min(LIMIT, scores.size())));
        save(file, best);
        return best;
    }

    //recupera os tempos e os movimentos validos das partidas anteriores
    private static List<Score> load(Path file) throws IOException {
        List<Score> scores = new ArrayList<>();
        if (Files.notExists(file)) {
            return scores;
        }

        for (String line : Files.readAllLines(file)) {
            String[] fields = line.split(",", -1);
            if (fields.length != 2) {
                continue;
            }
            try {
                long millis = Long.parseLong(fields[0]);
                int moves = Integer.parseInt(fields[1]);
                if (millis >= 0 && moves >= 0) {
                    scores.add(new Score(millis, moves));
                }
            } catch (NumberFormatException ignored) {
                //ignora esta linha para aproveitar os outros resultados
            }
        }
        return scores;
    }

    //escreve num ficheiro temporario antes de substituir a classificacao anterior
    private static void save(Path file, List<Score> scores) throws IOException {
        Path target = file.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "scores-", ".tmp");
        try {
            Files.write(temporary, scores.stream()
                    .map(score -> score.millis() + "," + score.moves()).toList());
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    //monta a tabela para mostrar no fim do jogo
    static String format(List<Score> scores) {
        StringBuilder table = new StringBuilder(
                "<html><table cellpadding='4'><tr><th>#</th><th>Tempo (s)</th><th>Movimentos</th></tr>");
        int rank = 1;
        for (Score score : scores) {
            table.append(String.format(Locale.ROOT, "<tr><td>%d</td><td>%.3f</td><td>%d</td></tr>",
                    rank++, score.millis() / 1000.0, score.moves()));
        }
        return table.append("</table></html>").toString();
    }
}
