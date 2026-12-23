package townsquare

import org.junit.jupiter.api.AfterEach

class TownsquarePlaywrightTest : TownsquareContract {
    override val driver = PlaywrightTownsquareDriver()

    @AfterEach
    fun close() = driver.close()
}
