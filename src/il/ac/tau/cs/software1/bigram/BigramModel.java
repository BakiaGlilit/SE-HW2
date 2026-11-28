package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];
        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            // Once the vocabulary is full, no later word can be added, so stop reading
            while (count < MAX_VOCABULARY_SIZE && (line = reader.readLine()) != null) {
                for (String token : splitToTokens(line)) {
                    String word = normalizeWord(token);
                    if (word != null && count < MAX_VOCABULARY_SIZE
                            && indexInPrefix(vocabulary, count, word) == ELEMENT_NOT_FOUND) {
                        vocabulary[count] = word;
                        count++;
                    }
                }
            }
        }

        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = vocabulary[i];
        }
        return result;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int[][] counts = new int[vocabulary.length][vocabulary.length];

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int previousIndex = ELEMENT_NOT_FOUND;
                for (String token : splitToTokens(line)) {
                    String word = normalizeWord(token);
                    int currentIndex = findIndex(vocabulary, word);

                    if (currentIndex == ELEMENT_NOT_FOUND) {
                        previousIndex = ELEMENT_NOT_FOUND;
                        continue;
                    }

                    if (previousIndex != ELEMENT_NOT_FOUND) {
                        counts[previousIndex][currentIndex]++;
                    }
                    previousIndex = currentIndex;
                }
            }
        }

        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName + VOC_FILE_SUFFIX))) {

            writer.write(mVocabulary.length + " words");
            writer.write('\n'); // "\n" on every OS, as in the given model files

            for (int i = 0; i < mVocabulary.length; i++) {
                writer.write(i + "," + mVocabulary[i]);
                writer.write('\n');
            }
        }
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName + COUNTS_FILE_SUFFIX))) {

            for (int i = 0; i < mBigramCounts.length; i++) {
                for (int j = 0; j < mBigramCounts[i].length; j++) {

                    if (mBigramCounts[i][j] != 0) {
                        writer.write(i + "," + j + ":" + mBigramCounts[i][j]);
                        writer.write('\n');
                    }
                }
            }
        }
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException {
        // read the vocabulary file
        try (BufferedReader reader = new BufferedReader(
                new FileReader(fileName + VOC_FILE_SUFFIX))) {

            String firstLine = reader.readLine();
            int size = Integer.parseInt(firstLine.split(" ")[0]);

            mVocabulary = new String[size];

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2);

                int index = Integer.parseInt(parts[0]);
                String word = parts[1];

                mVocabulary[index] = word;
            }
        }

        // init counts array
        int size = mVocabulary.length;
        mBigramCounts = new int[size][size];

        // read counts file
        try (BufferedReader reader = new BufferedReader(
                new FileReader(fileName + COUNTS_FILE_SUFFIX))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("[:,]");

                int i = Integer.parseInt(parts[0]);
                int j = Integer.parseInt(parts[1]);
                int count = Integer.parseInt(parts[2]);

                mBigramCounts[i][j] = count;
            }
        }
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()) {
            return true;
        }

        String[] words = sentence.split(" ");
        for (int i = 0; i < words.length; i++) {
            if (getWordIndex(words[i]) == ELEMENT_NOT_FOUND) {
                return false;
            }
            if (i > 0 && getBigramCount(words[i - 1], words[i]) == 0) {
                return false;
            }
        }
        return true;
    }

    // Helpers for Questions 1 - 2

    /*
     * @pre: line != null
     * @post: $ret = the whitespace-separated tokens of line (an empty token for a blank line)
     */
    private static String[] splitToTokens(String line) {
        return line.trim().split("\\s+");
    }

    /*
     * @pre: 0 <= size <= words.length, and words[0 .. size-1] != null
     * @post: $ret = the index of word in words[0 .. size-1], or ELEMENT_NOT_FOUND
     */
    private static int indexInPrefix(String[] words, int size, String word) {
        for (int i = 0; i < size; i++) {
            if (words[i].equals(word)) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
