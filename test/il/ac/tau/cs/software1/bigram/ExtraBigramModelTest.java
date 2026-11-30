package il.ac.tau.cs.software1.bigram;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * Extra tests for Part A (Questions 1 - 5), beyond the course's sanity tests.
 * Local use only: this file is on the extra-tests branch and must NOT be submitted.
 */
class ExtraBigramModelTest {

    @TempDir
    Path tempDir;

    private String writeFile(String name, String... lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, List.of(lines));
        return file.toString();
    }

    // ------------------------------------------------------------ Question 1

    @Test
    void q1_emptyFileHasEmptyVocabulary() throws IOException {
        String file = writeFile("empty.txt");
        assertEquals(0, new BigramModel().buildVocabularyIndex(file).length);
    }

    @Test
    void q1_onlyIllegalTokens() throws IOException {
        String file = writeFile("illegal.txt", ", !! -5 3.14 ...", "", "   ");
        assertEquals(0, new BigramModel().buildVocabularyIndex(file).length);
    }

    @Test
    void q1_blankLinesTabsAndExtraSpaces() throws IOException {
        String file = writeFile("spaces.txt", "", "   Hello \t\t World  ", "", "\thello");
        assertArrayEquals(new String[]{"hello", "world"},
                new BigramModel().buildVocabularyIndex(file));
    }

    @Test
    void q1_caseIsIgnoredAndFirstAppearanceWins() throws IOException {
        String file = writeFile("case.txt", "B a", "A b C");
        assertArrayEquals(new String[]{"b", "a", "c"},
                new BigramModel().buildVocabularyIndex(file));
    }

    @Test
    void q1_punctuationMakesADifferentWord() throws IOException {
        String file = writeFile("punct.txt", "man man's man, man");
        assertArrayEquals(new String[]{"man", "man's", "man,"},
                new BigramModel().buildVocabularyIndex(file));
    }

    @Test
    void q1_allNumbersAreOneWord() throws IOException {
        String file = writeFile("nums.txt", "1 22 333", "4444 x 5");
        assertArrayEquals(new String[]{BigramModel.SOME_NUM, "x"},
                new BigramModel().buildVocabularyIndex(file));
    }

    @Test
    void q1_vocabularyIsCappedAndKeepsTheFirstWords() throws IOException {
        int max = BigramModel.MAX_VOCABULARY_SIZE;
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < max + 50; i++) {
            line.append('w').append(i).append(' ');
        }
        String file = writeFile("big.txt", line.toString());

        String[] vocabulary = new BigramModel().buildVocabularyIndex(file);
        assertEquals(max, vocabulary.length);
        assertEquals("w0", vocabulary[0]);
        assertEquals("w" + (max - 1), vocabulary[max - 1]);
    }

    @Test
    void q1_doesNotChangeTheFields() throws IOException {
        BigramModel model = new BigramModel();
        model.buildVocabularyIndex("resources/bigram/all_you_need.txt");
        assertNull(model.mVocabulary);
        assertNull(model.mBigramCounts);
    }

    // ------------------------------------------------------------ Question 2

    @Test
    void q2_pairsDoNotCrossLines() throws IOException {
        String file = writeFile("lines.txt", "a b", "b a", "", "a");
        String[] vocabulary = {"a", "b"};
        assertArrayEquals(new int[][]{{0, 1}, {1, 0}},
                new BigramModel().buildCountsArray(file, vocabulary));
    }

    @Test
    void q2_illegalTokenBreaksThePair() throws IOException {
        String file = writeFile("break.txt", "a , b a !! a 3.14 b");
        String[] vocabulary = {"a", "b"};
        // only "b a" is adjacent; every other pair is broken by an illegal token
        assertArrayEquals(new int[][]{{0, 0}, {1, 0}},
                new BigramModel().buildCountsArray(file, vocabulary));
    }

    @Test
    void q2_wordOutsideTheGivenVocabularyBreaksThePair() throws IOException {
        String file = writeFile("outside.txt", "a x b a b");
        String[] vocabulary = {"a", "b"};
        assertArrayEquals(new int[][]{{0, 1}, {1, 0}},
                new BigramModel().buildCountsArray(file, vocabulary));
    }

    @Test
    void q2_numbersFormPairs() throws IOException {
        String file = writeFile("numpairs.txt", "in 1984 and 2001");
        BigramModel model = new BigramModel();
        model.initModel(file);
        assertEquals(1, model.getBigramCount("in", BigramModel.SOME_NUM));
        assertEquals(1, model.getBigramCount(BigramModel.SOME_NUM, "and"));
        assertEquals(1, model.getBigramCount("and", BigramModel.SOME_NUM));
    }

    @Test
    void q2_repeatedWordCountsWithItself() throws IOException {
        String file = writeFile("rep.txt", "go go go go");
        assertArrayEquals(new int[][]{{3}},
                new BigramModel().buildCountsArray(file, new String[]{"go"}));
    }

    @Test
    void q2_doesNotChangeTheFields() throws IOException {
        BigramModel model = new BigramModel();
        model.buildCountsArray("resources/bigram/all_you_need.txt", new String[]{"love"});
        assertNull(model.mVocabulary);
        assertNull(model.mBigramCounts);
    }

    // ------------------------------------------------------------ Questions 3 + 4

    @Test
    void q3_savedFilesEqualTheGivenFilesByteForByte() throws IOException {
        BigramModel model = new BigramModel();
        model.initModel("resources/bigram/all_you_need.txt");
        String saved = tempDir.resolve("m").toString();
        model.saveModel(saved);

        assertArrayEquals(Files.readAllBytes(Path.of("resources/bigram/all_you_need_model.voc")),
                Files.readAllBytes(Path.of(saved + ".voc")));
        assertArrayEquals(Files.readAllBytes(Path.of("resources/bigram/all_you_need_model.counts")),
                Files.readAllBytes(Path.of(saved + ".counts")));
    }

    @Test
    void q3_noPairsMeansAnEmptyCountsFile() throws IOException {
        BigramModel model = new BigramModel();
        model.mVocabulary = new String[]{"solo"};
        model.mBigramCounts = new int[][]{{0}};
        String saved = tempDir.resolve("solo").toString();
        model.saveModel(saved);

        assertEquals(List.of("1 words", "0,solo"), Files.readAllLines(Path.of(saved + ".voc")));
        assertEquals(0L, Files.size(Path.of(saved + ".counts")));
    }

    @Test
    void q3q4_saveThenLoadGivesTheSameModel() throws IOException {
        BigramModel original = new BigramModel();
        original.initModel("resources/bigram/alice.txt");
        String saved = tempDir.resolve("alice").toString();
        original.saveModel(saved);

        BigramModel loaded = new BigramModel();
        loaded.loadModel(saved);
        assertArrayEquals(original.mVocabulary, loaded.mVocabulary);
        assertArrayEquals(original.mBigramCounts, loaded.mBigramCounts);
    }

    @Test
    void q4_loadReplacesTheArraysWithoutWritingIntoTheOldOnes() throws IOException {
        BigramModel model = new BigramModel();
        String[] oldVocabulary = {"old"};
        int[][] oldCounts = {{7}};
        model.mVocabulary = oldVocabulary;
        model.mBigramCounts = oldCounts;

        model.loadModel("resources/bigram/all_you_need_model");

        assertNotSame(oldVocabulary, model.mVocabulary);
        assertNotSame(oldCounts, model.mBigramCounts);
        assertEquals("old", oldVocabulary[0]);
        assertEquals(7, oldCounts[0][0]);
        assertEquals(5, model.mVocabulary.length);
    }

    @Test
    void q4_wordsWithCommasAndColons() throws IOException {
        writeFile("odd.voc", "3 words", "0,man,", "1,a:b", "2,some_num");
        writeFile("odd.counts", "0,1:4", "2,2:1");
        BigramModel model = new BigramModel();
        model.loadModel(tempDir.resolve("odd").toString());

        assertArrayEquals(new String[]{"man,", "a:b", "some_num"}, model.mVocabulary);
        assertEquals(4, model.mBigramCounts[0][1]);
        assertEquals(1, model.mBigramCounts[2][2]);
        assertEquals(0, model.mBigramCounts[1][0]);
    }

    @Test
    void q4_bigCounts() throws IOException {
        writeFile("big.voc", "2 words", "0,a", "1,b");
        writeFile("big.counts", "1,0:123456");
        BigramModel model = new BigramModel();
        model.loadModel(tempDir.resolve("big").toString());
        assertEquals(123456, model.mBigramCounts[1][0]);
    }

    // ------------------------------------------------------------ Question 5

    @Test
    void q5_moreSentences() throws IOException {
        BigramModel model = new BigramModel();
        model.initModel("resources/bigram/all_you_need.txt");

        assertTrue(model.isLegalSentence("all you need is love"));
        assertTrue(model.isLegalSentence("love love love love"));
        assertTrue(model.isLegalSentence("is"));
        assertFalse(model.isLegalSentence("you all"));          // reversed pair never appeared
        assertFalse(model.isLegalSentence("love all you beatles"));
        assertFalse(model.isLegalSentence("beatles love"));     // unknown first word
    }

    @Test
    void q5_singleUnknownWordWithEmptyModel() {
        BigramModel model = new BigramModel();
        model.mVocabulary = new String[0];
        model.mBigramCounts = new int[0][0];
        assertTrue(model.isLegalSentence(""));
        assertFalse(model.isLegalSentence("anything"));
    }

    // ------------------------------------------------------------ More edge cases

    @Test
    void q1_lettersWithDigitsAreWordsAndDigitsOnlyAreNumbers() throws IOException {
        String file = writeFile("mixed.txt", "R2D2 abc123 -5 3.14 007 r2d2");
        assertArrayEquals(new String[]{"r2d2", "abc123", BigramModel.SOME_NUM},
                new BigramModel().buildVocabularyIndex(file));
    }

    @Test
    void q2_scansToTheEndOfALongFile() throws IOException {
        String[] lines = new String[20001];
        for (int i = 0; i < 20000; i++) {
            lines[i] = "filler" + i + " more" + i;
        }
        lines[20000] = "a b b";
        String file = writeFile("long.txt", lines);
        assertArrayEquals(new int[][]{{0, 1}, {0, 1}},
                new BigramModel().buildCountsArray(file, new String[]{"a", "b"}));
    }

    @Test
    void q3_pairsAreOrderedAsNumbersNotAsText() throws IOException {
        BigramModel model = new BigramModel();
        model.mVocabulary = new String[11];
        for (int i = 0; i < 11; i++) {
            model.mVocabulary[i] = "w" + i;
        }
        model.mBigramCounts = new int[11][11];
        model.mBigramCounts[10][0] = 1;
        model.mBigramCounts[2][10] = 4;
        model.mBigramCounts[2][3] = 5;
        model.mBigramCounts[1][0] = 2;
        String saved = tempDir.resolve("order").toString();
        model.saveModel(saved);

        assertEquals(List.of("1,0:2", "2,3:5", "2,10:4", "10,0:1"),
                Files.readAllLines(Path.of(saved + ".counts")));
        List<String> voc = Files.readAllLines(Path.of(saved + ".voc"));
        assertEquals("11 words", voc.get(0));
        assertEquals("10,w10", voc.get(11));
    }

    @Test
    void q3_saveOverwritesOldFilesWithTheSameName() throws IOException {
        String saved = tempDir.resolve("same").toString();
        BigramModel big = new BigramModel();
        big.initModel("resources/bigram/all_you_need.txt");
        big.saveModel(saved);

        BigramModel small = new BigramModel();
        small.mVocabulary = new String[]{"solo"};
        small.mBigramCounts = new int[][]{{0}};
        small.saveModel(saved);

        assertEquals(List.of("1 words", "0,solo"), Files.readAllLines(Path.of(saved + ".voc")));
        assertEquals(0L, Files.size(Path.of(saved + ".counts")));
    }

    @Test
    void q4_loadAnEmptyModel() throws IOException {
        writeFile("none.voc", "0 words");
        writeFile("none.counts");
        BigramModel model = new BigramModel();
        model.loadModel(tempDir.resolve("none").toString());
        assertEquals(0, model.mVocabulary.length);
        assertEquals(0, model.mBigramCounts.length);
        assertTrue(model.isLegalSentence(""));
        assertFalse(model.isLegalSentence("love"));
    }

    @Test
    void q4_loadThenSaveGivesTheGivenFilesBack() throws IOException {
        BigramModel model = new BigramModel();
        model.loadModel("resources/bigram/all_you_need_model");
        String saved = tempDir.resolve("again").toString();
        model.saveModel(saved);

        assertArrayEquals(Files.readAllBytes(Path.of("resources/bigram/all_you_need_model.voc")),
                Files.readAllBytes(Path.of(saved + ".voc")));
        assertArrayEquals(Files.readAllBytes(Path.of("resources/bigram/all_you_need_model.counts")),
                Files.readAllBytes(Path.of(saved + ".counts")));
    }

    @Test
    void q5_sentencesAreNotNormalized() throws IOException {
        String file = writeFile("year.txt", "In 1984 and 2001");
        BigramModel model = new BigramModel();
        model.initModel(file);
        assertTrue(model.isLegalSentence("in some_num and some_num"));
        assertFalse(model.isLegalSentence("in 1984"));   // "1984" itself is not in the vocabulary
        assertFalse(model.isLegalSentence("In"));        // neither is "In" with a capital letter
    }

    @Test
    void q5_worksOnALoadedModel() throws IOException {
        BigramModel model = new BigramModel();
        model.loadModel("resources/bigram/all_you_need_model");
        assertTrue(model.isLegalSentence("love all you"));
        assertFalse(model.isLegalSentence("love is is"));
        assertFalse(model.isLegalSentence("beatles"));
    }
}
