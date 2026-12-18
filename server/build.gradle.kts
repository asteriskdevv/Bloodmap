import groovy.json.JsonSlurper
import java.util.Properties

plugins {
	kotlin("jvm") version "2.3.21"
	kotlin("plugin.spring") version "2.3.21"
	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "2.3.21"
}

group = "io.github.asteriskdevv"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-h2console")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("tools.jackson.module:jackson-module-kotlin")
	runtimeOnly("com.h2database:h2")
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.mockito.kotlin:mockito-kotlin:3.2.0")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
	}
}

allOpen {
	annotation("jakarta.persistence.Entity")
	annotation("jakarta.persistence.MappedSuperclass")
	annotation("jakarta.persistence.Embeddable")
}

tasks.withType<Test> {
	useJUnitPlatform() {

	}
	testLogging {
		showStandardStreams = true
	}
}

tasks.register("setup") {
	group = "bloodmap"
	description = "Configure environment variables for application and server"

	val rootDir = projectDir.parentFile

	doLast {
		val envFile = rootDir.resolve(".env")
		if(!envFile.exists()) {
			throw GradleException("'.env' file not found. Copy '.env.example' and rename as '.env'.")
		}

		val googleServicesFile = rootDir.resolve("android/app/google-services.json")
		if(!googleServicesFile.exists()) {
			throw GradleException("'google-services.json' file not found. ")
		}

		val googleServicesJson = JsonSlurper().parse(googleServicesFile) as Map<*, *>
		val projectInfo = googleServicesJson.get("project_info") as? Map<*, *>
        val projectId = projectInfo?.get("project_id") as? String
            ?: throw GradleException("Failed to extract project id from 'google-services.json'. make sure to put a validated file from Firebase.")

        val properties = Properties()
		envFile.inputStream().use { stream ->
			properties.load(stream)
		}

		val mapsApiKey = properties.getProperty("MAPS_API_KEY")
		val baseUrl = properties.getProperty("BASE_URL")
		val username = properties.getProperty("postgres_username")
		val password = properties.getProperty("postgres_password")
		val adminEmail = properties.getProperty("admin_email", "")

		if(mapsApiKey.isNullOrBlank()) throw GradleException("API key cannot be blank.")
		if(baseUrl.isNullOrBlank()) throw GradleException("Base URL cannot be blank.")
		if(!baseUrl.endsWith("/")) throw GradleException("Base URL must end with a slash")
		if(username.isNullOrBlank()) throw GradleException("Username cannot be blank.")
		if(password.isNullOrBlank()) throw GradleException("Password cannot be blank.")

		val appEnvFile = rootDir.resolve("android/local.properties")
		val appProperties = Properties()

		if(appEnvFile.exists()) {
			appEnvFile.inputStream().use { stream ->
				appProperties.load(stream)
			}
		}

		appProperties.setProperty("MAPS_API_KEY", mapsApiKey)
		appProperties.setProperty("BASE_URL", baseUrl)

		appEnvFile.outputStream().use { stream ->
			appProperties.store(stream, null)
		}

		println("App environment configured successfully.")

		val serverEnvFile = rootDir.resolve("server/.env")
		serverEnvFile.writeText(
			"""
			postgres_username=$username
			postgres_password=$password
			admin_email=$adminEmail
			firebase_project_id=$projectId
			""".trimIndent() + "\n"
		)

		println("Server environment configured successfully.")
	}
}

tasks.register("run") {
	group = "bloodmap"
	description = "Automate preparing dependencies and run server."

	dependsOn("runDB", "bootRun")
}

tasks.register<Exec>("runDB") {
	group = "bloodmap"
	description = "Start PostgreSQL container."

	commandLine("docker", "compose", "up", "-d", "--wait", "--wait-timeout", "90")
}

tasks.named("bootRun") {
	mustRunAfter("runDB")
	group = "bloodmap"
	description = "Start SpringBoot server."
}
