import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
	java
	id("org.springframework.boot") version "4.1.2"
	id("io.spring.dependency-management") version "1.1.7"
	id("net.ltgt.errorprone") version "5.2.0"
}

group = "com.sendistudio"
version = "0.0.1-SNAPSHOT"
description = "Base project for Spring Boot with gradle"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// Null safety: JSpecify annotations (@NullMarked per package, @Nullable where null is allowed), enforced at
	// compile time by NullAway. A possible null dereference or a null passed where it is not allowed fails the build.
	implementation("org.jspecify:jspecify:1.0.0")
	errorprone("com.google.errorprone:error_prone_core:2.51.0")
	errorprone("com.uber.nullaway:nullaway:0.14.3")

	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("com.github.ulisesbocchio:jasypt-spring-boot-starter:4.0.4")

	// JWT
	implementation("io.jsonwebtoken:jjwt-api:0.13.0")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")

	// Security
	implementation("org.springframework.boot:spring-boot-starter-security")

	// annotation processor
	annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
	annotationProcessor("org.projectlombok:lombok")

	// compile only
	compileOnly("org.projectlombok:lombok")

	// dev only
	developmentOnly("org.springframework.boot:spring-boot-devtools")

	// test
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testImplementation("org.junit.platform:junit-platform-launcher")
	testImplementation("org.junit.jupiter:junit-jupiter")
	testImplementation("org.mockito:mockito-junit-jupiter")
	testCompileOnly("org.projectlombok:lombok")
	testAnnotationProcessor("org.projectlombok:lombok")

	// Scalar API Reference
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-scalar:3.2.0")
	implementation("io.swagger.core.v3:swagger-annotations:2.2.55")

	// JSON-P APIs
	implementation("jakarta.json:jakarta.json-api")
	runtimeOnly("org.eclipse.parsson:jakarta.json:1.1.9")

	// Persistence: JPA/Hibernate entities validated against the schema (ddl-auto=validate), Flyway owns the schema
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	// app/dialects/SqliteDialect compiles against it; it is bundled at runtime only for the sqlite engine
	compileOnly("org.hibernate.orm:hibernate-community-dialects")

	// Per-engine runtime artifacts: JDBC driver, Flyway database module, and the Hibernate dialect when it is not
	// part of hibernate-core. Every `engine:` found in properties/database.yaml is bundled, so changing the engine
	// there is the only step needed. Override for slim builds (e.g. Docker) with -PdbEngines=postgresql
	// (comma-separated). Add a new engine: one entry here + one constant in app/properties/DatabaseEngine.java
	val engineArtifacts = mapOf(
		"sqlite" to listOf(
			"org.xerial:sqlite-jdbc:3.47.1.0",
			"org.hibernate.orm:hibernate-community-dialects", // SQLiteDialect; Flyway supports SQLite in core
		),
		"postgresql" to listOf(
			"org.postgresql:postgresql",
			"org.flywaydb:flyway-database-postgresql",
		),
		"mysql" to listOf(
			"com.mysql:mysql-connector-j",
			"org.flywaydb:flyway-mysql",
		),
		"oracle" to listOf(
			"com.oracle.database.jdbc:ojdbc11",
			"org.flywaydb:flyway-database-oracle",
		),
	)

	// Matches `engine: sqlite` and `engine: ${DB_ENGINE:postgresql}` (placeholder default)
	val engineRegex = Regex("""engine:\s*(?:\$\{[^:}]+:)?([A-Za-z]+)\}?""")
	val databaseYaml = file("src/main/resources/properties/database.yaml")

	val dbEngines = (findProperty("dbEngines") as String?)
		?.split(",")?.map { it.trim().lowercase() }?.filter { it.isNotEmpty() }?.toSet()
		?: databaseYaml.takeIf { it.exists() }?.let { yaml ->
			engineRegex.findAll(yaml.readText()).map { it.groupValues[1].lowercase() }.toSet()
		}?.takeIf { it.isNotEmpty() }
		?: setOf("sqlite").also {
			logger.warn("No engines found in database.yaml — defaulting to sqlite only")
		}

	dbEngines.forEach { engine ->
		val artifacts = engineArtifacts[engine]
			?: error("Unknown dbEngine '$engine'. Supported: ${engineArtifacts.keys}")
		artifacts.forEach { runtimeOnly(it) }
	}

	// Integration tests always run against a throwaway SQLite file, whatever engine the app is built for
	engineArtifacts.getValue("sqlite").forEach { testRuntimeOnly(it) }
}

tasks.withType<JavaCompile>().configureEach {
	options.errorprone {
		// only the null checks run; other Error Prone checks stay off so the build stays focused
		disableAllChecks.set(true)
		check("NullAway", CheckSeverity.ERROR)
		option("NullAway:OnlyNullMarked", "true")
		option("NullAway:JSpecifyMode", "true")
		option("NullAway:CheckOptionalEmptiness", "true")
	}
	// lets NullAway read type-use annotations on generics from compiled classes (JSpecify mode)
	options.compilerArgs.add("-XDaddTypeAnnotationsToSymbol=true")
}

tasks.named<JavaCompile>("compileTestJava") {
	// tests build fixtures and assert on nulls freely; production code is the one held to the null contract
	options.errorprone.enabled.set(false)
}

tasks.withType<Test> {
	useJUnitPlatform()

	testLogging {
		showStandardStreams = true
		events("passed", "skipped", "failed", "standard_out", "standard_error")
	}
}
