package io.github.asteriskdevv.bloodmap

import io.github.asteriskdevv.bloodmap.entities.Marker
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

@Profile("postgres")
@Component
class InitDataLoader(
    private val markerRepository: MarkerRepository
) : CommandLineRunner {
    override fun run(vararg args: String) {
        if(markerRepository.count() <= 0) {
            val marker1 = Marker(
                id = null,
                name = "Melbourne CBD Blood Bank",
                lat = -37.808641,
                lng = 144.963670,
                shortages = setOf(BloodType.A_POS, BloodType.O_POS)
            )
            val marker2 = Marker(
                id = null,
                name = "Parkville Blood Bank",
                lat = -37.799374,
                lng = 144.956809,
                shortages = setOf(BloodType.A_POS, BloodType.AB_NEG)
            )
            val marker3 = Marker(
                id = null,
                name = "Docklands Blood Bank",
                lat = -37.818379,
                lng = 144.949878,
                shortages = setOf(BloodType.AB_NEG, BloodType.O_NEG, BloodType.B_NEG)
            )
            markerRepository.saveAll(listOf(marker1, marker2, marker3))
        }
    }
}