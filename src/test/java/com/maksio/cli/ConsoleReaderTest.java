package com.maksio.cli;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;

class ConsoleReaderTest {
    private static final String PROMPT = "Choose: ";

    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void captureOutput() {
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void shouldAskAgainWhenInputIsNotNumber() {
        ConsoleReader reader = createReader("two", "7");

        int number = reader.readInt(PROMPT);

        assertThat(number).isEqualTo(7);
        assertThat(output.toString()).containsSubsequence(PROMPT, "Invalid format.", PROMPT);
    }

    @Test
    void shouldReadNumberSurroundedBySpaces() {
        ConsoleReader reader = createReader("  5 ", "7");

        int number = reader.readInt(PROMPT);

        assertThat(number).isEqualTo(5);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void shouldAcceptBothEndsOfRange(int input) {
        ConsoleReader reader = createReader(String.valueOf(input), "2");

        int number = reader.readIntRange(PROMPT, 1, 3);

        assertThat(number).isEqualTo(input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "4"})
    void shouldAskAgainWhenNumberIsJustOutOfRange(String outOfRangeInput) {
        ConsoleReader reader = createReader(outOfRangeInput, "2");

        int number = reader.readIntRange(PROMPT, 1, 3);

        assertThat(number).isEqualTo(2);
        assertThat(output.toString()).containsSubsequence(PROMPT, "Number out of range.", PROMPT);
    }

    @Test
    void shouldTrimTypedText() {
        ConsoleReader reader = createReader("  XMAS10 ");

        String text = reader.readLine(PROMPT);

        assertThat(text).isEqualTo("XMAS10");
    }

    private static ConsoleReader createReader(String... lines) {
        return new ConsoleReader(new Scanner(String.join("\n", lines) + "\n"));
    }
}
