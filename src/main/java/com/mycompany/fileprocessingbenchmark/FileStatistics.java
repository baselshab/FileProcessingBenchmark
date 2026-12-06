package com.mycompany.fileprocessingbenchmark;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Immutable value object that stores the statistics of ONE file:
 * file name, number of lines, number of words and number of characters.
 *
 * It also offers the static factory {@link #fromFile(Path)} which performs the
 * actual counting. Parts A and B both call this method, which guarantees that
 * the sequential and the multithreaded version use exactly the same
 * processing logic.
 *
 * Counting rules:
 *  - Line      : every '\n' terminates a line; a last line without '\n' also counts.
 *  - Word      : a maximal sequence of non-whitespace characters.
 *  - Character : every UTF-16 character of the file, including line breaks.
 */
public class FileStatistics {

    private static final int BUFFER_SIZE = 64 * 1024; // 64 KB chunks

    private final String fileName;
    private final long lineCount;
    private final long wordCount;
    private final long characterCount;

    public FileStatistics(String fileName, long lineCount, long wordCount, long characterCount) {
        this.fileName = fileName;
        this.lineCount = lineCount;
        this.wordCount = wordCount;
        this.characterCount = characterCount;
    }

    public String getFileName()      { return fileName; }
    public long getLineCount()       { return lineCount; }
    public long getWordCount()       { return wordCount; }
    public long getCharacterCount()  { return characterCount; }

    /**
     * Reads the file in chunks (the file is only READ, never modified) and
     * counts lines, words and characters in a single pass.
     * No full file is ever held in memory.
     *
     * @throws IOException if the file is missing or cannot be read
     */
    public static FileStatistics fromFile(Path file) throws IOException {
        long lines = 0;
        long words = 0;
        long characters = 0;
        boolean insideWord = false;
        int lastChar = -1;

        char[] buffer = new char[BUFFER_SIZE];

        // InputStreamReader replaces malformed byte sequences instead of failing.
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8), BUFFER_SIZE)) {

            int read;
            while ((read = reader.read(buffer)) != -1) {
                for (int i = 0; i < read; i++) {
                    char c = buffer[i];
                    characters++;

                    if (c == '\n') {
                        lines++;
                    }
                    if (Character.isWhitespace(c)) {
                        insideWord = false;
                    } else if (!insideWord) {
                        insideWord = true;
                        words++;
                    }
                    lastChar = c;
                }
            }
        }

        // A non-empty file whose last line has no trailing '\n' still has that line.
        if (lastChar != -1 && lastChar != '\n') {
            lines++;
        }
        return new FileStatistics(file.getFileName().toString(), lines, words, characters);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FileStatistics)) return false;
        FileStatistics other = (FileStatistics) o;
        return lineCount == other.lineCount && wordCount == other.wordCount
                && characterCount == other.characterCount && fileName.equals(other.fileName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, lineCount, wordCount, characterCount);
    }

    @Override
    public String toString() {
        return String.format("FileStatistics{file='%s', lines=%d, words=%d, characters=%d}",
                fileName, lineCount, wordCount, characterCount);
    }
}
