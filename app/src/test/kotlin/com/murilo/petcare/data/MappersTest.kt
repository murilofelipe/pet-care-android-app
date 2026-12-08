package com.murilo.petcare.data

import com.murilo.petcare.data.remote.dto.ExpenseDto
import com.murilo.petcare.data.remote.dto.HealthRecordDto
import com.murilo.petcare.data.remote.dto.PetDto
import com.murilo.petcare.data.remote.dto.SupplyDto
import com.murilo.petcare.data.repository.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun `PetDto vira PetEntity e nome nulo vira vazio`() {
        val dto = PetDto(
            id = "p1", ownerId = "u1", ownerName = "Ana", name = null, species = "DOG",
            breed = "SRD", weight = 8.5, status = "ACTIVE",
        )

        val e = dto.toEntity(shared = true)

        assertEquals("p1", e.id)
        assertEquals("", e.name)
        assertEquals("DOG", e.species)
        assertEquals(8.5, e.weight!!, 0.0)
        assertTrue(e.shared)
        assertNull(e.birthDate)
    }

    @Test
    fun `HealthRecordDto mapeia animalId para petId`() {
        val dto = HealthRecordDto(
            id = "h1", animalId = "p1", type = "VACCINE", description = "V10",
            date = "2026-01-10", nextDueDate = "2027-01-10", cost = 90.0, vaccineBatch = "L1",
        )

        val e = dto.toEntity()

        assertEquals("p1", e.petId)
        assertEquals("VACCINE", e.type)
        assertEquals("2027-01-10", e.nextDueDate)
        assertEquals("L1", e.vaccineBatch)
        assertEquals(90.0, e.cost!!, 0.0)
    }

    @Test
    fun `ExpenseDto mapeia animalId e animalName`() {
        val dto = ExpenseDto(
            id = "e1", animalId = "p1", animalName = "Rex", description = "Ração",
            amount = 120.0, category = "FOOD", date = "2026-02-01", recurring = true,
        )

        val e = dto.toEntity()

        assertEquals("p1", e.petId)
        assertEquals("Rex", e.petName)
        assertEquals(120.0, e.amount, 0.0)
        assertTrue(e.recurring)
    }

    @Test
    fun `SupplyDto mantem campos e default de quantidade`() {
        val e = SupplyDto(id = "s1", name = "Coleira", category = "ACCESSORY").toEntity()

        assertEquals("Coleira", e.name)
        assertEquals(1.0, e.quantity, 0.0)
        assertNull(e.replacementDate)
        assertFalse(e.name.isEmpty())
    }
}
