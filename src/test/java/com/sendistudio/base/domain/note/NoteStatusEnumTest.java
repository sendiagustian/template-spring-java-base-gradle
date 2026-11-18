package com.sendistudio.base.domain.note;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.sendistudio.base.domain.note._datas.enums.NoteStatusEnum;

/**
 * The CHECK constraint on notes.status must list exactly the enum values, on every engine. The newest migration that
 * defines ck_notes_status wins, so a changed enum without a new migration fails here.
 */
class NoteStatusEnumTest {

    private static final Path MIGRATIONS = Path.of("src/main/resources/db/migration");
    private static final Pattern CHECK = Pattern.compile("ck_notes_status\\s+CHECK\\s*\\(\\s*status\\s+IN\\s*\\(([^)]*)\\)",
            Pattern.CASE_INSENSITIVE);

    @ParameterizedTest
    @ValueSource(strings = { "sqlite", "postgresql", "mysql", "oracle" })
    void checkConstraintMatchesTheEnum(String engine) throws IOException {
        List<String> enumValues = Arrays.stream(NoteStatusEnum.values()).map(NoteStatusEnum::value).toList();

        assertThat(latestCheckValues(MIGRATIONS.resolve(engine))).containsExactlyInAnyOrderElementsOf(enumValues);
    }

    private static List<String> latestCheckValues(Path folder) throws IOException {
        List<String> latest = List.of();
        try (Stream<Path> files = Files.list(folder)) {
            for (Path file : files.sorted((a, b) -> Integer.compare(version(a), version(b))).toList()) {
                Matcher matcher = CHECK.matcher(Files.readString(file));
                if (matcher.find()) {
                    latest = Arrays.stream(matcher.group(1).split(","))
                            .map(value -> value.trim().replace("'", ""))
                            .toList();
                }
            }
        }
        return latest;
    }

    private static int version(Path file) {
        String name = file.getFileName().toString();
        return Integer.parseInt(name.substring(1, name.indexOf("__")));
    }
}
