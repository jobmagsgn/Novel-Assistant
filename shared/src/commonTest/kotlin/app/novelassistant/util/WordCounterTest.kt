package app.novelassistant.util

import kotlin.test.Test
import kotlin.test.assertEquals

class WordCounterTest {
    @Test fun emptyAndBlank() {
        assertEquals(0, WordCounter.count(""))
        assertEquals(0, WordCounter.count("   \n\t "))
    }

    @Test fun plainSentence() = assertEquals(4, WordCounter.count("The cat sat down."))

    @Test fun markdownSyntaxIsIgnored() {
        assertEquals(5, WordCounter.count("# Chapter One\n\n**Bold** and _italic_"))
        assertEquals(3, WordCounter.count("> quoted text here"))
    }

    @Test fun sceneBreaksAreNotWords() {
        assertEquals(2, WordCounter.count("Before\n\n* * *\n\nAfter"))
        assertEquals(2, WordCounter.count("Before\n\n###\n\nAfter"))
        assertEquals(2, WordCounter.count("Before\n\n---\n\nAfter"))
    }

    @Test fun contractionsAndHyphensCountOnce() {
        assertEquals(3, WordCounter.count("Don't be well-known"))
        assertEquals(2, WordCounter.count("It’s fine"))
    }

    @Test fun linkTargetsIgnored() = assertEquals(2, WordCounter.count("[click here](https://example.com/a-b-c)"))

    @Test fun numbersAndUnicode() {
        assertEquals(4, WordCounter.count("Chapter 12: Zoë’s café"))
    }

    @Test fun dashesBetweenWordsSeparate() = assertEquals(2, WordCounter.count("wait — no"))
}
