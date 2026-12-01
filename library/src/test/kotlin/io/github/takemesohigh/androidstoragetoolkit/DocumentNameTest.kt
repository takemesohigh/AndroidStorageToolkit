package io.github.takemesohigh.androidstoragetoolkit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DocumentNameTest {
    @Test
    fun validatesNormalName() {
        assertEquals("notes.txt", DocumentName.validate("notes.txt"))
    }

    @Test
    fun rejectsEmptyName() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentName.validate("")
        }
    }

    @Test
    fun rejectsPathSeparators() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentName.validate("folder/notes.txt")
        }
    }

    @Test
    fun rejectsDotNames() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentName.validate("..")
        }
    }

    @Test
    fun rejectsLongName() {
        assertThrows(IllegalArgumentException::class.java) {
            DocumentName.validate("x".repeat(256))
        }
    }
}
