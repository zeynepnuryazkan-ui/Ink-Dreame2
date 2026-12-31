package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.InkDreamsDatabase
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.DistrictVenue
import com.example.data.model.FurnitureKind
import com.example.data.model.GenderIdentity
import com.example.data.model.HOME_TIER_SPECS
import com.example.data.model.ISTANBUL_COURT_CASES
import com.example.data.model.POOL_CENTER_X
import com.example.data.model.POOL_HALF_W
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerProfile
import com.example.data.model.SimCareer
import com.example.data.model.VISUAL_NOVEL_STORIES
import com.example.data.model.furnitureFrontSpot
import com.example.data.model.furnitureHalfExtents
import com.example.data.model.homeGridToWorld
import com.example.data.model.resolveFurnitureCollision
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameSystemsTest {

    @Test
    fun `fridge collision prevents sim from entering inside fridge bounds`() {
        val fridge = PlacedFurniture(
            id = "f1",
            userId = "u1",
            kind = FurnitureKind.FRIDGE,
            gridX = 2,
            gridZ = 1,
            rotationQuarter = 0
        )
        val (fx, fz) = homeGridToWorld(2, 1)
        val (hx, hz) = furnitureHalfExtents(FurnitureKind.FRIDGE)

        // Sim walking straight from outside toward fridge center gets pushed outside
        val (rx, rz) = resolveFurnitureCollision(
            oldX = fx,
            oldZ = fz + 1.2f,
            targetX = fx,
            targetZ = fz,
            furniture = listOf(fridge)
        )
        val insideFridge = abs(rx - fx) < hx && abs(rz - fz) < hz
        assertFalse("Sim must not clip inside FRIDGE", insideFridge)

        // Sim somehow trapped inside fridge gets pushed cleanly outside on next tick
        val (ex, ez) = resolveFurnitureCollision(
            oldX = fx,
            oldZ = fz,
            targetX = fx,
            targetZ = fz,
            furniture = listOf(fridge)
        )
        val stillInside = abs(ex - fx) < hx && abs(ez - fz) < hz
        assertFalse("Trapped sim must escape FRIDGE collision box", stillInside)

        // Front spot stands clear in front of fridge
        val (sx, sz) = furnitureFrontSpot(fridge)
        val frontInside = abs(sx - fx) < hx && abs(sz - fz) < hz
        assertFalse("furnitureFrontSpot must stand outside FRIDGE bounds", frontInside)
    }

    @Test
    fun `villa and yali home tiers include pool safely clear of city roads`() {
        assertEquals(5, HOME_TIER_SPECS.size)
        assertTrue(HOME_TIER_SPECS[3].hasPool)
        assertTrue(HOME_TIER_SPECS[4].hasPool)
        // East road sits around X >= 9.6f, pool edge + deck must remain safely < 9.55f
        assertTrue("Pool east edge must clear road", POOL_CENTER_X + POOL_HALF_W < 9.55f)
    }

    @Test
    fun `requested careers and city venues exist`() {
        val careers = SimCareer.entries.toSet()
        assertTrue(careers.contains(SimCareer.WORKER))
        assertTrue(careers.contains(SimCareer.GAMER))
        assertTrue(careers.contains(SimCareer.JUDGE))

        val venues = DistrictVenue.entries.toSet()
        assertTrue(venues.contains(DistrictVenue.HOSPITAL))
        assertTrue(venues.contains(DistrictVenue.PHARMACY))
        assertTrue(venues.contains(DistrictVenue.CINEMA))
        assertTrue(venues.contains(DistrictVenue.WORKPLACE))
        assertTrue(venues.contains(DistrictVenue.COURTHOUSE))
    }

    @Test
    fun `court cases and visual novel graphs are structurally valid`() {
        assertTrue(ISTANBUL_COURT_CASES.size >= 5)
        ISTANBUL_COURT_CASES.forEach { courtCase ->
            assertTrue(courtCase.choices.any { it.isFairVerdict })
        }

        assertTrue(VISUAL_NOVEL_STORIES.size >= 3)
        VISUAL_NOVEL_STORIES.forEach { story ->
            assertNotNull("Start node missing for ${story.id}", story.nodes[story.startNodeId])
            assertTrue("No ending node in ${story.id}", story.nodes.values.any { it.isEnding })
            story.nodes.values.forEach { node ->
                node.choices.forEach { choice ->
                    assertNotNull(
                        "Dangling nextNodeId ${choice.nextNodeId} in ${story.id}",
                        story.nodes[choice.nextNodeId]
                    )
                }
            }
        }
    }

    @Test
    fun `room registration persists preferred gender and spouse prenup profile fields`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val reg = repo.registerInGame(
                username = "hakim_test",
                displayName = "Zeynep Hakim",
                password = "secret123",
                preferredGender = GenderIdentity.NON_BINARY.name
            )
            assertTrue(reg.isSuccess)
            val uid = reg.getOrThrow()

            val acc = repo.getAccountSummary(uid)
            assertNotNull(acc)
            assertEquals(GenderIdentity.NON_BINARY.name, acc?.preferredGender)

            val profile = PlayerProfile(
                id = uid,
                userId = uid,
                fullName = "Zeynep Hakim",
                penName = "Zeynep",
                gender = acc!!.preferredGender,
                careerId = SimCareer.JUDGE.name,
                money = 12000L,
                spouseName = "Defne Karahan",
                spouseMoney = 24000L,
                prenupSigned = true,
                homeTier = 4
            )
            repo.createProfile(profile)
            val saved = repo.observeProfile(uid).first()
            assertNotNull(saved)
            assertEquals(GenderIdentity.NON_BINARY.name, saved?.gender)
            assertEquals(24000L, saved?.spouseMoney)
            assertTrue(saved?.prenupSigned == true)
            assertEquals(4, saved?.homeTier)
        } finally {
            db.close()
        }
    }
}
