package io.github.asteriskdevv.bloodmap

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class InitDataLoader(
    private val markerRepository: MarkerRepository
) : CommandLineRunner {
    override fun run(vararg args: String) {
        if(markerRepository.count() <= 0) {
            val aliveMarker = Marker(null, "alive marker", 0.0, 0.0)
            val deadMarker = Marker(null, "dead marker", 0.0, 0.0, Instant.now())
            markerRepository.saveAll(listOf(aliveMarker, deadMarker))
        }
    }
}