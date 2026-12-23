plugins {
	java
	// Kotlin only compiles the tests in src/test/kotlin; the application is Java.
	kotlin("jvm") version "2.2.21"
	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.miser"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-data-redis")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	implementation("org.flywaydb:flyway-database-postgresql")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	// @Audited and @Timed are applied by aspects
	implementation("org.springframework.boot:spring-boot-starter-aspectj")
	runtimeOnly("io.micrometer:micrometer-registry-prometheus")
	// Tracing (off unless TRACING_ENABLED=true): Micrometer Tracing -> OpenTelemetry -> OTLP
	implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
	// Crash/error reporting to a self-hosted GlitchTip (Sentry protocol); off unless SENTRY_DSN is set
	implementation("io.sentry:sentry-spring-boot-4-starter:8.66.0")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.0")
	implementation(platform("software.amazon.awssdk:bom:2.33.0"))
	implementation("software.amazon.awssdk:s3")
	implementation("org.apache.commons:commons-csv:1.11.0")
	implementation("org.apache.poi:poi-ooxml:5.3.0")
	implementation("org.apache.pdfbox:pdfbox:3.0.3")
	compileOnly("org.projectlombok:lombok")
	developmentOnly("org.springframework.boot:spring-boot-docker-compose")
	runtimeOnly("org.postgresql:postgresql")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-data-redis-test")
	testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.jetbrains.kotlin:kotlin-reflect")
	testImplementation("tools.jackson.module:jackson-module-kotlin")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-starter-restclient")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-postgresql")
	testCompileOnly("org.projectlombok:lombok")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testAnnotationProcessor("org.projectlombok:lombok")
}

tasks.withType<Test> {
	useJUnitPlatform()
	// Testcontainers with colima (no Docker Desktop): the docker host is read
	// from ~/.testcontainers.properties; Ryuk must mount the socket at the
	// path it has inside the VM. Harmless on standard Docker setups.
	// Tests are self-contained: local file storage, never the developer's .env stack.
	environment("STORAGE_TYPE", "local")
	environment("S3_CREATE_BUCKET", "false")
	environment("MANAGEMENT_PORT", "0") // random management port per test context
	System.getProperty("openapi.out")?.let { systemProperty("openapi.out", it) } // OpenApiContractTest export
	if (System.getenv("TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE") == null) {
		environment("TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE", "/var/run/docker.sock")
	}
}

// Fake bank + card statements for demos and dev accounts (never real data):
//   ./gradlew syntheticStatements -Pmonths=18 -Pseed=42   -> build/synthetic/{bank,card}.csv
tasks.register<JavaExec>("syntheticStatements") {
	group = "miser"
	description = "Generate synthetic bank and card CSV statements"
	dependsOn("testClasses")
	classpath = sourceSets["test"].runtimeClasspath
	mainClass.set("com.miser.moneyTracker.synthetic.SyntheticLedger")
	args(
		(project.findProperty("months") ?: "18").toString(),
		(project.findProperty("seed") ?: "42").toString(),
		layout.buildDirectory.dir("synthetic").get().asFile.absolutePath,
	)
}
