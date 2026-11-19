package io.github.asteriskdevv.bloodmap

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class BloodmapServerApplication

fun main(args: Array<String>) {
	runApplication<BloodmapServerApplication>(*args)

}
