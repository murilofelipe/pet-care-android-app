package com.murilo.petcare.data

import com.murilo.petcare.data.photo.inSampleSizeFor
import com.murilo.petcare.data.photo.petPhotoFile
import com.murilo.petcare.data.photo.targetSizeFor
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PetPhotoTest {

    @Test
    fun `caminho fica em filesDir pets id jpg`() {
        assertEquals(File("/data/files/pets/abc.jpg"), petPhotoFile(File("/data/files"), "abc"))
    }

    @Test
    fun `inSampleSize e potencia de 2 que mantem o lado maior ao menos no limite`() {
        assertEquals(1, inSampleSizeFor(800, 600))
        assertEquals(1, inSampleSizeFor(1024, 1024))
        assertEquals(1, inSampleSizeFor(2047, 1000)) // 2047/2 = 1023 < 1024
        assertEquals(2, inSampleSizeFor(2048, 1000))
        assertEquals(2, inSampleSizeFor(4000, 3000)) // 4000/4 = 1000 < 1024
        assertEquals(2, inSampleSizeFor(3000, 4000)) // usa o lado maior, retrato também
        assertEquals(8, inSampleSizeFor(8192, 100))
    }

    @Test
    fun `dimensao alvo limita o lado maior a 1024 e preserva proporcao`() {
        assertEquals(1024 to 768, targetSizeFor(4000, 3000))
        assertEquals(768 to 1024, targetSizeFor(3000, 4000))
        assertEquals(1024 to 1024, targetSizeFor(2000, 2000))
    }

    @Test
    fun `dimensao alvo nunca amplia e nunca zera um lado`() {
        assertEquals(640 to 480, targetSizeFor(640, 480))
        assertEquals(1024 to 1, targetSizeFor(100_000, 5))
    }
}
