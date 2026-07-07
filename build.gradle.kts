import org.gradle.kotlin.dsl.implementation

plugins {
    java
    id("org.springframework.boot") version "4.1.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.module_2_5"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

val jjwtVersion = "0.13.0"
val awsSdkVersion = "2.46.16"
val swagger = "3.0.3"
var r2dbcVersion = "1.1.2.RELEASE"
var postgresqlVersion = "42.7.11"
var flywayVersion = "12.9.0"
var jsr305Version = "3.0.2"
var mapstructVersion = "1.6.3"
var jaxbVersion = "4.0.5"
var lomboxMapstract = "0.2.0"
var testContainersVersion = "2.0.5"
var testContainersJUnitVersion = "1.21.4"
var hibernateValidator = "9.0.1.Final"


dependencies {
    // React
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:${swagger}")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")

    // Spring
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.session:spring-session-core")

    // BD
    implementation("org.postgresql:r2dbc-postgresql:${r2dbcVersion}")
    implementation("org.postgresql:postgresql:${postgresqlVersion}")
    implementation("org.hibernate.validator:hibernate-validator:$hibernateValidator")

    // Flyway
    implementation ("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")

    // Annotation
    implementation ("com.google.code.findbugs:jsr305:$jsr305Version")

    // Mapper
    implementation ("org.mapstruct:mapstruct:${mapstructVersion}")
    annotationProcessor("org.mapstruct:mapstruct-processor:${mapstructVersion}")
    implementation("jakarta.xml.bind:jakarta.xml.bind-api:${jaxbVersion}")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:${lomboxMapstract}")

    // JWT
    implementation("io.jsonwebtoken:jjwt-api:${jjwtVersion}")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:${jjwtVersion}")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:${jjwtVersion}")

    // Util
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // AWS S3 / MinIO
    implementation("software.amazon.awssdk:s3:$awsSdkVersion")

    // @ConfigurationProperties
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    // Tests
    testImplementation ("org.springframework.boot:spring-boot-starter-test")
    testImplementation ("io.projectreactor:reactor-test")

    // Testcontainers
    testImplementation("org.testcontainers:testcontainers:${testContainersVersion}")
    testImplementation("org.testcontainers:junit-jupiter:${testContainersJUnitVersion}")
    testImplementation ("org.testcontainers:postgresql:$testContainersJUnitVersion")
    testImplementation ("org.testcontainers:r2dbc:$testContainersJUnitVersion")
    testImplementation ("org.springframework.security:spring-security-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
}