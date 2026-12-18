package ru.bemz.waybill

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.bemz.waybill.data.AppDatabase
import ru.bemz.waybill.data.DraftInput
import ru.bemz.waybill.data.TripStatus
import ru.bemz.waybill.data.WaybillRepository

/** Интеграционные тесты хранилища на временном хранилище в оперативной памяти. */
@RunWith(AndroidJUnit4::class)
class RepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: WaybillRepository

    @Before
    fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = WaybillRepository(db)
        repo.ensureData()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun seed_createsJournal() = runBlocking {
        val journal = repo.observeJournal().first()
        assertEquals(7, journal.size)
        assertEquals(2, journal.count { it.trip.status == TripStatus.DRAFT })
    }

    @Test
    fun login_checksPasswordAndActivity() = runBlocking {
        assertNotNull(repo.login("disp", "Disp123456"))
        assertNotNull(repo.login("DISP", "Disp123456"))
        assertNull(repo.login("disp", "wrong-password"))
        assertNull(repo.login("nobody", "Disp123456"))
    }

    @Test
    fun issueAndClose_updatesStatusAndOdometer() = runBlocking {
        val issued = repo.issue(6, "Орлова Марина Викторовна")
        assertTrue(issued.message, issued.ok)
        assertEquals(TripStatus.ISSUED, repo.getTrip(6)!!.status)

        val departure = repo.getTrip(6)!!.departure!!
        val closed = repo.close(6, departure + 6 * 3600_000L, 61330.0, 10.0, 25.0, "Орлова Марина Викторовна")
        assertTrue(closed.message, closed.ok)
        assertEquals(TripStatus.CLOSED, repo.getTrip(6)!!.status)
        assertEquals(61330.0, repo.activeCars().first { it.id == 2L }.odometer, 0.001)
    }

    @Test
    fun issue_withoutDeparture_isRejected() = runBlocking {
        val result = repo.issue(7, "Орлова Марина Викторовна")
        assertFalse(result.ok)
        assertEquals("Укажите время выезда с парковки.", result.message)
        assertEquals(TripStatus.DRAFT, repo.getTrip(7)!!.status)
    }

    @Test
    fun saveDraft_assignsNextNumber() = runBlocking {
        val now = System.currentTimeMillis()
        val result = repo.saveDraft(0, DraftInput(1, 2, "Завод — склад — завод", "Для собственных нужд",
            "Городское", now, now, null, null, null, false, ""))
        assertTrue(result.ok)
        assertEquals(8L, result.id)
        assertTrue(repo.getTrip(8)!!.number.endsWith("-000008"))
    }

    @Test
    fun closedTrip_cannotBeEdited() = runBlocking {
        val now = System.currentTimeMillis()
        val result = repo.saveDraft(1, DraftInput(1, 1, "Изменённый маршрут", "Для собственных нужд",
            "Городское", now, now, null, null, null, false, ""))
        assertFalse(result.ok)
        assertEquals("Изменять можно только черновик.", result.message)
    }
}
