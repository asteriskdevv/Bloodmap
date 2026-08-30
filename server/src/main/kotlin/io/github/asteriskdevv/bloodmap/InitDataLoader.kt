package io.github.asteriskdevv.bloodmap

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import java.time.Instant

@Profile("development")
@Component
class InitDataLoader(
    private val markerRepository: MarkerRepository
) : CommandLineRunner {
    override fun run(vararg args: String) {
        if(markerRepository.count() <= 0) {
            val aliveMarker = Marker(null, "alive marker", 0.0, 0.0, null, setOf(BloodType.B_NEG, BloodType.AB_POS))
            val deadMarker = Marker(null, "dead marker", 0.0, 0.0, Instant.now(), setOf(BloodType.A_NEG))
            markerRepository.saveAll(listOf(aliveMarker, deadMarker))
        }
    }
}